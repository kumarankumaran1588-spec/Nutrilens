# NutriLens 🍃

A native Android app (Kotlin + Jetpack Compose) that turns a photo of a meal into a
full nutrition breakdown — calories, macros, 8–12 micronutrients, likely ingredients
and practical advice — with animated charts, a nutrition table, and a PDF report.

The food recognition is powered by the **Anthropic vision API** (Claude), the same
API you already use.

---

## What it does

1. **Take a photo** (camera) or **upload** one from the gallery.
2. While it analyses, an animated ring + building charts play ("charts while request").
3. You get a result screen with:
   - a **macro donut chart** (protein / carbs / fat by calories)
   - a full **nutrition table**
   - **micronutrient bars** (% daily value)
   - likely ingredients, health flags, and written advice
4. **Export PDF report** → shares a clean one-page PDF.
5. Recent scans are kept in a **history** list on the home screen.

---

## Build it (3 steps)

You need **Android Studio** (Hedgehog or newer) with the Android SDK installed.

### 1. Add your API key
- Open the project folder in Android Studio once so it creates `local.properties`
  (or copy `local.properties.example` → `local.properties`).
- Add this line (Android Studio keeps the `sdk.dir=…` line — don't remove it):
  ```
  ANTHROPIC_API_KEY=sk-ant-your-real-key
  ```
  Get the key from https://console.anthropic.com/ → API Keys.

### 2. Confirm the model
- Open `app/src/main/java/com/kumaran/nutrilens/data/NutritionRepository.kt`
- The line `private val model = "claude-sonnet-4-5"` — change it to whatever
  vision-capable model your key can access if needed (check the console).

### 3. Build the APK
- **Build → Build Bundle(s) / APK(s) → Build APK(s)**, or just press ▶ Run to
  install straight onto a connected phone.
- The APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

> First open triggers a Gradle sync that downloads dependencies. If you build from
> the command line instead of Studio and there's no `gradlew`, run `gradle wrapper`
> once (needs Gradle installed) — Android Studio does this for you automatically.

---

## Important: the API key caveat 🔐

This build bakes your API key into the app (via `BuildConfig`) so it can call the
API directly. **That's fine for a personal app on your own phone.** But if you ever
want to share the APK with other people or publish it, the key can be extracted from
the APK. For distribution you'd put a tiny backend (e.g. a Cloudflare Worker or small
server) between the app and the API, and have the app call *your* backend instead.
Happy to build that when you get there.

---

## Tech stack

- Kotlin 2.0.20, AGP 8.5.2, Gradle 8.9
- Jetpack Compose (BOM 2024.09.02), Material 3
- Coil (image loading), OkHttp (API calls)
- Charts drawn with Compose Canvas (no chart library)
- PDF via Android's built-in `PdfDocument` (no library)
- `minSdk 26`, `targetSdk 34`

## Project layout

```
app/src/main/java/com/kumaran/nutrilens/
├── MainActivity.kt          # camera/gallery, permissions, PDF share, navigation
├── data/
│   ├── NutritionModels.kt   # result data classes
│   └── NutritionRepository.kt  # Anthropic vision call + JSON parsing
├── ui/
│   ├── Theme.kt             # colors, typography, brand palette
│   ├── NutriViewModel.kt    # screen state + in-memory history
│   ├── UiComponents.kt      # donut chart, bar chart, cards, shimmer
│   ├── HomeScreen.kt
│   ├── AnalyzingScreen.kt   # animated loading charts
│   └── ResultScreen.kt      # charts + table + advice + PDF button
└── util/
    ├── ImageUtils.kt        # downscale + base64 encode
    └── PdfExporter.kt       # native PDF report
```

## Notes / ideas for later
- History is in-memory (clears when the app is killed). Add Room or DataStore to persist.
- Add a manual "edit portion" slider to rescale the estimate.
- Add your dietary profile (e.g. lacto-vegetarian) to the prompt for tailored advice.
