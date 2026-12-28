---
title: Giocare nel browser
description: "Swell Window in una pagina web: niente da installare."
---

<!-- Sources: README.md, web/src/main/java/com/b3dgs/swellwindow/web/Web.java -->

<script setup>
import { withBase } from 'vitepress'
</script>

# Giocare nel browser

Swell Window funziona in una pagina web, è lo stesso gioco del computer o del telefono. Non c'è niente da installare.

<a class="play-game" :href="withBase('/play/')" target="_self">Gioca a Swell Window</a>

## Buono a sapersi

- Il primo caricamento richiede qualche secondo. Il suono parte al tuo primo tasto, clic o tocco.
- La tua partita e le tue opzioni restano in questo browser, su questo dispositivo. Cancellare i dati del sito cancella anche loro.
- Per lo schermo intero, usa quello del tuo browser (F11 su un computer).
- I tasti sono quelli della versione per computer: vedi [i comandi](../01-start/01-controls.md).
- La pagina è provata con Chrome. Un altro browser recente dovrebbe funzionare, ma nessuno l'ha ancora verificato.
