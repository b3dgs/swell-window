---
title: Jouer dans le navigateur
description: "Swell Window dans une page web : rien à installer."
---

<!-- Sources: README.md, web/src/main/java/com/b3dgs/swellwindow/web/Web.java -->

<script setup>
import { withBase } from 'vitepress'
</script>

# Jouer dans le navigateur

Swell Window se joue dans une page web, c'est le même jeu que sur ordinateur ou sur téléphone. Il n'y a rien à installer.

<a class="play-game" :href="withBase('/play/')" target="_self">Jouer à Swell Window</a>

## Bon à savoir

- Le premier chargement prend quelques secondes. Le son démarre à ta première touche, au premier clic ou au premier appui.
- Ta partie et tes options sont gardées par ce navigateur, sur cet appareil. Effacer les données du site les efface aussi.
- Pour le plein écran, utilise celui de ton navigateur (F11 sur ordinateur).
- Les touches sont celles de la version ordinateur : voir [les commandes](../01-start/01-controls.md).
- La page est essayée avec Chrome. Un autre navigateur récent devrait convenir, mais personne ne l'a encore vérifié.
