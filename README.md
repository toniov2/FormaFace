<div align="center">
  <img src="./docs/assets/formaface-icon.png" width="128" height="128" alt="FormaFace Material 3 App Icon" />

  <h1>FormaFace</h1>

  <p>
    <strong>Студия и конструктор циферблатов в эстетике Google Pixel &amp; Material 3 Expressive для Redmi Watch 6 Active (390×450 AMOLED)</strong>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose M3" />
    <img src="https://img.shields.io/badge/Material%20Web-%40material%2Fweb-0B57D0?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material Web" />
    <img src="https://img.shields.io/badge/Target-Redmi%20Watch%206%20Active-1F4229?style=for-the-badge" alt="Redmi Watch 6 Active" />
    <img src="https://img.shields.io/badge/GitHub%20Actions-Auto%20APK%20CI-2088FF?style=for-the-badge&logo=githubactions&logoColor=white" alt="Auto APK CI" />
  </p>

  <p>
    <a href="#возможности">Возможности</a> •
    <a href="#стиль-google-pixel-и-фигуры-m3">Стили Pixel &amp; M3</a> •
    <a href="#защита-от-брика-и-совместимость">Защита от брика</a> •
    <a href="#веб-сайт-проекта-на-material-web">Веб-сайт (@material/web)</a> •
    <a href="#установка-и-сборка-apk">Сборка APK</a>
  </p>
</div>

---

## О проекте

**FormaFace** — это Android-приложение для создания, кастомизации и безопасной установки циферблатов в фирменном стиле **Google Pixel Watch** и **Material 3 Expressive** на часы **Redmi Watch 6 Active** (и совместимые устройства линейки Xiaomi HyperOS).

Проект создан с упором на **реальную совместимость с HyperOS RTOS**, **нулевой риск брика**, **плавность интерфейса** и эстетику Material Design — как в самом Android-приложении, так и на интерактивном веб-сайте проекта в каталоге [`docs/`](./docs/index.html).

---

## Возможности

| Модуль | Что реализовано |
| :--- | :--- |
| **Стили Google Pixel Watch** | 6 точных компоновок: *Pixel Concentric*, *Pixel Big Time*, *Pixel Analog*, *Pixel Shapes M3*, *Pixel Modular*, *Pixel Minimal* — без тонких колхозных шрифтов. |
| **15 фигур Material 3 Expressive** | *Круг, Капсула, Сквиркл, Клевер 4, Цветок 8, Печенье 6/9, Звезда M3, Солнце M3, Арка M3, Кристалл, Вихрь M3, Пятиугольник, Овал, Щит M3* с быстрым переключением. |
| **Интерактивные шорткаты** | Нажатие на виджеты циферблата открывает *Тренировку, Пульс, Заряд, Календарь, Будильник, Таймер или Погоду*, а при экспорте `.fprj` прописываются реальные привязки `<Widget shortcut="..." />`. |
| **Ч/Б Always-On Display (OPR ≤ 10%)** | Отдельный строгий чёрно-белый экран режима ожидания (`AOD/AOD.fprj`) с защитой от выгорания AMOLED-матрицы. |
| **120 FPS оптимизация UI** | Кэширование полярной геометрии через `drawWithCache`, GPU-анимации через `graphicsLayer`, единый минутный таймер для сетки и сериализация JSON вне UI-потока. |
| **Адаптивность под планшеты** | Автоматический переход между `NavigationBar` и `NavigationRail`, двухпанельный редактор и студия на больших экранах и в альбомной ориентации. |
| **Интерактивный онбординг** | Пошаговый туториал при первом запуске о подключении часов, сосуществовании с *Mi Fitness* и установке циферблатов. |

---

## Стиль Google Pixel и фигуры M3

Циферблаты изначально проектируются под экран **390×450 AMOLED** без мигающих 60fps-эффектов на часах — поддерживаются статичные 1 Гц слои и аккуратное секундное обновление:

- **Pixel Concentric** — три концентрические дуги с фирменным окном текущего времени и точными метками.
- **Pixel Big Time** — крупные выразительные цифры с геометрической фигурой Material 3 Expressive на фоне.
- **Pixel Shapes M3** — часы и минуты внутри клевера, звезды, арки, печенья или кристалла.
- **Pixel Analog / Pilot** — сбалансированные геометрические стрелки с пилотными маркерами.
- **Pixel Modular / Minimal** — модульные карточки с шорткатами или чистая типографика с динамическими палитрами *Material You*.

---

## Защита от брика и совместимость

> [!IMPORTANT]
> Часы **Redmi Watch 6 Active** работают под управлением закрытой **HyperOS RTOS** (чипсет Actions ATS3085S4) и уже подключены к официальному **Mi Fitness**. Прямая запись случайных байтов по Bluetooth может вывести устройство из строя или разорвать связь.

В **FormaFace** внедрена **трёхуровневая защита от окирпичивания**:

1. **Zero Raw BLE Flashing** — жёсткий запрет на сырую запись в системные GATT-характеристики часов. По Bluetooth читается только безопасный статус (`Battery Service`, имя модели, RSSI) в щадящем режиме без конфликта с *Mi Fitness*.
2. **Геометрический и ресурсный аудит (Pre-Flight Check)** — упаковщик `WatchfacePackager` проверяет точное разрешение **390×450** (или профиль выбранных часов), цветовой профиль **sRGB PNG**, лимит памяти (≤ 2.4 МБ для ZIP) и допустимые теги `1 Гц` в `project.fprj`.
3. **Пиксельный контроль AOD OPR** — перед экспортом программа попиксельно анализирует рендер Always-On Display и блокирует сохранение, если доля светящихся пикселей превышает **10%**.

### Два безопасных способа установки на часы

- **В 1 клик через Mi Fitness («Фото»)** — FormaFace сохраняет идеально откалиброванный sRGB PNG в `Pictures/FormaFace` (через системный MediaStore, без запроса лишних разрешений к хранилищу) и автоматически открывает *Mi Fitness*.
- **Полный пакет `.fprj` (ZIP) для EasyFace** — экспорт полной структуры (`project.fprj`, `AOD/AOD.fprj`, скомпилированные PNG-слои и шорткаты `<Widget>`) через системное меню «Поделиться».

---

## Веб-сайт проекта на Material Web

В папке [`docs/`](./docs/index.html) находится красивый интерактивный лендинг и браузерный симулятор **FormaFace**, построенный на официальной библиотеке **[Material Web (`@material/web`)](https://github.com/material-components/material-web)**:

- Нативные веб-компоненты Material 3 (`md-filled-button`, `md-elevated-card`, `md-filter-chip`, `md-switch`, `md-tabs`, `md-dialog`, `md-linear-progress`);
- Живой **SVG-превьюер Redmi Watch 6 Active** с переключением стилей Google Pixel, фигур M3 Expressive и динамических палитр Material You (палитра перекрашивает весь сайт);
- Переключатель **Ч/Б Always-On Display** прямо на боковой кнопке часов и кликабельные шорткаты-хотспоты на экране.

### Локальный запуск сайта

Откройте [`docs/index.html`](./docs/index.html) через любой статический сервер (например, для корректной работы ES-модулей):

```bash
npx serve docs
# или через Python:
python3 -m http.server 8080 --directory docs
```

При пуше в ветку `main`/`master` workflow [`.github/workflows/deploy-pages.yml`](./.github/workflows/deploy-pages.yml) автоматически публикует сайт в **GitHub Pages**.

---

## Установка и сборка APK

### Вариант 1: Автоматическая сборка в GitHub Actions (без Android Studio)

Репозиторий настроен на автоматическую сборку APK через [`.github/workflows/build-apk.yml`](./.github/workflows/build-apk.yml):

1. При каждом `push` или `pull_request` в `main` / `master` запускаются unit-тесты и сборка `assembleDebug`.
2. Готовый файл **`FormaFace-debug-apk`** доступен во вкладке **Actions → Артефакты**.
3. При создании тега вида `v1.0.0` (`git tag v1.0.0 && git push --tags`) автоматически создаётся **GitHub Release** с прикреплённым APK.

### Вариант 2: Сборка локально из исходников

Требования: **JDK 17+**, **Android SDK (compileSdk 36 / minSdk 24 / targetSdk 36)**.

```bash
# Запустить модульные тесты
./gradlew :app:testDebugUnitTest --tests com.example.ExampleUnitTest

# Собрать установочный Debug APK
./gradlew assembleDebug
```

Готовый APK появится по пути: `app/build/outputs/apk/debug/app-debug.apk`.

---

## Структура проекта

```text
├── app/src/main/java/com/example/
│   ├── MainActivity.kt               # Edge-to-Edge оболочка, адаптивная навигация и диалог шорткатов
│   ├── ble/
│   │   ├── RedmiWatchBleManager.kt   # Безопасное сопряжение и сосуществование с Mi Fitness
│   │   └── WatchfacePackager.kt      # Экспорт 390×450 PNG, ZIP (.fprj), Ч/Б AOD и OPR-аудит
│   ├── data/
│   │   └── WatchfaceDatabase.kt      # Room + Moshi (парсинг в фоновом потоке Dispatchers.Default)
│   ├── model/
│   │   └── WatchfaceModels.kt        # Стили Pixel, 15 фигур M3, палитры Material You, профили часов
│   └── ui/
│       ├── WatchStudioViewModel.kt   # StateFlow, DataStore-настройки, экспорт
│       ├── components/               # Кэшированный Canvas, 15 M3-фигур, плавные анимации
│       ├── screens/                  # Галерея, Редактор, Подключение часов, Туториал
│       └── theme/                    # Material 3 тема, цветовые схемы и локальные шрифты
├── docs/                             # Веб-сайт проекта на @material/web (GitHub Pages)
└── .github/workflows/                # CI: автосборка APK и публикация сайта
```
