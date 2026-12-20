#!/usr/bin/env python3
"""Static & structural project verifier for RAKOVAR CYBER OS."""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
errors = []

# 1. Verify all Gradle modules declared in settings.gradle.kts exist
settings = (ROOT / "settings.gradle.kts").read_text(encoding="utf-8")
modules = re.findall(r'include\(":([^"]+)"\)', settings)
if len(modules) < 15:
    errors.append(f"Expected >= 15 Gradle modules, found {len(modules)}")
for mod in modules:
    mod_dir = ROOT / mod.replace(":", "/")
    if not (mod_dir / "build.gradle.kts").exists():
        errors.append(f"Missing build.gradle.kts for module :{mod}")

# 2. Verify all XML files parse cleanly
xml_files = list(ROOT.rglob("*.xml"))
for xf in xml_files:
    try:
        ET.parse(xf)
    except Exception as e:
        errors.append(f"Invalid XML {xf}: {e}")

# 3. Verify RU/EN string parity
ru_keys = {e.attrib["name"] for e in ET.parse(ROOT / "app/src/main/res/values/strings.xml").findall("string")}
en_keys = {e.attrib["name"] for e in ET.parse(ROOT / "app/src/main/res/values-en/strings.xml").findall("string")}
if ru_keys != en_keys:
    errors.append(f"Localization key mismatch: RU-EN={ru_keys - en_keys}, EN-RU={en_keys - ru_keys}")

# 4. Verify >= 48 modules in ModuleRegistry.kt
reg = (ROOT / "core/common/src/main/java/com/rakovar/cyberos/core/common/ModuleRegistry.kt").read_text(encoding="utf-8")
mod_entries = re.findall(r'^\s+[A-Z0-9_]+\((\d+),\s*"([^"]+)"', reg, flags=re.MULTILINE)
if len(mod_entries) < 48:
    errors.append(f"Expected >= 48 modules in ModuleRegistry.kt, found {len(mod_entries)}")

# 5. Verify no private keys or hardcoded secrets in repository
secret_patterns = [r"BEGIN RSA PRIVATE KEY", r"BEGIN PRIVATE KEY", r"AKIA[0-9A-Z]{16}"]
for path in ROOT.rglob("*"):
    if path.is_file() and path.resolve() != Path(__file__).resolve() and path.suffix in {".kt", ".java", ".xml", ".py", ".kts", ".cpp", ".md"}:
        txt = path.read_text(encoding="utf-8", errors="ignore")
        for pat in secret_patterns:
            if re.search(pat, txt):
                errors.append(f"Potential secret pattern {pat} found in {path}")

if errors:
    print("VERIFICATION FAILED:")
    for e in errors:
        print("  -", e)
    sys.exit(1)

print(f"VERIFICATION PASSED: {len(modules)} Gradle modules, {len(xml_files)} XML files, {len(ru_keys)} RU/EN strings, {len(mod_entries)} functional modules.")
