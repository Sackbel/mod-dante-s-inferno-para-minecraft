---
name: publicar
description: Pasos para publicar una versión nueva del mod. Usar cuando una pieza está terminada y lista para subir a main.
---

# Publicar una versión

1. Subir `mod_version` en `gradle.properties`.
2. `python3 herramientas/probar.py`, **todas**. Si falla alguna, se busca la causa; no se repite hasta que pase por suerte.
3. `./gradlew build -q` y copiar `build/libs/nueveabismos-<versión>.jar` a `descargas/`; después, quitar el anterior (al revés, `git rm` borra la carpeta). Antes del commit, `git status --short`.
4. README: la versión nueva, en su sección, y el nombre del `.jar` en la instalación. Lo que hubiera pasa a `CAMBIOS.md`. `PLAN.md`: marcar lo hecho.
5. Repasar que ni el mensaje del commit, ni el README, ni el plan destripen nada. El `git diff --stat` basta para revisar el commit.
6. Commit y subida a la rama de trabajo. Con la pieza terminada, también a `main`, sin preguntar: el usuario dio permiso permanente.
7. Al usuario, en pocas líneas: qué se ha añadido, sin destripes, y el cierre de la skill `siguiente`. No juega hasta el final: no pedirle que instale ni pruebe.
