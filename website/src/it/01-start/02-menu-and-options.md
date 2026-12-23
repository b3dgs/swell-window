---
title: Menu e opzioni
description: I pulsanti del menu, le unità, la vista della surfata, le due difficoltà e il salvataggio.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/QuickScreen.java -->

# Menu e opzioni

<img src="/shots/menu.png" alt="Il menu sopra la spiaggia: Continua, Nuova partita, Sessione rapida, Opzioni, Esci">

| Pulsante | Che cosa fa |
|---|---|
| Continua | Apre la partita salvata sul suo calendario. È grigio quando non ce n'è |
| Nuova partita | Ricomincia dal primo giorno. Se c'è già una partita, prima arriva una domanda, perché andrà persa |
| Sessione rapida | Subito una sessione, fuori dalla tua partita, nelle condizioni che imposti |
| Opzioni | Le unità, la vista della surfata e la difficoltà |
| Esci | Chiude il gioco, come fa <kbd>Esc</kbd> qui |

## La sessione rapida

<img src="/shots/quick-session.png" alt="La sessione rapida: una riga per il momento, il cielo, la marea, l'acqua, la tavola, l'onda e il vento, e i pulsanti per il menu, i valori predefiniti, il caso e andare a surfare">

Imposta la sessione che vuoi, poi premi **Vai a surfare**. Le prime scelte sono una bella mattina, buona per allenarsi:
premi subito per giocarla.

| Riga | Scelte |
|---|---|
| Momento | Alba, Mattina, Pomeriggio, Sera |
| Cielo | Sereno, nebbia, foschia o pioggia |
| Marea | Alta, calante, bassa o crescente |
| Acqua | Da 12º a 22º. Arriva con la muta giusta |
| Tavola | Una qualsiasi delle nove |
| Onda | La sua altezza, il suo periodo e la sua direzione |
| Vento | La sua forza e la sua direzione |

**A caso** estrae a sorte tutte le righe, sempre con onde alla tua portata. **Predefinito** torna alle prime scelte. Quando
la tua onda romperebbe più al largo di dove puoi arrivare, una riga rossa lo dice: abbassa l'altezza o scegli una marea più
alta.

La sessione rapida non conta in nessuna partita: né diario, né soldi, né stanchezza il giorno dopo. Le tue scelte restano
finché non chiudi il gioco.

## Opzioni

<img src="/shots/options.png" alt="Le opzioni: vento, altezze, temperature, vista della surfata, difficoltà e un esempio nelle unità scelte">

| Riga | Scelte |
|---|---|
| Vento | Nodi, km/h, Beaufort |
| Altezze | Metri, Piedi |
| Temperature | Celsius, Fahrenheit |
| Vista surfata | Dall'alto, Di fronte |
| Difficoltà | Arcade, Reale |

La prima scelta di ogni riga è quella di partenza. Una riga in basso mostra un esempio nelle tue unità. Le tue scelte
restano da una volta all'altra.

## Arcade o Reale

Le onde, il tempo e il ritmo degli indicatori sono gli stessi. Quello che cambia è il tuo corpo:

| | Arcade | Reale |
|---|---|---|
| Remata e sprint | Più veloci | Più lenti |
| Resistenza e fiato | Costano meno, tornano prima | Costano di più, tornano più piano |

Un nuovo giocatore comincia in Arcade. La scelta vale dall'inizio della sessione successiva, e il diario ricorda quale hai
giocato.

## Il salvataggio

C'è una sola partita in corso, che si salva da sola: dopo una sessione, un cambio di giorno o di materiale, o un giorno di
ferie. Non c'è un pulsante per salvare. Una sessione in corso non viene salvata: se chiudi il gioco a metà, ritrovi il
calendario dello stesso giorno, prima della sessione.
