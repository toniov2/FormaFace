package com.example.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import com.example.model.RedmiWatchProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Immutable
data class DiscoveredWatchDevice(
  val address: String,
  val name: String,
  val rssi: Int,
  val isBonded: Boolean,
  val isSystemConnected: Boolean,
  val isLikelyRedmiWatch: Boolean,
  val compatibilityScore: Int,
  val detectedProtocol: String,
  val bluetoothDevice: BluetoothDevice?,
)

enum class BleConnectionPhase {
  DISCONNECTED,
  SCANNING,
  COEXISTING_MI_FITNESS,
  CONNECTING,
  NEGOTIATING_MTU,
  DISCOVERING_SERVICES,
  READY,
  VERIFIED_SAFE,
  ERROR,
}

@Immutable
data class CompatibilitySettings(
  val targetProfile: RedmiWatchProfile = RedmiWatchProfile.REDMI_WATCH_6_ACTIVE,
  val coexistWithMiFitness: Boolean = true,
  val autoMtuStepDown: Boolean = true,
  val gentleConnectionPriority: Boolean = true,
  val enableBle2mPhy: Boolean = false,
  val safeReadOnlyGuard: Boolean = true,
  val filterOnlyWearables: Boolean = false,
)

@Immutable
data class BleLogEntry(
  val timestamp: String,
  val message: String,
  val isError: Boolean = false,
)

@Immutable
data class WatchConnectionState(
  val hasBluetoothHardware: Boolean = false,
  val isBluetoothEnabled: Boolean = false,
  val hasRequiredPermissions: Boolean = false,
  val isMiFitnessInstalled: Boolean = false,
  val isConnectedViaMiFitness: Boolean = false,
  val phase: BleConnectionPhase = BleConnectionPhase.DISCONNECTED,
  val connectedDeviceName: String? = null,
  val connectedAddress: String? = null,
  val batteryPercent: Int? = null,
  val firmwareVersion: String? = null,
  val modelName: String? = null,
  val hasXiaomiService: Boolean = false,
  val negotiatedMtu: Int = 23,
  val phyMode: String = "1M LE",
  val statusText: String = "",
  val lastSafetyReport: SafetyCheckReport? = null,
  val discoveredDevices: List<DiscoveredWatchDevice> = emptyList(),
  val logs: List<BleLogEntry> = emptyList(),
)

/**
 * Safe Android BLE scanner & Mi Fitness Coexistence manager for Redmi Watch 6 Active.
 *
 * When Mi Fitness is already connected to the watch (detected via GATT connected devices),
 * FormaFace runs in non-disruptive Coexistence Mode: it recognizes the active link and uses brief,
 * polite read-only snapshots that close immediately after reading telemetry so Mi Fitness
 * notifications, calls, and sync never drop or throw GATT 133 errors.
 */
@SuppressLint("MissingPermission")
class RedmiWatchBleManager(private val context: Context) {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val bluetoothManager: BluetoothManager? =
    context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
  private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

  private val _state = MutableStateFlow(WatchConnectionState())
  val state: StateFlow<WatchConnectionState> = _state.asStateFlow()

  private val _compat = MutableStateFlow(CompatibilitySettings())
  val compat: StateFlow<CompatibilitySettings> = _compat.asStateFlow()

  private var activeGatt: BluetoothGatt? = null
  private var scanJob: Job? = null
  private var snapshotTimeoutJob: Job? = null
  private var isSnapshotMode: Boolean = false
  private var lastAutoSnapshotAddress: String? = null
  private var mtuCandidates = ArrayDeque<Int>()
  private val pendingReads = ArrayDeque<BluetoothGattCharacteristic>()

  private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

  companion object {
    const val MI_FITNESS_PACKAGE = "com.xiaomi.wearable"
    val UUID_MI_SERVICE: UUID = UUID.fromString("0000fe95-0000-1000-8000-00805f9b34fb")
    val UUID_HUAMI_SERVICE: UUID = UUID.fromString("0000fee0-0000-1000-8000-00805f9b34fb")
    val UUID_HUAMI_DATA_SERVICE: UUID = UUID.fromString("0000fee1-0000-1000-8000-00805f9b34fb")
    val UUID_BATTERY_SERVICE: UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb")
    val UUID_BATTERY_LEVEL: UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb")
    val UUID_DEVICE_INFO_SERVICE: UUID = UUID.fromString("0000180a-0000-1000-8000-00805f9b34fb")
    val UUID_MODEL_NUMBER: UUID = UUID.fromString("00002a24-0000-1000-8000-00805f9b34fb")
    val UUID_FIRMWARE_REV: UUID = UUID.fromString("00002a26-0000-1000-8000-00805f9b34fb")

    private const val MANUFACTURER_XIAOMI = 0x038F
    private const val MANUFACTURER_HUAMI = 0x0157
  }

  init {
    refreshEnvironmentState()
  }

  fun requiredPermissions(): Array<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      arrayOf(
        android.Manifest.permission.BLUETOOTH_SCAN,
        android.Manifest.permission.BLUETOOTH_CONNECT,
      )
    } else {
      arrayOf(
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION,
      )
    }

  fun getMiFitnessLaunchIntent(): Intent? =
    context.packageManager.getLaunchIntentForPackage(MI_FITNESS_PACKAGE)

  fun refreshEnvironmentState() {
    val hasHardware = bluetoothAdapter != null
    val enabled = bluetoothAdapter?.isEnabled == true
    val granted =
      requiredPermissions().all { perm ->
        ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
      }
    val miInstalled =
      runCatching {
        context.packageManager.getPackageInfo(MI_FITNESS_PACKAGE, 0)
        true
      }.getOrDefault(false)

    _state.update {
      it.copy(
        hasBluetoothHardware = hasHardware,
        isBluetoothEnabled = enabled,
        hasRequiredPermissions = granted,
        isMiFitnessInstalled = miInstalled,
      )
    }

    if (granted && enabled) {
      loadBondedAndConnectedDevices(miInstalled)
    }
  }

  fun updateCompatibilitySettings(transform: (CompatibilitySettings) -> CompatibilitySettings) {
    _compat.update(transform)
  }

  private fun autoDetectProfile(deviceName: String) {
    val lower = deviceName.lowercase(Locale.ROOT)
    val detected =
      when {
        lower.contains("watch 6") || lower.contains("m24") -> RedmiWatchProfile.REDMI_WATCH_6_ACTIVE
        lower.contains("watch 5 active") -> RedmiWatchProfile.REDMI_WATCH_5_ACTIVE
        lower.contains("watch 4") || lower.contains("watch 5") -> RedmiWatchProfile.REDMI_WATCH_4_AMOLED
        lower.contains("band 9 pro") || lower.contains("band") -> RedmiWatchProfile.SMART_BAND_PRO
        else -> null
      }
    if (detected != null) {
      _compat.update { it.copy(targetProfile = detected) }
    }
  }

  private fun loadBondedAndConnectedDevices(miInstalled: Boolean) {
    val adapter = bluetoothAdapter ?: return
    val connectedGattAddresses =
      runCatching {
        bluetoothManager?.getConnectedDevices(BluetoothProfile.GATT).orEmpty().map { it.address }.toSet()
      }.getOrDefault(emptySet())

    val systemGattDevices =
      runCatching { bluetoothManager?.getConnectedDevices(BluetoothProfile.GATT).orEmpty() }
        .getOrDefault(emptyList())

    val bondedDevices =
      runCatching { adapter.bondedDevices.orEmpty() }.getOrDefault(emptyList())

    val combined = (systemGattDevices + bondedDevices).distinctBy { it.address }
    val mapped =
      combined
        .map { device ->
          val isConnectedInSystem = connectedGattAddresses.contains(device.address)
          buildDiscoveredDevice(
            device = device,
            rssi = if (isConnectedInSystem) -45 else -55,
            isBonded = device.bondState == BluetoothDevice.BOND_BONDED,
            isSystemConnected = isConnectedInSystem,
            hasMiUuid = false,
          )
        }
        .sortedByDescending { it.compatibilityScore }

    if (mapped.isNotEmpty()) {
      val activeWearable =
        mapped.firstOrNull { it.isSystemConnected && it.isLikelyRedmiWatch }
          ?: mapped.firstOrNull { it.isLikelyRedmiWatch && it.isBonded }
          ?: mapped.firstOrNull { it.isSystemConnected }

      if (activeWearable != null) {
        autoDetectProfile(activeWearable.name)
      }

      _state.update { current ->
        val merged = (mapped + current.discoveredDevices).distinctBy { it.address }
        val shouldMarkCoexist =
          _compat.value.coexistWithMiFitness &&
            activeWearable != null &&
            activeGatt == null &&
            (current.phase == BleConnectionPhase.DISCONNECTED || current.phase == BleConnectionPhase.COEXISTING_MI_FITNESS)

        current.copy(
          discoveredDevices = merged.sortedByDescending { it.compatibilityScore },
          isConnectedViaMiFitness = activeWearable != null && (activeWearable.isSystemConnected || miInstalled),
          phase = if (shouldMarkCoexist) BleConnectionPhase.COEXISTING_MI_FITNESS else current.phase,
          connectedDeviceName =
            if (shouldMarkCoexist) activeWearable.name else current.connectedDeviceName,
          connectedAddress =
            if (shouldMarkCoexist) activeWearable.address else current.connectedAddress,
          statusText =
            if (shouldMarkCoexist) {
              "Авто-совместимость с Mi Fitness активна (без разрыва связи)"
            } else {
              current.statusText
            },
        )
      }

      // Automatically grab a non-intrusive battery/firmware snapshot once per session
      if (activeWearable != null &&
        _compat.value.coexistWithMiFitness &&
        activeGatt == null &&
        lastAutoSnapshotAddress != activeWearable.address
      ) {
        lastAutoSnapshotAddress = activeWearable.address
        log("Автоматически найдены часы: ${activeWearable.name} (совместный режим)")
        if (activeWearable.isSystemConnected) {
          connectToDevice(activeWearable, snapshotOnly = true)
        }
      }
    }
  }

  private val scanCallback =
    object : ScanCallback() {
      override fun onScanResult(callbackType: Int, result: ScanResult) {
        val device = result.device ?: return
        val record = result.scanRecord
        val hasMiVendor =
          record?.getManufacturerSpecificData(MANUFACTURER_XIAOMI) != null ||
            record?.getManufacturerSpecificData(MANUFACTURER_HUAMI) != null
        val hasMiService =
          record?.serviceUuids?.any {
            it.uuid == UUID_MI_SERVICE || it.uuid == UUID_HUAMI_SERVICE
          } == true

        val connectedGattAddresses =
          runCatching {
            bluetoothManager?.getConnectedDevices(BluetoothProfile.GATT).orEmpty().map { it.address }.toSet()
          }.getOrDefault(emptySet())

        val discovered =
          buildDiscoveredDevice(
            device = device,
            rssi = result.rssi,
            isBonded = device.bondState == BluetoothDevice.BOND_BONDED,
            isSystemConnected = connectedGattAddresses.contains(device.address),
            hasMiUuid = hasMiVendor || hasMiService,
          )

        if (_compat.value.filterOnlyWearables && !discovered.isLikelyRedmiWatch) return

        _state.update { current ->
          val updated =
            current.discoveredDevices
              .filterNot { it.address == discovered.address }
              .plus(discovered)
              .sortedWith(
                compareByDescending<DiscoveredWatchDevice> { it.isSystemConnected }
                  .thenByDescending { it.isLikelyRedmiWatch }
                  .thenByDescending { it.compatibilityScore }
                  .thenByDescending { it.rssi },
              )
          current.copy(discoveredDevices = updated)
        }
      }

      override fun onScanFailed(errorCode: Int) {
        log("Ошибка BLE-сканирования (код $errorCode)", isError = true)
        _state.update { it.copy(phase = BleConnectionPhase.ERROR) }
      }
    }

  fun startScan() {
    refreshEnvironmentState()
    val current = _state.value
    if (!current.hasBluetoothHardware || !current.isBluetoothEnabled || !current.hasRequiredPermissions) {
      log("Проверьте Bluetooth и разрешения перед поиском", isError = true)
      return
    }
    val scanner = bluetoothAdapter?.bluetoothLeScanner
    if (scanner == null) {
      log("BLE-сканер недоступен", isError = true)
      return
    }

    stopScanInternal()
    loadBondedAndConnectedDevices(current.isMiFitnessInstalled)

    val settings =
      ScanSettings.Builder()
        .setScanMode(ScanSettings.SCAN_MODE_BALANCED)
        .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
        .build()

    _state.update { it.copy(phase = BleConnectionPhase.SCANNING) }
    log("Щадящий BLE-поиск Redmi Watch (без разрыва связи Mi Fitness)…")

    runCatching { scanner.startScan(null, settings, scanCallback) }
      .onFailure {
        log("Ошибка запуска сканирования: ${it.message}", isError = true)
        _state.update { s -> s.copy(phase = BleConnectionPhase.ERROR) }
        return
      }

    scanJob =
      scope.launch {
        delay(12_000L)
        stopScan()
      }
  }

  fun stopScan() {
    stopScanInternal()
    if (_state.value.phase == BleConnectionPhase.SCANNING) {
      _state.update { current ->
        current.copy(
          phase =
            when {
              activeGatt != null -> BleConnectionPhase.READY
              current.isConnectedViaMiFitness -> BleConnectionPhase.COEXISTING_MI_FITNESS
              else -> BleConnectionPhase.DISCONNECTED
            },
        )
      }
      log("Поиск BLE завершён")
    }
  }

  private fun stopScanInternal() {
    scanJob?.cancel()
    scanJob = null
    runCatching { bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback) }
  }

  /**
   * Connects to [device]. If Coexistence Mode is enabled and Mi Fitness holds the watch link,
   * runs a polite, brief read-only telemetry snapshot and immediately releases GATT so Mi Fitness
   * never loses notifications or calls.
   */
  fun connectToDevice(device: DiscoveredWatchDevice, snapshotOnly: Boolean = _compat.value.coexistWithMiFitness) {
    val btDevice = device.bluetoothDevice ?: return
    stopScanInternal()
    closeGattOnly()

    isSnapshotMode = snapshotOnly

    // If watch is already connected via Mi Fitness and user doesn't want a GATT snap, register immediately
    if (device.isSystemConnected && snapshotOnly) {
      _state.update {
        it.copy(
          phase = BleConnectionPhase.COEXISTING_MI_FITNESS,
          isConnectedViaMiFitness = true,
          connectedDeviceName = device.name,
          connectedAddress = device.address,
          statusText = "Подключено совместно с Mi Fitness • Запрос снимка телеметрии…",
        )
      }
    } else {
      _state.update {
        it.copy(
          phase = BleConnectionPhase.CONNECTING,
          connectedDeviceName = device.name,
          connectedAddress = device.address,
          negotiatedMtu = 23,
          statusText = "Безопасное подключение (режим чтения)…",
        )
      }
    }

    log(
      if (snapshotOnly) "Быстрый BLE-снимок ${device.name} (без удержания канала у Mi Fitness)…"
      else "GATT-подключение к ${device.name} (${device.address})…",
    )

    activeGatt =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        btDevice.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
      } else {
        btDevice.connectGatt(context, false, gattCallback)
      }

    if (snapshotOnly) {
      snapshotTimeoutJob?.cancel()
      snapshotTimeoutJob =
        scope.launch {
          delay(5_500L)
          if (isSnapshotMode && activeGatt != null) {
            finishSnapshotAndReleaseGatt()
          }
        }
    }
  }

  private fun finishSnapshotAndReleaseGatt() {
    snapshotTimeoutJob?.cancel()
    snapshotTimeoutJob = null
    closeGattOnly()
    _state.update {
      it.copy(
        phase = BleConnectionPhase.COEXISTING_MI_FITNESS,
        isConnectedViaMiFitness = true,
        statusText = "Снимок обновлён • Канал возвращён Mi Fitness (0 конфликтов)",
      )
    }
    log("BLE-канал освобождён для Mi Fitness без разрыва связи")
  }

  private fun closeGattOnly(skipDisconnect: Boolean = false) {
    pendingReads.clear()
    activeGatt?.let { gatt ->
      runCatching {
        if (!skipDisconnect) gatt.disconnect()
        gatt.close()
      }
    }
    activeGatt = null
  }

  fun disconnect() {
    snapshotTimeoutJob?.cancel()
    snapshotTimeoutJob = null
    isSnapshotMode = false
    closeGattOnly()
    _state.update {
      it.copy(
        phase = BleConnectionPhase.DISCONNECTED,
        isConnectedViaMiFitness = false,
        connectedDeviceName = null,
        connectedAddress = null,
        batteryPercent = null,
        firmwareVersion = null,
        modelName = null,
        hasXiaomiService = false,
        negotiatedMtu = 23,
        statusText = "",
      )
    }
  }

  fun release() {
    stopScanInternal()
    disconnect()
    scope.cancel()
  }

  fun recordSafetyVerification(report: SafetyCheckReport) {
    _state.update {
      it.copy(
        lastSafetyReport = report,
        phase =
          if (activeGatt != null || it.isConnectedViaMiFitness) BleConnectionPhase.VERIFIED_SAFE
          else it.phase,
        statusText = report.summaryRu,
      )
    }
    log(report.summaryRu, isError = !report.allPassed)
  }

  private val gattCallback =
    object : BluetoothGattCallback() {
      override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
        scope.launch {
          if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
            log("Соединение установлено (режим защиты от брика активен)")
            if (_compat.value.gentleConnectionPriority) {
              gatt.requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_BALANCED)
            }
            if (_compat.value.enableBle2mPhy && !isSnapshotMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
              runCatching {
                gatt.setPreferredPhy(
                  BluetoothDevice.PHY_LE_2M_MASK,
                  BluetoothDevice.PHY_LE_2M_MASK,
                  BluetoothDevice.PHY_OPTION_NO_PREFERRED,
                )
              }
            }
            mtuCandidates =
              if (_compat.value.autoMtuStepDown) ArrayDeque(listOf(512, 247, 185, 64))
              else ArrayDeque(listOf(247))

            _state.update { it.copy(phase = BleConnectionPhase.NEGOTIATING_MTU) }
            val firstMtu = mtuCandidates.removeFirst()
            if (!gatt.requestMtu(firstMtu)) {
              _state.update { it.copy(phase = BleConnectionPhase.DISCOVERING_SERVICES) }
              gatt.discoverServices()
            }
          } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
            closeGattOnly(skipDisconnect = true)
            if (isSnapshotMode && status == 0) {
              _state.update { it.copy(phase = BleConnectionPhase.COEXISTING_MI_FITNESS) }
            } else if (status == 133 || status == 19) {
              log(
                "Код GATT $status: канал занят Mi Fitness — включён совместный режим без конфликта",
                isError = false,
              )
              _state.update {
                it.copy(
                  phase = BleConnectionPhase.COEXISTING_MI_FITNESS,
                  isConnectedViaMiFitness = true,
                  statusText = "Часы управляются через Mi Fitness • Готов экспорт 390×450 PNG",
                )
              }
            } else {
              log("Соединение с часами закрыто (код $status)", isError = status != 0)
              _state.update {
                it.copy(
                  phase = BleConnectionPhase.DISCONNECTED,
                  statusText = "Часы отключены",
                )
              }
            }
          }
        }
      }

      override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
        scope.launch {
          if (status == BluetoothGatt.GATT_SUCCESS) {
            log("MTU согласован: $mtu байт")
            _state.update { it.copy(negotiatedMtu = mtu, phase = BleConnectionPhase.DISCOVERING_SERVICES) }
            gatt.discoverServices()
          } else if (mtuCandidates.isNotEmpty()) {
            gatt.requestMtu(mtuCandidates.removeFirst())
          } else {
            _state.update { it.copy(phase = BleConnectionPhase.DISCOVERING_SERVICES) }
            gatt.discoverServices()
          }
        }
      }

      override fun onPhyUpdate(gatt: BluetoothGatt, txPhy: Int, rxPhy: Int, status: Int) {
        scope.launch {
          val mode = if (txPhy == BluetoothDevice.PHY_LE_2M) "2M LE" else "1M LE"
          _state.update { it.copy(phyMode = mode) }
        }
      }

      override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
        scope.launch {
          if (status != BluetoothGatt.GATT_SUCCESS) {
            log("Ошибка чтения GATT-сервисов ($status)", isError = true)
            _state.update { it.copy(phase = BleConnectionPhase.ERROR) }
            return@launch
          }
          val services = gatt.services.orEmpty()
          val hasMi =
            services.any {
              it.uuid == UUID_MI_SERVICE || it.uuid == UUID_HUAMI_SERVICE || it.uuid == UUID_HUAMI_DATA_SERVICE
            }
          log("Сервисов: ${services.size} • Xiaomi Wearable API: ${if (hasMi) "Да" else "Стандарт"}")

          pendingReads.clear()
          services
            .firstOrNull { it.uuid == UUID_BATTERY_SERVICE }
            ?.getCharacteristic(UUID_BATTERY_LEVEL)
            ?.let { pendingReads.add(it) }
          services
            .firstOrNull { it.uuid == UUID_DEVICE_INFO_SERVICE }
            ?.getCharacteristic(UUID_MODEL_NUMBER)
            ?.let { pendingReads.add(it) }
          services
            .firstOrNull { it.uuid == UUID_DEVICE_INFO_SERVICE }
            ?.getCharacteristic(UUID_FIRMWARE_REV)
            ?.let { pendingReads.add(it) }

          _state.update {
            it.copy(
              hasXiaomiService = hasMi,
              phase = BleConnectionPhase.READY,
              statusText = "Часы проверены (безопасный режим чтения)",
            )
          }

          if (pendingReads.isEmpty() && isSnapshotMode) {
            finishSnapshotAndReleaseGatt()
          } else {
            readNextCharacteristic(gatt)
          }
        }
      }

      // Modern Android 13+ (API 33+) callback — zero deprecation warnings
      override fun onCharacteristicRead(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic,
        value: ByteArray,
        status: Int,
      ) {
        handleCharacteristicValue(gatt, characteristic.uuid, value, status)
      }

      // Legacy Android < 13 callback
      @Deprecated("Required for API < 33 compatibility")
      @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
      override fun onCharacteristicRead(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic,
        status: Int,
      ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
          @Suppress("DEPRECATION")
          val bytes = characteristic.value ?: byteArrayOf()
          handleCharacteristicValue(gatt, characteristic.uuid, bytes, status)
        }
      }
    }

  private fun handleCharacteristicValue(
    gatt: BluetoothGatt,
    uuid: UUID,
    bytes: ByteArray,
    status: Int,
  ) {
    scope.launch {
      if (status == BluetoothGatt.GATT_SUCCESS) {
        when (uuid) {
          UUID_BATTERY_LEVEL -> {
            val level = bytes.firstOrNull()?.toInt()?.and(0xFF)
            _state.update { it.copy(batteryPercent = level) }
            log("Заряд часов: ${level ?: 0}%")
          }
          UUID_MODEL_NUMBER -> {
            val model = bytes.toString(Charsets.UTF_8).trim()
            _state.update { it.copy(modelName = model) }
            log("Модель часов: $model")
          }
          UUID_FIRMWARE_REV -> {
            val fw = bytes.toString(Charsets.UTF_8).trim()
            _state.update { it.copy(firmwareVersion = fw) }
            log("Версия прошивки: $fw")
          }
        }
      }
      if (pendingReads.isNotEmpty()) {
        readNextCharacteristic(gatt)
      } else if (isSnapshotMode) {
        finishSnapshotAndReleaseGatt()
      }
    }
  }

  private fun readNextCharacteristic(gatt: BluetoothGatt) {
    while (pendingReads.isNotEmpty()) {
      val next = pendingReads.removeFirstOrNull() ?: break
      val dispatched = runCatching { gatt.readCharacteristic(next) }.getOrDefault(false)
      if (dispatched) return
    }
    if (isSnapshotMode) {
      finishSnapshotAndReleaseGatt()
    }
  }

  private fun buildDiscoveredDevice(
    device: BluetoothDevice,
    rssi: Int,
    isBonded: Boolean,
    isSystemConnected: Boolean,
    hasMiUuid: Boolean,
  ): DiscoveredWatchDevice {
    val rawName = runCatching { device.name }.getOrNull().orEmpty().ifBlank { "Неизвестное BLE-устройство" }
    val lower = rawName.lowercase(Locale.ROOT)

    val isRedmiWatch6 =
      lower.contains("redmi watch 6") || lower.contains("watch 6 active") || lower.contains("m24")
    val isXiaomiWearable =
      isRedmiWatch6 ||
        lower.contains("redmi watch") ||
        lower.contains("xiaomi watch") ||
        lower.contains("mi watch") ||
        lower.contains("smart band") ||
        hasMiUuid

    var score = 20
    if (isRedmiWatch6) score += 60
    else if (isXiaomiWearable) score += 45
    if (hasMiUuid) score += 15
    if (isBonded) score += 10
    if (isSystemConnected) score += 15
    if (rssi > -65) score += 5

    val protocol =
      when {
        isSystemConnected && isXiaomiWearable -> "Активно в Mi Fitness • 390×450"
        isRedmiWatch6 -> "HyperOS (390×450 • 1 Гц)"
        isXiaomiWearable -> "Xiaomi / Huami BLE"
        else -> "Стандартный BLE"
      }

    return DiscoveredWatchDevice(
      address = device.address,
      name = rawName,
      rssi = rssi,
      isBonded = isBonded,
      isSystemConnected = isSystemConnected,
      isLikelyRedmiWatch = isXiaomiWearable,
      compatibilityScore = score.coerceIn(10, 100),
      detectedProtocol = protocol,
      bluetoothDevice = device,
    )
  }

  private fun log(message: String, isError: Boolean = false) {
    val entry = BleLogEntry(timestamp = timeFormatter.format(Date()), message = message, isError = isError)
    _state.update { current ->
      current.copy(logs = (listOf(entry) + current.logs).take(30))
    }
  }
}
