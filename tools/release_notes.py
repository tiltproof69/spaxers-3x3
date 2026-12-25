import os
import re

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")

with open(os.path.join(ROOT, "tools", "version.txt"), encoding="utf-8") as f:
    version = f.read().strip()
with open(os.path.join(ROOT, "CHANGELOG.md"), encoding="utf-8") as f:
    part = re.search(rf"^## {re.escape(version)}\b[^\n]*\n(.*?)(?=^## |\Z)", f.read(), re.S | re.M)
if not part:
    raise SystemExit(f"CHANGELOG.md has nothing about {version}")
print(part[1].strip())
print("""
---

**Download:** [CurseForge](https://www.curseforge.com/minecraft/mc-mods/tools-extension/files) or [Modrinth](https://modrinth.com/mod/spaxers-3x3/versions)""")
