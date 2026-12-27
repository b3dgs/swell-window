---
title: Surfear
description: Dirigirse sobre la ola, las maniobras, las dos vistas y las maneras en que acaba un ride.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/ride/ManoeuvreSection.java -->

# Surfear

Estás de pie y la ola rompe detrás de ti. Una sola regla: **ve delante de la espuma, pero no demasiado lejos**.

<img src="/shots/ride-front.png" alt="Un ride visto de frente: la espuma viene de la derecha y el surfista corre hacia la izquierda en la base de la ola">

Vista de frente, la ola empieza con tu [despegue](./02-catching-a-wave.md#_3-ponte-de-pie).

## Mantén tu línea

| Dirección | Qué hace |
|---|---|
| Arriba y abajo, rápido | Bombeas: ganas velocidad y te adelantas a la espuma |
| Hacia la espuma | Frenas, y la espuma te alcanza |
| Lejos de la espuma | Nada: solo el bombeo te hace ir más rápido |
| Arriba | Subes hasta el labio y pierdes velocidad |
| Abajo | Bajas la ola y ganas velocidad |
| Nada | Mantienes la altura, y la ola te lleva justo delante de la espuma |

Nunca vas hacia atrás con la dirección: solo puedes frenar. Solo un **cutback** te lleva de vuelta hacia la espuma.

La fuerza está en el bolsillo, justo delante de la espuma. Lejos, en el hombro, la ola es plana: pierdes velocidad y se va sin
ti.

### El bombeo

Cambia de arriba a abajo y vuelta unas dos veces por segundo, en buena parte de la ola. Cada buen empujón se oye, da
velocidad y ventaja sobre la espuma, y cuesta un poco de energía rápida. Bombea para pasar una sección que rompe rápido, o para
tener sitio para un cutback, y suelta: vuelves junto a la espuma. Si bombeas todo el tiempo, acabas en el hombro plano.

La velocidad ganada se apaga en un par de segundos. En Arcade cada empujón cuesta menos, y la opción **Precisión** en
Amplia facilita el ritmo. En un ride sobre espuma, o sobre un mar de fondo sin romper, no hay bombeo.

## Las maniobras

Cuando la ola y tu línea lo permiten, aparecen un nombre y un indicador. Pulsa <kbd>Espacio</kbd> en el verde, o déjala pasar: no
ocurre nada malo. Una pulsación justo fuera del verde cuesta velocidad. Muy lejos del verde, te caes.

<div class="shots">
<figure><img src="/shots/bottom-turn.png" alt="Un bottom turn, abajo en la ola"><figcaption><strong>Bottom turn</strong>: en la base de la ola, con algo de velocidad</figcaption></figure>
<figure><img src="/shots/cutback.png" alt="Un cutback, lejos en el hombro"><figcaption><strong>Cutback</strong>: lejos en el hombro, para volver a la espuma</figcaption></figure>
<figure><img src="/shots/carve.png" alt="Un carve en mitad de la ola, con su abanico de agua"><figcaption><strong>Carve</strong>: en mitad de la ola, con mucha velocidad</figcaption></figure>
<figure><img src="/shots/snap.png" alt="Un snap en lo alto de la ola, al amanecer"><figcaption><strong>Snap</strong>: en lo alto de una ola empinada</figcaption></figure>
</div>

El juego nunca ofrece la misma dos veces seguidas: cambia de línea, baja y vuelve a subir.

Otras tres se abren a medida que sube tu [nivel de surf](../02-prepare/03-character.md#el-nivel-y-la-resistencia): el **Floater**, luego el **Tubo** y luego el **Aéreo**.

Las maniobras dibujan líneas amplias que da tiempo a ver. Un cutback sube al labio, baja de vuelta hacia la espuma, gira y sale de nuevo con la ola. Una tabla más larga las hace más estrechas y un poco más difíciles. En la espuma no hay ninguna.

Cada maniobra gasta **energía rápida**, el rayo: el bottom turn la que menos, el aéreo la que más. Si te queda poca, la maniobra
se hace pero más débil: llega menos lejos y te deja más lento. Cuando el anillo del rayo se pone rojo bajo una oferta, no
puedes pagarla entera: déjala pasar, y la energía vuelve.

<img src="/shots/manoeuvre-short.png" alt="Un bottom turn ofrecido mientras el anillo del rayo está rojo y vacío (texto en inglés)">

## Dos vistas

Pulsa <kbd>V</kbd> durante un ride para verlo desde arriba o de frente. Es el mismo ride, con las mismas teclas: la derecha es la
derecha y arriba es el labio. El juego conserva la última vista usada. También puedes elegirla en las
[opciones](../01-start/02-menu-and-options.md#opciones).

<img src="/shots/ride-above.png" alt="El mismo ride desde arriba: el surfista delante de la espuma, con el indicador de un cutback">

En la espuma, la vista de frente no muestra de la ola más que su espuma.

## Cómo acaba un ride

**¡Se cierra!** te avisa de que la ola va a caer de golpe delante de ti. Aprovecha lo que queda, o sal.

<img src="/shots/closing-out.png" alt="El aviso de que la ola se cierra, debajo del surfista, en lo alto de la ola">

| El juego dice | Qué ha pasado |
|---|---|
| Salida limpia | Has salido por arriba: en el labio, lejos de la espuma, suelta arriba y mantenlo otra vez |
| La ola se apagó | Llegó a agua profunda o a la orilla |
| La ola siguió sola | Ibas demasiado lento, o demasiado lejos en el hombro |
| La ola se cerró | Cayó de golpe, contigo dentro |
| Atrapado por la espuma | La espuma te alcanzó: una caída |
| Caída en una maniobra | Pulsaste mucho antes o mucho después |
| Choque con otro surfista | Chocaste con el surfista que te quitó la ola: una caída |
| El oleaje perdió fuerza | Una ola sin romper: ya nada empujaba |
| El oleaje perdió velocidad | Una ola sin romper: frenó demasiado |
| Soltada antes de romper | Una ola sin romper: iba a romper |

Después, una línea da la longitud, el tiempo, la altura de la ola y el número de maniobras. Vuelve a salir remando, o
regresa a la arena.

Un ride que te lleva a las rocas de un espigón termina sin caída.

<img src="/shots/ride-result.png" alt="El final de un ride: la ola cerró, 142 m en 17 s, ola de 2,4 m, 3 maniobras (texto en inglés)">
