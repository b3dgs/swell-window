---
title: Gli indicatori
description: La resistenza, il fiato, i loro segni bianchi e la barra del comfort.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java -->

# Gli indicatori

Sono in alto a sinistra appena sei in acqua.

<img src="/shots/gauges.png" alt="Gli indicatori all'inizio: la resistenza con un cuore, il fiato con un fulmine e sotto il comfort, tutti al meglio">

| Indicatore | Segno | Che cos'è |
|---|---|---|
| Resistenza | Un cuore, la barra spessa | Tutta la tua sessione. Vuota, è finita |
| Fiato | Un fulmine, la sottile barra gialla | Qualche secondo di sprint |
| Comfort | Un termometro | Freddo a sinistra, caldo a destra |

## La resistenza

Paga quasi tutto: remare, superare le onde rotte, le cadute, fare surf. Torna quando riposi: piano se galleggi, molto più in
fretta sulla sabbia.

- Dopo un'onda rotta, quello che ti è costata lampeggia per un momento.
- Quando ne resta poca, la barra diventa **rossa**.

<img src="/shots/gauges-low.png" alt="Poca resistenza: la barra è rossa, e la parte oltre il segno bianco è fuori uso">

## Il fiato

Ogni pressione dello sprint ne consuma un po', e anche remare per un'onda. Le cinque piccole tacche sotto la barra mostrano
quanto premi in fretta.

<img src="/shots/gauges-sprint.png" alt="In pieno sprint: il fiato è mezzo vuoto e le cinque tacche sono accese">

Vuota, la barra diventa rossa e lo sprint non fa niente per qualche secondo. Rema piano o galleggia: torna presto. Non perdi
nient'altro.

<img src="/shots/gauges-out-of-breath.png" alt="Senza fiato: la barra sottile è rossa e quasi vuota">

## I segni bianchi

Ognuna delle due barre ha un segno bianco: il riposo non la riempie oltre. I segni scendono con il tempo e lo sforzo, un po'
a ogni bracciata e di più in una caduta, e risalgono solo con la sessione successiva. La parte spenta oltre il segno è fuori
uso.

Così una sessione ha una fine naturale. Quando il segno del cuore è basso, è ora di scegliere la tua ultima onda.

## Il comfort

Il cursore deve restare nel **verde**. La temperatura dell'acqua e [la tua muta](../02-prepare/02-equipment.md) decidono dove
va; remare ti scalda, galleggiare ti raffredda.

| Cursore | Che cosa fa |
|---|---|
| Nel verde | Niente: va tutto bene |
| Nel blu, troppo freddo | La resistenza si svuota e riposare non la riporta |
| Nell'arancione, troppo caldo | Remare costa più resistenza |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Troppo freddo: il cursore è all'estremo blu, che lampeggia"><figcaption>Troppo freddo: esci dall'acqua, o continua a remare</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Troppo caldo: il cursore è all'estremo arancione, che lampeggia"><figcaption>Troppo caldo: galleggia per un po'</figcaption></figure>
</div>

Con la muta consigliata, il cursore resta nel verde qualunque cosa tu faccia.

## Senza resistenza

<img src="/shots/gauges-exhausted.png" alt="Senza resistenza: la barra del cuore è vuota">

Vuota, non puoi più fare duck dive, né sprint, né prendere onde, e riposare non cambia niente. Torna sulla sabbia: lì finisce
la sessione. Se ci metti troppo, finisce da sola.
