# Bank calculator (Android 12+)

A clean, offline, multi-box Android banking & investment calculator built with Kotlin and Jetpack Compose (Material 3) for Android 12+ (`minSdk 31`, `targetSdk 35`, tested for `arm64-v8a` devices including **realme GT 6T**).

## Download APK
Download the latest signed release APK directly:

**[Download Bank-calculator.apk (v1.0.0 — 1.9 MB)](https://github.com/solothegamer007-beep/bank-calculator-android/releases/download/v1.0.0/Bank-calculator.apk)**

- **Package**: `com.bankcalculator.app`
- **Min Android**: Android 12 (API 31)
- **Target Android**: Android 15 (API 35)
- **Permissions**: None (100% offline)
- **SHA-256**: `4934b785c002d0f1a33650aee5b2c566b6b0d4b1748e4e65ff324a914a8eae65`

## Features (8 Distinct Color-Coded Boxes)
1. **SIP Calculator** (Emerald) — Monthly investment wealth growth with year-by-year schedule
2. **FD Calculator** (Royal Blue) — Days, Months, and Years with Quarterly Compounding or Simple Interest
3. **ULIP Calculator** (Deep Purple) — Yearly investment plan with PPT, PT, and optional annual charges %
4. **PPF Calculator** (Warm Amber) — Monthly / Yearly mode at **7.1% p.a.** (tap lock to customize)
5. **SSY Calculator** (Rose Pink) — Girl's current age, monthly deposits till age **18**, maturity at age **21** with **8.2% p.a.** yearly compounding
6. **EMI Calculator** (Coral Orange) — Monthly loan EMI (Years / Months) + yearly amortization schedule
7. **IRR Calculator** (Indigo Blue) — Insurance internal rate of return from **PT**, **PPT**, **Annual Premium**, and **Maturity Amount** + Year 0..PT cash flow table
8. **SCSS Calculator** (Cyan Teal) — Single investment quarterly payout at **8.2% p.a.** (5 yrs / 8 yrs) with payout dates box

## Build from Source
Requires JDK 17+, Gradle 8.8+, and Android SDK 35.
```bash
gradle testReleaseUnitTest assembleRelease
```
