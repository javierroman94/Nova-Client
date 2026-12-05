# Nova Client: hoja de ruta

Estado a diciembre de 2026 (versión 0.8.0 publicada). Cada etapa se hace en su rama, con PR y pruebas; las versiones y
releases las publica el dueño.

## Hecho en la etapa 1 (menú y HUD) y la etapa 2 (rendimiento)

- **Menú:** pestañas Todos, Activos, Modos, HUD, Visual, Cámara, Rendimiento, Jugador y Utilidades. La pestaña HUD reúne a todos los módulos que dibujan en pantalla; las demás agrupan por tema. Si las pestañas no caben, se usan nombres cortos. La cuadrícula elige de 3 a 6 columnas para que las tarjetas quepan y los nombres se lean.
- **Teclas por módulo:** cada módulo tiene su tecla de encendido en *Controles → Nova Client* (sin asignar al principio). Se guardan con las opciones de Minecraft.
- **Perfiles de HUD:** tres huecos en el editor; guardan qué elementos están encendidos y su posición (`hudProfiles` en `config/nova-client.json`).
- **Módulos nuevos:** Bioma, Información del servidor (la dirección es opcional y está apagada por defecto) y Tiempos de fotograma (media y «1 % bajo»).
- **Instalador de optimización:** suma C2ME, Not Enough Crashes y Log Cleaner (solo versiones estables). Los textos ya no prometen cifras de FPS.

## Pendiente

| Tema | Qué falta | Nota |
|---|---|---|
| Tamaño de elementos del HUD | Escalar cada elemento | Requiere añadir escala al dibujo en cada familia de versiones (`Gfx`); la API cambia mucho entre 1.15 y 26.x. Hay que probarlo en cada una. |
| Colores del HUD | Ya hay color de texto y fondo por módulo | Falta un selector de color libre. |
| Pestañas con muchos módulos | Desplazamiento con la rueda | Hoy caben unos 20 módulos; al crecer hará falta. |
| Iconos | Los módulos nuevos usan el icono genérico | Dibujar iconos propios. |
| Cosméticos | Solo diseño | Necesita un servidor de cuentas y de distribución. No se construye sin él ni se simula una tienda. |
| Rendimiento | Diagnóstico de overlays, mediciones reproducibles | Los overlays se detectan mejor en el launcher; las mediciones necesitan un equipo real con GPU. |
| Launcher | Hecho en el repositorio del launcher | El perfil llega por `config/nova-client.json` y los errores de instalación se muestran. |
| Compatibilidad | Probar en ejecución cada versión | Las 36 compilan en CI; solo se ha arrancado el juego en unas pocas. No se anuncia compatibilidad sin esa prueba. |
| Logo de arranque | Nova reemplaza al de Mojang solo en 1.17 a 1.21.1 | Se probó en pantalla en 1.21.1. Faltan 1.15.2, 1.16.5, 1.21.2 a 1.21.11 y 26.x (el juego cambia la clase o la carga de la textura). `tools/make_splash.py` genera la imagen. |
| 1.7.10, 1.8.9, 1.12.2 y otras anteriores a 1.14 | No existen | Fabric oficial empieza en 1.14; para 1.7 a 1.13 existe Legacy Fabric. Cada una es una familia nueva (menú, HUD y teclas se reescriben) y además hay que adaptar el launcher. Orden propuesto: 1.8.9, 1.12.2, 1.7.10. |
| Forge | No existe | Proyecto aparte. |
