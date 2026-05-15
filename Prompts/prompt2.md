# SURYA-SHAKTI SOLAR MONITOR — PROMPT 2 OF 2
## Savings Report Screen + Notifications + Polish + Final Integration

---

## CONTEXT & ROLE

You are an expert Android developer. You are continuing development of the **Surya-Shakti** Android app built in Prompt 1. All architecture, Room DB, ViewModels, utilities (`EnergyCalculator`, `SimulationEngine`), and the Home + Generation Log screens are already fully implemented. Your task in this prompt is to complete the remaining features and make the app production-ready.

Do NOT re-generate any files from Prompt 1 unless you are explicitly asked to modify them. Only generate new files or additions/modifications clearly marked as such.

---

## WHAT TO BUILD IN PROMPT 2

### FEATURE 1 — Savings Report Screen (30-Day View)

**File: `SavingsReportFragment.kt` + `fragment_savings_report.xml` + `SavingsReportViewModel.kt`**

This is the third tab in the BottomNav. It must display a 30-day electricity savings history.

#### UI Layout (`fragment_savings_report.xml`):

**Summary Banner (top):**
- Full-width yellow card
- "30-Day Total Savings: ₹XXXX.XX"
- "Total Generated: XX.X kWh | Total Consumed: XX.X kWh"
- "Average Daily Independence: XX%"

**Bar Chart (custom drawn — NO external chart libraries):**
- File: `SavingsBarChartView.kt` — a custom `View` subclass
- Draws a horizontal-scrollable 30-bar chart using `Canvas`
- X-axis: dates (last 30 days, abbreviated "01/Jul")
- Y-axis: savings in ₹ (auto-scaled to max value)
- Each bar: yellow fill if net positive (generation ≥ consumption), red if net negative
- Bars animate upward from 0 on first draw using `ValueAnimator`
- Touch handling: tapping a bar shows a `PopupWindow` tooltip with that day's full stats (Generated, Consumed, Savings, Independence %)
- If a day has no data, bar is drawn in grey with label "No Data"

**Daily Log List (`RecyclerView`):**
- File: `EnergyLogAdapter.kt` + `item_energy_log.xml`
- Each list item shows:
  - Date (bold, large)
  - Weather icon emoji (☀ / 🌤 / ☁)
  - Generated kWh | Consumed kWh
  - Net: green "+X.X kWh (Export)" or red "-X.X kWh (Deficit)"
  - Savings: "₹XX.XX"
  - Independence score as a thin horizontal progress bar (yellow fill, black track)
- Items are sorted by date DESC (most recent first)
- Empty state: if no logs exist, show centered message "No energy logs yet.\nStart logging from the Home screen ☀"

**Export Button (FAB):**
- Exports the 30-day data as a CSV file to external storage
- CSV columns: Date, Generated_kWh, Consumed_kWh, Net_kWh, Savings_INR, Independence_%, Weather, Battery_%
- Uses `FileProvider` for Android 10+ scoped storage
- Shows a share intent after export so user can send via WhatsApp/email

#### `SavingsReportViewModel.kt`:
```kotlin
class SavingsReportViewModel(application: Application) : AndroidViewModel(application) {
    val last30DaysLogs: LiveData<List<EnergyLog>>
    val totalSavings: LiveData<Float>         // sum of all savings
    val totalGenerated: LiveData<Float>
    val totalConsumed: LiveData<Float>
    val averageIndependence: LiveData<Float>  // mean independence score across days
    
    // Triggers CSV export, posts file Uri to LiveData
    fun exportToCsv(): LiveData<Uri>
}
```

---

### FEATURE 2 — Local Notifications (Peak Sun Alert)

**File: `SolarNotificationManager.kt`**

Implement a complete Android notification system:

```kotlin
object SolarNotificationManager {
    const val CHANNEL_ID = "surya_shakti_peak_sun"
    const val NOTIFICATION_ID_PEAK_SUN = 1001

    // Call once in Application.onCreate() to register the channel
    fun createNotificationChannel(context: Context)

    // Posts a high-priority notification:
    // Title: "🌞 High Sun Alert!"
    // Body: "Perfect time to run heavy appliances like pump, washing machine, or AC. 
    //        You're generating peak solar power right now!"
    // Tapping it opens MainActivity on the Home tab
    fun showPeakSunNotification(context: Context)

    // Cancels the peak sun notification
    fun cancelPeakSunNotification(context: Context)
}
```

**File: `PeakSunCheckWorker.kt`** — WorkManager periodic worker:
- Runs every hour between 9am–4pm using `PeriodicWorkRequest` with flex interval
- Checks `SimulationEngine.isPeakSunTime()` with the stored weather condition for today (fetched from Room DB via a synchronous call)
- If peak sun: calls `SolarNotificationManager.showPeakSunNotification()`
- Register this worker in `SuryaShaktiApp.kt` (modify that file — show the full modified version)
- Add WorkManager dependency: `implementation "androidx.work:work-runtime-ktx:2.9.0"`

**Manifest additions** (show only the additions, clearly labeled):
- `POST_NOTIFICATIONS` permission (for Android 13+)
- `RECEIVE_BOOT_COMPLETED` permission
- Worker registration

---

### FEATURE 3 — Settings Screen

**File: `SettingsFragment.kt` + `fragment_settings.xml`**

A simple `PreferenceFragmentCompat`-based settings screen. Add it as a 4th bottom nav item (⚙ icon).

Settings to include:
- **Per-Unit Rate (₹/kWh)** — `EditTextPreference`, default "8.0", validates numeric > 0, persists via `SharedPreferences`; the `EnergyRepository` must read this value when inserting new logs
- **Enable Peak Sun Notifications** — `SwitchPreferenceCompat`, default ON; when toggled OFF, cancel any pending WorkManager tasks and dismiss active notifications
- **Simulate Mode** — `SwitchPreferenceCompat`; when ON, the Generation Log screen auto-fills generation based on weather on open (no manual trigger needed)
- **Reset All Data** — `Preference` with a confirmation `MaterialAlertDialog`; on confirm, deletes all Room DB records and shows Snackbar "All data cleared"

---

### FEATURE 4 — Over-Generation Logic (Export to Grid)

This must be applied **app-wide**. Modify `HomeFragment.kt` and `EnergyLogAdapter.kt` (show only the changed sections, clearly marked with `// MODIFIED` comments):

- When `EnergyCalculator.isOverGeneration()` is true for any day:
  - Display "📤 EXPORTING TO GRID" badge on the Home screen stats card (animated blinking yellow badge)
  - In the RecyclerView item, show a small "GRID EXPORT" chip in green
  - The Net value in the stats card turns green and shows "▲ +X.X kWh exported"

---

### FEATURE 5 — App Polish & UX Completions

#### 5a. Splash Screen
**File: `SplashActivity.kt`** (add to Manifest as launcher activity)
- Full-screen black background
- Animated sun icon (custom `AnimatedVectorDrawable` or Lottie-equivalent using simple `ObjectAnimator`)
- App name "Surya-Shakti" animates in from below with fade
- Tagline: "Your Solar Energy Dashboard" fades in 300ms later
- After 2 seconds, starts `MainActivity` and calls `finish()`

#### 5b. Empty States
In `HomeFragment.kt` — if `todayLog` is null (no data logged today):
- Hide the CircularEnergyView and stats cards
- Show a centered empty state view:
  - Large ☀ emoji
  - Text: "No data for today yet"
  - Sub-text: "Tap below to log your solar generation"
  - Yellow outlined button: "Log Today's Energy"

#### 5c. Input Validation UX
Already specified in Prompt 1 but ensure:
- All `TextInputLayout` fields show yellow error color (not red) per the brand palette
- Error messages appear inline below the field
- Keyboard is dismissed on Save button tap

#### 5d. Date Utilities
**File: `DateUtils.kt`**
```kotlin
object DateUtils {
    fun getStartOfDayTimestamp(date: Date = Date()): Long  // midnight of given date
    fun getEndOfDayTimestamp(date: Date = Date()): Long    // 23:59:59 of given date
    fun formatDisplayDate(timestamp: Long): String         // "14 Jul 2025"
    fun formatShortDate(timestamp: Long): String           // "14/Jul"
    fun isSameDay(ts1: Long, ts2: Long): Boolean
}
```

---

### UPDATED NAV GRAPH

Show the **complete updated `nav_graph.xml`** with all 4 destinations:
1. `homeFragment`
2. `generationLogFragment`  
3. `savingsReportFragment`
4. `settingsFragment`

And the updated `activity_main.xml` with `BottomNavigationView` showing 4 tabs with icons:
- 🏠 Home
- ➕ Log
- 📊 Report  
- ⚙ Settings

---

### STRINGS TO ADD TO `strings.xml`

Show only the new string entries to add for all Prompt 2 features.

---

### FILEMANIFEST FOR `AndroidManifest.xml`

Show the **complete final `AndroidManifest.xml`** incorporating all activities, permissions, providers, and workers from both prompts.

---

## OUTPUT FORMAT RULES

- Output every file in FULL with zero truncation
- Each file begins with `// FILE: <full relative path>` (or `<!-- FILE: ... -->` for XML)
- For files modified from Prompt 1: output the **complete** modified file, not just a diff
- All code must be compilable with zero unresolved references
- No placeholder TODOs — every method fully implemented
- Do not omit imports

Begin generating all files now.