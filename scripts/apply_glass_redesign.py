#!/usr/bin/env python3
"""
Cinnamon — Liquid Glass (miuix-glass) redesign integration.

Run from the repository root AFTER copying the redesign files over the project:

    python3 scripts/apply_glass_redesign.py            # apply
    python3 scripts/apply_glass_redesign.py --dry-run  # only show what would change

What it does (idempotent, safe to run twice):
  1. gradle/libs.versions.toml  -> miuix version + libraries
  2. app/build.gradle.kts       -> implementation(...) lines
  3. AndroidManifest.xml        -> tools:overrideLibrary for miuix-blur (minSdk 33 lib, app minSdk 26)
  4. Activities                 -> `CinnamonTheme {` in setContent becomes `CinnamonGlassApp {`
                                   (theme + GlassRoot popup host for glass dialogs / sheets)
  5. Every other screen         -> Material3 Scaffold / AlertDialog imports are aliased to the
                                   glass drop-ins (GlassScaffold / GlassAlertDialog), so ALL
                                   remaining screens get a recorded backdrop and glass dialogs
                                   without touching their code.
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
DRY = "--dry-run" in sys.argv
MIUIX_VERSION = "0.9.5-rc01"

changed = []


def write(path: pathlib.Path, old: str, new: str):
    if old == new:
        return
    changed.append(str(path.relative_to(ROOT)))
    if not DRY:
        path.write_text(new, encoding="utf-8")


# 1. Version catalog -----------------------------------------------------------------------------
toml = ROOT / "gradle" / "libs.versions.toml"
MIUIX_LIBS = {
    "miuix-ui": "miuix-ui-android",
    "miuix-material": "miuix-material-android",
    "miuix-blur": "miuix-blur-android",
    "miuix-glass": "miuix-glass-android",
}
# Liquid Glass (Kyant0/AndroidLiquidGlass), same versions as ZeroUI / CZero
KYANT_LIBS = {
    "kyant-backdrop": ("io.github.kyant0:backdrop", "kyantBackdrop", "2.0.0"),
    "kyant-shapes": ("io.github.kyant0:shapes", "kyantShapes", "1.2.0"),
}


def dedupe_toml(text: str) -> str:
    """Drops repeated keys inside a section (keeps the first one)."""
    seen, out, section = set(), [], None
    for line in text.splitlines():
        stripped = line.strip()
        if stripped.startswith("["):
            section = stripped
            out.append(line)
            continue
        m = re.match(r"([\w.\-]+)\s*=", stripped)
        if m and section:
            k = (section, m.group(1))
            if k in seen:
                print(f"   removed duplicate {section} {m.group(1)}")
                continue
            seen.add(k)
        out.append(line)
    return "\n".join(out) + "\n"


if toml.exists():
    s = toml.read_text(encoding="utf-8")
    new = dedupe_toml(s)
    if not re.search(r"(?m)^miuix\s*=", new):
        new = new.replace("[versions]", f'[versions]\nmiuix = "{MIUIX_VERSION}"', 1)
    missing = [k for k in MIUIX_LIBS if not re.search(rf"(?m)^{re.escape(k)}\s*=", new)]
    if missing:
        libs = "[libraries]\n" + "\n".join(
            f'{k} = {{ module = "top.yukonga.miuix.kmp:{MIUIX_LIBS[k]}", version.ref = "miuix" }}'
            for k in missing
        )
        new = new.replace("[libraries]", libs, 1)
    for alias, (module, vkey, ver) in KYANT_LIBS.items():
        if not re.search(rf"(?m)^{re.escape(vkey)}\s*=", new):
            new = new.replace("[versions]", f'[versions]\n{vkey} = "{ver}"', 1)
        if not re.search(rf"(?m)^{re.escape(alias)}\s*=", new):
            new = new.replace("[libraries]", f'[libraries]\n{alias} = {{ module = "{module}", version.ref = "{vkey}" }}', 1)
    write(toml, s, new)
else:
    print("!! gradle/libs.versions.toml not found, add the miuix libraries manually")

# 2. app/build.gradle.kts ------------------------------------------------------------------------
gradle = ROOT / "app" / "build.gradle.kts"
if gradle.exists():
    s = gradle.read_text(encoding="utf-8")
    new = s
    deps = ["libs.miuix.ui", "libs.miuix.material", "libs.miuix.blur", "libs.miuix.glass",
            "libs.kyant.backdrop", "libs.kyant.shapes"]
    missing = [d for d in deps if f"implementation({d})" not in new]
    if missing:
        block = "implementation(libs.androidx.material3)\n\n    // Liquid glass UI (miuix)\n" + "\n".join(
            f"    implementation({d})" for d in missing
        )
        if "implementation(libs.androidx.material3)" in new:
            new = new.replace("implementation(libs.androidx.material3)", block.rstrip(), 1)
        else:
            print("!! could not find implementation(libs.androidx.material3) in app/build.gradle.kts")
    if "material-color-utilities" not in new:
        new = new.rstrip() + """

// miuix-ui pulls material-color-utilities 6.x, materialkolor 5.x needs 5.x
// (otherwise: NoClassDefFoundError com.materialkolor.scheme.DynamicScheme$Platform)
configurations.configureEach {
    resolutionStrategy {
        force("com.materialkolor:material-color-utilities:5.0.1")
        force("com.materialkolor:material-color-utilities-android:5.0.1")
    }
}
"""
    write(gradle, s, new)

# 3. Manifest ------------------------------------------------------------------------------------
manifest = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"
if manifest.exists():
    s = manifest.read_text(encoding="utf-8")
    new = s
    if "xmlns:tools" not in new:
        new = new.replace("<manifest", '<manifest\n    xmlns:tools="http://schemas.android.com/tools"', 1)
    if "top.yukonga.miuix.kmp.blur" not in new:
        new = re.sub(
            r"(<manifest[^>]*>)",
            r'\1\n\n    <!-- miuix-blur declares minSdk 33; below API 33 glass falls back to opaque fills -->\n'
            r'    <uses-sdk tools:overrideLibrary="top.yukonga.miuix.kmp.blur" />',
            new,
            count=1,
            flags=re.S,
        )
    write(manifest, s, new)

# 4 + 5. Kotlin sources --------------------------------------------------------------------------
src = ROOT / "app" / "src" / "main" / "java"
glass_pkg = src / "com" / "sosauce" / "cinnamon" / "core" / "ui" / "glass"

SCAFFOLD_IMPORT = "import androidx.compose.material3.Scaffold\n"
SCAFFOLD_ALIAS = "import com.sosauce.cinnamon.core.ui.glass.GlassScaffold as Scaffold\n"
ALERT_IMPORT = "import androidx.compose.material3.AlertDialog\n"
ALERT_ALIAS = "import com.sosauce.cinnamon.core.ui.glass.GlassAlertDialog as AlertDialog\n"
APP_IMPORT = "import com.sosauce.cinnamon.core.ui.glass.CinnamonGlassApp\n"

for kt in src.rglob("*.kt"):
    if glass_pkg in kt.parents:
        continue
    s = kt.read_text(encoding="utf-8")
    new = s

    # Activities: theme + glass root
    if "setContent" in new and re.search(r"\bCinnamonTheme\s*\{", new):
        new = re.sub(r"\bCinnamonTheme(\s*\{)", r"CinnamonGlassApp\1", new)
        if APP_IMPORT not in new:
            new = re.sub(r"(\n)(import )", r"\1" + APP_IMPORT.replace("\\", "\\\\") + r"\2", new, count=1)

    # Screens: glass drop-ins
    if SCAFFOLD_IMPORT in new:
        new = new.replace(SCAFFOLD_IMPORT, SCAFFOLD_ALIAS)
    if ALERT_IMPORT in new:
        new = new.replace(ALERT_IMPORT, ALERT_ALIAS)

    write(kt, s, new)

print(("Would change" if DRY else "Changed") + f" {len(changed)} file(s):")
for c in changed:
    print("  -", c)
print("\nNext: Sync Gradle, then ./gradlew assembleDebug")
