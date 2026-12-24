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

<img src="/shots/lineup.png" alt="Il cerchio giallo sull'acqua, con due frecce verso sinistra, e il consiglio che lo spiega">

Il cerchio svanisce quando ci sei dentro e si sposta a ogni nuova onda. Quando è fuori dall'immagine, un piccolo riquadro sul
bordo ne dà la direzione e la distanza.

<img src="/shots/way-on-the-side.png" alt="Il riquadro sul bordo dell'immagine: una freccia verso destra e 185 m">

## 2. Rema quando il gioco te lo dice

Arriva un'onda, e appare **Rema ora!**. Girati verso la spiaggia, tieni giù e premi veloce <kbd>F</kbd>.

<img src="/shots/paddle-now.png" alt="Il surfista nel cerchio, l'onda che arriva da dietro e il segnale per remare">

Si apre un riquadro con due barre. Quella sottile è il tuo **ritmo**: deve superare il segno bianco, e passa dall'arancione
al verde quando vai abbastanza veloce.

<img src="/shots/pace.png" alt="Il riquadro per alzarsi: il ritmo è ancora arancione, sotto il segno bianco">

Hai cambiato idea? Muoviti verso il largo e lasci andare l'onda.

## 3. Alzati

Quando l'onda solleva la tavola, il cursore corre sulla barra in alto. Premi <kbd>Spazio</kbd> nel verde. Se in quel momento tieni
un lato, vai da quel lato; altrimenti prendi quello che si apre.

<img src="/shots/stand-up.png" alt="Il ritmo è verde e il cursore si avvicina alla parte verde: è il momento di alzarsi">

## Se va male

| Il gioco dice | Perché | La prossima volta |
|---|---|---|
| Troppo lento! | Il tuo ritmo era sotto il segno bianco: ti è passata sotto | Premi più veloce, finché il ritmo è verde |
| Troppo piatta qui! | Non è abbastanza ripida dove sei, troppo al largo o troppo lontano dal picco: ti è passata sotto | Aspetta un po' più vicino al picco |
| Qui rompe già! | La schiuma è già lì: ci cadi dentro | Aspetta un po' più al largo |
| Onda persa | Hai premuto fuori dal verde, o non hai premuto: ti è passata sotto | Premi quando il cursore è nel verde |
| Troppo tardi! | Non hai premuto nel verde e si è rotta addosso a te: cadi nella schiuma | Alzati prima |

La fortuna non c'entra: premere nel verde fallisce solo per uno dei primi tre motivi.

Un vento debole da terra e braccia riposate rendono tutto più facile. Quando la resistenza è vuota, non puoi più prendere
onde.
