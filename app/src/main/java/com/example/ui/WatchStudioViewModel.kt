package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ble.CompatibilitySettings
import com.example.ble.DiscoveredWatchDevice
import com.example.ble.ExportedWatchfaceBundle
import com.example.ble.RedmiWatchBleManager
import com.example.ble.WatchConnectionState
import com.example.ble.WatchfacePackager
import com.example.data.WatchfaceDatabase
import com.example.data.WatchfaceRepository
import com.example.model.BuiltInWatchfaces
import com.example.model.M3ShapeStyle
import com.example.model.MaterialPalettes
import com.example.model.RedmiWatchProfile
import com.example.model.WatchfaceCategory
import com.example.model.WatchfaceConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private val Application.compatDataStore by preferencesDataStore(name = "watch_studio_prefs")

@Immutable
data class PreviewTelemetry(
  val simulatedSteps: Int = 8420,
  val simulatedHeartRate: Int = 72,
  val simulatedBattery: Int = 86,
  val isAodPreview: Boolean = false,
)

enum class OnboardingState {
  LOADING,
  SHOW_TUTORIAL,
  COMPLETED,
}

sealed interface UiToastEvent {
  data class Message(val text: String) : UiToastEvent
  data class SharePackage(val intent: Intent) : UiToastEvent
}

class WatchStudioViewModel(application: Application) : AndroidViewModel(application) {
  private val db = WatchfaceDatabase.getInstance(application)
  private val repository = WatchfaceRepository(db.watchfaceDao())
  val bleManager = RedmiWatchBleManager(application)

  val watchfaces: StateFlow<List<WatchfaceConfig>> =
    repository.watchfaces.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = BuiltInWatchfaces.defaults,
    )

  val bleState: StateFlow<WatchConnectionState> = bleManager.state
  val compatSettings: StateFlow<CompatibilitySettings> = bleManager.compat

  private val _selectedCategory = MutableStateFlow(WatchfaceCategory.ALL)
  val selectedCategory: StateFlow<WatchfaceCategory> = _selectedCategory.asStateFlow()

  private val _selectedWatchfaceId = MutableStateFlow(BuiltInWatchfaces.defaults.first().id)
  val selectedWatchfaceId: StateFlow<String> = _selectedWatchfaceId.asStateFlow()

  private val _editorDraft = MutableStateFlow(BuiltInWatchfaces.defaults.first())
  val editorDraft: StateFlow<WatchfaceConfig> = _editorDraft.asStateFlow()

  private val _telemetry = MutableStateFlow(PreviewTelemetry())
  val telemetry: StateFlow<PreviewTelemetry> = _telemetry.asStateFlow()

  private val _appPaletteId = MutableStateFlow(MaterialPalettes.presets.first().id)
  val appPaletteId: StateFlow<String> = _appPaletteId.asStateFlow()

  private val _useDynamicColor = MutableStateFlow(true)
  val useDynamicColor: StateFlow<Boolean> = _useDynamicColor.asStateFlow()

  private val _events = MutableSharedFlow<UiToastEvent>()
  val events: SharedFlow<UiToastEvent> = _events.asSharedFlow()

  private val _onboardingState = MutableStateFlow(OnboardingState.LOADING)
  val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

  private object PrefKeys {
    val PROFILE = stringPreferencesKey("target_profile")
    val COEXIST_MI_FITNESS = booleanPreferencesKey("coexist_mi_fitness")
    val AUTO_MTU = booleanPreferencesKey("auto_mtu")
    val GENTLE_PRIO = booleanPreferencesKey("gentle_prio")
    val BLE_2M = booleanPreferencesKey("ble_2m")
    val SAFE_GUARD = booleanPreferencesKey("safe_guard")
    val APP_PALETTE = stringPreferencesKey("app_palette")
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val HAS_SEEN_TUTORIAL = booleanPreferencesKey("has_seen_tutorial")
  }

  init {
    viewModelScope.launch {
      repository.ensureSeeded(BuiltInWatchfaces.defaults)
      loadPreferences()
    }
  }

  private suspend fun loadPreferences() {
    val prefs = getApplication<Application>().compatDataStore.data.first()
    val profileId = prefs[PrefKeys.PROFILE] ?: RedmiWatchProfile.REDMI_WATCH_6_ACTIVE.id
    val profile =
      RedmiWatchProfile.entries.firstOrNull { it.id == profileId }
        ?: RedmiWatchProfile.REDMI_WATCH_6_ACTIVE

    bleManager.updateCompatibilitySettings {
      it.copy(
        targetProfile = profile,
        coexistWithMiFitness = prefs[PrefKeys.COEXIST_MI_FITNESS] ?: true,
        autoMtuStepDown = prefs[PrefKeys.AUTO_MTU] ?: true,
        gentleConnectionPriority = prefs[PrefKeys.GENTLE_PRIO] ?: true,
        enableBle2mPhy = prefs[PrefKeys.BLE_2M] ?: false,
        safeReadOnlyGuard = prefs[PrefKeys.SAFE_GUARD] ?: true,
      )
    }
    _appPaletteId.value = prefs[PrefKeys.APP_PALETTE] ?: MaterialPalettes.presets.first().id
    _useDynamicColor.value = prefs[PrefKeys.DYNAMIC_COLOR] ?: true
    val hasSeenTutorial = prefs[PrefKeys.HAS_SEEN_TUTORIAL] ?: false
    _onboardingState.value =
      if (hasSeenTutorial) OnboardingState.COMPLETED else OnboardingState.SHOW_TUTORIAL
  }

  fun completeTutorial() {
    _onboardingState.value = OnboardingState.COMPLETED
    viewModelScope.launch {
      getApplication<Application>().compatDataStore.edit { prefs ->
        prefs[PrefKeys.HAS_SEEN_TUTORIAL] = true
      }
    }
  }

  fun reopenTutorial() {
    _onboardingState.value = OnboardingState.SHOW_TUTORIAL
  }

  fun selectCategory(category: WatchfaceCategory) {
    _selectedCategory.value = category
  }

  fun selectWatchface(watchface: WatchfaceConfig) {
    _selectedWatchfaceId.value = watchface.id
  }

  fun quickApplyShapeToSelected(shape: M3ShapeStyle) {
    val current =
      watchfaces.value.firstOrNull { it.id == _selectedWatchfaceId.value } ?: return
    if (current.shapeStyle == shape) return
    val updated = current.copy(shapeStyle = shape, updatedAt = System.currentTimeMillis())
    viewModelScope.launch {
      repository.save(updated)
      if (_editorDraft.value.id == current.id) {
        _editorDraft.value = updated
      }
    }
  }

  fun quickApplyPaletteToSelected(paletteId: String) {
    val current =
      watchfaces.value.firstOrNull { it.id == _selectedWatchfaceId.value } ?: return
    if (current.paletteId == paletteId && current.customAccentHex == null) return
    val updated =
      current.copy(
        paletteId = paletteId,
        customAccentHex = null,
        updatedAt = System.currentTimeMillis(),
      )
    viewModelScope.launch {
      repository.save(updated)
      if (_editorDraft.value.id == current.id) {
        _editorDraft.value = updated
      }
    }
  }

  fun startEditing(watchface: WatchfaceConfig, asNewCopy: Boolean = false) {
    _editorDraft.value =
      if (asNewCopy) {
        watchface.copy(
          id = "custom_${UUID.randomUUID().toString().take(8)}",
          name = "${watchface.name} M3",
          category = WatchfaceCategory.CUSTOM,
          isBuiltIn = false,
          isFavorite = false,
          updatedAt = System.currentTimeMillis(),
        )
      } else {
        watchface
      }
  }

  fun createBlankCustomWatchface() {
    val base = BuiltInWatchfaces.defaults.first()
    _editorDraft.value =
      base.copy(
        id = "custom_${UUID.randomUUID().toString().take(8)}",
        name = "Мой циферблат",
        subtitle = "1 Гц • 390×450 Material 3",
        category = WatchfaceCategory.CUSTOM,
        isBuiltIn = false,
        isFavorite = true,
        updatedAt = System.currentTimeMillis(),
      )
  }

  fun updateDraft(transform: (WatchfaceConfig) -> WatchfaceConfig) {
    _editorDraft.update(transform)
  }

  private fun prepareSavedDraftConfig(): WatchfaceConfig {
    val current = _editorDraft.value
    return if (current.isBuiltIn) {
      current.copy(
        id = "custom_${UUID.randomUUID().toString().take(8)}",
        name = "${current.name} (Копия)",
        category = WatchfaceCategory.CUSTOM,
        isBuiltIn = false,
        updatedAt = System.currentTimeMillis(),
      )
    } else {
      current.copy(category = WatchfaceCategory.CUSTOM, updatedAt = System.currentTimeMillis())
    }
  }

  fun saveDraft() {
    val toSave = prepareSavedDraftConfig()
    _editorDraft.value = toSave
    _selectedWatchfaceId.value = toSave.id
    viewModelScope.launch {
      repository.save(toSave)
      _events.emit(UiToastEvent.Message("Циферблат «${toSave.name}» сохранён"))
    }
  }

  fun saveDraftAndExportWallpaper() {
    val toSave = prepareSavedDraftConfig()
    _editorDraft.value = toSave
    _selectedWatchfaceId.value = toSave.id
    viewModelScope.launch {
      repository.save(toSave)
      exportMiFitnessWallpaper(toSave)
    }
  }

  fun saveDraftAndExportProject() {
    val toSave = prepareSavedDraftConfig()
    _editorDraft.value = toSave
    _selectedWatchfaceId.value = toSave.id
    viewModelScope.launch {
      repository.save(toSave)
      exportMiCreateProject(toSave)
    }
  }

  fun duplicateWatchface(watchface: WatchfaceConfig) {
    viewModelScope.launch {
      val copy =
        watchface.copy(
          id = "custom_${UUID.randomUUID().toString().take(8)}",
          name = "${watchface.name} (M3)",
          category = WatchfaceCategory.CUSTOM,
          isBuiltIn = false,
          updatedAt = System.currentTimeMillis(),
        )
      repository.save(copy)
      _events.emit(UiToastEvent.Message("Создана копия «${copy.name}»"))
    }
  }

  fun deleteWatchface(watchface: WatchfaceConfig) {
    if (watchface.isBuiltIn) return
    viewModelScope.launch {
      repository.delete(watchface.id)
      if (_selectedWatchfaceId.value == watchface.id) {
        val fallback =
          watchfaces.value.firstOrNull { it.id != watchface.id } ?: BuiltInWatchfaces.defaults.first()
        _selectedWatchfaceId.value = fallback.id
      }
      _events.emit(UiToastEvent.Message("Удалён «${watchface.name}»"))
    }
  }

  fun toggleFavorite(watchface: WatchfaceConfig) {
    viewModelScope.launch { repository.toggleFavorite(watchface) }
  }

  fun toggleAodPreview() {
    _telemetry.update { it.copy(isAodPreview = !it.isAodPreview) }
  }

  fun updateTelemetry(transform: (PreviewTelemetry) -> PreviewTelemetry) {
    _telemetry.update(transform)
  }

  fun setAppThemePalette(paletteId: String, useDynamic: Boolean) {
    _appPaletteId.value = paletteId
    _useDynamicColor.value = useDynamic
    viewModelScope.launch {
      getApplication<Application>().compatDataStore.edit { prefs ->
        prefs[PrefKeys.APP_PALETTE] = paletteId
        prefs[PrefKeys.DYNAMIC_COLOR] = useDynamic
      }
    }
  }

  fun updateCompatSettings(transform: (CompatibilitySettings) -> CompatibilitySettings) {
    bleManager.updateCompatibilitySettings(transform)
    val latest = bleManager.compat.value
    viewModelScope.launch {
      getApplication<Application>().compatDataStore.edit { prefs ->
        prefs[PrefKeys.PROFILE] = latest.targetProfile.id
        prefs[PrefKeys.COEXIST_MI_FITNESS] = latest.coexistWithMiFitness
        prefs[PrefKeys.AUTO_MTU] = latest.autoMtuStepDown
        prefs[PrefKeys.GENTLE_PRIO] = latest.gentleConnectionPriority
        prefs[PrefKeys.BLE_2M] = latest.enableBle2mPhy
        prefs[PrefKeys.SAFE_GUARD] = latest.safeReadOnlyGuard
      }
    }
  }

  fun verifyAndPrepareWatchface(config: WatchfaceConfig) {
    viewModelScope.launch {
      val profile = compatSettings.value.targetProfile
      val bundle: ExportedWatchfaceBundle =
        withContext(Dispatchers.Default) {
          WatchfacePackager.buildSafeExportBundle(
            context = getApplication(),
            config = config,
            profile = profile,
            watchBatteryPercent = bleState.value.batteryPercent,
          )
        }
      bleManager.recordSafetyVerification(bundle.safetyReport)
      _events.emit(UiToastEvent.Message(bundle.safetyReport.summaryRu))
    }
  }

  fun exportMiFitnessWallpaper(config: WatchfaceConfig, openMiFitnessIfInstalled: Boolean = true) {
    viewModelScope.launch {
      val app = getApplication<Application>()
      val profile = compatSettings.value.targetProfile
      val bundle =
        withContext(Dispatchers.Default) {
          WatchfacePackager.buildSafeExportBundle(
            context = app,
            config = config,
            profile = profile,
            watchBatteryPercent = bleState.value.batteryPercent,
          )
        }
      bleManager.recordSafetyVerification(bundle.safetyReport)

      val galleryUri =
        withContext(Dispatchers.IO) {
          WatchfacePackager.saveWallpaperToPhotosGallery(
            context = app,
            pngFile = bundle.wallpaperPngFile,
            title = config.name,
          )
        }

      if (galleryUri != null) {
        _events.emit(
          UiToastEvent.Message(
            "Готово! Фон ${profile.widthPx}×${profile.heightPx} сохранён в Фото → FormaFace. Выберите его в Mi Fitness → Циферблаты → Фото.",
          ),
        )
        if (openMiFitnessIfInstalled) {
          bleManager.getMiFitnessLaunchIntent()?.let { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            _events.emit(UiToastEvent.SharePackage(intent))
          }
        }
      } else {
        shareFile(
          file = bundle.wallpaperPngFile,
          mimeType = "image/png",
          title = "Фон ${profile.widthPx}×${profile.heightPx} PNG для Mi Fitness",
        )
      }
    }
  }

  fun exportMiCreateProject(config: WatchfaceConfig) {
    viewModelScope.launch {
      val profile = compatSettings.value.targetProfile
      val bundle =
        withContext(Dispatchers.Default) {
          WatchfacePackager.buildSafeExportBundle(
            context = getApplication(),
            config = config,
            profile = profile,
            watchBatteryPercent = bleState.value.batteryPercent,
          )
        }
      bleManager.recordSafetyVerification(bundle.safetyReport)
      shareFile(
        file = bundle.miCreateZipFile,
        mimeType = "application/zip",
        title = "Проект EasyFace / Mi Create (.fprj) для ${profile.displayName}",
      )
    }
  }

  private suspend fun shareFile(file: File, mimeType: String, title: String) {
    val app = getApplication<Application>()
    val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
    val shareIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    _events.emit(UiToastEvent.SharePackage(Intent.createChooser(shareIntent, title)))
  }

  fun connectWatch(device: DiscoveredWatchDevice) {
    bleManager.connectToDevice(device)
  }

  override fun onCleared() {
    bleManager.release()
    super.onCleared()
  }
}
