#!/usr/bin/env python3
"""Genera un .mrpack (modpack de Modrinth) por versión de Minecraft: Nova Client + Fabric API + mods de optimización.

Se instala desde la app de Modrinth, Prism Launcher o ATLauncher. Uso:
    python3 tools/build_mrpack.py <carpeta_con_jars> <etiqueta> <carpeta_salida>
Los jar se llaman nova-client-<versión>+mc<minecraft>.jar. Cada mod se descarga de cdn.modrinth.com y Nova Client
de la release de GitHub; las huellas SHA-1 y SHA-512 se calculan o las da Modrinth.
"""
import hashlib, json, re, sys, urllib.parse, urllib.request, zipfile
from pathlib import Path

REPO = "javierroman94/nova-client"
API = "https://api.modrinth.com/v2"
# (slug, solo estables): la misma lista que el instalador del juego (Optimizer.java), más Fabric API.
MODS = [("fabric-api", False), ("sodium", False), ("lithium", False), ("ferrite-core", False), ("modernfix", False),
        ("entityculling", False), ("immediatelyfast", False), ("c2me-fabric", True), ("notenoughcrashes", True),
        ("log-cleaner", True)]


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "Nova-Client/mrpack"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return r.read()


def fabric_loader():
    data = json.loads(get("https://meta.fabricmc.net/v2/versions/loader"))
    return next(x["version"] for x in data if x.get("stable"))


def pick(slug, mc, stable_only):
    q = "?loaders=" + urllib.parse.quote('["fabric"]') + "&game_versions=" + urllib.parse.quote('["%s"]' % mc)
    try:
        versions = json.loads(get("%s/project/%s/version%s" % (API, slug, q)))
    except Exception:
        return None
    rel = [v for v in versions if v.get("version_type") == "release"]
    v = rel[0] if rel else (None if stable_only or not versions else versions[0])
    if not v:
        return None
    f = next((x for x in v["files"] if x.get("primary")), v["files"][0])
    if not f["url"].startswith("https://cdn.modrinth.com/") or not re.fullmatch(r"[A-Za-z0-9._+-]{1,120}\.jar", f["filename"]):
        return None
    return {"path": "mods/" + f["filename"], "hashes": {"sha1": f["hashes"]["sha1"], "sha512": f["hashes"]["sha512"]},
            "env": {"client": "required", "server": "optional"}, "downloads": [f["url"]], "fileSize": f["size"]}


def build(jar, tag, out, loader):
    m = re.fullmatch(r"nova-client-(.+)\+mc(.+)\.jar", jar.name)
    if not m:
        return None
    version, mc = m.groups()
    if re.match(r"1\.(\d+)", mc) and int(re.match(r"1\.(\d+)", mc).group(1)) < 14:
        return None  # Legacy Fabric (1.8.9...): el formato .mrpack no lo soporta, solo existe el jar
    data = jar.read_bytes()
    nova = {"path": "mods/" + jar.name,
            "hashes": {"sha1": hashlib.sha1(data).hexdigest(), "sha512": hashlib.sha512(data).hexdigest()},
            "env": {"client": "required", "server": "unsupported"},
            "downloads": ["https://github.com/%s/releases/download/%s/%s" % (REPO, tag, urllib.parse.quote(jar.name))],
            "fileSize": len(data)}
    files = [nova] + [f for f in (pick(s, mc, st) for s, st in MODS) if f]
    index = {"formatVersion": 1, "game": "minecraft", "versionId": "%s+mc%s" % (version, mc),
             "name": "Nova Client", "summary": "Nova Client con Fabric API y los mods de optimización.",
             "files": files, "dependencies": {"minecraft": mc, "fabric-loader": loader}}
    dest = out / ("Nova-Client-%s.mrpack" % mc)
    with zipfile.ZipFile(dest, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("modrinth.index.json", json.dumps(index, indent=2))
    return dest, len(files)


def main():
    if len(sys.argv) != 4:
        sys.exit(__doc__)
    jars, tag, out = Path(sys.argv[1]), sys.argv[2], Path(sys.argv[3])
    out.mkdir(parents=True, exist_ok=True)
    loader = fabric_loader()
    for jar in sorted(jars.glob("nova-client-*.jar")):
        r = build(jar, tag, out, loader)
        if r:
            print("%s (%d archivos)" % r)


if __name__ == "__main__":
    main()
