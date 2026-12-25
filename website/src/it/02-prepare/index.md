---
title: Il calendario
description: Le quattro fasce del giorno, le icone del calendario, i giorni di lavoro e le ferie.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/CalendarScreen.java -->

# Il calendario

Tutto comincia qui: c'è un buon momento oggi, e sei libero?

<img src="/shots/calendar.png" alt="Il calendario: in alto la data e le maree, le quattro fasce di oggi, sotto gli undici giorni, poi le condizioni a parole">

## La riga in alto

La data, le ore dell'alta e della bassa marea e il coefficiente di marea: più è grande, più il mare sale e scende.

## Le quattro fasce

Alba, Mattina, Pomeriggio e Sera, con le stesse colonne. Indica l'icona di una colonna per leggerne il nome.

| Colonna | Come leggerla |
|---|---|
| Altezza dell'onda | Al largo. Quando rompono, le onde sono spesso più alte |
| Periodo | I secondi tra due onde. Un periodo lungo dà onde più potenti |
| Direzione | Una freccia: dove va l'onda |
| Vento | La forza, la direzione, il lato e la velocità |
| Temperatura dell'aria e dell'acqua | Quella dell'acqua decide la muta |
| Marea | Crescente o calante, e la sua altezza |
| Sessione | Una tavola: puoi fare surf. Un divieto: non puoi |
| Voto | Da zero a cinque punti gialli, solo in base a mareggiata e vento. Al suo posto un segnale di avviso: le onde romperebbero fuori dalla tua portata |

La piccola immagine del lato del vento è la più importante:

- **Freccia bianca, verso il mare**: il vento viene da terra. Pulisce le onde.
- **Freccia rossa, verso la sabbia**: viene dal mare. Le rovina.
- **Freccia gialla, di lato**: soffia di traverso. Una via di mezzo.

::: warning Il voto non conosce la sabbia
Non dice niente dei banchi di sabbia. Un voto basso vuol dire quasi sempre una brutta sessione. Un voto alto è solo una
promessa: lo saprai in spiaggia.
:::

Il calendario si apre sulla fascia migliore del giorno ancora disponibile: prima una con onde alla tua portata, poi quella con più punti, poi quella con il vento più debole. Un segnale di avviso su una fascia o su un giorno vuol dire **Troppo grande per te: le onde rompono troppo al largo.** Puoi andare lo stesso.

Sopra i giorni, una riga dà le ore in cui dovrebbe alzarsi la brezza: **Brezza di mare tra 10 e 13**, per il giorno mostrato.

Sotto i giorni, una riga racconta la fascia a parole: l'onda, il vento e il [cielo](../04-world/01-sky.md) se c'è nebbia,
foschia o pioggia. La riga successiva ricorda la fascia e il materiale, ti chiede di
controllare la tua [attrezzatura](./02-equipment.md) quando un pezzo manca o è consumato, oppure dice perché non puoi fare surf.

## Giorni di lavoro e ferie

| Giorno | Intestazione | Che cosa vuol dire |
|---|---|---|
| Giorno libero | Verde, una tavola | Puoi fare surf |
| Giorno di lavoro | Rossa, una valigetta | Lavori, e vieni pagato |
| Bloccato | Un divieto | Un imprevisto ti occupa la giornata |

Lavori dal lunedì al venerdì. Ogni tanto un imprevisto libera un giorno di lavoro o si prende un giorno del tuo fine settimana, e il calendario dice quale: un pranzo di famiglia, un amico che trasloca, una perdita in casa o un brutto raffreddore bloccano la giornata; il lavoro chiuso, un blackout o il capo te ne regalano una. In un giorno di lavoro, **Prendi ferie** lo libera subito. Hai dieci giorni di ferie l'anno: il numero è in alto a destra, accanto ai soldi.

<img src="/shots/calendar-work-day.png" alt="Un giorno di lavoro: i pulsanti per prendere ferie e passare al giorno dopo, e la riga che dice che oggi lavori">

Puoi fare surf una volta al giorno. Dopo la sessione, usa **Giorno dopo**: un orologio percorre il giorno e la notte in due
secondi, poi arriva il calendario del nuovo giorno. Premi <kbd>Spazio</kbd>, o tocca lo schermo, per saltarlo.

<img src="/shots/clock.png" alt="L'orologio di notte: le lancette girano sopra la spiaggia, la luna gli gira intorno e la data è sotto">

Dopo una sessione, il pulsante **Abilità** del calendario mostra cosa hai imparato.
