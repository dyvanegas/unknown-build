# UNKNOWN BUILD (Minecraft Java 1.7.10)

Mod de terror psicológico estilo ARG. Solo para Minecraft Java Edition 1.7.10 con Forge 10.13.4.1614. Versión 0.2.0.

## Estado

| Sistema | Estado |
| --- | --- |
| Proyecto base, `session.dat`, tiempo de juego, configuración | Escrito |
| Menú clásico con splash texts por nivel y silueta lejana | Escrito |
| Archivo ARG `LEEME_primero.txt` | Escrito |
| Herobrine: entidad, textura y apariciones aleatorias | Escrito |
| Santuarios de invocación generados en el mundo | Escrito |
| Cruces flotantes en el cielo | Escrito |
| Build automático con GitHub Actions (JDK 8, Forge 10.13.4.1614) | Preparado, **sin ejecutar todavía** |
| Errores 422, resto de entidades, Wonderland, sonido, corrupción, finales | Pendiente (ver la biblia del proyecto) |

## Qué se ha comprobado y qué no

- **Comprobado:** el código compila contra stubs de la API de 1.7.10 que escribí yo, y los nombres de métodos y campos de Minecraft, Forge y FML que usa el mod se contrastaron con los mapeos y fuentes oficiales de 1.7.10 en GitHub. Esa revisión encontró y corrigió un fallo real (el atributo `clientSideOnly` no existe en 1.7.10).
- **No comprobado:** la compilación real con Forge, el arranque del mod en el juego y todo el comportamiento visual (menú, cruces, renderer de Herobrine). El flujo de GitHub Actions incluye una verificación del JAR y una prueba de arranque en servidor, pero todavía nadie la ha ejecutado.

## Obtener UNKNOWN_BUILD.jar

El JAR se compila en GitHub Actions (guía paso a paso en `GUIA_GITHUB.md`). El flujo instala JDK 8 y las herramientas de build, descarga Minecraft 1.7.10 y Forge 10.13.4.1614, compila, comprueba el JAR y lo publica para descargar como `UNKNOWN_BUILD.jar`.

Compilar en tu PC (opcional): necesitas JDK 8 y JDK 25 (el de Gradle 9; Gradle descarga los que falten) y ejecutar `./gradlew setupCIWorkspace` y luego `./gradlew assemble`. El JAR queda en `build/libs/` (usa el que no termina en `-dev` ni `-sources`).

La infraestructura de build (RetroFuturaGradle) viene de la plantilla mantenida de GTNH para 1.7.10. Sustituye al `build.gradle` antiguo de ForgeGradle 1.2, que ya no es utilizable.

**Java:** el JAR usa bytecode de Java 8. Minecraft 1.7.10 con este mod necesita Java 8 en el lanzador, no Java 7.

## Instalar en SKlauncher

1. Instala Forge 1.7.10-10.13.4.1614 (en SKlauncher elígelo en la lista de versiones; si no aparece, usa el instalador oficial de Forge y recarga el lanzador). Usa un perfil independiente con su propia carpeta de juego.
2. Copia `UNKNOWN_BUILD.jar` en la carpeta `mods` de ese perfil.
3. Abre el perfil. Debe aparecer "UNKNOWN BUILD" en la lista de mods de Forge.

## Qué hace

- **Menú:** idéntico al de 1.7.10, con splash texts anómalos y una silueta tenue según el nivel (`tier` en `unknown_build/session.dat`, de 0 a 5; empieza en 0 y sube a 1 tras 30 minutos de juego).
- **Herobrine:** aparece al azar a 28 a 45 bloques, quieto y mirándote (una vez cada 8 minutos de juego en promedio, nunca dos con menos de 3 minutos de diferencia). Desaparece si lo miras unos 2,5 s, te acercas a menos de 9 bloques, lo golpeas o pasan 30 s. No ataca y no se guarda en el mundo.
- **Santuarios:** en chunks nuevos del Overworld, suelo 5x5 de cobblestone musgoso, netherrack con antorcha de redstone y oro en las esquinas. Acercarte a menos de 20 bloques de uno intacto lo invoca (una vez por día de juego por santuario). Solo aparecen en chunks que aún no estaban generados.
- **Cruces:** vuelos de 1 a 3 cruces planas a gran altura, cada unos 6 minutos, dibujadas solo en el cliente.
- **Archivos ARG:** `unknown_build/LEEME_primero.txt` y `session.dat` en la carpeta del juego.
- El mod solo escribe dentro de `unknown_build/` y de `config/unknownbuild.cfg`.

## Configuración

`config/unknownbuild.cfg`: `menuAnomalies`, `visualEffects`, `herobrineEnabled`, `shrinesEnabled`, `crossesEnabled`, `minutesBetweenSightings`, `minutesBetweenCrossFlights`, `shrineRarity`.

Prueba rápida: mundo nuevo, `shrineRarity=20`, y los dos intervalos en 1.

Para probar los niveles del menú, cierra el juego y edita `tier=` en `session.dat` (0 a 5).

## Estructura del código

| Paquete | Contenido |
| --- | --- |
| `unknownbuild` | Clase principal (proxies por lado) |
| `proxy` | `CommonProxy` (servidor, también en un jugador) y `ClientProxy` (menú, cielo, renderer, ARG) |
| `core` | `SessionManager`, `UBConfig`, `PlaytimeTracker` |
| `menu` | Menú, splash texts, silueta |
| `entity` | `EntityHerobrine`, `RenderHerobrine` |
| `events` | `HerobrineSpawner`, `CrossSky` |
| `world` | `ShrineGenerator`, `ShrineData` |
| `arg` | Archivos del ARG |

## Si algo falla al compilar o al abrir el juego

Pega aquí el final del registro del paso que falló en GitHub Actions, o el `logs/fml-client-latest.log` del juego, y se corrige.
