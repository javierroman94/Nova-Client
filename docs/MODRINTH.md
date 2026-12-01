# Publicar Nova Client en Modrinth

El CI ya sabe subir los `.jar` a Modrinth cada vez que se crea una release (paso «Publicar en Modrinth» de
`.github/workflows/build.yml`, que usa `tools/modrinth_publish.py`). Solo hay que crear el proyecto y darle permiso,
una vez. Mientras falten el token o el id del proyecto, ese paso no hace nada.

## 1. Crear el proyecto (una vez, con tu cuenta)

1. Entra en <https://modrinth.com>, inicia sesión y pulsa **Create a project** (crear proyecto).
2. Tipo **Mod**, nombre **Nova Client**, URL `nova-client` (o la que esté libre), resumen corto:
   *Cliente PvP ligero para Fabric: panel de mods, editor del HUD y módulos (FPS, CPS, teclas, pociones…).*
3. En la página del proyecto:
   - **Icono:** `src/brand/resources/assets/nova_client/icon.png` (se genera con `python3 tools/gen_icon.py`).
   - **Descripción:** copia el texto de `docs/modrinth-descripcion.md`.
   - **Entorno:** Cliente = obligatorio, Servidor = no compatible.
   - **Categorías:** Utility (y, si quieres, Optimization).
   - **Licencia:** MIT. **Código fuente:** `https://github.com/javierroman94/Nova-Client`. **Issues:** `…/issues`.
4. Envía el proyecto a revisión. Modrinth revisa los proyectos nuevos antes de hacerlos públicos (suele tardar poco).
5. Copia el **ID del proyecto** (en la página del proyecto, menú ⋯ → *Copy ID*).

## 2. Crear el token

1. Modrinth → **Settings → Personal access tokens → Create a token**.
2. Permisos: solo **Create versions** (`VERSION_CREATE`). Sin fecha de caducidad, o la que prefieras.
3. Copia el token (solo se muestra una vez).

## 3. Dárselo a GitHub

En el repositorio: **Settings → Secrets and variables → Actions**.

- Pestaña **Secrets** → *New repository secret*: nombre `MODRINTH_TOKEN`, valor = el token.
- Pestaña **Variables** → *New repository variable*: nombre `MODRINTH_PROJECT_ID`, valor = el ID del proyecto.

## 4. Publicar

La próxima vez que llegue a `main` un `mod_version` nuevo en `gradle.properties` (o una etiqueta `vX.Y.Z`), el CI
crea la release en GitHub y sube cada `.jar` a Modrinth con su versión de Minecraft y Fabric API como dependencia.

Para ver qué subiría sin publicar nada: `python3 tools/modrinth_publish.py <carpeta-con-los-jar> v0.7.0 --dry-run`.

Al estar en Modrinth, Mod Menu y los lanzadores (Prism, Modrinth App…) también avisan de las versiones nuevas.
