import json
import os
import sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")


def load(names=()):
    with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "versions.json"), encoding="utf-8") as f:
        versions = json.load(f)
    unknown = set(names) - {v["folder"] for v in versions}
    if unknown:
        sys.exit("unknown version: " + ", ".join(sorted(unknown)))
    return [v for v in versions if not names or v["folder"] in names]


def mod_version():
    with open(os.path.join(ROOT, "tools", "version.txt"), encoding="utf-8") as f:
        return f.read().strip()


def jar(v):
    name = f"spaxers-{v['loader']}-{v['folder'].split('-')[0]}-{mod_version()}.jar"
    return os.path.join(ROOT, v["folder"], "build", "libs", name)


if __name__ == "__main__":
    print(json.dumps(load(sys.argv[1:])))
