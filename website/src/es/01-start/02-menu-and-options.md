---
title: Menú y opciones
description: Los botones del menú, las unidades, la vista del ride, las dos dificultades y el guardado.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/QuickScreen.java, game/src/main/java/com/b3dgs/swellwindow/sound/SoundMusic.java -->

# Menú y opciones

<img src="/shots/menu.png" alt="El menú sobre la playa: Continuar, Nueva partida, Sesión rápida, Opciones, Salir">

| Botón | Qué hace |
|---|---|
| Continuar | Abre tu partida guardada en su calendario. Está gris cuando no hay ninguna |
| Nueva partida | Vuelve a empezar en el primer día. Si ya hay una partida, antes te pregunta, porque se perderá |
| Sesión rápida | Una sesión al momento, aparte de tu partida, en las condiciones que pongas |
| Opciones | El sonido, el idioma, la vista del ride, la precisión, la remada, la dificultad y las unidades |
| Salir | Cierra el juego, igual que <kbd>Esc</kbd> aquí |

## La sesión rápida

<img src="/shots/quick-session.png" alt="La sesión rápida: una línea para el momento, el cielo, la marea, el agua, la tabla, el nivel, el mar de fondo y el viento, y los botones de menú, valores por defecto, al azar e ir a surfear">

Ajusta la sesión que quieras y pulsa **Ir a surfear**. Lo primero que sale es una mañana buena, que va bien para practicar:
pulsa enseguida para jugarla.

| Línea | Opciones |
|---|---|
| Momento | Amanecer, Mañana, Tarde, Atardecer |
| Cielo | Despejado, niebla, bruma o lluvia |
| Marea | Pleamar, menguante, bajamar o creciente |
| Agua | De 12º a 22º. Viene con el traje adecuado |
| Tabla | Cualquiera de las nueve |
| Nivel | 10, 30, 50 o 70%: cada habilidad a ese nivel; desde el 50%, se pueden intentar todas las maniobras |
| Oleaje | Su altura, su periodo y su dirección |
| Viento | Su fuerza y su dirección |

**Al azar** sortea todas las líneas, siempre con olas a tu alcance. **Por defecto** vuelve a lo primero. Cuando tu oleaje
rompería más afuera de donde puedes llegar, una línea roja lo dice: baja la altura o elige una marea más alta.

La sesión rápida no cuenta en ninguna partida: ni diario, ni dinero, ni cansancio al día siguiente. Lo que elijas se queda
hasta que cierres el juego.

Nada se aprende en una sesión rápida: tus habilidades no cambian.

## Opciones

<img src="/shots/options.png" alt="Las opciones en dos columnas: sonido, idioma, vista del ride, precisión y remada, y luego dificultad, viento, alturas, temperaturas y un ejemplo (texto en inglés)">

| Línea | Valores |
|---|---|
| Sonido | 100, 75, 50, 25 %, Apagado |
| Idioma | La del sistema, y luego English, Français, Español, Deutsch, Português, Italiano |
| Vista del ride | Desde arriba, De frente |
| Precisión | Normal, Amplia, Amplia, pato automático |
| Remada | Pulsar, Mantener |
| Dificultad | Arcade, Real |
| Viento | Nudos, km/h, Beaufort |
| Alturas | Metros, Pies |
| Temperaturas | Celsius, Fahrenheit |

El primer valor de cada línea es el del principio. Una línea de abajo muestra un ejemplo en tus unidades. Tus elecciones se conservan de una vez para otra.

**Sonido** ajusta todo lo que oyes: la música del menú y de las pantallas, y los sonidos de la playa. La música se para cuando empieza una sesión: en la playa y en el agua, pausa incluida, solo oyes el lugar. Vuelve con el resumen de la sesión.

Con **Amplia**, la parte verde de los indicadores es el doble de ancha y el cursor va más despacio para ponerte de pie y para las maniobras. **Amplia, pato automático** añade que pasas bajo una ola rota sin pulsar, no tan bien como con una buena pulsación; una ola demasiado fuerte sigue pidiendo tu pulsación para soltar la tabla. Con **Mantener**, dejas pulsada la tecla de remar en vez de pulsar muchas veces.

## Arcade o Real

Las olas, el tiempo y el ritmo de los indicadores son los mismos. Lo que cambia es tu cuerpo:

| | Arcade | Real |
|---|---|---|
| Remada y esprint | Más rápidos | Más lentos |
| Resistencia, energía rápida y aliento | Gastan menos, vuelven antes | Gastan más, vuelven más despacio |

Un jugador nuevo empieza en Arcade. La elección cuenta desde el principio de la siguiente sesión, y el diario recuerda
cuál jugaste.

## El guardado

Hay una sola partida en curso, que se guarda sola: tras una sesión, un cambio de día o de equipo, o unas vacaciones. No hay
botón de guardar. Una sesión a medias no se guarda: si cierras el juego en mitad de ella, vuelves al calendario del mismo
día, antes de empezarla.
