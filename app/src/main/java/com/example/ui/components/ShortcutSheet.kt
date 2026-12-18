package com.example.ui.components

import android.content.Intent
import android.provider.AlarmClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ble.WatchConnectionState
import com.example.model.WatchShortcutAction
import com.example.ui.PreviewTelemetry
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchShortcutSheet(
  action: WatchShortcutAction,
  telemetry: PreviewTelemetry,
  bleState: WatchConnectionState,
  onUpdateTelemetry: ((PreviewTelemetry) -> PreviewTelemetry) -> Unit,
  onOpenWatchTab: () -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
    ) {
      ShortcutSheetHeader(action = action)

      when (action) {
        WatchShortcutAction.WORKOUT -> WorkoutShortcutContent(telemetry = telemetry)
        WatchShortcutAction.HEART_RATE ->
          HeartRateShortcutContent(telemetry = telemetry, onUpdateTelemetry = onUpdateTelemetry)
        WatchShortcutAction.TIMER -> TimerShortcutContent()
        WatchShortcutAction.ALARM -> AlarmShortcutContent()
        WatchShortcutAction.CALENDAR -> CalendarShortcutContent()
        WatchShortcutAction.WEATHER -> WeatherShortcutContent()
        WatchShortcutAction.BATTERY ->
          BatteryShortcutContent(
            telemetry = telemetry,
            bleState = bleState,
            onOpenWatchTab = {
              onDismiss()
              onOpenWatchTab()
            },
          )
      }
    }
  }
}

@Composable
private fun ShortcutSheetHeader(action: WatchShortcutAction) {
  val icon: ImageVector
  val subtitle: String
  when (action) {
    WatchShortcutAction.WORKOUT -> {
      icon = Icons.Rounded.FitnessCenter
      subtitle = "Быстрый запуск тренировки с циферблата"
    }
    WatchShortcutAction.HEART_RATE -> {
      icon = Icons.Rounded.Favorite
      subtitle = "Зоны пульса и текущие показания"
    }
    WatchShortcutAction.ALARM -> {
      icon = Icons.Rounded.Alarm
      subtitle = "Быстрый переход к системным будильникам"
    }
    WatchShortcutAction.TIMER -> {
      icon = Icons.Rounded.Timer
      subtitle = "Обратный отсчёт прямо здесь или в Часах"
    }
    WatchShortcutAction.CALENDAR -> {
      icon = Icons.Rounded.CalendarToday
      subtitle = "Сегодняшняя дата и календарь"
    }
    WatchShortcutAction.WEATHER -> {
      icon = Icons.Rounded.WbSunny
      subtitle = "Прогноз погоды на сегодня"
    }
    WatchShortcutAction.BATTERY -> {
      icon = Icons.Rounded.BatteryChargingFull
      subtitle = "Заряд Redmi Watch 6 Active и связь"
    }
  }

  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(48.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = action.labelRu,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(24.dp),
      )
    }
    Spacer(Modifier.width(14.dp))
    Column {
      Text(
        text = "Шорткат: ${action.labelRu}",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun WorkoutShortcutContent(telemetry: PreviewTelemetry) {
  val modes =
    listOf(
      "Бег" to Icons.AutoMirrored.Rounded.DirectionsRun,
      "Ходьба" to Icons.AutoMirrored.Rounded.DirectionsWalk,
      "Велосипед" to Icons.AutoMirrored.Rounded.DirectionsBike,
      "Силовая" to Icons.Rounded.FitnessCenter,
    )
  var selectedMode by remember { mutableStateOf("Бег") }
  var running by remember { mutableStateOf(false) }
  var elapsedSeconds by remember { mutableIntStateOf(0) }

  LaunchedEffect(running) {
    while (running) {
      delay(1000L)
      elapsedSeconds++
    }
  }

  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
    items(modes, key = { it.first }) { (label, modeIcon) ->
      ExpressiveFilterChip(
        label = label,
        leadingIcon = modeIcon,
        selected = selectedMode == label,
        onClick = { selectedMode = label },
      )
    }
  }

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.padding(18.dp),
    ) {
      Text(
        text = "$selectedMode • Тренировка",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      val mins = elapsedSeconds / 60
      val secs = elapsedSeconds % 60
      Text(
        text = "%02d:%02d".format(mins, secs),
        style = MaterialTheme.typography.displayMedium,
        fontWeight = FontWeight.ExtraBold,
      )
      Text(
        text = "Пульс ${telemetry.simulatedHeartRate} уд/м • ${(elapsedSeconds * 0.16f).toInt()} ккал",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ExpressiveBounceButton(
          onClick = { running = !running },
          modifier = Modifier.weight(1f).testTag("shortcut_workout_toggle"),
        ) {
          Icon(
            imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(if (running) "Пауза" else "Старт")
        }
        ExpressiveTonalButton(
          onClick = {
            running = false
            elapsedSeconds = 0
          },
          modifier = Modifier.weight(0.7f),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Сброс")
        }
      }
    }
  }
}

@Composable
private fun HeartRateShortcutContent(
  telemetry: PreviewTelemetry,
  onUpdateTelemetry: ((PreviewTelemetry) -> PreviewTelemetry) -> Unit,
) {
  val hr = telemetry.simulatedHeartRate
  val zoneLabel =
    when {
      hr < 100 -> "Спокойная зона • Отдых"
      hr < 130 -> "Разминка / Сжигание жира"
      hr < 155 -> "Аэробная зона (Кардио)"
      else -> "Высокая интенсивность"
    }

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(18.dp)) {
      Text(
        text = "$hr уд/мин",
        style = MaterialTheme.typography.displayMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = zoneLabel,
        style = MaterialTheme.typography.titleMedium,
      )
      Slider(
        value = ((hr - 50) / 130f).coerceIn(0f, 1f),
        onValueChange = { v -> onUpdateTelemetry { it.copy(simulatedHeartRate = 50 + (v * 130).toInt()) } },
      )
    }
  }
}

@Composable
private fun TimerShortcutContent() {
  val context = LocalContext.current
  var remainingSeconds by remember { mutableIntStateOf(180) }
  var running by remember { mutableStateOf(false) }

  var launchError by remember { mutableStateOf(false) }

  LaunchedEffect(running) {
    while (running && remainingSeconds > 0) {
      delay(1000L)
      remainingSeconds--
      if (remainingSeconds == 0) running = false
    }
  }

  val presets = listOf(60 to "1 мин", 180 to "3 мин", 300 to "5 мин", 600 to "10 мин")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
    items(presets, key = { it.first }) { (sec, label) ->
      ExpressiveFilterChip(
        label = label,
        selected = remainingSeconds == sec,
        onClick = {
          running = false
          remainingSeconds = sec
        },
      )
    }
  }

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.padding(18.dp),
    ) {
      Text(
        text = "%02d:%02d".format(remainingSeconds / 60, remainingSeconds % 60),
        style = MaterialTheme.typography.displayMedium,
      )
      if (launchError) {
        Text(
          text = "Системные «Часы» недоступны — используйте таймер выше.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ExpressiveBounceButton(
          onClick = { running = !running },
          modifier = Modifier.weight(1f),
        ) {
          Text(if (running) "Пауза" else "Старт")
        }
        ExpressiveTonalButton(
          onClick = {
            val intent =
              Intent(AlarmClock.ACTION_SHOW_TIMERS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            launchError = runCatching { context.startActivity(intent) }.isFailure
          },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Часы")
        }
      }
    }
  }
}

@Composable
private fun AlarmShortcutContent() {
  val context = LocalContext.current
  var launchError by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    ExpressiveBounceButton(
      onClick = {
        val intent =
          Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        launchError = runCatching { context.startActivity(intent) }.isFailure
      },
      modifier = Modifier.fillMaxWidth(),
    ) {
      Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text("Открыть будильники на устройстве")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      listOf(7 to 0, 8 to 30, 9 to 0).forEach { (h, m) ->
        ExpressiveTonalButton(
          onClick = {
            val intent =
              Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, h)
                putExtra(AlarmClock.EXTRA_MINUTES, m)
                putExtra(AlarmClock.EXTRA_MESSAGE, "FormaFace")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              }
            launchError = runCatching { context.startActivity(intent) }.isFailure
          },
          modifier = Modifier.weight(1f),
        ) {
          Text("%02d:%02d".format(h, m))
        }
      }
    }
    if (launchError) {
      Text(
        text = "Приложение «Часы» не найдено на этом устройстве.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
      )
    }
  }
}

@Composable
private fun CalendarShortcutContent() {
  val context = LocalContext.current
  var launchError by remember { mutableStateOf(false) }
  val formattedDate =
    remember {
      SimpleDateFormat("EEEE, d MMMM yyyy", Locale.forLanguageTag("ru")).format(Date())
        .replaceFirstChar { it.uppercase() }
    }
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(18.dp)) {
      Text(
        text = formattedDate,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
      if (launchError) {
        Text(
          text = "Приложение «Календарь» не установлено.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }
      ExpressiveTonalButton(
        onClick = {
          val intent =
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
              .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          launchError = runCatching { context.startActivity(intent) }.isFailure
        },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Открыть Календарь")
      }
    }
  }
}

@Composable
private fun WeatherShortcutContent() {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth().padding(18.dp),
    ) {
      Column {
        Text("+18°", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
        Text("Переменная облачность • Днём +21° / Ночью +14°", style = MaterialTheme.typography.bodyMedium)
      }
      Icon(
        imageVector = Icons.Rounded.WbSunny,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.size(44.dp),
      )
    }
  }
}

@Composable
private fun BatteryShortcutContent(
  telemetry: PreviewTelemetry,
  bleState: WatchConnectionState,
  onOpenWatchTab: () -> Unit,
) {
  val percent = bleState.batteryPercent ?: telemetry.simulatedBattery
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(18.dp)) {
      Text(
        text = "${bleState.connectedDeviceName ?: "Redmi Watch 6 Active"} • $percent%",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Рекомендуемый уровень для обновления в Mi Fitness: от 25% и выше.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      ExpressiveBounceButton(onClick = onOpenWatchTab, modifier = Modifier.fillMaxWidth()) {
        Text("Открыть вкладку «Часы и Защита»")
      }
    }
  }
}
