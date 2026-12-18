package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import java.util.Calendar
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ble.BleConnectionPhase
import com.example.ble.CompatibilitySettings
import com.example.ble.WatchConnectionState
import com.example.model.BuiltInWatchfaces
import com.example.model.M3ShapeStyle
import com.example.model.MaterialPalettes
import com.example.model.WatchShortcutAction
import com.example.model.WatchfaceCategory
import com.example.model.WatchfaceConfig
import com.example.ui.PreviewTelemetry
import com.example.ui.components.ExpressiveBounceButton
import com.example.ui.components.ExpressiveFilterChip
import com.example.ui.components.ExpressiveIconButton
import com.example.ui.components.ExpressiveOutlinedButton
import com.example.ui.components.ExpressiveSurfaceCard
import com.example.ui.components.ExpressiveTonalButton
import com.example.ui.components.M3ShapePreviewIcon
import com.example.ui.components.MorphingFab
import com.example.ui.components.RedmiWatch6ActivePreview
import com.example.ui.components.WatchfaceThumbnailPreview

@Composable
fun GalleryScreen(
  watchfaces: List<WatchfaceConfig>,
  selectedCategory: WatchfaceCategory,
  selectedWatchfaceId: String,
  telemetry: PreviewTelemetry,
  bleState: WatchConnectionState,
  compatSettings: CompatibilitySettings,
  onSelectCategory: (WatchfaceCategory) -> Unit,
  onSelectWatchface: (WatchfaceConfig) -> Unit,
  onToggleFavorite: (WatchfaceConfig) -> Unit,
  onEditWatchface: (WatchfaceConfig) -> Unit,
  onCreateNew: () -> Unit,
  onDuplicateWatchface: (WatchfaceConfig) -> Unit,
  onDeleteWatchface: (WatchfaceConfig) -> Unit,
  onExportWallpaper: (WatchfaceConfig) -> Unit,
  onVerifyAndExportZip: (WatchfaceConfig) -> Unit,
  onToggleAod: () -> Unit,
  onOpenWatchConnection: () -> Unit,
  onQuickApplyShape: (M3ShapeStyle) -> Unit,
  onQuickApplyPalette: (String) -> Unit,
  onShortcutClick: (WatchShortcutAction) -> Unit,
  onOpenTutorial: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val filtered =
    remember(watchfaces, selectedCategory) {
      when (selectedCategory) {
        WatchfaceCategory.ALL -> watchfaces
        WatchfaceCategory.CUSTOM ->
          watchfaces.filter { !it.isBuiltIn || it.category == WatchfaceCategory.CUSTOM }
        else -> watchfaces.filter { it.category == selectedCategory }
      }
    }

  val activeWatchface =
    remember(watchfaces, selectedWatchfaceId) {
      watchfaces.firstOrNull { it.id == selectedWatchfaceId }
        ?: watchfaces.firstOrNull()
        ?: BuiltInWatchfaces.defaults.first()
    }

  val gridState = rememberLazyGridState()
  val fabExpanded by remember { derivedStateOf { gridState.firstVisibleItemIndex == 0 } }
  val profileLabel =
    "${compatSettings.targetProfile.displayName} • ${compatSettings.targetProfile.widthPx}×${compatSettings.targetProfile.heightPx}"

  var sharedMinuteMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      val now = System.currentTimeMillis()
      sharedMinuteMillis = now
      delay((60_000L - (now % 60_000L)).coerceAtLeast(1_000L))
    }
  }
  val cal = remember(sharedMinuteMillis) { Calendar.getInstance().apply { timeInMillis = sharedMinuteMillis } }
  val sharedHour24 = cal.get(Calendar.HOUR_OF_DAY)
  val sharedMinute = cal.get(Calendar.MINUTE)
  val sharedDateShort =
    remember(cal.get(Calendar.DAY_OF_YEAR)) {
      val dName =
        when (cal.get(Calendar.DAY_OF_WEEK)) {
          Calendar.MONDAY -> "ПН"
          Calendar.TUESDAY -> "ВТ"
          Calendar.WEDNESDAY -> "СР"
          Calendar.THURSDAY -> "ЧТ"
          Calendar.FRIDAY -> "ПТ"
          Calendar.SATURDAY -> "СБ"
          else -> "ВС"
        }
      "$dName ${cal.get(Calendar.DAY_OF_MONTH)}"
    }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isTwoPane = maxWidth >= 600.dp

    if (isTwoPane) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier =
            Modifier.weight(0.44f)
              .widthIn(min = 290.dp, max = 430.dp)
              .fillMaxHeight()
              .verticalScroll(rememberScrollState()),
        ) {
          HeroShowcaseCard(
            activeWatchface = activeWatchface,
            telemetry = telemetry,
            bleState = bleState,
            profileName = profileLabel,
            onToggleAod = onToggleAod,
            onOpenWatchConnection = onOpenWatchConnection,
            onOpenTutorial = onOpenTutorial,
            onShortcutClick = onShortcutClick,
            onEdit = { onEditWatchface(activeWatchface) },
            onExportWallpaper = { onExportWallpaper(activeWatchface) },
            onVerifyZip = { onVerifyAndExportZip(activeWatchface) },
          )

          ExpressiveQuickStudioPanel(
            activeWatchface = activeWatchface,
            onQuickApplyShape = onQuickApplyShape,
            onQuickApplyPalette = onQuickApplyPalette,
            onShortcutClick = onShortcutClick,
          )
          Spacer(Modifier.height(16.dp))
        }

        Column(modifier = Modifier.weight(0.56f).fillMaxHeight()) {
          CategoryFilterRow(
            selectedCategory = selectedCategory,
            onSelectCategory = onSelectCategory,
          )
          Spacer(Modifier.height(10.dp))
          LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(bottom = 104.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            if (filtered.isEmpty()) {
              item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyCategoryCard(onCreateNew = onCreateNew)
              }
            } else {
              itemsIndexed(filtered, key = { _, item -> item.id }) { _, item ->
                WatchfaceGridCard(
                  config = item,
                  telemetry = telemetry,
                  hour24 = sharedHour24,
                  minute = sharedMinute,
                  dateShort = sharedDateShort,
                  selected = item.id == activeWatchface.id,
                  onSelect = { onSelectWatchface(item) },
                  onToggleFavorite = { onToggleFavorite(item) },
                  onEdit = { onEditWatchface(item) },
                  onDuplicate = { onDuplicateWatchface(item) },
                  onDelete = if (!item.isBuiltIn) ({ onDeleteWatchface(item) }) else null,
                )
              }
            }
          }
        }
      }
    } else {
      LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 158.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).align(Alignment.TopCenter),
      ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          HeroShowcaseCard(
            activeWatchface = activeWatchface,
            telemetry = telemetry,
            bleState = bleState,
            profileName = profileLabel,
            onToggleAod = onToggleAod,
            onOpenWatchConnection = onOpenWatchConnection,
            onOpenTutorial = onOpenTutorial,
            onShortcutClick = onShortcutClick,
            onEdit = { onEditWatchface(activeWatchface) },
            onExportWallpaper = { onExportWallpaper(activeWatchface) },
            onVerifyZip = { onVerifyAndExportZip(activeWatchface) },
          )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          ExpressiveQuickStudioPanel(
            activeWatchface = activeWatchface,
            onQuickApplyShape = onQuickApplyShape,
            onQuickApplyPalette = onQuickApplyPalette,
            onShortcutClick = onShortcutClick,
          )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          CategoryFilterRow(
            selectedCategory = selectedCategory,
            onSelectCategory = onSelectCategory,
          )
        }

        if (filtered.isEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            EmptyCategoryCard(onCreateNew = onCreateNew)
          }
        } else {
          itemsIndexed(filtered, key = { _, item -> item.id }) { _, item ->
            WatchfaceGridCard(
              config = item,
              telemetry = telemetry,
              hour24 = sharedHour24,
              minute = sharedMinute,
              dateShort = sharedDateShort,
              selected = item.id == activeWatchface.id,
              onSelect = { onSelectWatchface(item) },
              onToggleFavorite = { onToggleFavorite(item) },
              onEdit = { onEditWatchface(item) },
              onDuplicate = { onDuplicateWatchface(item) },
              onDelete = if (!item.isBuiltIn) ({ onDeleteWatchface(item) }) else null,
            )
          }
        }
      }
    }

    MorphingFab(
      icon = Icons.Rounded.Add,
      label = stringResource(R.string.action_create_watchface),
      expanded = fabExpanded,
      onClick = onCreateNew,
      modifier =
        Modifier.align(Alignment.BottomEnd)
          .padding(end = 18.dp, bottom = 18.dp)
          .testTag("create_watchface_fab"),
    )
  }
}

@Composable
private fun CategoryFilterRow(
  selectedCategory: WatchfaceCategory,
  onSelectCategory: (WatchfaceCategory) -> Unit,
) {
  LazyRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(vertical = 2.dp),
  ) {
    items(WatchfaceCategory.entries, key = { it.name }) { category ->
      ExpressiveFilterChip(
        label = category.labelRu,
        selected = selectedCategory == category,
        onClick = { onSelectCategory(category) },
        modifier = Modifier.testTag("filter_${category.name.lowercase()}"),
      )
    }
  }
}

@Composable
private fun HeroShowcaseCard(
  activeWatchface: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  bleState: WatchConnectionState,
  profileName: String,
  onToggleAod: () -> Unit,
  onOpenWatchConnection: () -> Unit,
  onOpenTutorial: () -> Unit,
  onShortcutClick: (WatchShortcutAction) -> Unit,
  onEdit: () -> Unit,
  onExportWallpaper: () -> Unit,
  onVerifyZip: () -> Unit,
) {
  val isActiveLink =
    bleState.phase == BleConnectionPhase.READY ||
      bleState.phase == BleConnectionPhase.VERIFIED_SAFE ||
      bleState.phase == BleConnectionPhase.COEXISTING_MI_FITNESS

  val statusLabel =
    when {
      bleState.phase == BleConnectionPhase.COEXISTING_MI_FITNESS -> {
        val dev = bleState.connectedDeviceName ?: "Redmi Watch"
        "Mi Fitness • $dev" + (bleState.batteryPercent?.let { " • $it%" } ?: "")
      }
      bleState.connectedDeviceName != null ->
        "${bleState.connectedDeviceName}${bleState.batteryPercent?.let { b -> " • $b%" } ?: ""}"
      else -> profileName
    }

  Surface(
    shape = RoundedCornerShape(34.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 3.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.verticalGradient(
              listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f),
                MaterialTheme.colorScheme.surfaceContainer,
                MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
              ),
            ),
          )
          .padding(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Surface(
          onClick = onOpenWatchConnection,
          shape = RoundedCornerShape(50),
          color =
            if (isActiveLink) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surface,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ble_status_pill"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          ) {
            Box(
              modifier =
                Modifier.size(8.dp)
                  .clip(CircleShape)
                  .background(
                    if (isActiveLink) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                  ),
            )
            Spacer(Modifier.width(8.dp))
            Icon(
              imageVector =
                when {
                  bleState.phase == BleConnectionPhase.COEXISTING_MI_FITNESS ->
                    Icons.Rounded.VerifiedUser
                  bleState.connectedDeviceName != null -> Icons.Rounded.BluetoothConnected
                  else -> Icons.AutoMirrored.Rounded.BluetoothSearching
                },
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = statusLabel,
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Surface(
          onClick = onToggleAod,
          shape = RoundedCornerShape(50),
          color =
            if (telemetry.isAodPreview) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surface,
          contentColor =
            if (telemetry.isAodPreview) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("hero_aod_toggle"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          ) {
            Icon(
              imageVector = if (telemetry.isAodPreview) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny,
              contentDescription = stringResource(R.string.editor_preview_aod),
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = if (telemetry.isAodPreview) "AOD Ч/Б" else "AOD",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }

        ExpressiveIconButton(
          onClick = onOpenTutorial,
          icon = Icons.AutoMirrored.Rounded.HelpOutline,
          contentDescription = "Открыть инструкцию по установке",
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.testTag("open_tutorial_btn"),
        )
      }

      Spacer(Modifier.height(14.dp))

      RedmiWatch6ActivePreview(
        config = activeWatchface,
        telemetry = telemetry,
        showHardwareBezel = true,
        onCrownTap = onToggleAod,
        onWatchTap = onToggleAod,
        onShortcutClick = onShortcutClick,
      )

      Spacer(Modifier.height(12.dp))

      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Нажмите на любой виджет часов для шортката",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      Text(
        text = activeWatchface.name,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text =
          if (telemetry.isAodPreview) "Чёрно-белый Always-On Display • Низкий OPR (< 7%)"
          else activeWatchface.subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(Modifier.height(14.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        ExpressiveBounceButton(
          onClick = onExportWallpaper,
          modifier = Modifier.weight(1.35f).testTag("export_mifitness_btn"),
        ) {
          Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("На часы", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        ExpressiveTonalButton(
          onClick = onEdit,
          modifier = Modifier.weight(1.0f).testTag("edit_watchface_btn"),
        ) {
          Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.action_edit), maxLines = 1)
        }

        ExpressiveIconButton(
          onClick = onVerifyZip,
          icon = Icons.Rounded.FolderZip,
          contentDescription = "Экспорт проекта EasyFace (.fprj)",
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.testTag("export_micreate_btn"),
        )
      }
    }
  }
}

/**
 * Dedicated Material 3 Expressive Live Studio Panel directly on the Home screen:
 * - Quick 15-Shape Expressive Carousel (live swaps the geometry on the active Pixel watchface)
 * - Quick 14-Palette Material You Swatches
 * - Instant Interactive Complication Shortcuts strip
 */
@Composable
private fun ExpressiveQuickStudioPanel(
  activeWatchface: WatchfaceConfig,
  onQuickApplyShape: (M3ShapeStyle) -> Unit,
  onQuickApplyPalette: (String) -> Unit,
  onShortcutClick: (WatchShortcutAction) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(30.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.padding(16.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Фигуры Material 3 Expressive",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = activeWatchface.shapeStyle.labelRu,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(M3ShapeStyle.entries, key = { it.name }) { shape ->
          val selected = activeWatchface.shapeStyle == shape
          val bg by
            animateColorAsState(
              targetValue =
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
              animationSpec = tween(150),
              label = "home_shape_bg",
            )
          val scale by
            animateFloatAsState(
              targetValue = if (selected) 1.05f else 1f,
              animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
              label = "home_shape_scale",
            )

          Surface(
            onClick = { onQuickApplyShape(shape) },
            shape = if (selected) RoundedCornerShape(16.dp) else CircleShape,
            color = bg,
            border =
              BorderStroke(
                width = if (selected) 1.8.dp else 1.dp,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
              ),
            modifier =
              Modifier.defaultMinSize(minWidth = 54.dp, minHeight = 54.dp)
                .minimumInteractiveComponentSize()
                .graphicsLayer {
                  scaleX = scale
                  scaleY = scale
                }
                .testTag("home_shape_${shape.name.lowercase()}"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
              M3ShapePreviewIcon(
                shape = shape,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(30.dp),
              )
            }
          }
        }
      }

      Text(
        text = "Цвета Material You",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(MaterialPalettes.presets, key = { it.id }) { preset ->
          val selected = activeWatchface.paletteId == preset.id
          Surface(
            onClick = { onQuickApplyPalette(preset.id) },
            shape = RoundedCornerShape(if (selected) 14.dp else 24.dp),
            color =
              if (selected) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (selected) 1.8.dp else 1.dp,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
              ),
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("home_palette_${preset.id}"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
              Box(Modifier.size(16.dp).clip(CircleShape).background(preset.primary))
              Spacer(Modifier.width(4.dp))
              Box(Modifier.size(12.dp).clip(CircleShape).background(preset.tertiary))
              Spacer(Modifier.width(8.dp))
              Text(
                text = preset.nameRu,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
              )
            }
          }
        }
      }

      Text(
        text = "Быстрые шорткаты",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )

      val quickShortcuts =
        listOf(
          WatchShortcutAction.WORKOUT to Icons.Rounded.FitnessCenter,
          WatchShortcutAction.HEART_RATE to Icons.Rounded.Favorite,
          WatchShortcutAction.TIMER to Icons.Rounded.Timer,
          WatchShortcutAction.ALARM to Icons.Rounded.Alarm,
          WatchShortcutAction.WEATHER to Icons.Rounded.WbSunny,
        )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(quickShortcuts, key = { it.first.name }) { (action, icon) ->
          ExpressiveFilterChip(
            label = action.labelRu,
            leadingIcon = icon,
            selected = false,
            onClick = { onShortcutClick(action) },
            modifier = Modifier.testTag("home_shortcut_${action.name.lowercase()}"),
          )
        }
      }
    }
  }
}

@Composable
private fun WatchfaceGridCard(
  config: WatchfaceConfig,
  telemetry: PreviewTelemetry,
  hour24: Int,
  minute: Int,
  dateShort: String,
  selected: Boolean,
  onSelect: () -> Unit,
  onToggleFavorite: () -> Unit,
  onEdit: () -> Unit,
  onDuplicate: () -> Unit,
  onDelete: (() -> Unit)?,
) {
  val favScale by
    animateFloatAsState(
      targetValue = if (config.isFavorite) 1.12f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "fav_scale",
    )

  ExpressiveSurfaceCard(
    onClick = onSelect,
    selected = selected,
    modifier = Modifier.fillMaxWidth().testTag("watchface_card_${config.id}"),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(12.dp),
    ) {
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        WatchfaceThumbnailPreview(
          config = config,
          telemetry = telemetry,
          hour24 = hour24,
          minute = minute,
          dateShort = dateShort,
          modifier = Modifier.fillMaxWidth(0.84f),
        )
        ExpressiveIconButton(
          onClick = onToggleFavorite,
          icon = if (config.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription = stringResource(R.string.cd_favorite),
          containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
          contentColor =
            if (config.isFavorite) MaterialTheme.colorScheme.tertiary
            else MaterialTheme.colorScheme.onSurface,
          modifier =
            Modifier.align(Alignment.TopEnd).graphicsLayer {
              scaleX = favScale
              scaleY = favScale
            },
        )
      }

      Spacer(Modifier.height(10.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        M3ShapePreviewIcon(
          shape = config.shapeStyle,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = config.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${config.layoutStyle.labelRu} • ${config.shapeStyle.labelRu}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(Modifier.height(8.dp))

      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        ExpressiveIconButton(
          onClick = onEdit,
          icon = Icons.Rounded.Edit,
          contentDescription = stringResource(R.string.action_edit),
          containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        ExpressiveIconButton(
          onClick = onDuplicate,
          icon = Icons.Rounded.ContentCopy,
          contentDescription = stringResource(R.string.action_duplicate),
        )
        if (onDelete != null) {
          ExpressiveIconButton(
            onClick = onDelete,
            icon = Icons.Rounded.DeleteOutline,
            contentDescription = stringResource(R.string.action_delete),
            contentColor = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyCategoryCard(onCreateNew: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(28.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Watch,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(48.dp),
      )
      Spacer(Modifier.height(12.dp))
      Text(
        text = "В этой категории пока пусто",
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = "Создайте собственный циферблат в стиле Pixel & Material 3 и сохраните его для Redmi Watch 6 Active.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(16.dp))
      ExpressiveOutlinedButton(onClick = onCreateNew) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.action_create_watchface))
      }
    }
  }
}
