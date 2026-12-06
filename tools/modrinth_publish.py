"""Sube los .jar de una release de Nova Client a Modrinth (una versión de Modrinth por versión de Minecraft).

Uso (lo hace el CI al publicar una release):
    MODRINTH_TOKEN=... MODRINTH_PROJECT_ID=... python3 tools/modrinth_publish.py jars/ v0.7.0
    python3 tools/modrinth_publish.py jars/ v0.7.0 --dry-run      # solo muestra lo que subiría

- Lee los archivos nova-client-<versión>+mc<minecraft>.jar de la carpeta (ignora los -sources.jar).
- Declara Fabric API como dependencia obligatoria y «fabric» como cargador.
- Se salta las versiones de Minecraft que Modrinth no conoce y los archivos que ya estaban subidos.
Solo usa la biblioteca estándar de Python.
"""
import json
import os
import re
import sys
import urllib.error
import urllib.request
import uuid
from pathlib import Path

API = "https://api.modrinth.com/v2"
USER_AGENT = "javierroman94/Nova-Client (publicación automática)"
FABRIC_API_FALLBACK = "P7dR8mSH"  # id de Fabric API en Modrinth, por si no se puede consultar
JAR = re.compile(r"^nova-client-(?P<ver>[^+]+)\+mc(?P<mc>.+)\.jar$")


def request(method, path, token=None, body=None, content_type=None):
    req = urllib.request.Request(API + path, data=body, method=method)
    req.add_header("User-Agent", USER_AGENT)
    if token:
        req.add_header("Authorization", token)
    if content_type:
        req.add_header("Content-Type", content_type)
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.loads(r.read().decode("utf-8") or "null")


def fabric_api_id():
    try:
        return request("GET", "/project/fabric-api")["id"]
    except Exception as e:  # noqa: BLE001 - cualquier fallo de red: se usa el id conocido
        print(f"Aviso: no se pudo consultar Fabric API en Modrinth ({e}); se usa {FABRIC_API_FALLBACK}.")
        return FABRIC_API_FALLBACK


def known_game_versions():
    try:
        return {v["version"] for v in request("GET", "/tag/game_version")}
    except Exception as e:  # noqa: BLE001
        print(f"Aviso: no se pudo leer la lista de versiones de Minecraft de Modrinth ({e}); no se filtrará.")
        return None


def multipart(data, file_path):
    boundary = uuid.uuid4().hex
    parts = [
        f"--{boundary}\r\nContent-Disposition: form-data; name=\"data\"\r\nContent-Type: application/json\r\n\r\n".encode()
        + json.dumps(data).encode("utf-8") + b"\r\n",
        f"--{boundary}\r\nContent-Disposition: form-data; name=\"file\"; filename=\"{file_path.name}\"\r\n"
        f"Content-Type: application/java-archive\r\n\r\n".encode() + file_path.read_bytes() + b"\r\n",
        f"--{boundary}--\r\n".encode(),
    ]
    return b"".join(parts), f"multipart/form-data; boundary={boundary}"


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    dry = "--dry-run" in sys.argv
    if len(args) != 2:
        print(__doc__)
        return 2
    folder, tag = Path(args[0]), args[1]
    token = os.environ.get("MODRINTH_TOKEN", "")
    project = os.environ.get("MODRINTH_PROJECT_ID", "")
    if not dry and (not token or not project):
        print("Falta MODRINTH_TOKEN o MODRINTH_PROJECT_ID: no se publica en Modrinth.")
        return 0

    jars = sorted(p for p in folder.glob("nova-client-*.jar") if not p.name.endswith("-sources.jar"))
    if not jars:
        print(f"No hay .jar en {folder}.")
        return 1
    dep = fabric_api_id() if not dry else FABRIC_API_FALLBACK
    known = known_game_versions() if not dry else None
    changelog = f"Novedades de la versión: https://github.com/javierroman94/Nova-Client/releases/tag/{tag}"

    failed = 0
    for jar in jars:
        m = JAR.match(jar.name)
        if not m:
            print(f"Se salta {jar.name}: el nombre no sigue el formato esperado.")
            continue
        ver, mc = m["ver"], m["mc"]
        if re.match(r"1\.(\d+)", mc) and int(re.match(r"1\.(\d+)", mc).group(1)) < 14:
            print(f"Se salta {jar.name}: es de Legacy Fabric y se publica solo en GitHub.")
            continue
        if known is not None and mc not in known:
            print(f"Se salta {jar.name}: Modrinth no conoce la versión de Minecraft {mc}.")
            continue
        data = {
            "name": f"Nova Client {ver} para Minecraft {mc}",
            "version_number": f"{ver}+mc{mc}",
            "changelog": changelog,
            "dependencies": [{"project_id": dep, "dependency_type": "required"}],
            "game_versions": [mc],
            "version_type": "release",
            "loaders": ["fabric"],
            "featured": False,
            "project_id": project or "(proyecto)",
            "file_parts": ["file"],
            "primary_file": "file",
        }
        if dry:
            print(f"[prueba] {jar.name} -> {data['version_number']} (Minecraft {mc})")
            continue
        body, ctype = multipart(data, jar)
        try:
            request("POST", "/version", token, body, ctype)
            print(f"Subido {jar.name} como {data['version_number']}.")
        except urllib.error.HTTPError as e:
            text = e.read().decode("utf-8", "replace")
            if e.code == 400 and "uplicate" in text:
                print(f"Ya estaba subido: {jar.name}.")
            else:
                failed += 1
                print(f"Error al subir {jar.name}: HTTP {e.code} {text[:300]}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
