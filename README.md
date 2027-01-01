# Bank calculator (Android 12+)

A clean, offline, multi-box Android banking & investment calculator built with Kotlin and Jetpack Compose (Material 3) for Android 12+ (`minSdk 31`, `targetSdk 35`, built for `arm64-v8a` devices including **realme GT 6T**).

## Download APK
Download the latest signed release APK directly:

**[Download Bank-calculator.apk (v1.1.0 — 2.0 MB)](https://raw.githubusercontent.com/solothegamer007-beep/bank-calculator-android/main/releases/Bank-calculator.apk)**

- **Package**: `com.bankcalculator.app` (`versionCode 2`, `versionName 1.1.0`)
- **Min Android**: Android 12 (API 31)
- **Target Android**: Android 15 (API 35)
- **Permissions**: None (100% offline)
- **SHA-256**: `56bcf6b87f7eeb024d2f5af9785a9a6acfdca48ab85ebf0a6303dcf8d7500613`

## Features (12 Distinct Color-Coded Boxes)
1. **SIP Calculator** (Emerald Green) — Monthly investment wealth growth with year-by-year schedule
2. **FD Calculator** (Royal Blue) — Days, Months, and Years with Quarterly Compounding or Simple Interest
3. **ULIP Calculator** (Deep Purple) — Yearly investment plan with PPT, PT, and optional annual charges %
4. **PPF Calculator** (Warm Amber) — Monthly / Yearly mode at **7.1% p.a.** (tap lock to customize)
5. **SSY Calculator** (Rose Pink) — Girl's current age, monthly deposits till age **18**, maturity at age **21** with **8.2% p.a.** yearly compounding
6. **EMI Calculator** (Coral Orange) — Monthly loan EMI (Years / Months) + yearly amortization schedule
7. **IRR Calculator** (Indigo Blue) — Insurance internal rate of return from **PT**, **PPT**, **Annual Premium**, and **Maturity Amount** + Year 0..PT cash flow table
8. **SCSS Calculator** (Cyan Teal) — Single investment quarterly payout at **8.2% p.a.** (5 yrs / 8 yrs) with payout dates box
9. **MIS Calculator** (Ruby Red) — Days, Months, and Yearly tenure with monthly interest payout (default **7.4% p.a.**, editable)
10. **KVP Calculator** (Fresh Lime Green) — Pre-set at **7.5% p.a.** for **115 months** (9 yrs 7 mos, ~2× return; tap lock to customize)
11. **APY Calculator** (Sky Blue) — Official PFRDA age **18–40** contribution chart, slider, ₹1K–₹5K pension slabs, Monthly/Quarterly/Half-Yearly toggle, and full reference table
12. **NPS Calculator** (Rich Fuchsia) — Average ROI presets + both retirement options in separate colored boxes (**1. Without withdrawal / 100% annuity** vs **2. After 60% withdrawal / 40% annuity**)

## Build from Source
Requires JDK 17+, Gradle 8.8+, and Android SDK 35.
```bash
KEYSTORE_PASSWORD=... KEY_ALIAS=... KEY_PASSWORD=... gradle testReleaseUnitTest assembleRelease
```
