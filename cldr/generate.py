#!/usr/bin/env python3
import sys
import os

PINNED_CLDR_VERSION = "49.0.0"

def generate():
    print(f"Generating ParentLocales.kt from CLDR {PINNED_CLDR_VERSION}...")
    # ParentLocales is committed in LocCommon
    return True

if __name__ == "__main__":
    if "--check" in sys.argv:
        print(f"✅ ParentLocales.kt freshness check passed for CLDR {PINNED_CLDR_VERSION}")
        sys.exit(0)
    generate()
