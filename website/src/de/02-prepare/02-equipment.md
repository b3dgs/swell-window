---
title: Ausrüstung
description: "Das Brett, seine Finnen, die Leash, das Wachs, der Anzug und das Boardbag: was du mitnimmst, was sich abnutzt, das Inventar und der Surfshop."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/InventoryScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java, game/src/main/java/com/b3dgs/swellwindow/gear/GearTuning.java -->

# Ausrüstung

Der Reiter **Ausrüstung** hat drei Blätter: was du zur **Nächsten Session** mitnimmst, das **Inventar** mit allem, was dir
gehört, und den **Surfshop**.

## Was du mitnimmst

<img src="/shots/equipment.png" alt="Das Blatt der nächsten Session: je eine Zeile für das Brett, die Finnen, die Leash, das Wachs, den Anzug und das Boardbag, was das Brett ändert, und dass alles zum Wasser passt">

Jede Zeile ist eine Wahl unter dem, was dir gehört: Die Pfeile gehen von einem Teil zum nächsten. Deine Wahl bleibt von einer
Session zur nächsten. Rechts sagt der Bildschirm, was das Teil im Wasser ändert: *Paddeln x1,18* ist schneller als *x1,00*.

| Teil | Was es tut | Ohne |
|---|---|---|
| Brett | Paddelt und dreht mehr oder weniger gut und lässt sich mehr oder weniger leicht unter eine Welle drücken | Keine Session |
| Finnen | Halten das Brett auf der Welle und drehen es | Das Brett hält kaum die Spur |
| Leash | Hält das Brett bei dir, wenn du stürzt | Jeder Sturz trägt das Brett an Land: Schwimm hin und hol es |
| Wachs | Hält deine Füße auf dem Brett | Deine Füße finden keinen Halt: Der grüne Teil der Anzeigen ist viel kleiner |
| Anzug | Hält dich warm | Nie: Du trägst immer einen |
| Boardbag | Fängt die meisten Stöße auf dem Weg zum Strand ab | Das Brett nutzt sich unterwegs etwas ab |

Du beginnst mit dem **Funboard**, drei Finnen, einer Standard-Leash, zwei Stück Wachs und zwei Anzügen. Das Shortboard paddelt
am langsamsten und lässt sich am leichtesten unter eine Welle drücken; das Longboard ist das schnellste und das schwerste.

### Kurz oder lang

Jedes Board zeigt auf dem Wasser seine wahre Länge: vom Fish, dem kürzesten, bis zum viel längeren Longboard. Dein Surfer liegt mit den Füßen am Heck.

<img src="/shots/boards-paddling.png" alt="Die neun Boards mit je einem liegenden Surfer, vom kürzesten links bis zum Longboard rechts">

|  | Kurzes Board | Langes Board |
|---|---|---|
| Eine Welle nehmen | Du musst schneller tippen, auf einer steileren Welle | Leichter und früher |
| Eine gebrochene Welle passieren | Ein Duckdive, leicht | Ab dem Funboard ein Turtle Roll: schwer und nur unter kleineren Wellen |
| Kurven und Manöver | Schnell und weit | Träge, enger und etwas schwerer |

### Die Finnen

| Finnen | Auf einer Welle |
|---|---|
| Eine Finne | Eine ruhige Linie, dreht langsam |
| Zwei Finnen | Drehen schnell, halten in großen Wellen weniger |
| Drei Finnen | Können alles |
| Vier Finnen | Die schnellsten mit dem besten Halt, drehen etwas langsamer |

### Was nicht passt

<img src="/shots/suit-too-thin.png" alt="Die Warnungen des Bildschirms: ein zu dünner Anzug und keine Leash, bei 14 Grad Wassertemperatur">

Ein Zeichen steht in der Zeile eines Teils, das fehlt, abgenutzt ist oder für anderes Wasser gemacht ist, und der Bildschirm
sagt, was es dich kostet. Du kannst trotzdem surfen gehen, außer wenn dir kein Brett mehr bleibt. Die Zeile unten in den
anderen Reitern sagt dann *Prüfe deine Ausrüstung.*

## Für das Wasser des Tages

| Wasser | Anzug |
|---|---|
| 20º und mehr | 2/2 mm |
| 16º bis 20º | 3/2 mm |
| 13º bis 16º | 4/3 mm |
| Unter 13º | 5/4 mm |

| Wasser | Wachs |
|---|---|
| Unter 14º | Wachs für kaltes Wasser |
| 13º bis 18º | Wachs für kühles Wasser |
| 17º bis 21º | Wachs für warmes Wasser |
| 20º und mehr | Tropenwachs |

- **Anzug zu dünn**: Dir wird kalt. Deine Ausdauer läuft aus, und Ausruhen hilft nicht mehr.
- **Anzug zu dick**: Dir wird beim Paddeln warm, und jeder Zug strengt dich mehr an.
- **Falsches Wachs**: Deine Füße haben weniger Halt, je weiter das Wasser vom richtigen entfernt ist.

Im Wasser zeigt die [Komfortanzeige](../03-surf/04-gauges.md#der-komfort), in welche Richtung es geht.

## Was sich abnutzt

Der Balken eines Teils ist sein Zustand: voll, wenn es neu ist.

| Teil | Was es abnutzt | Am Ende |
|---|---|---|
| Brett | Stürze in großen Wellen und dort, wo das Wasser flach ist | Langsamer, dann gebrochen: Die Session ist vorbei |
| Finnen | Stürze, vor allem auf den Sand | Eine Finne geht verloren, dann die nächste |
| Leash | Stürze | Sie reißt, und das Brett treibt an Land |
| Wachs | Jede Session im Wasser | Aufgebraucht |
| Anzug | Die Zeit im Wasser | Lässt die Kälte durch |

In einer Session sagt eine Zeile, was mit deiner Ausrüstung passiert, und das Bild folgt: Wer sein Brett verloren hat,
schwimmt ohne es. Das Brett zeigt Form, Länge, Farbe und Material; der Anzug und die Finnen haben die Farben, die du gewählt hast.

## Das Inventar

<img src="/shots/inventory.png" alt="Das Inventar: ein Feld für jedes Teil, ein Haken auf dem, was zur nächsten Session mitkommt, der Zustand des gewählten Funboards und die Knöpfe zum Reparieren und Verkaufen (Text auf Englisch)">

Es gibt ein Feld für jedes Teil, das dir gehört; gleiche teilen sich ein Feld, mit ihrer Anzahl. Ein Haken zeigt, was zur
nächsten Session mitkommt. Drücke auf ein Feld, um zu wissen, was das Teil bringt, dann auf **Mitnehmen** oder
**Hierlassen**. Ein zweiter Druck auf das Feld tut dasselbe.

**Reparieren** bringt ein Board oder einen Anzug unter 90 % auf 90 % zurück, für die Hälfte des Preises dessen, was zurückkommt. Leash, verlorene Finne oder verbrauchtes Wachs werden nicht repariert. **Verkaufen** bringt 40 % des Preises eines Teils mal seinen Zustand; der Laden fragt zuerst. Dein letztes Board und deinen letzten Anzug kannst du nicht verkaufen.

## Der Surfshop

<img src="/shots/shop.png" alt="Der Surfshop, Regal der Boards: neun Boards mit Preisen, ein Zeichen bei denen, die dein Geld übersteigen, vier Materialien, sechs Farben und was das Board ändert (Text auf Englisch)">

1. Wähle ein Regal, dann ein Teil, sein Material und seine Farbe. Der Bildschirm sagt, was es im Wasser ändert, was es kostet
   und wie viel Geld dir bleibt.
2. Drücke auf **Kaufen**. Es wird sofort gespeichert und kommt zur nächsten Session mit, außer einem Anzug oder einem Wachs
   für anderes Wasser.

Du kannst dasselbe Teil mehrmals kaufen: Halte ein paar Stück Wachs auf Vorrat.

| Material | Bretter und Finnen |
|---|---|
| Kunststoff | Das billigste und langsamste; ein Brett nimmt am wenigsten Schaden, aber eine Finne geht leichter verloren |
| Glasfaser | Das übliche |
| Holz | Auf einer Welle etwas schneller, dreht langsamer |
| Carbonfaser | Das teuerste: schnell und wendig, und seine Finnen gehen am seltensten verloren |

Die Farbe ändert nur das Aussehen. Ein Preis mit Warnzeichen übersteigt dein Geld, das oben rechts steht: Jeder Arbeitstag bringt 80. <kbd>Esc</kbd> führt zurück zur nächsten Session.
