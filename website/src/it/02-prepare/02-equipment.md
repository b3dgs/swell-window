---
title: Attrezzatura
description: "La tavola, le sue pinne, il leash, la paraffina, la muta e la sacca: cosa portare, cosa si consuma, l'inventario e il negozio di surf."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/InventoryScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java, game/src/main/java/com/b3dgs/swellwindow/gear/GearTuning.java -->

# Attrezzatura

La scheda **Attrezzatura** ha tre fogli: quello che porti alla **Prossima sessione**, l'**Inventario** di tutto ciò che
possiedi e il **Negozio di surf**.

## Quello che porti

<img src="/shots/equipment.png" alt="Il foglio della prossima sessione: una riga per la tavola, le pinne, il leash, la paraffina, la muta e la sacca, quello che cambia la tavola, e che tutto va bene per l'acqua">

Ogni riga è una scelta tra quello che possiedi: le frecce passano da un pezzo al successivo. Le tue scelte restano da una
sessione all'altra. A destra, lo schermo dice cosa cambia il pezzo in acqua: *remata x1,18* è più veloce di *x1,00*.

| Pezzo | Cosa fa | Senza |
|---|---|---|
| Tavola | Rema e gira più o meno bene, e si spinge più o meno facilmente sotto un'onda | Nessuna sessione |
| Pinne | Tengono la tavola sull'onda e la fanno girare | La tavola tiene a malapena la sua linea |
| Leash | Tiene la tavola con te quando cadi | Ogni caduta porta la tavola a riva: nuota per riprenderla |
| Paraffina | Tiene i tuoi piedi sulla tavola | I tuoi piedi non tengono: la parte verde degli indicatori è molto più piccola |
| Muta | Ti tiene al caldo | Mai: ne indossi sempre una |
| Sacca | Prende quasi tutti i colpi del tragitto fino alla spiaggia | La tavola si consuma un po' lungo la strada |

Cominci con il **Funboard**, tre pinne, un leash standard, due panetti di paraffina e due mute. La Shortboard è la tavola più
lenta da remare e la più facile da spingere sotto un'onda; la Longboard è la più veloce e la più difficile.

### Corta o lunga

Ogni tavola mostra in acqua la sua vera lunghezza: dalla Fish, la più corta, al Longboard, molto più lungo. Il tuo surfista si sdraia con i piedi in coda.

<img src="/shots/boards-paddling.png" alt="Le nove tavole con un surfista sdraiato su ciascuna, dalla più corta a sinistra al longboard a destra">

|  | Tavola corta | Tavola lunga |
|---|---|---|
| Prendere un'onda | Bisogna premere più veloce, su un'onda più ripida | Più facile e prima |
| Superare un'onda rotta | Un duck dive, facile | Dalla funboard in su, un turtle roll: difficile e solo sotto onde più piccole |
| Curve e manovre | Rapide e ampie | Lente, più strette e un po' più difficili |

### Le pinne

| Pinne | Su un'onda |
|---|---|
| Una pinna | Una linea stabile, lenta a girare |
| Due pinne | Girano in fretta, tengono meno nelle onde grandi |
| Tre pinne | Fanno tutto |
| Quattro pinne | Le più veloci e la tenuta migliore, un po' più lente a girare |

### Quello che non va bene

<img src="/shots/suit-too-thin.png" alt="Gli avvisi dello schermo: una muta troppo sottile e nessun leash, per un'acqua a 14 gradi">

Un segno appare sulla riga di un pezzo che manca, che è consumato o che è fatto per un'altra acqua, e lo schermo dice cosa ti
costa. Puoi andare a surfare lo stesso, a meno che non ti resti nessuna tavola. La riga in basso delle altre schede dice allora
*Controlla la tua attrezzatura.*

## Per l'acqua del giorno

| Acqua | Muta |
|---|---|
| 20º e più | 2/2 mm |
| Da 16º a 20º | 3/2 mm |
| Da 13º a 16º | 4/3 mm |
| Sotto i 13º | 5/4 mm |

| Acqua | Paraffina |
|---|---|
| Sotto i 14º | Paraffina acqua fredda |
| Da 13º a 18º | Paraffina acqua fresca |
| Da 17º a 21º | Paraffina acqua tiepida |
| 20º e più | Paraffina tropicale |

- **Muta troppo sottile**: prendi freddo. La resistenza si svuota e riposare non aiuta più.
- **Muta troppo spessa**: hai caldo quando remi e ogni bracciata ti stanca di più.
- **Paraffina sbagliata**: i tuoi piedi tengono meno, quanto più l'acqua è lontana da quella giusta.

In acqua, l'[indicatore del comfort](../03-surf/04-gauges.md#il-comfort) mostra da che parte stai andando.

## Quello che si consuma

La barra di un pezzo è il suo stato: piena quando è nuovo.

| Pezzo | Cosa lo consuma | Alla fine |
|---|---|---|
| Tavola | Le cadute nelle onde grandi e dove c'è poca acqua | Più lenta, poi rotta: la sessione è finita |
| Pinne | Le cadute, soprattutto sulla sabbia | Si perde una pinna, poi un'altra |
| Leash | Le cadute | Si rompe, e la tavola va a riva |
| Paraffina | Ogni sessione in acqua | Finita |
| Muta | Il tempo in acqua | Lascia passare il freddo |

In una sessione, una riga dice cosa succede alla tua attrezzatura, e l'immagine la segue: un surfista che ha perso la tavola
nuota senza. La tavola mostra forma, lunghezza, colore e materiale; la muta e le pinne hanno i colori che hai scelto.

## L'inventario

<img src="/shots/inventory.png" alt="L'inventario: una casella per pezzo, una spunta su quello che va alla prossima sessione, lo stato della soft top scelta e i pulsanti per riparare e vendere (testo in inglese)">

C'è una casella per ogni pezzo che possiedi; quelli uguali condividono una casella, con il loro numero. Una spunta segna quello
che va alla prossima sessione. Premi una casella per sapere quanto vale il pezzo, poi **Prendi** o **Lascia**. Premere di nuovo
la casella fa la stessa cosa.

**Ripara** riporta al 90% una tavola o una muta sotto il 90%, per metà del prezzo di ciò che viene recuperato. Il leash, una pinna persa o la paraffina consumata non si riparano. **Vendi** paga il 40% del prezzo di un pezzo, per il suo stato; il negozio chiede prima. Non puoi vendere la tua ultima tavola né la tua ultima muta.

## Il negozio di surf

<img src="/shots/shop.png" alt="Il negozio, sullo scaffale delle tavole: nove tavole con i prezzi, un segnale su quelle oltre i tuoi soldi, quattro materiali, sei colori e che cosa cambia la tavola (testo in inglese)">

1. Scegli un reparto, poi un pezzo, il suo materiale e il suo colore. Lo schermo dice cosa cambia in acqua, il suo prezzo e i
   soldi che ti resteranno.
2. Premi **Compra**. Viene salvato subito e va alla tua prossima sessione, tranne una muta o una paraffina per un'altra acqua.

Puoi comprare lo stesso pezzo più volte: tieni qualche panetto di paraffina di scorta.

| Materiale | Tavole e pinne |
|---|---|
| Plastica | Il più economico e il più lento; una tavola si danneggia meno, ma una pinna si perde più facilmente |
| Fibra di vetro | Il solito |
| Legno | Un po' più veloce su un'onda, più lento a girare |
| Fibra di carbonio | Il più caro: veloce e agile, e le sue pinne sono le più difficili da perdere |

Il colore cambia solo l'aspetto. Un prezzo con un segnale di avviso supera i tuoi soldi, in alto a destra: ogni giorno di lavoro paga 80. <kbd>Esc</kbd> torna alla prossima sessione.
