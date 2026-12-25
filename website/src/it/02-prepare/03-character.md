---
title: Il tuo personaggio
description: Il livello di surf, la resistenza e la forma del tuo surfista, e che cosa cambiano in acqua.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/body/Character.java, game/src/main/java/com/b3dgs/swellwindow/body/Skill.java -->

# Il tuo personaggio

<img src="/shots/character.png" alt="Il personaggio: altezza, peso, livello di surf con un segno per ogni manovra da sbloccare, resistenza, forma di oggi e se il giorno è libero (testo in inglese)">

| Riga | Che cosa cambia |
|---|---|
| Altezza, Peso | Per ora niente, in acqua |
| Livello di surf | Le manovre che ti vengono offerte e quanto sono facili |
| Resistenza | La grandezza della tua barra della resistenza |
| Forma di oggi | Quanto sono pieni la resistenza e l'energia rapida quando entri in acqua |
| Oggi | Giorno libero, in ferie, giorno di lavoro o bloccato da un imprevisto |

## Tieniti in forma

La forma è l'unica riga che cambia da un giorno all'altro. Una sessione la abbassa, tanto più quanto ti ha stancato. Un
giorno senza surf la riporta su. Dopo tre lunghe sessioni di fila, cominci la quarta con una parte delle barre già fuori
uso.

::: tip
Un giorno piatto è un buon giorno per riposare.
:::

## Le abilità

Il tuo surfista impara facendo, campo per campo. Ogni tentativo fa salire il suo campo, anche mancato, ma meno. Un campo sale
di meno quanto più sei bravo. Una sessione si gioca con le abilità con cui sei arrivato: ciò che impari conta dalla successiva.
Una sessione rapida non insegna nulla.

<img src="/shots/skills.png" alt="Il pannello delle abilità: una casella per campo e una per il livello, con il valore, quanto ha dato la sessione, la barra e cosa dà ora (testo in inglese)">

| Abilità | Che cosa la fa salire | Che cosa dà quando la padroneggi |
|---|---|---|
| Take-off | Ogni onda che tenti | Un verde più largo che aspetta l'onda, meno energia rapida |
| Scivolata | Il tempo in piedi, anche nella schiuma e sul mare lungo | Più velocità sull'onda, più in fretta di lato |
| Remata | Il tempo a remare, il doppio allo sprint | Più veloce, meno resistenza, un'onda presa più facilmente |
| Duck dive | Ogni onda rotta | Un verde più largo, un duck dive debole costa meno fiato |
| Resistenza | Ogni sforzo | Una barra più grande per tutta la sessione |
| Fiato | Il tempo sotto le onde | Più tempo nella schiuma prima di restare senza fiato |
| Bottom turn, cutback, carve, snap | Ogni tentativo | Un verde più largo, una curva più grande, meno energia rapida |
| Floater, tubo, aerial | Ogni tentativo, una volta aperti | Lo stesso |

Apri il pannello con **Abilità**: nella scheda Personaggio, nel calendario dopo una sessione e nella pausa. La fine di una
sessione nomina le abilità cresciute di più. Dopo 7 giorni senza surf, calano piano, mai sotto quelle di una nuova partita.

## Il livello e la resistenza

Il tuo livello di surf viene dalle tue abilità: il take-off, la scivolata e le tue due curve migliori. Apre il **Floater** al
20%, il **Tubo** al 30% e l'**Aerial** al 50%. Un segno sulla barra mostra ciascuno. La resistenza è la grandezza della barra
del cuore: ogni sforzo in acqua la aumenta. Entrambi calano piano senza surf.

## Soldi e ferie

In alto a destra ci sono i tuoi soldi e i tuoi giorni di ferie. Ogni giorno di lavoro ti paga, e il
[negozio di surf](./02-equipment.md) vende tavole e tutto quello che serve con loro. Le ferie ti liberano dal lavoro, e il 1º gennaio ne ritrovi dieci.
