---
title: Prendere un'onda
description: Il cerchio giallo, il momento di remare, il ritmo e alzarsi in piedi.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json -->

# Prendere un'onda

Hai superato le onde rotte. Fermati, e il tuo surfista si siede sulla tavola. Adesso si tratta di essere nel posto giusto,
poi di remare al momento giusto.

## 1. Vai al cerchio giallo

Il cerchio sull'acqua è il posto dove aspettare la prossima onda buona. Le frecce accanto mostrano da che lato si aprirà.
Nessuna freccia: l'onda chiuderà in un colpo.

Il cerchio è spesso e preferisce un'onda che si apre: quando la prossima chiuderà in un colpo, va su una che si apre e arriva presto, anche un po' più piccola.

<img src="/shots/lineup.png" alt="Il cerchio giallo sull'acqua, con due frecce verso sinistra, e il consiglio che lo spiega">

Il cerchio svanisce quando ci sei dentro e si sposta a ogni nuova onda. Quando è fuori dall'immagine, un piccolo riquadro sul
bordo ne dà la direzione e la distanza.

<img src="/shots/way-on-the-side.png" alt="Il riquadro sul bordo dell'immagine: una freccia verso destra e 185 m">

## 2. Rema quando il gioco te lo dice

Arriva un'onda, e appare **Rema ora!** con il suo tasto. Girati verso la spiaggia, tieni giù e premi veloce <kbd>F</kbd> finché l'onda ti solleva.

<img src="/shots/paddle-now.png" alt="Il surfista sulla tavola, l'onda che arriva dietro e l'ordine di remare con il tasto F (testo in inglese)">

Si apre un riquadro con due barre, chiamato **Rema!** finché devi premere. Quella sottile è il tuo **ritmo**: deve superare il segno bianco, e passa dall'arancione al verde quando vai abbastanza veloce. Una riga in alto mostra il tasto.

<img src="/shots/pace.png" alt="Il riquadro della remata: il ritmo è ancora arancione, sotto il segno bianco (testo in inglese)">

Hai cambiato idea? Muoviti verso il largo e lasci andare l'onda.

## 3. Alzati

Quando l'onda solleva la tavola, il riquadro dice **In piedi** e il cursore corre sulla barra in alto. Premi <kbd>Spazio</kbd> nel verde e continua a remare fino ad allora. Se in quel momento tieni un lato, vai da quel lato; altrimenti prendi quello che si apre.

<img src="/shots/stand-up.png" alt="Il ritmo è verde e il cursore si avvicina alla parte verde: è il momento di alzarsi">

## Surfare la schiuma

Anche un'onda già rotta si surfa, come fa un principiante.

1. Aspetta dal lato della spiaggia rispetto a dove rompe, dove corre la schiuma, e girati verso la spiaggia.
2. Quando arriva la schiuma e appare **Rema ora!**, premi <kbd>F</kbd>. La stessa pressione mette da parte l'indicatore del duck dive di quella schiuma.
3. Premi <kbd>Spazio</kbd> nel verde per alzarti. È più facile che su un'onda, e serve meno ritmo.

<div class="shots">
<figure><img src="/shots/foam-front.png" alt="Una surfata nella schiuma vista di fronte: solo schiuma, e il surfista ai suoi piedi"><figcaption>Di fronte: solo schiuma</figcaption></figure>
<figure><img src="/shots/foam-above.png" alt="Una surfata nella schiuma dall'alto: il surfista sulla schiuma, verso la spiaggia"><figcaption>Dall'alto: dritto verso la spiaggia</figcaption></figure>
</div>

- **Non troppo grande.** La schiuma deve essere alta al massimo 1,2 m dove sei. Altrimenti il gioco dice **Schiuma enorme!**: puoi ancora passarci sotto. Una schiuma perde altezza per strada: aspetta più vicino alla spiaggia.
- **Abbastanza lunga.** La schiuma deve correre ancora qualche secondo. In acqua più fonda dietro un banco, spesso una piccola non lo fa.
- **Dritto verso la spiaggia.** Sinistra e destra ti spostano di lato. Non è proposta nessuna manovra, e su e giù non fanno nulla.
- **Se va male.** Troppo lento, o nessuna pressione nel verde: la schiuma ti rotola addosso e costa la metà della resistenza di una caduta.

Se l'onda per cui remi si rompe addosso a te e la sua schiuma è abbastanza piccola, surfi quella schiuma.

## Se va male

| Il gioco dice | Perché | La prossima volta |
|---|---|---|
| Troppo lento! | Il tuo ritmo era sotto il segno bianco: ti è passata sotto | Premi più veloce, finché il ritmo è verde |
| Troppo piatta qui! | Non è abbastanza ripida dove sei, troppo al largo o troppo lontano dal picco: ti è passata sotto | Aspetta un po' più vicino al picco |
| Qui rompe già! | La schiuma lì è troppo grande per surfarla: ci cadi dentro | Aspetta un po' più al largo |
| Onda persa | Hai premuto fuori dal verde, o non hai premuto: ti è passata sotto | Premi quando il cursore è nel verde |
| Troppo tardi! | Non hai premuto nel verde e si è rotta addosso a te, con una schiuma troppo grande: ci cadi dentro | Alzati prima |

La fortuna non c'entra: premere nel verde fallisce solo per uno dei primi tre motivi.

Un vento debole da terra e braccia riposate rendono tutto più facile. Quando la resistenza è vuota, non puoi più prendere
onde.
