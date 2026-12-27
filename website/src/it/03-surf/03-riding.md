---
title: Fare surf
description: Guidare sull'onda, le manovre, le due viste e i modi in cui finisce una surfata.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/ride/ManoeuvreSection.java -->

# Fare surf

Sei in piedi, e l'onda rompe dietro di te. Una sola regola: **resta davanti alla schiuma, ma non troppo lontano**.

<img src="/shots/ride-front.png" alt="Una surfata vista di fronte: la schiuma arriva da destra, il surfista corre verso sinistra alla base dell'onda">

Vista di fronte, la surfata comincia con il tuo [take-off](./02-catching-a-wave.md#_3-alzati).

## Tieni la tua linea

| Direzione | Che cosa fa |
|---|---|
| Su e giù, veloce | Pompi: prendi velocità e scappi avanti alla schiuma |
| Verso la schiuma | Freni, e la schiuma ti raggiunge |
| Lontano dalla schiuma | Niente: solo il pompaggio ti fa andare più veloce |
| Su | Sali fino al labbro e perdi velocità |
| Giù | Scendi l'onda e prendi velocità |
| Niente | Tieni l'altezza, e l'onda ti tiene appena davanti alla schiuma |

Non vai mai all'indietro con la direzione: puoi solo frenare. Solo un **cutback** ti riporta verso la schiuma.

La potenza è nella tasca, appena davanti alla schiuma. Lontano, sulla spalla, l'onda è piatta: rallenti, e lei va via senza di te.

### Il pompaggio

Passa da su a giù e ritorno circa due volte al secondo, su una buona parte dell'onda. Ogni buona spinta si sente, dà velocità e
vantaggio sulla schiuma, e costa un po' di energia rapida. Pompa per superare una sezione che rompe veloce, o per avere spazio per
un cutback, poi lascia: torni vicino alla schiuma. Se pompi sempre, finisci sulla spalla piatta.

La velocità guadagnata svanisce in un paio di secondi. In Arcade ogni spinta costa meno, e l'opzione **Tempismo** su Ampio
rende il ritmo più facile. In una surfata sulla schiuma, o su un'onda lunga non ancora rotta, non si pompa.

## Le manovre

Quando l'onda e la tua linea lo permettono, appaiono un nome e un indicatore. Premi <kbd>Spazio</kbd> nel verde, o lasciala andare:
non succede niente di male. Premere appena fuori dal verde costa velocità. Molto lontano dal verde, cadi.

<div class="shots">
<figure><img src="/shots/bottom-turn.png" alt="Un bottom turn, in basso sull'onda"><figcaption><strong>Bottom turn</strong>: alla base dell'onda, con un po' di velocità</figcaption></figure>
<figure><img src="/shots/cutback.png" alt="Un cutback, lontano sulla spalla"><figcaption><strong>Cutback</strong>: lontano sulla spalla, per tornare alla schiuma</figcaption></figure>
<figure><img src="/shots/carve.png" alt="Un carve a metà dell'onda, con il suo spruzzo"><figcaption><strong>Carve</strong>: a metà dell'onda, con molta velocità</figcaption></figure>
<figure><img src="/shots/snap.png" alt="Uno snap in cima all'onda, all'alba"><figcaption><strong>Snap</strong>: in alto su un'onda ripida</figcaption></figure>
</div>

Il gioco non offre mai la stessa due volte di fila: cambia linea, scendi, poi risali.

Altre tre si sbloccano man mano che sale il tuo [livello di surf](../02-prepare/03-character.md#il-livello-e-la-resistenza): il **Floater**, poi il **Tubo** e poi l'**Aerial**.

Le manovre disegnano linee ampie che hai il tempo di guardare. Un cutback sale al labbro, ridiscende verso la schiuma, gira e riparte con l'onda. Una tavola più lunga le fa più strette e un po' più difficili. Nella schiuma non ce ne sono.

Ogni manovra consuma **energia rapida**, il fulmine: il bottom turn meno di tutte, l'aerial più di tutte. Se ne resta poca, la
manovra riesce lo stesso ma più debole: va meno lontano e ti lascia più lento. Quando l'anello del fulmine diventa rosso sotto
un'offerta, non puoi pagarla per intero: lasciala andare, l'energia torna.

<img src="/shots/manoeuvre-short.png" alt="Un bottom turn proposto mentre l'anello del fulmine è rosso e vuoto (testo in inglese)">

## Due viste

Premi <kbd>V</kbd> durante una surfata per vederla dall'alto o di fronte. È la stessa surfata, con gli stessi tasti: la destra è a
destra, su è il labbro. Il gioco ricorda l'ultima vista usata. Puoi sceglierla anche nelle
[opzioni](../01-start/02-menu-and-options.md#opzioni).

<img src="/shots/ride-above.png" alt="La stessa surfata dall'alto: il surfista davanti alla schiuma, con l'indicatore di un cutback">

Nella schiuma, la vista di fronte non mostra dell'onda altro che la schiuma.

## Come finisce una surfata

**Si chiude!** ti avverte che l'onda sta per cadere in un colpo davanti a te. Prendi quello che resta, oppure esci.

<img src="/shots/closing-out.png" alt="L'avviso che l'onda si chiude, sotto il surfista, in alto sull'onda">

| Il gioco dice | Che cosa è successo |
|---|---|
| Uscita pulita | Sei uscito dall'alto: al labbro, lontano dalla schiuma, lascia su, poi tienilo di nuovo |
| L'onda si è spenta | È arrivata in acqua profonda o a riva |
| L'onda è andata via | Eri troppo lento, o troppo lontano sulla spalla |
| L'onda ha chiuso | È caduta in un colpo, con te dentro |
| Preso dalla schiuma | La schiuma ti ha raggiunto: una caduta |
| Caduta in una manovra | Hai premuto davvero troppo presto o troppo tardi |
| Urto con un altro surfista | Sei andato addosso al surfista che ti ha rubato l'onda: una caduta |
| L'onda lunga è troppo debole | Surfata sull'onda lunga: non spingeva più niente |
| L'onda lunga è troppo lenta | Surfata sull'onda lunga: ha rallentato troppo |
| Lasciata prima che rompesse | Surfata sull'onda lunga: stava per rompere |

Poi una riga dà la lunghezza, il tempo, l'altezza dell'onda e il numero di manovre. Esci di nuovo al largo, o torna sulla
sabbia.

Una surfata che porta sugli scogli di un pennello finisce senza caduta.

<img src="/shots/ride-result.png" alt="La fine di una surfata: l'onda ha chiuso, 142 m in 17 s, onda di 2,4 m, 3 manovre (testo in inglese)">
