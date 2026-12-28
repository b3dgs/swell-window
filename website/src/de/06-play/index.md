---
title: Im Browser spielen
description: "Swell Window auf einer Webseite: nichts zu installieren."
---

<!-- Sources: README.md, web/src/main/java/com/b3dgs/swellwindow/web/Web.java -->

<script setup>
import { withBase } from 'vitepress'
</script>

# Im Browser spielen

Swell Window läuft auf einer Webseite, dasselbe Spiel wie auf dem Computer oder dem Handy. Es gibt nichts zu installieren.

<a class="play-game" :href="withBase('/play/')" target="_self">Swell Window spielen</a>

## Gut zu wissen

- Das erste Laden dauert einige Sekunden. Der Ton beginnt mit deinem ersten Tastendruck, Klick oder Antippen.
- Dein Spielstand und deine Optionen bleiben in diesem Browser, auf diesem Gerät. Wer die Daten der Website löscht, löscht auch sie.
- Für das Vollbild nutzt du das deines Browsers (F11 am Computer).
- Die Tasten sind die der Computerversion: siehe [die Steuerung](../01-start/01-controls.md).
- Die Seite ist mit Chrome ausprobiert. Ein anderer aktueller Browser sollte gehen, aber das hat noch niemand geprüft.
