package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.M3ShapeStyle
import com.example.ui.components.ExpressiveBounceButton
import com.example.ui.components.ExpressiveTonalButton
import com.example.ui.components.M3ShapePreviewIcon
import kotlinx.coroutines.launch

private data class TutorialStep(
  val badge: String,
  val title: String,
  val description: String,
  val bulletPoints: List<Pair<ImageVector, String>>,
  val showcaseShapes: List<M3ShapeStyle>,
)

private val TutorialSteps =
  listOf(
    TutorialStep(
      badge = "ШАГ 1 ИЗ 4 • ДОБРО ПОЖАЛОВАТЬ",
      title = "FormaFace в стиле Pixel и Material 3",
      description =
        "Создавайте и настраивайте эстетичные циферблаты для Redmi Watch 6 Active с геометрическими фигурами Material 3 Expressive и чистой типографикой Google Pixel.",
      bulletPoints =
        listOf(
          Icons.Rounded.Watch to "Стили Pixel Concentric, Big Time, Pilot Аналог и Pixel Minimal",
          Icons.Rounded.AutoAwesome to "15 фигур Material 3 Expressive и 14 тональных палитр You",
          Icons.Rounded.VerifiedUser to "Чёрно-белый экономичный режим AOD без лишнего мерцания",
        ),
      showcaseShapes =
        listOf(
          M3ShapeStyle.CLOVER,
          M3ShapeStyle.SCALLOP_STAR,
          M3ShapeStyle.COOKIE_9,
          M3ShapeStyle.ARCH,
        ),
    ),
    TutorialStep(
      badge = "ШАГ 2 ИЗ 4 • БЫСТРЫЕ ШОРТКАТЫ",
      title = "Нажимайте прямо на виджеты часов",
      description =
        "Каждый виджет на циферблате — это живой шорткат. Нажмите на шаги, пульс, дату, таймер или погоду прямо на экране часов или в нижней панели.",
      bulletPoints =
        listOf(
          Icons.Rounded.FitnessCenter to "Нажали на спорт/шаги — сразу открылась «Тренировка»",
          Icons.Rounded.TouchApp to "Настраивайте действия в редакторе для каждого из 3 слотов",
          Icons.Rounded.CheckCircle to "Поддержка системных будильников, таймеров и календаря",
        ),
      showcaseShapes =
        listOf(
          M3ShapeStyle.GEM,
          M3ShapeStyle.PILL,
          M3ShapeStyle.PENTAGON,
          M3ShapeStyle.SHIELD,
        ),
    ),
    TutorialStep(
      badge = "ШАГ 3 ИЗ 4 • УСТАНОВКА НА ЧАСЫ",
      title = "Как поставить циферблат на Redmi Watch 6 Active",
      description =
        "Серия Active работает на HyperOS RTOS и защищена от прошивки посторонних системных файлов. Чтобы всё работало безопасно и без сбоев:",
      bulletPoints =
        listOf(
          Icons.Rounded.Image to "1. Нажмите «На часы» — фон 390×450 сохранится в Фото → FormaFace",
          Icons.Rounded.BluetoothConnected to "2. Откройте Mi Fitness → Устройство → Циферблаты → Фото",
          Icons.Rounded.Watch to "3. Выберите картинку из альбома FormaFace и нажмите «Применить»",
        ),
      showcaseShapes =
        listOf(
          M3ShapeStyle.SQUIRCLE,
          M3ShapeStyle.SOFT_BURST,
          M3ShapeStyle.CLOVER_8,
          M3ShapeStyle.COOKIE_6,
        ),
    ),
    TutorialStep(
      badge = "ШАГ 4 ИЗ 4 • ЗАЩИТА И ПРОЕКТЫ .FPRJ",
      title = "Без конфликтов с Mi Fitness и EasyFace",
      description =
        "FormaFace не прерывает связь часов с Mi Fitness и всегда проверяет разрешение 390×450 и AOD OPR (≤ 10%) перед экспортом.",
      bulletPoints =
        listOf(
          Icons.Rounded.VerifiedUser to "Строго безопасное чтение BLE без записи в разделы часов",
          Icons.Rounded.AutoAwesome to "Для энтузиастов есть экспорт проекта EasyFace / Mi Create (.fprj)",
          Icons.Rounded.CheckCircle to "Этот экран больше не появится сам (доступен по значку «?»)",
        ),
      showcaseShapes =
        listOf(
          M3ShapeStyle.FLOWER_SLANTED,
          M3ShapeStyle.OVAL_TILTED,
          M3ShapeStyle.CIRCLE,
          M3ShapeStyle.SHIELD,
        ),
    ),
  )

@Composable
fun OnboardingTutorialScreen(
  onFinishTutorial: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val pagerState = rememberPagerState(pageCount = { TutorialSteps.size })
  val scope = rememberCoroutineScope()
  val isLastPage = pagerState.currentPage == TutorialSteps.lastIndex

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              MaterialTheme.colorScheme.surfaceContainer,
              MaterialTheme.colorScheme.background,
            ),
          ),
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 20.dp, vertical = 14.dp),
  ) {
    val wide = maxWidth >= 600.dp

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = if (wide) 680.dp else 540.dp)
          .align(Alignment.Center),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "FormaFace • Обучение",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          )
        }
        TextButton(
          onClick = onFinishTutorial,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("tutorial_skip_btn"),
        ) {
          Text("Пропустить")
        }
      }

      Spacer(Modifier.height(10.dp))

      HorizontalPager(
        state = pagerState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) { page ->
        TutorialPageCard(step = TutorialSteps[page])
      }

      Spacer(Modifier.height(14.dp))

      // Morphing Pill Page Indicator
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        repeat(TutorialSteps.size) { index ->
          val active = pagerState.currentPage == index
          val dotWidth by
            animateDpAsState(
              targetValue = if (active) 28.dp else 10.dp,
              animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
              label = "indicator_w",
            )
          val dotColor by
            animateColorAsState(
              targetValue =
                if (active) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
              animationSpec = tween(220),
              label = "indicator_c",
            )
          Box(
            modifier =
              Modifier.height(10.dp)
                .width(dotWidth)
                .clip(CircleShape)
                .background(dotColor),
          )
        }
      }

      Spacer(Modifier.height(16.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        if (pagerState.currentPage > 0) {
          ExpressiveTonalButton(
            onClick = {
              scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
            },
            modifier = Modifier.weight(0.8f).testTag("tutorial_back_btn"),
          ) {
            Text("Назад")
          }
        }

        ExpressiveBounceButton(
          onClick = {
            if (isLastPage) {
              onFinishTutorial()
            } else {
              scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }
          },
          modifier = Modifier.weight(1.4f).testTag("tutorial_next_btn"),
        ) {
          Text(if (isLastPage) "Начать работу" else "Далее")
          Spacer(Modifier.width(8.dp))
          Icon(
            imageVector =
              if (isLastPage) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun TutorialPageCard(step: TutorialStep) {
  Surface(
    shape = RoundedCornerShape(32.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxSize(),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = step.badge,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(14.dp))

        // Showcase row of Material 3 Expressive geometric shapes
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          step.showcaseShapes.forEachIndexed { idx, shape ->
            val containerColor =
              when (idx % 3) {
                0 -> MaterialTheme.colorScheme.primaryContainer
                1 -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.tertiaryContainer
              }
            val shapeTint =
              when (idx % 3) {
                0 -> MaterialTheme.colorScheme.primary
                1 -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.tertiary
              }
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = containerColor.copy(alpha = 0.8f),
              modifier = Modifier.size(56.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                M3ShapePreviewIcon(
                  shape = shape,
                  color = shapeTint,
                  modifier = Modifier.size(34.dp),
                )
              }
            }
          }
        }

        Spacer(Modifier.height(18.dp))

        Text(
          text = step.title,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(8.dp))

        Text(
          text = step.description,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }

      Spacer(Modifier.height(18.dp))

      Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        step.bulletPoints.forEach { (icon, text) ->
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(18.dp),
                )
              }
              Spacer(Modifier.width(12.dp))
              Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}
