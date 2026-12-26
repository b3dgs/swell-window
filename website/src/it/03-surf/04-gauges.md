---
title: Lo schermo e gli indicatori
description: "I tempi, la bussola, le condizioni e i quattro indicatori rotondi: resistenza, energia rapida, fiato e comfort."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudRingPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudCompass.java -->

# Lo schermo e gli indicatori

Durante una sessione, lo schermo ti dice l'ora, il vento, le onde e come sta il tuo corpo. La bussola, i tempi e, su computer, le condizioni si vedono anche sulla sabbia. Gli indicatori compaiono appena sei in acqua.

## Cosa sta dove

<img src="/shots/interface.png" alt="Lo schermo in acqua su computer: due tempi in alto a sinistra, un consiglio in alto, la bussola in alto a destra, quattro indicatori rotondi in basso a sinistra e le condizioni in basso a destra (testo in inglese)">

| Posto | Cosa c'è |
|---|---|
| In alto a sinistra | Due tempi |
| In alto al centro | Un consiglio, o il risultato della tua ultima surfata |
| In alto a destra | La bussola. Il pulsante di pausa è alla sua sinistra quando si vede |
| In basso a sinistra | I quattro indicatori rotondi |
| Sotto il tuo surfista | L'indicatore di una pressione: duck dive, alzarsi, manovra |
| In basso a destra | Su computer, le condizioni. Su schermo tattile, i tuoi due pulsanti |
| Ai lati | La direzione e la distanza degli altri picchi |

Su uno schermo tattile non c'è il riquadro delle condizioni: i due pulsanti prendono il suo angolo.

<img src="/shots/interface-touch.png" alt="Lo stesso momento su uno schermo tattile: i due grandi pulsanti in basso a destra, al posto delle condizioni (testo in inglese)">

## I due tempi

- Sopra, con un orologio: l'ora del tuo apparecchio, su 24 ore. Va avanti anche in pausa, per sapere quando smettere di giocare.
- Sotto, con un cronometro: da quanto sei in questa sessione. Parte da zero e si ferma in pausa.

## La bussola

La spiaggia è sulla costa ovest della Francia: l'oceano è a ovest, in alto sullo schermo, la duna a est, in basso, il nord a destra e il sud a sinistra.

- La **freccia** segue il vento: punta dove va. La coda è dal lato da cui arriva.
- Le **creste** fuori dal quadrante sono dal lato da cui arrivano le onde, e avanzano con loro.
- L'**anello** dice il lato del vento. Non è acceso, e la freccia è pallida, quando quasi non c'è vento.

<div class="shots">
<figure><img src="/shots/compass-offshore.png" alt="La bussola con un anello verde in basso: il vento viene da terra"><figcaption><strong>Verde</strong>: vento da terra (offshore). Il migliore</figcaption></figure>
<figure><img src="/shots/compass-cross-shore.png" alt="La bussola con un anello giallo da entrambi i lati: il vento soffia lungo la spiaggia"><figcaption><strong>Giallo</strong>: di traverso (cross-shore), lungo la spiaggia</figcaption></figure>
<figure><img src="/shots/compass-onshore.png" alt="La bussola con un anello rosso in alto: il vento viene dall'oceano"><figcaption><strong>Rosso</strong>: da mare (onshore), dall'oceano</figcaption></figure>
</div>

## Le condizioni

Su computer, il riquadro in basso a destra dà la forza del vento, l'altezza delle onde, la marea con una freccia che dice se sale o scende, e il periodo della mareggiata. Usa le [unità delle opzioni](../01-start/02-menu-and-options.md#options). Le onde sono spesso più alte dove rompono. Su un telefono, guarda il [calendario](../02-prepare/01-forecast.md) prima di partire.

## Gli indicatori

Quattro indicatori rotondi sono in basso a sinistra. Ogni anello si riempie in senso orario intorno al suo segno. Un segnale di avviso in fondo a un anello chiede la tua attenzione.

<img src="/shots/gauges.png" alt="I quattro indicatori rotondi al meglio: un cuore per la resistenza, un fulmine per l'energia rapida, bolle per il fiato e un termometro per il comfort">

| Indicatore | Segno | Che cos'è |
|---|---|---|
| Resistenza | Un cuore | Tutta la tua sessione. Vuoto, è finita |
| Energia rapida | Un fulmine, un anello giallo | Sprint, onda, alzarsi, manovre |
| Fiato | Bolle, un anello azzurro | Quello che ti resta dopo un po' nella schiuma |
| Comfort | Un termometro | Freddo nel blu, caldo nell'arancione, bene nel verde |

## La resistenza

Paga quasi tutto: remare, passare le schiume, rotolare, surfare. Torna quando riposi: piano
quando galleggi, molto più in fretta sulla sabbia.

- Dopo un'onda rotta, quello che ti è costata lampeggia per un istante.
- Quando ne resta poca, l'anello diventa **rosso** e mostra il segnale di avviso.

<img src="/shots/gauges-low.png" alt="Poca resistenza: l'anello del cuore è rosso, con un segnale di avviso, e la parte oltre la tacca bianca è fuori uso">

## L'energia rapida

Ogni tocco dello sprint ne prende un po', come remare per un'onda, alzarsi e ogni [manovra](./03-riding.md#le-manovre).
Mentre remi, cinque piccole tacche dentro l'anello mostrano quanto veloce premi.

<img src="/shots/gauges-sprint.png" alt="In uno sprint: le cinque tacche dentro l'anello del fulmine sono accese">

Vuoto, l'anello diventa rosso e lo sprint non fa nulla per qualche secondo. Rema piano o galleggia: torna presto.
Sotto una manovra che costa più di quanto resta, diventa rosso anche lui.

<img src="/shots/gauges-out-of-breath.png" alt="Niente più energia rapida: l'anello del fulmine è vuoto e rosso">

## Il fiato

La schiuma ti toglie il fiato: un duck dive mancato, un take-off mancato, una caduta o un'onda che chiude. Anche lasciare la tavola,
un po'. Un buon duck dive lo conserva. Torna in superficie, più in fretta a riposo.

| Anello del fiato | Che cosa vuol dire |
|---|---|
| Azzurro | Va tutto bene |
| Arancione | Si accorcia: passa sotto le onde, o riposa fuori dalla schiuma |
| Rosso, lampeggiante | Pericolo: la resistenza cala in fretta. Esci dalla schiuma e galleggia |

<img src="/shots/breath-danger.png" alt="Senza fiato nella schiuma: l'anello delle bolle è rosso e una riga dice di uscire e galleggiare (testo in inglese)">

## Le tacche bianche

Il cuore e il fulmine hanno una tacca bianca: il riposo non riempie l'anello oltre. Le tacche scendono con il tempo e lo
sforzo, un po' a ogni bracciata e di più in una rotolata, e non risalgono prima della sessione dopo. La parte spenta oltre
la tacca è fuori uso. Il fiato non ha tacca.

Così una sessione ha una fine naturale. Quando la tacca del cuore è bassa, è ora di scegliere la tua ultima onda.

## Il comfort

Il cursore deve stare nel **verde**, in cima all'anello. La temperatura dell'acqua e
[la tua muta](../02-prepare/02-equipment.md) decidono dove va; remare ti scalda, galleggiare ti raffredda.

| Cursore | Che cosa fa |
|---|---|
| Nel verde | Niente: stai bene |
| Nel blu, troppo freddo | La resistenza si svuota, e il riposo non la riporta |
| Nell'arancione, troppo caldo | Remare costa più resistenza |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Troppo freddo: il cursore è all'estremità blu dell'anello, con un segnale di avviso"><figcaption>Troppo freddo: esci, o continua a remare</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Troppo caldo: il cursore è all'estremità arancione dell'anello, con un segnale di avviso"><figcaption>Troppo caldo: galleggia un po'</figcaption></figure>
</div>

Con la muta consigliata, il cursore resta nel verde qualunque cosa tu faccia.

## Senza resistenza

<img src="/shots/gauges-exhausted.png" alt="Senza resistenza: l'anello del cuore è vuoto">

Vuoto, non puoi più fare duck dive, sprint né prendere onde, e riposare non cambia niente. Torna sulla sabbia: lì la sessione
finisce. Se ci metti troppo, finisce da sola.
