---
title: Surfar
description: Dirigir na onda, as manobras, as duas vistas e as maneiras como uma onda acaba.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/ride/ManoeuvreSection.java -->

# Surfar

Estás de pé, e a onda rebenta atrás de ti. Uma só regra: **fica à frente da espuma, mas não longe demais**.

<img src="/shots/ride-front.png" alt="Uma onda surfada vista de frente: a espuma vem da direita e o surfista corre para a esquerda na base da onda">

Vista de frente, a onda começa com o teu [take-off](./02-catching-a-wave.md#_3-levanta-te).

## Mantém a tua linha

| Direção | O que faz |
|---|---|
| Cima e baixo, depressa | Fazes pumping: ganhas velocidade e adiantas-te à espuma |
| Para a espuma | Abrandas, e a espuma apanha-te |
| Para longe da espuma | Nada: só o pumping te torna mais rápido |
| Cima | Sobes até ao lábio e perdes velocidade |
| Baixo | Desces a onda e ganhas velocidade |
| Nada | Manténs a altura, e a onda leva-te mesmo à frente da espuma |

Nunca andas para trás só com a direção: podes apenas abrandar. Só um **cutback** te leva de volta à espuma.

A força está no bolso, mesmo à frente da espuma. Longe, no ombro, a onda é plana: abrandas, e ela segue sem ti.

### O pumping

Muda de cima para baixo e volta cerca de duas vezes por segundo, numa boa parte da onda. Cada bom impulso ouve-se, dá
velocidade e avanço sobre a espuma, e custa um pouco de energia rápida. Faz pumping para passar uma secção que rebenta depressa,
ou para ter espaço para um cutback, e depois larga: voltas para junto da espuma. Se o fizeres o tempo todo, acabas no ombro
plano.

A velocidade ganha desvanece-se em poucos segundos. Em Arcade cada impulso custa menos, e a opção **Precisão** em Larga
torna o ritmo mais fácil. Numa onda sobre espuma, ou sobre um swell que não rebentou, não há pumping.

## As manobras

Quando a onda e a tua linha o permitem, aparecem um nome e um indicador. Carrega em <kbd>Espaço</kbd> no verde, ou deixa passar: não
acontece nada de mal. Carregar mesmo ao lado do verde custa velocidade. Muito longe do verde, cais.

<div class="shots">
<figure><img src="/shots/bottom-turn.png" alt="Um bottom turn, em baixo na onda"><figcaption><strong>Bottom turn</strong>: na base da onda, com alguma velocidade</figcaption></figure>
<figure><img src="/shots/cutback.png" alt="Um cutback, longe no ombro"><figcaption><strong>Cutback</strong>: longe no ombro, para voltar à espuma</figcaption></figure>
<figure><img src="/shots/carve.png" alt="Um carve a meio da onda, com o seu leque de água"><figcaption><strong>Carve</strong>: a meio da onda, com muita velocidade</figcaption></figure>
<figure><img src="/shots/snap.png" alt="Um snap no alto da onda, ao amanhecer"><figcaption><strong>Snap</strong>: no alto de uma onda íngreme</figcaption></figure>
</div>

O jogo nunca oferece a mesma duas vezes seguidas: muda de linha, desce e volta a subir.

Outras três abrem-se à medida que o teu [nível de surf](../02-prepare/03-character.md#o-nivel-e-a-resistencia) sobe: o **Floater**, depois o **Tubo** e depois o **Aéreo**.

As manobras desenham linhas largas que há tempo para ver. Um cutback sobe ao lábio, desce de volta para a espuma, vira e volta a sair com a onda. Uma prancha mais comprida faz linhas mais apertadas e acha-as um pouco mais difíceis. Na espuma não há nenhuma.

Cada manobra gasta **energia rápida**, o raio: o bottom turn a que menos, o aéreo a que mais. Se te sobrar pouca, a manobra faz-se,
mas mais fraca: vai menos longe e deixa-te mais lento. Quando o anel do raio fica vermelho sob uma oferta, não a podes pagar
por inteiro: deixa-a passar, a energia volta.

<img src="/shots/manoeuvre-short.png" alt="Um bottom turn proposto com o anel do raio vermelho e vazio (texto em inglês)">

## Duas vistas

Carrega em <kbd>V</kbd> durante uma onda para a veres de cima ou de frente. É a mesma onda, com as mesmas teclas: a direita é a
direita e cima é o lábio. O jogo guarda a última vista usada. Também a podes escolher nas
[opções](../01-start/02-menu-and-options.md#opcoes).

<img src="/shots/ride-above.png" alt="A mesma onda vista de cima: o surfista à frente da espuma, com o indicador de um cutback">

Na espuma, a vista de frente não mostra da onda senão a espuma.

## Como acaba uma onda

**Vai fechar!** avisa-te de que a onda vai cair de uma vez à tua frente. Aproveita o que resta, ou sai.

<img src="/shots/closing-out.png" alt="O aviso de que a onda vai fechar, por baixo do surfista, no alto da onda">

| O jogo diz | O que aconteceu |
|---|---|
| Saída limpa | Saíste por cima: no lábio, longe da espuma, larga para cima e mantém outra vez |
| A onda desfez-se | Chegou a água funda ou à margem |
| A onda seguiu sozinha | Ias devagar demais, ou longe demais no ombro |
| A onda fechou | Caiu de uma vez, contigo lá dentro |
| Apanhado pela espuma | A espuma alcançou-te: uma queda |
| Queda numa manobra | Carregaste muito cedo ou muito tarde |
| Choque com outro surfista | Foste contra o surfista que te roubou a onda: uma queda |
| A ondulação ficou fraca demais | Uma onda por rebentar: já nada empurrava |
| A ondulação ficou lenta demais | Uma onda por rebentar: abrandou demais |
| Largada antes de rebentar | Uma onda por rebentar: ia rebentar |

Depois, uma linha dá o comprimento, o tempo, a altura da onda e o número de manobras. Volta a remar para o largo, ou regressa
à areia.

Uma onda que te leva às rochas de um esporão acaba sem queda.

<img src="/shots/ride-result.png" alt="O fim de uma onda: a onda fechou, 142 m em 17 s, onda de 2,4 m, 3 manobras (texto em inglês)">
