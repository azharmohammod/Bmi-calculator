# BMI Calculator — Android App

A clean, modern Body Mass Index calculator for Android built with native Java and Material Design components.

![Screenshot placeholder — home screen](screenshots/home.png)
![Screenshot placeholder — result screen](screenshots/result.png)

## Features

- **Dual unit system** — switch between Metric (kg / cm) and Imperial (lbs / inches)
- **Instant BMI calculation** — standard WHO formula: `BMI = weight(kg) / height(m)²`
- **Color-coded results** — animated result card changes colour per category
- **Four BMI categories** with advice text:
  - 🔵 Underweight  — BMI < 18.5
  - 🟢 Normal Weight — 18.5 – 24.9
  - 🟡 Overweight    — 25.0 – 29.9
  - 🔴 Obesity       — BMI ≥ 30.0
- **Input validation** — friendly error messages, range checks, crash prevention
- **BMI reference card** — always-visible category legend at the bottom

## Requirements

| Item | Version |
|------|---------|
| Android Studio | Hedgehog 2023.1.1+ (or newer) |
| Gradle | 8.0 |
| Android Gradle Plugin | 8.1.0 |
| Minimum SDK | 21 (Android 5.0 Lollipop) |
| Target / Compile SDK | 34 (Android 14) |
| Java | 1.8 |

## Opening in Android Studio

1. Extract the archive:
   ```bash
   tar -xzf BMICalculator.tar.gz
   ```
2. Launch **Android Studio**.
3. Choose **File → Open** and navigate to the `BMICalculator/` folder.
4. Let Gradle sync complete (internet connection required to download dependencies).
5. Connect a device or start an AVD, then press **Run ▶**.

## Project Structure

```
BMICalculator/
├── app/
│   ├── build.gradle                   # App-level Gradle config
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/bmicalculator/
│       │   └── MainActivity.java      # All app logic lives here
│       └── res/
│           ├── drawable/              # Custom button, input, dot, icon drawables
│           ├── layout/
│           │   └── activity_main.xml  # Single-screen XML layout
│           ├── mipmap-anydpi-v26/     # Adaptive launcher icons
│           └── values/
│               ├── colors.xml
│               ├── strings.xml
│               └── themes.xml
├── build.gradle                       # Root Gradle config
├── settings.gradle
├── gradle/wrapper/
│   └── gradle-wrapper.properties
├── gradlew                            # Unix Gradle wrapper
├── gradlew.bat                        # Windows Gradle wrapper
├── .gitignore
└── README.md
```

## Building from Command Line

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requires signing config)
./gradlew assembleRelease

# Run unit tests
./gradlew test
```

The debug APK is output to `app/build/outputs/apk/debug/app-debug.apk`.

## Uploading to GitHub

```bash
# 1. Initialise the repo (inside BMICalculator/)
git init
git add .
git commit -m "Initial commit: BMI Calculator Android app"

# 2. Create a new repository on GitHub (do not initialise with README)
# 3. Link and push
git remote add origin https://github.com/<your-username>/BMICalculator.git
git branch -M main
git push -u origin main
```

## License

MIT — free to use, modify, and distribute.
