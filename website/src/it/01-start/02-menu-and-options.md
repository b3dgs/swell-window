---
title: Menu e opzioni
description: I pulsanti del menu, le unità, la vista della surfata, le due difficoltà e il salvataggio.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/QuickScreen.java, game/src/main/java/com/b3dgs/swellwindow/sound/SoundMusic.java -->

# Menu e opzioni

<img src="/shots/menu.png" alt="Il menu sopra la spiaggia: Continua, Nuova partita, Sessione rapida, Opzioni, Esci">

| Pulsante | Che cosa fa |
|---|---|
| Continua | Apre la partita salvata sul suo calendario. È grigio quando non ce n'è |
| Nuova partita | Ricomincia dal primo giorno. Se c'è già una partita, prima arriva una domanda, perché andrà persa |
| Sessione rapida | Subito una sessione, fuori dalla tua partita, nelle condizioni che imposti |
| Opzioni | L'audio, la lingua, la vista della surfata, il tempismo, la remata, la difficoltà e le unità |
| Esci | Chiude il gioco, come fa <kbd>Esc</kbd> qui |

## La sessione rapida

<img src="/shots/quick-session.png" alt="La sessione rapida: una riga per il momento, il cielo, la marea, l'acqua, la tavola, il livello, la mareggiata e il vento, e i pulsanti menu, predefiniti, a caso e vai a surfare">

Imposta la sessione che vuoi, poi premi **Vai a surfare**. Le prime scelte sono una bella mattina, buona per allenarsi:
premi subito per giocarla.

| Riga | Scelte |
|---|---|
| Momento | Alba, Mattina, Pomeriggio, Sera |
| Cielo | Sereno, nebbia, foschia o pioggia |
| Marea | Alta, calante, bassa o crescente |
| Acqua | Da 12º a 22º. Arriva con la muta giusta |
| Tavola | Una qualsiasi delle nove |
| Livello | 10, 30, 50 o 70%: ogni abilità a quel livello; dal 50% puoi provare ogni manovra |
| Onda | La sua altezza, il suo periodo e la sua direzione |
| Vento | La sua forza e la sua direzione |

**A caso** estrae a sorte tutte le righe, sempre con onde alla tua portata. **Predefinito** torna alle prime scelte. Quando
la tua onda romperebbe più al largo di dove puoi arrivare, una riga rossa lo dice: abbassa l'altezza o scegli una marea più
alta.

La sessione rapida non conta in nessuna partita: né diario, né soldi, né stanchezza il giorno dopo. Le tue scelte restano
finché non chiudi il gioco.

In una sessione rapida non si impara niente: le tue abilità non cambiano.

## Opzioni

<img src="/shots/options.png" alt="Le opzioni su due colonne: audio, lingua, vista della surfata, tempismo e remata, poi difficoltà, vento, altezze, temperature e un esempio (testo in inglese)">

| Riga | Scelte |
|---|---|
| Audio | 100, 75, 50, 25%, Spento |
| Lingua | Come il sistema, poi English, Français, Español, Deutsch, Português, Italiano |
| Vista surfata | Dall'alto, Di fronte |
| Tempismo | Normale, Ampio, Ampio, duck dive automatico |
| Remata | Premere, Tenere |
| Difficoltà | Arcade, Reale |
| Vento | Nodi, km/h, Beaufort |
| Altezze | Metri, Piedi |
| Temperature | Celsius, Fahrenheit |

La prima scelta di ogni riga è quella di partenza. Una riga in basso mostra un esempio nelle tue unità. Le tue scelte restano da una volta all'altra.

**Audio** regola tutto ciò che senti: la musica del menu e delle schermate, e i suoni della spiaggia. La musica si ferma quando comincia una sessione: in spiaggia e in acqua, pausa compresa, senti solo il luogo. Torna con il riepilogo della sessione.

Con **Ampio**, il verde degli indicatori è largo il doppio e il cursore va più piano per alzarti e per le manovre. **Ampio, duck dive automatico** aggiunge che passi sotto un'onda rotta senza premere, non bene come con una buona pressione; un'onda troppo forte chiede ancora la tua pressione per lasciare la tavola. Con **Tenere**, tieni premuto il tasto della remata invece di premere più volte.

## Arcade o Reale

Le onde, il tempo e il ritmo degli indicatori sono gli stessi. Quello che cambia è il tuo corpo:

| | Arcade | Reale |
|---|---|---|
| Remata e sprint | Più veloci | Più lenti |
| Resistenza, energia rapida e fiato | Costano meno, tornano prima | Costano di più, tornano più piano |

Un nuovo giocatore comincia in Arcade. La scelta vale dall'inizio della sessione successiva, e il diario ricorda quale hai
giocato.

## Il salvataggio

C'è una sola partita in corso, che si salva da sola: dopo una sessione, un cambio di giorno o di materiale, o un giorno di
ferie. Non c'è un pulsante per salvare. Una sessione in corso non viene salvata: se chiudi il gioco a metà, ritrovi il
calendario dello stesso giorno, prima della sessione.
