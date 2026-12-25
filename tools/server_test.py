import argparse
import glob
import gzip
import json
import os
import re
import shutil
import socket
import struct
import subprocess
import sys
import threading
import time
import zipfile

import versions

MOD, TOOL = "spaxers", "spaxers:iron_spaxer"
FORGE = "https://maven.minecraftforge.net/net/minecraftforge/forge/{0}/forge-{0}-installer.jar"
NEOFORGE = "https://maven.neoforged.net/releases/net/neoforged/neoforge/{0}/neoforge-{0}-installer.jar"
FABRIC = "https://meta.fabricmc.net/v2/versions/loader/{0}/{1}/1.1.1/server/jar"
FABRIC_API = "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{0}/fabric-api-{0}.jar"


def fetch(url, path):
    subprocess.run(["curl", "-fsSL", "--retry", "6", "--retry-delay", "15", "--retry-all-errors", "-A", "spaxers-3x3", "-o", path, url], check=True)
    return path


def install(d, java, loader, mc, lv, api):
    memory = ["-Xmx2G"]
    if loader == "fabric":
        fetch(FABRIC.format(mc, lv), os.path.join(d, "server.jar"))
        fetch(FABRIC_API.format(api), os.path.join(d, "mods", "fabric-api.jar"))
        return [java, *memory, "-jar", "server.jar", "nogui"]
    installer = fetch(FORGE.format(f"{mc}-{lv}") if loader == "forge" else NEOFORGE.format(lv), os.path.join(d, "installer.jar"))
    for wait in (20, 60, 0):
        if subprocess.run([java, "-jar", installer, "--installServer"], cwd=d, stdout=subprocess.DEVNULL).returncode == 0:
            break
        if not wait:
            sys.exit("the installer failed")
        time.sleep(wait)
    args = glob.glob(os.path.join(d, "libraries", "**", "win_args.txt" if os.name == "nt" else "unix_args.txt"), recursive=True)
    if args:
        return [java, *memory, "@" + os.path.relpath(args[0], d), "nogui"]
    jar = next(f for f in os.listdir(d) if re.fullmatch(r"forge-[\d.-]+\.jar", f))
    return [java, *memory, "-jar", jar, "nogui"]


def content(jar):
    with zipfile.ZipFile(jar) as z:
        name = next(n for n in z.namelist() if re.search(rf"assets/{MOD}/lang/en_us\.(json|lang)$", n))
        text = z.read(name).decode("utf-8")
    keys = json.loads(text) if name.endswith("json") else [line.split("=")[0] for line in text.splitlines()]
    keys = [re.sub(r"\.name$", "", k.strip()) for k in keys]
    items = {m[1] for k in keys if (m := re.fullmatch(rf"item\.(?:{MOD}\.)?(\w+)", k))}
    enchantments = {m[1] for k in keys if (m := re.fullmatch(rf"enchantment\.{MOD}\.(\w+)", k))}
    return [f"{MOD}:{i}" for i in sorted(items)], [f"{MOD}:{e}" for e in sorted(enchantments)]


class Server:
    def __init__(self, command, d):
        self.lines = []
        self.process = subprocess.Popen(command, cwd=d, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        threading.Thread(target=self.read, daemon=True).start()

    def read(self):
        for line in self.process.stdout:
            self.lines.append(line.decode("utf-8", "replace").rstrip())

    def wait(self, pattern, seconds):
        end = time.time() + seconds
        while time.time() < end:
            if any(re.search(pattern, line) for line in list(self.lines)):
                return True
            if self.process.poll() is not None:
                return False
            time.sleep(1)
        return False

    def say(self, *commands):
        for c in commands:
            self.process.stdin.write((c + "\n").encode())
        self.process.stdin.flush()


def spawn(d):
    with gzip.open(os.path.join(d, "world", "level.dat")) as f:
        data = f.read()
    x, z = (struct.unpack(">i", re.search(re.escape(b"\x03\x00\x06" + k) + b"(....)", data, re.S)[1])[0] for k in (b"SpawnX", b"SpawnZ"))
    return f"{x} 100 {z}"


def ask(server, d, mc, items, enchantments):
    number = [int(x) for x in mc.split(".")]
    old, count = number == [1, 12, 2], "Count:1b" if number < [1, 20, 5] else "count:1"
    where = "0 100 0"
    server.say("save-all" if old else "forceload add 0 0")
    time.sleep(5)
    if old:
        where = spawn(d)
    for n, item in enumerate(items):
        entity = f'{{NoGravity:1b,Tags:["probe"],Item:{{id:"{item}",{count}}}}}'
        if old:
            server.say(f"say <probe item {n}>", f"summon item {where} {entity}", f'testfor @e[type=item,tag=probe] {{Item:{{id:"{item}"}}}}', "kill @e[type=item,tag=probe]")
        else:
            server.say(f"say <probe item {n}>", f"summon item {where} {entity}", f'execute if entity @e[type=item,tag=probe,nbt={{Item:{{id:"{item}"}}}}]', "kill @e[type=item,tag=probe]")
    for n, enchantment in enumerate(enchantments):
        hand = f'HandItems:[{{id:"{TOOL}",{count}}},{{}}]' if number < [1, 21, 5] else f'equipment:{{mainhand:{{id:"{TOOL}",count:1}}}}'
        one = "c=1" if old else "limit=1"
        server.say(f"say <probe enchantment {n}>", f'summon armor_stand {where} {{NoGravity:1b,Tags:["probe"],{hand}}}',
                   f"enchant @e[type=armor_stand,tag=probe,{one}] {enchantment} 1", "kill @e[type=armor_stand,tag=probe]")
    server.say("say <probe end>")
    server.wait("<probe end>", 180)
    log = "\n".join(server.lines)
    answers = dict(re.findall(r"<probe ((?:item|enchantment) \d+)>(.*?)(?=<probe )", log, re.S))
    refused = [i for n, i in enumerate(items) if not re.search("Test passed|Found ", answers.get(f"item {n}", ""))]
    return refused + [e for n, e in enumerate(enchantments) if not re.search("Applied|nchanting succeeded", answers.get(f"enchantment {n}", ""))]


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("folder")
    ap.add_argument("--minecraft")
    ap.add_argument("--server")
    ap.add_argument("--fabric-api")
    a = ap.parse_args()
    v = versions.load([a.folder])[0]
    mc, lv, api = a.minecraft or v["minecraft"][0], a.server or v["server"], a.fabric_api or v.get("fabric_api")
    java = os.path.join(os.environ.get(f"JAVA_HOME_{v['java']}_X64") or os.environ["JAVA_HOME"], "bin", "java")
    jar = versions.jar(v)
    d = os.path.abspath(os.path.join(versions.ROOT, "build", "server-test", f"{a.folder}-{mc}"))
    shutil.rmtree(d, ignore_errors=True)
    os.makedirs(os.path.join(d, "mods"))
    command = install(d, java, v["loader"], mc, lv, api)
    shutil.copy(jar, os.path.join(d, "mods"))
    with open(os.path.join(d, "eula.txt"), "w") as f:
        f.write("eula=true\n")
    with socket.socket() as s:
        s.bind(("127.0.0.1", 0))
        port = s.getsockname()[1]
    flat = "flat" if mc in ("1.12.2", "1.16.5", "1.17.1", "1.18.2") else "minecraft\\:flat"
    with open(os.path.join(d, "server.properties"), "w") as f:
        f.write(f"online-mode=false\nserver-ip=127.0.0.1\nserver-port={port}\nlevel-type={flat}\nspawn-protection=0\nview-distance=4\nmax-tick-time=-1\ngenerate-structures=false\n")

    items, enchantments = content(jar)
    server = Server(command, d)
    problems = []
    if server.wait(r"Done \(", 600):
        problems += [f"missing: {x}" for x in ask(server, d, mc, items, enchantments)]
        server.say("stop")
        try:
            server.process.wait(120)
        except subprocess.TimeoutExpired:
            problems.append("the server didn't stop")
    else:
        problems.append("the server didn't start")
    server.process.kill()
    with open(os.path.join(d, "console.log"), "w", encoding="utf-8") as f:
        f.write("\n".join(server.lines))
    problems += [line[:300] for line in server.lines if re.search(r"ERROR|FATAL|Exception", line) and re.search(MOD.replace("_", "_?"), line, re.I) and "<probe" not in line]
    print(f"{a.folder} on Minecraft {mc} with {v['loader']} {lv}: {len(items)} items, {len(enchantments)} enchantments, {len(problems)} problems")
    print("\n".join(problems))
    sys.exit(1 if problems else 0)
