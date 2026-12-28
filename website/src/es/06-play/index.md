---
title: Jugar en el navegador
description: "Swell Window en una página web: nada que instalar."
---

<!-- Sources: README.md, web/src/main/java/com/b3dgs/swellwindow/web/Web.java -->

<script setup>
import { withBase } from 'vitepress'
</script>

# Jugar en el navegador

Swell Window funciona en una página web, es el mismo juego que en el ordenador o en el teléfono. No hay nada que instalar.

<a class="play-game" :href="withBase('/play/')" target="_self">Jugar a Swell Window</a>

## Conviene saber

- La primera carga tarda unos segundos. El sonido empieza con tu primera tecla, clic o toque.
- Este navegador guarda tu partida y tus opciones en este dispositivo. Borrar los datos del sitio también las borra.
- Para la pantalla completa, usa la de tu navegador (F11 en un ordenador).
- Las teclas son las de la versión de ordenador: mira [los controles](../01-start/01-controls.md).
- La página está probada con Chrome. Otro navegador reciente debería funcionar, pero nadie lo ha comprobado todavía.
