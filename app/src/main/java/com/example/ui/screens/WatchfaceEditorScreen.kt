package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BackgroundEffect
import com.example.model.ClockLayoutStyle
import com.example.model.ComplicationType
import com.example.model.ComplicationWidgetStyle
import com.example.model.M3ShapeStyle
import com.example.model.MaterialPalettes
import com.example.model.SecondsStyle
import com.example.model.WatchShortcutAction
import com.example.model.WatchfaceConfig
import com.example.model.WatchfaceFontStyle
import com.example.ui.PreviewTelemetry
import com.example.ui.components.ExpressiveBounceButton
import com.example.ui.components.ExpressiveFilterChip
import com.example.ui.components.ExpressiveIconButton
import com.example.ui.components.ExpressiveOutlinedButton
import com.example.ui.components.ExpressiveSurfaceCard
import com.example.ui.components.ExpressiveTonalButton
import com.example.ui.components.M3ShapePreviewIcon
import com.example.ui.components.RedmiWatch6ActivePreview

private enum class EditorTab(val labelRu: String, val icon: ImageVector) {
  LAYOUT("Формы", Icons.Rounded.DashboardCustomize),
  COLORS("Палитры", Icons.Rounded.ColorLens),
  TYPOGRAPHY("Шрифты", Icons.Rounded.FormatSize),
  WIDGETS("Виджеты", Icons.Rounded.Widgets),
  DECOR("Material", Icons.Rounded.AutoAwesome),
}

@Composable
fun WatchfaceEditorScreen(
  draft: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  appPaletteId: String,
  useDynamicColor: Boolean,
  onUpdateDraft: ((WatchfaceConfig) -> WatchfaceConfig) -> Unit,
  onSaveDraft: () -> Unit,
  onExportWallpaper: () -> Unit,
  onExportMiCreateZip: () -> Unit,
  onToggleAod: () -> Unit,
  onShortcutClick: (WatchShortcutAction) -> Unit,
  onUpdateTelemetry: ((PreviewTelemetry) -> PreviewTelemetry) -> Unit,
  onSetAppPalette: (String, Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var activeTab by remember { mutableStateOf(EditorTab.LAYOUT) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
      if (uri != null) {
        onUpdateDraft {
          it.copy(
            backgroundEffect = BackgroundEffect.CUSTOM_PHOTO,
            customPhotoUri = uri.toString(),
          )
        }
      }
    }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isTablet = maxWidth >= 600.dp

    if (isTablet) {
      // Canonical Tablet & Landscape Two-Pane Live Studio: Sticky Preview left + Controls right
      Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 14.dp),
      ) {
        Column(
          modifier =
            Modifier.weight(0.42f)
              .widthIn(min = 280.dp, max = 420.dp)
              .fillMaxHeight()
              .verticalScroll(rememberScrollState()),
        ) {
          EditorPreviewCard(
            draft = draft,
            telemetry = telemetry,
            onUpdateDraft = onUpdateDraft,
            onSaveDraft = onSaveDraft,
            onExportWallpaper = onExportWallpaper,
            onExportMiCreateZip = onExportMiCreateZip,
            onToggleAod = onToggleAod,
            onShortcutClick = onShortcutClick,
          )
        }

        Column(
          modifier =
            Modifier.weight(0.58f)
              .fillMaxHeight()
              .verticalScroll(rememberScrollState()),
        ) {
          EditorTabRow(activeTab = activeTab, onSelectTab = { activeTab = it })
          Spacer(Modifier.height(12.dp))
          EditorTabBody(
            activeTab = activeTab,
            draft = draft,
            telemetry = telemetry,
            appPaletteId = appPaletteId,
            useDynamicColor = useDynamicColor,
            isTablet = true,
            onUpdateDraft = onUpdateDraft,
            onUpdateTelemetry = onUpdateTelemetry,
            onSetAppPalette = onSetAppPalette,
            onPickPhoto = {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
              )
            },
          )
          Spacer(Modifier.height(28.dp))
        }
      }
    } else {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 580.dp)
            .align(Alignment.TopCenter)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        EditorPreviewCard(
          draft = draft,
          telemetry = telemetry,
          onUpdateDraft = onUpdateDraft,
          onSaveDraft = onSaveDraft,
          onExportWallpaper = onExportWallpaper,
          onExportMiCreateZip = onExportMiCreateZip,
          onToggleAod = onToggleAod,
          onShortcutClick = onShortcutClick,
        )

        Spacer(Modifier.height(14.dp))

        EditorTabRow(activeTab = activeTab, onSelectTab = { activeTab = it })

        Spacer(Modifier.height(12.dp))

        EditorTabBody(
          activeTab = activeTab,
          draft = draft,
          telemetry = telemetry,
          appPaletteId = appPaletteId,
          useDynamicColor = useDynamicColor,
          isTablet = false,
          onUpdateDraft = onUpdateDraft,
          onUpdateTelemetry = onUpdateTelemetry,
          onSetAppPalette = onSetAppPalette,
          onPickPhoto = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
          },
        )

        Spacer(Modifier.height(28.dp))
      }
    }
  }
}

@Composable
private fun EditorPreviewCard(
  draft: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  onUpdateDraft: ((WatchfaceConfig) -> WatchfaceConfig) -> Unit,
  onSaveDraft: () -> Unit,
  onExportWallpaper: () -> Unit,
  onExportMiCreateZip: () -> Unit,
  onToggleAod: () -> Unit,
  onShortcutClick: (WatchShortcutAction) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(30.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = stringResource(R.string.editor_title),
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = if (telemetry.isAodPreview) "Чёрно-белый AOD • OPR < 7%" else "390×450 AMOLED • Pixel & M3",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        ExpressiveIconButton(
          onClick = onToggleAod,
          icon = if (telemetry.isAodPreview) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny,
          contentDescription = stringResource(R.string.editor_preview_aod),
          selected = telemetry.isAodPreview,
          modifier = Modifier.testTag("editor_aod_toggle"),
        )
      }

      Spacer(Modifier.height(10.dp))

      RedmiWatch6ActivePreview(
        config = draft,
        telemetry = telemetry,
        showHardwareBezel = true,
        onCrownTap = onToggleAod,
        onWatchTap = onToggleAod,
        onShortcutClick = onShortcutClick,
      )

      Spacer(Modifier.height(12.dp))

      OutlinedTextField(
        value = draft.name,
        onValueChange = { name -> onUpdateDraft { it.copy(name = name.take(28)) } },
        label = { Text("Название циферблата") },
        singleLine = true,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().testTag("editor_name_input"),
      )

      Spacer(Modifier.height(12.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        ExpressiveBounceButton(
          onClick = onSaveDraft,
          modifier = Modifier.weight(1f).testTag("editor_save_btn"),
        ) {
          Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.editor_save), maxLines = 1)
        }

        ExpressiveTonalButton(
          onClick = onExportWallpaper,
          modifier = Modifier.weight(1f).testTag("editor_png_btn"),
        ) {
          Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Фон PNG", maxLines = 1)
        }

        ExpressiveIconButton(
          onClick = onExportMiCreateZip,
          icon = Icons.Rounded.FolderZip,
          contentDescription = "Экспорт проекта Mi Create (.fprj)",
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.testTag("editor_zip_btn"),
        )
      }
    }
  }
}

@Composable
private fun EditorTabRow(
  activeTab: EditorTab,
  onSelectTab: (EditorTab) -> Unit,
) {
  LazyRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(vertical = 4.dp),
  ) {
    items(EditorTab.entries, key = { it.name }) { tab ->
      ExpressiveFilterChip(
        label = tab.labelRu,
        leadingIcon = tab.icon,
        selected = activeTab == tab,
        onClick = { onSelectTab(tab) },
        modifier = Modifier.testTag("editor_tab_${tab.name.lowercase()}"),
      )
    }
  }
}

@Composable
private fun EditorTabBody(
  activeTab: EditorTab,
  draft: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  appPaletteId: String,
  useDynamicColor: Boolean,
  isTablet: Boolean,
  onUpdateDraft: ((WatchfaceConfig) -> WatchfaceConfig) -> Unit,
  onUpdateTelemetry: ((PreviewTelemetry) -> PreviewTelemetry) -> Unit,
  onSetAppPalette: (String, Boolean) -> Unit,
  onPickPhoto: () -> Unit,
) {
  AnimatedContent(
    targetState = activeTab,
    transitionSpec = {
      val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
      (slideInHorizontally(tween(260)) { it / 5 * dir } + fadeIn(tween(240))) togetherWith
        (slideOutHorizontally(tween(200)) { -it / 5 * dir } + fadeOut(tween(180)))
    },
    label = "editor_tab_content",
  ) { tab ->
    when (tab) {
      EditorTab.LAYOUT ->
        LayoutTabSection(draft = draft, isTablet = isTablet, onUpdateDraft = onUpdateDraft)
      EditorTab.COLORS ->
        ColorsTabSection(
          draft = draft,
          isTablet = isTablet,
          onUpdateDraft = onUpdateDraft,
          onPickPhoto = onPickPhoto,
        )
      EditorTab.TYPOGRAPHY -> TypographyTabSection(draft = draft, onUpdateDraft = onUpdateDraft)
      EditorTab.WIDGETS ->
        WidgetsTabSection(
          draft = draft,
          telemetry = telemetry,
          onUpdateDraft = onUpdateDraft,
          onUpdateTelemetry = onUpdateTelemetry,
        )
      EditorTab.DECOR ->
        MaterialDecorTabSection(
          draft = draft,
          appPaletteId = appPaletteId,
          useDynamicColor = useDynamicColor,
          onUpdateDraft = onUpdateDraft,
          onSetAppPalette = onSetAppPalette,
        )
    }
  }
}

@Composable
private fun LayoutTabSection(
  draft: WatchfaceConfig,
  isTablet: Boolean,
  onUpdateDraft: ((WatchfaceConfig) -> WatchfaceConfig) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionHeader("Компоновка циферблата")
    ClockLayoutStyle.entries.chunked(2).forEach { pair ->
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        pair.forEach { layout ->
          ExpressiveSurfaceCard(
            onClick = { onUpdateDraft { it.copy(layoutStyle = layout) } },
            selected = draft.layoutStyle == layout,
            modifier = Modifier.weight(1f),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(layout.labelRu, style = MaterialTheme.typography.titleMedium)
              Spacer(Modifier.height(4.dp))
              Text(
                layout.descriptionRu,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        if (pair.size == 1) Spacer(Modifier.weight(1f))
      }
    }

    SectionHeader("15 фигур Material 3 Expressive")
    val shapeColumns = if (isTablet) 5 else 3
    M3ShapeStyle.entries.chunked(shapeColumns).forEach { rowShapes ->
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        rowShapes.forEach { shape ->
          val selected = draft.shapeStyle == shape
          ExpressiveSurfaceCard(
            onClick = { onUpdateDraft { it.copy(shapeStyle = shape) } },
            selected = selected,
            modifier = Modifier.weight(1f).testTag("shape_${shape.name.lowercase()}"),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 10.dp),
            ) {
              M3ShapePreviewIcon(
                shape = shape,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp),
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = shape.labelRu,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        repeat(shapeColumns - rowShapes.size) { Spacer(Modifier.weight(1f)) }
      }
    }

    SliderCard(
      title = "Скругление контейнеров",
      value = draft.cornerRoundness,
      valueLabel = "${(draft.cornerRoundness * 100).toInt()}%",
      onValueChange = { v -> onUpdateDraft { it.copy(cornerRoundness = v) } },
    )
  }
}

@Composable
private fun ColorsTabSection(
  draft: WatchfaceConfig,
  isTablet: Boolean,
  onUpdateDraft: ((WatchfaceConfig) -> WatchfaceConfig) -> Unit,
  onPickPhoto: () -> Unit,
) {
  val customAccents =
    listOf(
      null to "По умолчанию",
      0xFFFFB4A9L to "Коралл",
      0xFF6FF7D0L to "Мята",
      0xFFBAC3FFL to "Индиго",
      0xFFFFD97DL to "Солнце",
      0xFFFFB1D6L to "Сакура",
      0xFF8CD0FFL to "Небо",
    )

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionHeader("14 тональных палитр Material You")
    val cols = if (isTablet) 3 else 2
    MaterialPalettes.presets.chunked(cols).forEach { rowPresets ->
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        rowPresets.forEach { preset ->
          val selected = draft.paletteId == preset.id && draft.customAccentHex == null
          ExpressiveSurfaceCard(
            onClick = { onUpdateDraft { it.copy(paletteId = preset.id, customAccentHex = null) } },
            selected = selected,
            modifier = Modifier.weight(1f),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.fillMaxWidth().padding(12.dp),
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(16.dp).clip(CircleShape).background(preset.primary))
                Box(Modifier.size(16.dp).clip(CircleShape).background(preset.tertiary))
                Box(Modifier.size(16.dp).clip(CircleShape).background(preset.primaryContainer))
                Box(
                  Modifier.size(16.dp)
                    .clip(CircleShape)
                    .background(preset.background)
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                )
              }
              Spacer(Modifier.height(6.dp))
              Text(
                text = preset.nameRu,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        repeat(cols - rowPresets.size) { Spacer(Modifier.weight(1f)) }
      }
    }

    SectionHeader("Акцентный цвет цифр")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      items(customAccents, key = { it.second }) { (hex, label) ->
        val selected = draft.customAccentHex == hex
        Surface(
          onClick = { onUpdateDraft { it.copy(customAccentHex = hex) } },
          shape = RoundedCornerShape(20.dp),
          color =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          ) {
            Box(
              modifier =
                Modifier.size(18.dp)
                  .clip(CircleShape)
                  .background(hex?.let { Color(it) } ?: MaterialTheme.colorScheme.primary)
                  .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    SectionHeader("Эффект фона и обои")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(BackgroundEffect.entries, key = { it.name }) { effect ->
        ExpressiveFilterChip(
          label = effect.labelRu,
          selected = draft.backgroundEffect == effect,
          onClick = {
            if (effect == BackgroundEffect.CUSTOM_PHOTO && draft.customPhotoUri == null) {
              onPickPhoto()
            } else {
              onUpdateDraft { it.copy(backgroundEffect = effect) }
            }
          },
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
      ExpressiveTonalButton(onClick = onPickPhoto, modifier = Modifier.weight(1f)) {
        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.editor_pick_photo))
      }
      if (draft.customPhotoUri != null) {
        ExpressiveOutlinedButton(
          onClick = {
            onUpdateDraft {
              it.copy(customPhotoUri = null, backgroundEffect = BackgroundEffect.RADIAL_GLOW)
            }
          },
        ) {
          Text(stringResource(R.string.editor_clear_photo))
        }
      }
    }
  }
}

@Composable
private fun TypographyTabSection(
  draft: WatchfaceConfig,
  onUpdateDraft: ((WatchfaceConfig) -> WatchfaceConfig) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionHeader("Начертание шрифта Pixel")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(WatchfaceFontStyle.entries, key = { it.name }) { font ->
        ExpressiveFilterChip(
          label = font.labelRu,
          selected = draft.fontStyle == font,
          onClick = { onUpdateDraft { it.copy(fontStyle = font) } },
        )
      }
    }

    SliderCard(
      title = "Толщина цифр",
      value = draft.digitWeight,
      valueLabel = if (draft.digitWeight > 0.55f) "Сверхжирный" else "Жирный",
      onValueChange = { v -> onUpdateDraft { it.copy(digitWeight = v) } },
    )

    SectionHeader("Индикатор секунд (шаг 1 Гц)")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(SecondsStyle.entries, key = { it.name }) { sec ->
        ExpressiveFilterChip(
          label = sec.labelRu,
          selected = draft.secondsStyle == sec,
          onClick = { onUpdateDraft { it.copy(secondsStyle = sec) } },
        )
      }
    }

    ToggleCard(
      title = "24-часовой формат",
      subtitle = "Показывать 14:30 вместо 02:30 PM",
      checked = draft.use24Hour,
      onCheckedChange = { v -> onUpdateDraft { it.copy(use24Hour = v) } },
    )

    SliderCard(
      title = "Яркость Always-On Display (AOD)",
      value = draft.aodBrightness,
      valueLabel = "${(draft.aodBrightness * 100).toInt()}%",
      onValueChange = { v -> onUpdateDraft { it.copy(aodBrightness = v) } },
    )
  }
}

@Composable
private fun WidgetsTabSection(
  draft: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  onUpdateDraft: ((WatchfaceConfig) -> WatchfaceConfig) -> Unit,
  onUpdateTelemetry: ((PreviewTelemetry) -> PreviewTelemetry) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionHeader("Стиль виджетов Material 3")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(ComplicationWidgetStyle.entries, key = { it.name }) { style ->
        ExpressiveFilterChip(
          label = style.labelRu,
          selected = draft.complicationStyle == style,
          onClick = { onUpdateDraft { it.copy(complicationStyle = style) } },
        )
      }
    }

    SectionHeader("Верхний слот")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(ComplicationType.entries, key = { "top_${it.name}" }) { comp ->
        ExpressiveFilterChip(
          label = comp.labelRu,
          selected = draft.topComplication == comp,
          onClick = {
            onUpdateDraft {
              it.copy(topComplication = comp, topShortcut = comp.defaultShortcut)
            }
          },
        )
      }
    }
    ShortcutPickerRow(
      title = "Шорткат верхнего виджета",
      selected = draft.topShortcut,
      onSelect = { act -> onUpdateDraft { it.copy(topShortcut = act) } },
    )

    SectionHeader("Нижний левый слот")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(ComplicationType.entries, key = { "bl_${it.name}" }) { comp ->
        ExpressiveFilterChip(
          label = comp.labelRu,
          selected = draft.bottomLeftComplication == comp,
          onClick = {
            onUpdateDraft {
              it.copy(bottomLeftComplication = comp, bottomLeftShortcut = comp.defaultShortcut)
            }
          },
        )
      }
    }
    ShortcutPickerRow(
      title = "Шорткат нижнего левого виджета",
      selected = draft.bottomLeftShortcut,
      onSelect = { act -> onUpdateDraft { it.copy(bottomLeftShortcut = act) } },
    )

    SectionHeader("Нижний правый слот")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(ComplicationType.entries, key = { "br_${it.name}" }) { comp ->
        ExpressiveFilterChip(
          label = comp.labelRu,
          selected = draft.bottomRightComplication == comp,
          onClick = {
            onUpdateDraft {
              it.copy(bottomRightComplication = comp, bottomRightShortcut = comp.defaultShortcut)
            }
          },
        )
      }
    }
    ShortcutPickerRow(
      title = "Шорткат нижнего правого виджета",
      selected = draft.bottomRightShortcut,
      onSelect = { act -> onUpdateDraft { it.copy(bottomRightShortcut = act) } },
    )

    SectionHeader("Тест датчиков на превью")
    SliderCard(
      title = "Шаги",
      value = telemetry.simulatedSteps / 12000f,
      valueLabel = "${telemetry.simulatedSteps}",
      onValueChange = { v -> onUpdateTelemetry { it.copy(simulatedSteps = (v * 12000).toInt()) } },
    )
    SliderCard(
      title = "Пульс",
      value = (telemetry.simulatedHeartRate - 50) / 130f,
      valueLabel = "${telemetry.simulatedHeartRate} уд/м",
      onValueChange = { v ->
        onUpdateTelemetry { it.copy(simulatedHeartRate = 50 + (v * 130).toInt()) }
      },
    )
    SliderCard(
      title = "Заряд часов",
      value = telemetry.simulatedBattery / 100f,
      valueLabel = "${telemetry.simulatedBattery}%",
      onValueChange = { v ->
        onUpdateTelemetry { it.copy(simulatedBattery = (v * 100).toInt().coerceIn(5, 100)) }
      },
    )
  }
}

@Composable
private fun ShortcutPickerRow(
  title: String,
  selected: WatchShortcutAction,
  onSelect: (WatchShortcutAction) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(WatchShortcutAction.entries, key = { "${title}_${it.name}" }) { action ->
        ExpressiveFilterChip(
          label = action.labelRu,
          selected = selected == action,
          onClick = { onSelect(action) },
        )
      }
    }
  }
}

@Composable
private fun MaterialDecorTabSection(
  draft: WatchfaceConfig,
  appPaletteId: String,
  useDynamicColor: Boolean,
  onUpdateDraft: ((WatchfaceConfig) -> WatchfaceConfig) -> Unit,
  onSetAppPalette: (String, Boolean) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionHeader("Элементы Material 3 Expressive на циферблате")
    ToggleCard(
      title = "Разделитель Material",
      subtitle = "Геометрическая пилюля между часами и минутами",
      checked = draft.showWavyDivider,
      onCheckedChange = { v -> onUpdateDraft { it.copy(showWavyDivider = v) } },
    )
    ToggleCard(
      title = "Орбитальные кольца",
      subtitle = "Статичные декоративные концентрические контуры",
      checked = draft.showOrbitalRings,
      onCheckedChange = { v -> onUpdateDraft { it.copy(showOrbitalRings = v) } },
    )
    ToggleCard(
      title = "Верхняя капсула виджета",
      subtitle = "Показывать верхний M3-бейдж даты или погоды",
      checked = draft.showDatePill,
      onCheckedChange = { v -> onUpdateDraft { it.copy(showDatePill = v) } },
    )
    ToggleCard(
      title = "Мигание разделителя (1 Гц)",
      subtitle = "Переключение двоеточия раз в секунду как на реальных часах",
      checked = draft.pulseColon,
      onCheckedChange = { v -> onUpdateDraft { it.copy(pulseColon = v) } },
    )

    SectionHeader("Тема самого приложения (Material You)")
    ToggleCard(
      title = "Системный Dynamic Color",
      subtitle = "Подстраивать цвета приложения под обои Android 12+",
      checked = useDynamicColor,
      onCheckedChange = { dyn -> onSetAppPalette(appPaletteId, dyn) },
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(MaterialPalettes.presets, key = { "app_${it.id}" }) { preset ->
        val selected = !useDynamicColor && appPaletteId == preset.id
        Surface(
          onClick = { onSetAppPalette(preset.id, false) },
          shape = RoundedCornerShape(20.dp),
          color =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          ) {
            Box(Modifier.size(16.dp).clip(CircleShape).background(preset.primary))
            Spacer(Modifier.width(8.dp))
            Text(preset.nameRu, style = MaterialTheme.typography.labelLarge)
            if (selected) {
              Spacer(Modifier.width(6.dp))
              Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SectionHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.titleMedium,
    fontWeight = FontWeight.Bold,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(top = 4.dp),
  )
}

@Composable
private fun SliderCard(
  title: String,
  value: Float,
  valueLabel: String,
  onValueChange: (Float) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Text(
          valueLabel,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Slider(value = value.coerceIn(0f, 1f), onValueChange = onValueChange)
    }
  }
}

@Composable
private fun ToggleCard(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Surface(
    onClick = { onCheckedChange(!checked) },
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Text(
          subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
  }
}
