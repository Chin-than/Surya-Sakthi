# SURYA-SHAKTI SOLAR MONITOR — PROMPT 1 OF 2
## Android Studio Project Scaffold + Core Architecture + UI Foundation

---

## CONTEXT & ROLE

You are an expert Android developer using Kotlin and Jetpack libraries. You will build a complete, production-ready Android application called **Surya-Shakti** — a personal solar energy dashboard for Indian households with rooftop solar panels. The app targets API 24+ (Android 7.0), uses MVVM architecture, Room DB for persistence, and follows Material Design 3 guidelines. The UI color scheme is **high-contrast Yellow (#FFD600) and Black (#000000)** for sunlight readability, as per project requirements.

This is **Prompt 1 of 2**. You will deliver the full project scaffold, all data layer components, all Room DB entities/DAOs/database, the ViewModel layer, and the complete UI for the **Home Dashboard screen** and **Generation Log screen**. Do NOT leave TODO stubs — every function must be fully implemented.

---

## PROJECT STRUCTURE TO CREATE

Generate every file listed below with 100% complete, compilable Kotlin/XML code:

```
app/
├── src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/suryashakti/solarmonitor/
│   │   ├── SuryaShaktiApp.kt                    ← Application class (Room DB init)
│   │   ├── MainActivity.kt                       ← Single-activity host with BottomNav
│   │   │
│   │   ├── data/
│   │   │   ├── model/
│   │   │   │   ├── EnergyLog.kt                  ← Room @Entity
│   │   │   │   └── WeatherCondition.kt           ← Enum: SUNNY, PARTLY_CLOUDY, CLOUDY
│   │   │   ├── db/
│   │   │   │   ├── EnergyLogDao.kt               ← Room DAO (all queries)
│   │   │   │   └── SuryaShaktiDatabase.kt        ← Room @Database
│   │   │   └── repository/
│   │   │       └── EnergyRepository.kt           ← Repository (LiveData + coroutines)
│   │   │
│   │   ├── ui/
│   │   │   ├── home/
│   │   │   │   ├── HomeFragment.kt               ← Dashboard screen
│   │   │   │   └── HomeViewModel.kt              ← Dashboard ViewModel
│   │   │   ├── generationlog/
│   │   │   │   ├── GenerationLogFragment.kt      ← Log entry screen
│   │   │   │   └── GenerationLogViewModel.kt
│   │   │   └── common/
│   │   │       └── CircularEnergyView.kt         ← Custom View: circular progress
│   │   │
│   │   └── util/
│   │       ├── EnergyCalculator.kt               ← All business logic calculations
│   │       └── SimulationEngine.kt               ← Weather-based generation simulation
│   │
│   └── res/
│       ├── layout/
│       │   ├── activity_main.xml
│       │   ├── fragment_home.xml
│       │   └── fragment_generation_log.xml
│       ├── values/
│       │   ├── colors.xml
│       │   ├── strings.xml
│       │   ├── themes.xml
│       │   └── dimens.xml
│       └── navigation/
│           └── nav_graph.xml
├── build.gradle (app-level) — full dependencies
└── build.gradle (project-level)
```

---

## DETAILED SPECIFICATIONS

### 1. Data Model — `EnergyLog.kt`

```kotlin
@Entity(tableName = "energy_logs")
data class EnergyLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,                      // Unix timestamp (start of day)
    val generatedKwh: Float,             // Solar energy produced today
    val consumedKwh: Float,              // Total household consumption
    val batteryLevelPercent: Int,        // Battery charge (0–100)
    val weatherCondition: WeatherCondition,
    val perUnitRateRupees: Float = 8.0f, // Electricity rate (₹/kWh)
    val isSimulated: Boolean = false     // Was this entry auto-simulated?
)
```

### 2. `EnergyCalculator.kt` — ALL METHODS FULLY IMPLEMENTED

Implement the following with complete logic, no stubs:

```kotlin
object EnergyCalculator {
    // Net energy = generated - consumed (negative = deficit, positive = surplus/export)
    fun calculateNetEnergy(generated: Float, consumed: Float): Float

    // Savings = min(generated, consumed) * perUnitRate (you don't pay for solar you used)
    fun calculateSavings(generated: Float, consumed: Float, perUnitRate: Float): Float

    // Export = max(0, generated - consumed) * perUnitRate (sold back to grid)
    fun calculateGridExport(generated: Float, consumed: Float): Float

    // Independence score = (generated / consumed).coerceIn(0f, 1f) * 100 → percentage
    fun calculateGreenIndependenceScore(generated: Float, consumed: Float): Float

    // Aggregate 30-day savings from a list of EnergyLog entries
    fun calculate30DaySavings(logs: List<EnergyLog>): Float

    // Over-generation check: returns true if generated > consumed
    fun isOverGeneration(generated: Float, consumed: Float): Boolean

    // 30-day totals for generation and consumption
    fun calculate30DayTotals(logs: List<EnergyLog>): Pair<Float, Float>
}
```

### 3. `SimulationEngine.kt` — FULLY IMPLEMENTED

```kotlin
object SimulationEngine {
    // Returns simulated kWh based on weather:
    // SUNNY: random between 4.0–6.5 kWh
    // PARTLY_CLOUDY: random between 2.0–3.5 kWh
    // CLOUDY: random between 0.5–1.5 kWh
    fun simulateDailyGeneration(weather: WeatherCondition): Float

    // Returns a "Peak Sun" boolean — true only for SUNNY condition between 10am–3pm
    fun isPeakSunTime(weather: WeatherCondition): Boolean

    // Returns a human-readable weather description string
    fun getWeatherDescription(weather: WeatherCondition): String
}
```

### 4. Room DB — `EnergyLogDao.kt`

Implement ALL these queries:
- `insertLog(log: EnergyLog)` — suspend fun
- `updateLog(log: EnergyLog)` — suspend fun
- `deleteLog(log: EnergyLog)` — suspend fun
- `getTodayLog(startOfDay: Long, endOfDay: Long): LiveData<EnergyLog?>` — date range query
- `getLast30DaysLogs(startDate: Long): LiveData<List<EnergyLog>>` — ordered DESC by date
- `getAllLogs(): LiveData<List<EnergyLog>>`
- `getLogByDate(date: Long): EnergyLog?` — suspend fun, for checking existing entry

### 5. `HomeFragment.kt` + `fragment_home.xml` — COMPLETE DASHBOARD UI

The Home screen must contain ALL of the following UI elements:

**Header Section:**
- App name "Surya-Shakti ☀" in bold yellow on black
- Today's date (formatted as "DD MMM YYYY")
- Weather condition chip (tappable, cycles through SUNNY/PARTLY_CLOUDY/CLOUDY)

**Circular Energy View (Custom View — `CircularEnergyView.kt`):**
- A fully custom `View` subclass drawn with `Canvas` and `Paint`
- Outer ring: total consumption (black track, yellow filled arc)
- Inner ring: solar generation (black track, green filled arc)  
- Center text: shows Green Independence Score as "XX%"
- Sub-label: "Energy Independence"
- Animates arcs from 0 to target value using `ValueAnimator` on bind

**Stats Cards Row (horizontal, 3 cards):**
- Card 1: "Generated" — value in kWh, solar icon
- Card 2: "Consumed" — value in kWh, lightning icon  
- Card 3: "Net" — value in kWh (green if positive/export, red if negative/deficit)

**Savings Banner:**
- Full-width yellow card
- "Today's Savings: ₹XX.XX"
- If over-generation: append "📤 Exporting XX kWh to grid"

**Peak Sun Notification Banner (conditional):**
- Shown only when `SimulationEngine.isPeakSunTime()` returns true
- Yellow pulsing banner: "🌞 High Sun: Ideal time for heavy appliances!"
- Implemented as a visible/gone View, with a CSS-style pulse animation via `ObjectAnimator`

**Quick Action Button:**
- FAB: "Log Today's Energy" → navigates to GenerationLogFragment

### 6. `GenerationLogFragment.kt` + `fragment_generation_log.xml` — COMPLETE ENTRY FORM

Fields:
- **kWh Generated** — `TextInputEditText` (decimal, pre-filled if simulated)
- **kWh Consumed** — `TextInputEditText` (decimal)
- **Battery Level** — `Slider` (0–100%, shows % label live)
- **Weather Condition** — `MaterialButtonToggleGroup` with 3 buttons: ☀ Sunny / 🌤 Partly Cloudy / ☁ Cloudy
- **Simulate Generation** toggle button — when ON, auto-fills the kWh Generated field using `SimulationEngine.simulateDailyGeneration()` based on selected weather
- **Per Unit Rate** — `TextInputEditText` pre-filled with ₹8.00, editable
- **Save Button** — validates inputs, calls ViewModel to insert/update today's log, shows Snackbar on success, navigates back

Validation rules (show inline errors via TextInputLayout):
- Generated and Consumed kWh must be > 0
- Battery level between 0–100
- Per unit rate > 0

### 7. `HomeViewModel.kt`

```kotlin
class HomeViewModel(application: Application) : AndroidViewModel(application) {
    // Expose as LiveData:
    val todayLog: LiveData<EnergyLog?>
    val last30DaysLogs: LiveData<List<EnergyLog>>
    val todaySavings: LiveData<Float>
    val independenceScore: LiveData<Float>
    val isOverGeneration: LiveData<Boolean>
    val exportKwh: LiveData<Float>
    val isPeakSun: LiveData<Boolean>  // derived from SimulationEngine + current time

    // All computed from EnergyCalculator using todayLog data
}
```

### 8. Theming — `colors.xml`, `themes.xml`

```xml
<!-- colors.xml -->
<color name="solar_yellow">#FFD600</color>
<color name="solar_black">#000000</color>
<color name="solar_dark_surface">#1A1A1A</color>
<color name="solar_green">#00C853</color>
<color name="solar_red">#FF1744</color>
<color name="solar_grey">#424242</color>
<color name="solar_white">#FFFFFF</color>
```

The theme must be a dark Material3 theme with `colorPrimary = solar_yellow`, `colorOnPrimary = solar_black`, `colorSurface = solar_dark_surface`.

### 9. Navigation — `nav_graph.xml`

Bottom navigation with 3 destinations:
1. Home (homeFragment) — default start
2. Generation Log (generationLogFragment)
3. Savings Report (savingsReportFragment — placeholder Fragment for now, will be built in Prompt 2)

---

## BUILD.GRADLE DEPENDENCIES (app-level)

Include ALL of the following with current stable versions:
```
implementation "androidx.room:room-runtime:2.6.1"
kapt "androidx.room:room-compiler:2.6.1"
implementation "androidx.room:room-ktx:2.6.1"
implementation "androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0"
implementation "androidx.lifecycle:lifecycle-livedata-ktx:2.7.0"
implementation "androidx.navigation:navigation-fragment-ktx:2.7.7"
implementation "androidx.navigation:navigation-ui-ktx:2.7.7"
implementation "com.google.android.material:material:1.12.0"
implementation "androidx.core:core-ktx:1.13.1"
implementation "androidx.appcompat:appcompat:1.7.0"
```

---

## OUTPUT FORMAT RULES

- Output EVERY file in full — no truncation, no `// ... rest of implementation`
- Each file starts with a comment: `// FILE: <full path>`
- Kotlin files use `package com.suryashakti.solarmonitor.<subpackage>`
- XML layouts use `ConstraintLayout` as root where applicable
- All string literals must be in `strings.xml` (no hardcoded strings in Kotlin/XML)
- All dimensions in `dimens.xml`
- Code must be compilable as-is — zero missing imports, zero unresolved references

Begin generating all files now.