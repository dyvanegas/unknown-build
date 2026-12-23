# Guía: conseguir UNKNOWN_BUILD.jar con GitHub

No necesitas instalar nada en tu PC. GitHub compila el mod por ti.

## 1. Crear la cuenta y el repositorio

1. Entra en https://github.com y crea una cuenta (o inicia sesión).
2. Arriba a la derecha pulsa **+ → New repository**.
3. Nombre: `unknown-build`. Déjalo en **Public** (así las compilaciones son gratis sin límite) o **Private** (también funciona, con un límite mensual amplio).
4. **No** marques "Add a README", ni .gitignore, ni licencia. Pulsa **Create repository**.

## 2. Subir el proyecto

Descomprime el ZIP del proyecto. Dentro hay una carpeta `UNKNOWN_BUILD`. Lo que se sube es **el contenido** de esa carpeta (que `gradlew`, `src` y `README.md` queden en la raíz del repositorio, no dentro de otra carpeta).

### Opción A: desde el navegador

1. En el repositorio nuevo pulsa **uploading an existing file**.
2. Abre la carpeta `UNKNOWN_BUILD`, selecciona todo su contenido y arrástralo a la página. Espera a que termine la subida.
3. Abajo, en **Commit changes**, deja la rama `main` y pulsa **Commit changes**.
4. **Comprueba que se subió la carpeta oculta `.github`.** En la página principal del repositorio debe verse una carpeta `.github`. Muchos sistemas ocultan las carpetas que empiezan por punto y el navegador no las sube. Si no aparece:
   1. Pulsa **Add file → Create new file**.
   2. En el nombre escribe exactamente `.github/workflows/build.yml` (al escribir las barras `/` se crean las carpetas).
   3. Abre `github-workflow-copia.txt` (viene en el ZIP), copia todo su contenido y pégalo en el editor.
   4. Pulsa **Commit changes**.
5. Comprueba también que se subieron `gradlew`, `gradle/wrapper/gradle-wrapper.jar` y `gradle.properties`.

### Opción B: con Git (si lo tienes instalado)

En una terminal, dentro de la carpeta `UNKNOWN_BUILD`:

```
git init
git add -A
git commit -m "UNKNOWN BUILD 0.2.0"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/unknown-build.git
git push -u origin main
```

## 3. Ejecutar la compilación

1. Abre la pestaña **Actions** del repositorio. Si GitHub pide activar los flujos, acéptalo.
2. La subida a `main` lanza sola el flujo **Build UNKNOWN_BUILD.jar**. Si no se ha lanzado, entra en él y pulsa **Run workflow → Run workflow**.
3. Abre la ejecución en curso. La primera vez tarda entre 10 y 30 minutos (descarga y prepara Minecraft 1.7.10 y Forge).
4. Los pasos importantes, en orden: *Set up the Forge 1.7.10 workspace*, *Compile and package the mod*, *Verify the jar*, *Publish UNKNOWN_BUILD.jar* y *Server smoke test*. Este último es solo una prueba extra; si falla, el JAR se publica igualmente.

## 4. Descargar el JAR

1. Cuando la ejecución tenga el check verde, baja hasta la sección **Artifacts** al final de la página de la ejecución.
2. Descarga **UNKNOWN_BUILD.jar**. Se descarga directamente como `.jar`, sin ZIP.
3. En la parte de arriba, **Summary** muestra el resultado de la verificación del JAR y de la prueba de servidor.

## 5. Instalar en SKlauncher

1. Instala Forge 1.7.10-10.13.4.1614 (elígelo en la lista de versiones de SKlauncher; si no aparece, usa el instalador oficial de Forge y recarga el lanzador). Usa Java 8.
2. Copia `UNKNOWN_BUILD.jar` en la carpeta `mods` del perfil de Forge 1.7.10.
3. Abre el perfil. En el menú **Mods** de Forge debe aparecer UNKNOWN BUILD 0.2.0.

## Si la ejecución sale en rojo

1. Abre la ejecución y pulsa en el paso marcado con la X roja.
2. Copia las últimas 50 o 100 líneas del registro (donde dice `error` o `FAILED`) y pégalas en el chat. Se corrige y se vuelve a subir.
3. Para volver a lanzar tras corregir: sube los archivos cambiados (**Add file → Upload files**, mismo nombre, sustituye) o haz `git push`.

## Si el juego se cierra al abrirlo

Copia el archivo `logs/fml-client-latest.log` de la carpeta del juego y pégalo en el chat.
