#!/usr/bin/env python3
import os
import sys
import re

FORBIDDEN_PATTERNS = [
    (re.compile(r'^\s*import\s+java\..*'), "java.*"),
    (re.compile(r'^\s*import\s+javax\..*'), "javax.*"),
    (re.compile(r'^\s*import\s+android\..*'), "android.*"),
    (re.compile(r'^\s*import\s+platform\..*'), "platform.*"),
    (re.compile(r'^\s*import\s+kotlin\.reflect\.full\..*'), "kotlin.reflect.full.*"),
]

def check_purity(root_dir):
    violations = []
    for dirpath, _, filenames in os.walk(root_dir):
        if "src/commonMain" in dirpath:
            for filename in filenames:
                if filename.endswith(".kt"):
                    filepath = os.path.join(dirpath, filename)
                    with open(filepath, 'r', encoding='utf-8') as f:
                        for line_num, line in enumerate(f, 1):
                            for pattern, desc in FORBIDDEN_PATTERNS:
                                if pattern.match(line):
                                    rel_path = os.path.relpath(filepath, root_dir)
                                    violations.append((rel_path, line_num, line.strip(), desc))
    return violations

def main():
    repo_root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
    violations = check_purity(repo_root)

    if violations:
        print("❌ Purity Check FAILED! Forbidden platform imports found in commonMain:\n")
        for filepath, line_num, line, desc in violations:
            print(f"  {filepath}:{line_num} -> {line} (Forbidden: {desc})")
        sys.exit(1)
    else:
        print("✅ Purity Check PASSED! All commonMain source sets are 100% pure Kotlin.")
        sys.exit(0)

if __name__ == "__main__":
    main()
