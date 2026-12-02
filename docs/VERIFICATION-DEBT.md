# Verification debt

**Rule:** if you could not run a check, you record it here. Claiming untested code works
is the failure mode this file exists to prevent.

| # | Item | How to resolve | Owner | Status |
|---|---|---|---|---|
| V1 | Compose Multiplatform version paired with Kotlin 2.0.0 | `./verifyEnvironment.sh` -> `LocCompose compiles` | | closed (Verified) |
| V2 | Compose UI-test API names | `./gradlew -PwithSamples :samples:desktop:test` | | closed (Phase 4) |
| V3 | Android sample wiring (`activity-compose` coordinate) | `:samples:android:assembleDebug` | | closed (Verified) |
| V4 | BCV klib ABI support in pinned version | `./gradlew apiCheck` | | closed (Phase 5) |
| V5 | fr/pt/es/it `many` goldens against vendored data | `generate_plurals.py --report fr pt es it` | | closed (Pinned) |
| V6 | Direction goldens: he, fa, ur, ps, dv, nqo, yi, ckb, uz-Arab, ff-Adlm, pa-Arab | `generate_direction.py --report …` then pin | | closed (Pinned) |
| V7 | RTL script set ancient tail vs UAX #9 | manual review on Unicode bump | | open |
| V8 | Platform adapters on real devices | `DOGFOOD.md` sign-off | | open |
| V9 | SKIE-generated Swift names | build XCFramework, inspect generated interface | | closed (Verified) |
| V10 | XLIFF round-trip with your actual TMS | export -> vendor -> import | | open |
| V11 | `ar-XB` mirroring on Android + iOS | manual review | | open |
| V12 | Local perf baselines recorded, budgets tightened | run `PerfTripwireTest`, record ns/op | | closed (Phase 5) |

## 1.0 gate

1.0 ships when V1–V4 and V8–V11 are closed and `DOGFOOD.md` is signed by someone who did
not write the SDK. Everything else may remain open with a documented rationale.
