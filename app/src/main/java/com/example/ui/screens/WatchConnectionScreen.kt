package com.example.ui.screens

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ble.BleConnectionPhase
import com.example.ble.CompatibilitySettings
import com.example.ble.DiscoveredWatchDevice
import com.example.ble.RedmiWatchBleManager
import com.example.ble.SafetyCheckReport
import com.example.ble.WatchConnectionState
import com.example.model.RedmiWatchProfile
import com.example.model.WatchfaceConfig
import com.example.ui.components.ExpressiveBounceButton
import com.example.ui.components.ExpressiveFilterChip
import com.example.ui.components.ExpressiveOutlinedButton
import com.example.ui.components.ExpressiveSurfaceCard
import com.example.ui.components.ExpressiveTonalButton

@Composable
fun WatchConnectionScreen(
  bleManager: RedmiWatchBleManager,
  bleState: WatchConnectionState,
  compatSettings: CompatibilitySettings,
  selectedWatchface: WatchfaceConfig,
  onConnectDevice: (DiscoveredWatchDevice) -> Unit,
  onDisconnect: () -> Unit,
  onUpdateCompat: ((CompatibilitySettings) -> CompatibilitySettings) -> Unit,
  onVerifyWatchface: () -> Unit,
  onExportWallpaper: () -> Unit,
  onExportMiCreateZip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var showAdvanced by remember { mutableStateOf(false) }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        bleManager.refreshEnvironmentState()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
      bleManager.refreshEnvironmentState()
    }

  val enableBtLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult(),
    ) {
      bleManager.refreshEnvironmentState()
    }

  val launchMiFitness: (() -> Unit)? =
    if (bleState.isMiFitnessInstalled) {
      {
        bleManager.getMiFitnessLaunchIntent()?.let { intent ->
          intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          runCatching { context.startActivity(intent) }
        }
      }
    } else {
      null
    }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isTwoPane = maxWidth >= 600.dp

    if (isTwoPane) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 14.dp),
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.weight(0.46f).fillMaxHeight().verticalScroll(rememberScrollState()),
        ) {
          AutoWatchStatusCard(
            bleState = bleState,
            selectedWatchfaceName = selectedWatchface.name,
            onGrantPermissions = { permissionLauncher.launch(bleManager.requiredPermissions()) },
            onEnableBluetooth = {
              enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            },
            onAutoRefresh = {
              bleManager.refreshEnvironmentState()
              bleManager.startScan()
            },
            onStopScan = { bleManager.stopScan() },
            onVerifyWatchface = onVerifyWatchface,
          )

          SimpleInstallCard(
            profile = compatSettings.targetProfile,
            safetyReport = bleState.lastSafetyReport,
            onExportWallpaper = onExportWallpaper,
            onExportMiCreateZip = onExportMiCreateZip,
            onOpenMiFitness = launchMiFitness,
          )

          Spacer(Modifier.height(16.dp))
        }

        Column(
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.weight(0.54f).fillMaxHeight().verticalScroll(rememberScrollState()),
        ) {
          if (bleState.discoveredDevices.isNotEmpty()) {
            DiscoveredDevicesSection(
              bleState = bleState,
              onConnectDevice = onConnectDevice,
            )
          }

          AntiBrickRecoveryCard()

          AdvancedCompatAccordion(
            expanded = showAdvanced,
            onToggle = { showAdvanced = !showAdvanced },
            compat = compatSettings,
            bleState = bleState,
            onDisconnect = onDisconnect,
            onUpdateCompat = onUpdateCompat,
          )

          Spacer(Modifier.height(16.dp))
        }
      }
    } else {
      Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 580.dp)
            .align(Alignment.TopCenter)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        AutoWatchStatusCard(
          bleState = bleState,
          selectedWatchfaceName = selectedWatchface.name,
          onGrantPermissions = { permissionLauncher.launch(bleManager.requiredPermissions()) },
          onEnableBluetooth = {
            enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
          },
          onAutoRefresh = {
            bleManager.refreshEnvironmentState()
            bleManager.startScan()
          },
          onStopScan = { bleManager.stopScan() },
          onVerifyWatchface = onVerifyWatchface,
        )

        SimpleInstallCard(
          profile = compatSettings.targetProfile,
          safetyReport = bleState.lastSafetyReport,
          onExportWallpaper = onExportWallpaper,
          onExportMiCreateZip = onExportMiCreateZip,
          onOpenMiFitness = launchMiFitness,
        )

        if (bleState.discoveredDevices.isNotEmpty()) {
          DiscoveredDevicesSection(
            bleState = bleState,
            onConnectDevice = onConnectDevice,
          )
        }

        AntiBrickRecoveryCard()

        AdvancedCompatAccordion(
          expanded = showAdvanced,
          onToggle = { showAdvanced = !showAdvanced },
          compat = compatSettings,
          bleState = bleState,
          onDisconnect = onDisconnect,
          onUpdateCompat = onUpdateCompat,
        )

        Spacer(Modifier.height(24.dp))
      }
    }
  }
}

@Composable
private fun AutoWatchStatusCard(
  bleState: WatchConnectionState,
  selectedWatchfaceName: String,
  onGrantPermissions: () -> Unit,
  onEnableBluetooth: () -> Unit,
  onAutoRefresh: () -> Unit,
  onStopScan: () -> Unit,
  onVerifyWatchface: () -> Unit,
) {
  val isScanning = bleState.phase == BleConnectionPhase.SCANNING
  val isCoexisting = bleState.phase == BleConnectionPhase.COEXISTING_MI_FITNESS
  val isConnected =
    isCoexisting ||
      bleState.phase == BleConnectionPhase.READY ||
      bleState.phase == BleConnectionPhase.VERIFIED_SAFE

  val primary = MaterialTheme.colorScheme.primary

  Surface(
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(20.dp),
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
        if (isScanning) {
          val infinite = rememberInfiniteTransition(label = "radar")
          val pulse by
            infinite.animateFloat(
              initialValue = 0.2f,
              targetValue = 1f,
              animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
              label = "radar_pulse",
            )
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
              color = primary.copy(alpha = (1f - pulse) * 0.6f),
              radius = (size.minDimension / 2f) * pulse,
              style = Stroke(width = 3.5f),
            )
          }
        }
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(56.dp)
              .clip(CircleShape)
              .background(
                if (isConnected) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.primaryContainer,
              ),
        ) {
          Icon(
            imageVector =
              when {
                !bleState.hasBluetoothHardware -> Icons.Rounded.BluetoothDisabled
                isCoexisting -> Icons.Rounded.VerifiedUser
                isConnected -> Icons.Rounded.BluetoothConnected
                isScanning -> Icons.AutoMirrored.Rounded.BluetoothSearching
                else -> Icons.Rounded.Bluetooth
              },
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(26.dp),
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      Text(
        text =
          when {
            !bleState.hasBluetoothHardware -> "Bluetooth недоступен"
            !bleState.hasRequiredPermissions -> stringResource(R.string.watch_permission_title)
            !bleState.isBluetoothEnabled -> "Включите Bluetooth"
            isCoexisting -> bleState.connectedDeviceName ?: "Redmi Watch 6 Active (Mi Fitness)"
            isConnected -> bleState.connectedDeviceName ?: "Redmi Watch 6 Active"
            isScanning -> "Автопоиск часов…"
            else -> "Авто-подключение к часам"
          },
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Spacer(Modifier.height(4.dp))

      Text(
        text =
          when {
            !bleState.hasBluetoothHardware || !bleState.isBluetoothEnabled ->
              "Для экспорта 390×450 в Mi Fitness Bluetooth необязателен."
            !bleState.hasRequiredPermissions -> stringResource(R.string.watch_permission_desc)
            isConnected ->
              "Работает совместно с Mi Fitness без обрыва связи" +
                (bleState.batteryPercent?.let { " • Заряд $it%" } ?: "") +
                (bleState.firmwareVersion?.let { " • ПО $it" } ?: "")
            else -> "Циферблат: «$selectedWatchfaceName» • Готов к авто-экспорту"
          },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(Modifier.height(14.dp))

      when {
        bleState.hasBluetoothHardware && !bleState.hasRequiredPermissions -> {
          ExpressiveBounceButton(
            onClick = onGrantPermissions,
            modifier = Modifier.fillMaxWidth().testTag("grant_bt_perm_btn"),
          ) {
            Icon(Icons.Rounded.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.watch_permission_grant))
          }
        }
        bleState.hasBluetoothHardware && !bleState.isBluetoothEnabled -> {
          ExpressiveBounceButton(
            onClick = onEnableBluetooth,
            modifier = Modifier.fillMaxWidth().testTag("enable_bt_btn"),
          ) {
            Icon(Icons.Rounded.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Включить Bluetooth")
          }
        }
        else -> {
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ExpressiveBounceButton(
              onClick = if (isScanning) onStopScan else onAutoRefresh,
              enabled = bleState.hasBluetoothHardware,
              modifier = Modifier.weight(1.2f).testTag("scan_watch_btn"),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(if (isScanning) "Стоп" else if (isConnected) "Обновить" else "Найти часы")
            }
            ExpressiveTonalButton(
              onClick = onVerifyWatchface,
              modifier = Modifier.weight(0.9f).testTag("watch_tab_verify_btn"),
            ) {
              Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Проверка", maxLines = 1)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SimpleInstallCard(
  profile: RedmiWatchProfile,
  safetyReport: SafetyCheckReport?,
  onExportWallpaper: () -> Unit,
  onExportMiCreateZip: () -> Unit,
  onOpenMiFitness: (() -> Unit)?,
) {
  Surface(
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.padding(18.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.VerifiedUser,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = "Установка на Redmi Watch Active",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }

      Text(
        text = "На серии Active (HyperOS RTOS) нет сторонних системных приложений, а официальный Mi Fitness защищён от сырых файлов. Нажмите «Сохранить в Фото» — приложение само сохранит фон ${profile.widthPx}×${profile.heightPx} в альбом FormaFace и откроет Mi Fitness.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      AnimatedVisibility(visible = safetyReport != null) {
        safetyReport?.let { rep ->
          Surface(
            shape = RoundedCornerShape(16.dp),
            color =
              if (rep.allPassed) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
              else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(12.dp)) {
              SafetyCheckLine("${profile.widthPx}×${profile.heightPx} sRGB PNG", rep.resolutionMatches && rep.isFlattenedSrgbPng)
              SafetyCheckLine("AOD Ч/Б OPR ${"%.1f".format(rep.aodOprPercent)}% (норма ≤ 10%)", rep.aodOprSafe)
              SafetyCheckLine("Размер ${rep.estimatedSizeKb} КБ • Заряд ок • CRC ${rep.crc32Hex}", rep.withinMemoryBudget && rep.batterySafe)
            }
          }
        }
      }

      ExpressiveBounceButton(
        onClick = onExportWallpaper,
        modifier = Modifier.fillMaxWidth().testTag("safe_export_mifitness_btn"),
      ) {
        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Сохранить в Фото и открыть Mi Fitness")
      }

      ExpressiveTonalButton(
        onClick = onExportMiCreateZip,
        modifier = Modifier.fillMaxWidth().testTag("safe_export_micreate_btn"),
      ) {
        Icon(Icons.Rounded.FolderZip, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Проект EasyFace / Mi Create (.zip)")
      }

      if (onOpenMiFitness != null) {
        ExpressiveOutlinedButton(
          onClick = onOpenMiFitness,
          modifier = Modifier.fillMaxWidth().testTag("open_mifitness_btn"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Открыть Mi Fitness отдельно")
        }
      }
    }
  }
}

@Composable
private fun DiscoveredDevicesSection(
  bleState: WatchConnectionState,
  onConnectDevice: (DiscoveredWatchDevice) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = "Обнаруженные часы",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    bleState.discoveredDevices.take(4).forEach { device ->
      val isConnected = bleState.connectedAddress == device.address
      ExpressiveSurfaceCard(
        onClick = { onConnectDevice(device) },
        selected = isConnected,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.padding(12.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = if (isConnected) Icons.Rounded.CheckCircle else Icons.Rounded.Watch,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = device.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = device.detectedProtocol,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Spacer(Modifier.width(8.dp))
          ExpressiveTonalButton(onClick = { onConnectDevice(device) }) {
            Text(if (isConnected) "Ок" else "Снимок")
          }
        }
      }
    }
  }
}

@Composable
private fun SafetyCheckLine(label: String, passed: Boolean) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      imageVector = if (passed) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
      contentDescription = null,
      tint = if (passed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
      modifier = Modifier.size(16.dp),
    )
    Spacer(Modifier.width(8.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun AntiBrickRecoveryCard() {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.HealthAndSafety,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = "Защита от брика HyperOS",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = "• Программа никогда не записывает сырые байты в системные разделы часов и не прошивает пакеты от других моделей.\n" +
          "• Если сторонний мод вызвал зависание: зажмите боковую кнопку на 15–20 сек, отключите Bluetooth и поставьте стандартный циферблат в Mi Fitness.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun AdvancedCompatAccordion(
  expanded: Boolean,
  onToggle: () -> Unit,
  compat: CompatibilitySettings,
  bleState: WatchConnectionState,
  onDisconnect: () -> Unit,
  onUpdateCompat: ((CompatibilitySettings) -> CompatibilitySettings) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Модель часов, BLE-режим и журнал",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
            )
          }
          Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
          )
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(RedmiWatchProfile.entries, key = { it.id }) { profile ->
              ExpressiveFilterChip(
                label = "${profile.displayName} (${profile.widthPx}×${profile.heightPx})",
                selected = compat.targetProfile == profile,
                onClick = { onUpdateCompat { it.copy(targetProfile = profile) } },
              )
            }
          }

          CompatSwitchRow(
            title = stringResource(R.string.watch_compat_coexist),
            checked = compat.coexistWithMiFitness,
            onCheckedChange = { v -> onUpdateCompat { it.copy(coexistWithMiFitness = v) } },
          )
          CompatSwitchRow(
            title = stringResource(R.string.watch_compat_safeguard),
            checked = compat.safeReadOnlyGuard,
            onCheckedChange = { v -> onUpdateCompat { it.copy(safeReadOnlyGuard = v) } },
          )
          CompatSwitchRow(
            title = stringResource(R.string.watch_compat_mtu),
            checked = compat.autoMtuStepDown,
            onCheckedChange = { v -> onUpdateCompat { it.copy(autoMtuStepDown = v) } },
          )
          CompatSwitchRow(
            title = stringResource(R.string.watch_compat_priority),
            checked = compat.gentleConnectionPriority,
            onCheckedChange = { v -> onUpdateCompat { it.copy(gentleConnectionPriority = v) } },
          )
          CompatSwitchRow(
            title = stringResource(R.string.watch_compat_phy),
            checked = compat.enableBle2mPhy,
            onCheckedChange = { v -> onUpdateCompat { it.copy(enableBle2mPhy = v) } },
          )
          CompatSwitchRow(
            title = "Фильтровать только часы Xiaomi/Redmi",
            checked = compat.filterOnlyWearables,
            onCheckedChange = { v -> onUpdateCompat { it.copy(filterOnlyWearables = v) } },
          )

          if (bleState.connectedDeviceName != null) {
            ExpressiveOutlinedButton(onClick = onDisconnect, modifier = Modifier.fillMaxWidth()) {
              Text("Сбросить BLE-сессию")
            }
          }

          if (bleState.logs.isNotEmpty()) {
            bleState.logs.take(6).forEach { log ->
              Text(
                text = "[${log.timestamp}] ${log.message}",
                style = MaterialTheme.typography.bodyMedium,
                color =
                  if (log.isError) MaterialTheme.colorScheme.error
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CompatSwitchRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge,
      modifier = Modifier.weight(1f).padding(end = 12.dp),
    )
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
