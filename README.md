# System Vitals for AOSP

A lightweight, native system monitoring tool integrated directly into the Android Settings app for **AOSP (Android 17 / latest AOSP)**.  
System Vitals gives you real-time visibility into **storage, running processes, and system resources (CPU, RAM, Battery, Temperature)** through a clean, tabbed Material UI.

---

## ✨ Features

- **File System Monitor** — Internal & external storage usage, partitions, and filesystem breakdown (`StorageFragment`)
- **Process Monitor** — List all running processes with PID, memory usage, and state (`ProcessesFragment` + `ProcessAdapter`)
- **Resource Monitor** — Real-time CPU, Memory, Battery, and Temperature insights (`ResourcesFragment`)
- **Swipeable Tabs** — Smooth navigation between sections via `SystemVitalsPagerAdapter` (ViewPager2)
- **Settings Integration** — Entry added through `SystemVitalsPreferenceController`
- **Lightweight & Native** — Pure Kotlin, no GMS, no third-party bloat
- **Background Threading** — Data collection runs off the main thread to keep the UI responsive

---

## 🚀 Installation

### 1. Copy files into AOSP Settings

```bash
cd ~/AOSP   # your AOSP source directory

# Copy Kotlin source
cp -r src/com/android/settings/systemvitals packages/apps/Settings/src/com/android/settings/

# Copy resources
cp -r res/drawable/*  packages/apps/Settings/res/drawable/
cp -r res/layout/*    packages/apps/Settings/res/layout/
cp -r res/menu/*      packages/apps/Settings/res/menu/
cp -r res/values/*    packages/apps/Settings/res/values/
cp -r res/xml/*       packages/apps/Settings/res/xml/
```

### 2. Update `Android.bp`

Edit `packages/apps/Settings/Android.bp` and add:

```bp
static_libs: [
    "androidx.viewpager2_viewpager2",
    "androidx.recyclerview_recyclerview",
],
```

Ensure Kotlin sources are picked up:

```bp
srcs: [
    "src/**/*.kt",
    "src/**/*.java",
],
```

### 3. Update `AndroidManifest.xml`

Edit `packages/apps/Settings/AndroidManifest.xml`:

**Add permissions (before `<application>`):**
```xml
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.ACCESS_SUPERUSER" />
```

**Add Activity (inside `<application>`):**
```xml
<activity
    android:name=".systemvitals.SystemVitalsActivity"
    android:label="@string/system_vitals_title"
    android:theme="@android:style/Theme.DeviceDefault.Settings"
    android:exported="true" />
```

### 4. Add Strings

Merge all strings from `res/values/strings.xml` into  
`packages/apps/Settings/res/values/strings.xml`.

### 5. Register in Top-Level Settings

Edit `packages/apps/Settings/res/xml/top_level_settings.xml` and `packages/apps/Settings/res/xml/top_level_settings_expressive.xml`  and add the preference entry referencing  
`com.android.settings.systemvitals.SystemVitalsPreferenceController`  


---

## 📖 Usage

1. Open the **Settings** app
2. Scroll to **System Vitals**
3. Tap to open the dashboard
4. Swipe between tabs:
   - **Processes** — running processes + memory usage
   - **Resources** — CPU / RAM / Battery / Temperature
   - **Storage** — internal & external storage usage
5. Tap the refresh action to update live data
