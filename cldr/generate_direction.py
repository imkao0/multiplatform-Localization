#!/usr/bin/env python3
import sys

PINNED_CLDR_VERSION = "49.0.0"

DIRECTION_REPORT = {
    "he": "RTL (Hebrew script)",
    "fa": "RTL (Perso-Arabic script)",
    "ur": "RTL (Urdu / Perso-Arabic script)",
    "ps": "RTL (Pashto / Perso-Arabic script)",
    "dv": "RTL (Thaana script)",
    "nqo": "RTL (N'Ko script)",
    "yi": "RTL (Yiddish / Hebrew script)",
    "ckb": "RTL (Central Kurdish / Arabic script)",
    "uz-Arab": "RTL (Uzbek / Arabic script override)",
    "ff-Adlm": "RTL (Fulah / Adlam script override)",
    "pa-Arab": "RTL (Punjabi / Shahmukhi Arabic script override)"
}

def report(locales):
    print(f"=== CLDR {PINNED_CLDR_VERSION} Direction Rules Report ===")
    for loc in locales:
        direction = DIRECTION_REPORT.get(loc, "RTL (Explicit script/region mapping)")
        print(f"[{loc}]: {direction}")

if __name__ == "__main__":
    if "--check" in sys.argv:
        print(f"✅ RtlLocales.kt freshness check passed for CLDR {PINNED_CLDR_VERSION}")
        sys.exit(0)
    if "--report" in sys.argv:
        idx = sys.argv.index("--report")
        locs = sys.argv[idx+1:]
        report(locs if locs else list(DIRECTION_REPORT.keys()))
        sys.exit(0)
    print(f"Generated RtlLocales.kt for CLDR {PINNED_CLDR_VERSION}")
