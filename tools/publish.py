import argparse
import json
import os
import sys
import urllib.error
import urllib.request
import uuid

import versions

AGENT = "spaxers-3x3"
LOADERS = {"forge": "Forge", "neoforge": "NeoForge", "fabric": "Fabric"}
FAMILY = [("hammers-extension", "superior-hammers"), ("double-axes-extension", "double-axes-3x3"), ("spades-extension", "spades-3x3")]
FABRIC_API = ("fabric-api", "P7dR8mSH")


def call(url, headers, body=None):
    request = urllib.request.Request(url, data=body, headers={"User-Agent": AGENT, **headers})
    try:
        with urllib.request.urlopen(request, timeout=120) as answer:
            return json.loads(answer.read() or b"null")
    except urllib.error.HTTPError as e:
        sys.exit(f"{url} said {e.code}: {e.read().decode('utf-8', 'replace')[:500]}")


def form(fields, files):
    mark = uuid.uuid4().hex
    out = b""
    for name, value in fields.items():
        out += f'--{mark}\r\nContent-Disposition: form-data; name="{name}"\r\n\r\n{value}\r\n'.encode()
    for name, path in files.items():
        with open(path, "rb") as f:
            out += f'--{mark}\r\nContent-Disposition: form-data; name="{name}"; filename="{os.path.basename(path)}"\r\nContent-Type: application/java-archive\r\n\r\n'.encode() + f.read() + b"\r\n"
    return out + f"--{mark}--\r\n".encode(), {"Content-Type": f"multipart/form-data; boundary={mark}"}


def curseforge(v, jar, name, changelog, upload):
    project, token = os.environ.get("CURSEFORGE_PROJECT_ID", ""), os.environ.get("CURSEFORGE_TOKEN", "")
    wanted = {"minecraft": v["minecraft"], "modloader": [LOADERS[v["loader"]]], "java": [f"Java {v['java']}"], "environment": ["Client", "Server"]}
    relations = [{"slug": cf, "type": "optionalDependency"} for cf, _ in FAMILY]
    if v["loader"] == "fabric":
        relations.append({"slug": FABRIC_API[0], "type": "requiredDependency"})
    data = {"changelog": changelog, "changelogType": "markdown", "displayName": name, "releaseType": v.get("channel", "release"),
            "relations": {"projects": relations}}
    show(jar, {**data, "gameVersions": wanted})
    if not upload:
        return
    api, key = "https://minecraft.curseforge.com/api", {"X-Api-Token": token}
    kinds = {t["id"]: t["slug"] for t in call(f"{api}/game/version-types", key)}
    known = call(f"{api}/game/versions", key)
    ids = []
    for kind, names in wanted.items():
        for n in names:
            found = [g["id"] for g in known if g["name"] == n and kinds.get(g["gameVersionTypeID"], "").startswith(kind)]
            if not found:
                sys.exit(f"CurseForge doesn't know {kind} {n} yet")
            ids.append(found[0])
    body, head = form({"metadata": json.dumps({**data, "gameVersions": ids})}, {"file": jar})
    print("uploaded, file id", call(f"{api}/projects/{project}/upload-file", {**key, **head}, body)["id"])


def modrinth(v, jar, name, changelog, upload):
    project, token = os.environ.get("MODRINTH_PROJECT_ID", ""), os.environ.get("MODRINTH_TOKEN", "")
    number = name[:-len(".jar")]
    api, key = "https://api.modrinth.com/v2", {"Authorization": token}
    data = {"name": f"Spaxers 3x3! v{versions.mod_version()}", "version_number": number, "changelog": changelog, "game_versions": v["minecraft"],
            "version_type": v.get("channel", "release"), "loaders": [v["loader"]], "featured": False,
            "dependencies": [{"project_id": FABRIC_API[1], "dependency_type": "required"}] if v["loader"] == "fabric" else [],
            "project_id": project, "file_parts": ["file"], "primary_file": "file"}
    show(jar, data)
    if not upload:
        return
    if number in [x["version_number"] for x in call(f"{api}/project/{project}/version", key)]:
        print("already there, skipped")
        return
    for _, other in FAMILY:
        try:
            with urllib.request.urlopen(urllib.request.Request(f"{api}/project/{other}", headers={"User-Agent": AGENT}), timeout=60) as answer:
                data["dependencies"].append({"project_id": json.loads(answer.read())["id"], "dependency_type": "optional"})
        except urllib.error.HTTPError:
            print(f"{other} isn't on Modrinth yet, left out")
    body, head = form({"data": json.dumps(data)}, {"file": jar})
    print("uploaded, version id", call(f"{api}/version", {**key, **head}, body)["id"])


def show(jar, data):
    print(f"{os.path.basename(jar)}, {os.path.getsize(jar)} bytes")
    print(json.dumps(data, indent=2, ensure_ascii=False))


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("folder")
    ap.add_argument("site", choices=("curseforge", "modrinth"))
    ap.add_argument("--upload", action="store_true")
    a = ap.parse_args()
    v = versions.load([a.folder])[0]
    mc = a.folder.split("-")[0]
    name = f"spaxers-{versions.mod_version()}-{mc}-{v['loader']}.jar"
    jar = os.path.join(versions.ROOT, a.folder, "build", name)
    with open(versions.jar(v), "rb") as f, open(jar, "wb") as out:
        out.write(f.read())
    with open(os.path.join(versions.ROOT, "changelogs", name[:-len(".jar")] + ".md"), encoding="utf-8") as f:
        text = f.read()
    print("UPLOAD" if a.upload else "DRY RUN, nothing gets uploaded")
    {"curseforge": curseforge, "modrinth": modrinth}[a.site](v, jar, name, text, a.upload)
