---
title: Equipamento
description: "A prancha, as suas quilhas, o leash, o wax, o fato e a capa: o que levar, o que se gasta, o inventário e a loja de surf."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/InventoryScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java, game/src/main/java/com/b3dgs/swellwindow/gear/GearTuning.java -->

# Equipamento

O separador **Equipamento** tem três folhas: o que levas para a **Próxima sessão**, o **Inventário** de tudo o que tens e a
**Loja de surf**.

## O que levas

<img src="/shots/equipment.png" alt="A folha da próxima sessão: uma linha para a prancha, as quilhas, o leash, o wax, o fato e a capa, o que a prancha muda, e que tudo serve para a água">

Cada linha é uma escolha entre o que tens: as setas passam de uma peça para a seguinte. O que escolhes fica de uma sessão para
a outra. À direita, o ecrã diz o que a peça muda na água: *remada x1,18* é mais rápido do que *x1,00*.

| Peça | O que faz | Sem ela |
|---|---|---|
| Prancha | Rema e curva mais ou menos, e afunda-se mais ou menos facilmente sob uma onda | Não há sessão |
| Quilhas | Seguram a prancha na onda e fazem-na curvar | A prancha mal segura a sua linha |
| Leash | Mantém a prancha contigo quando cais | Cada queda leva a prancha para a praia: nada para a recuperar |
| Wax | Mantém os teus pés na prancha | Os teus pés não agarram: a parte verde dos indicadores é muito mais pequena |
| Fato | Mantém-te quente | Nunca: levas sempre um |
| Capa | Fica com quase todas as pancadas do caminho até à praia | A prancha gasta-se um pouco no caminho |

Começas com a **Funboard**, três quilhas, um leash normal, duas barras de wax e dois fatos. A Shortboard é a prancha mais lenta
a remar e a mais fácil de afundar sob uma onda; a Longboard é a mais rápida e a mais difícil.

### Curta ou comprida

Cada prancha mostra o seu comprimento real na água: da Fish, a mais curta, à Longboard, muito mais comprida. O teu surfista deita-se com os pés na cauda.

<img src="/shots/boards-paddling.png" alt="As nove pranchas com um surfista deitado em cada uma, da mais curta à esquerda à longboard à direita">

|  | Prancha curta | Prancha comprida |
|---|---|---|
| Apanhar uma onda | Tens de carregar mais depressa, numa onda mais inclinada | Mais fácil e mais cedo |
| Passar uma onda rebentada | Um bico de pato, fácil | A partir da funboard, uma tartaruga: difícil e só sob ondas mais pequenas |
| Curvas e manobras | Rápidas e largas | Lentas, mais apertadas e um pouco mais difíceis |

### As quilhas

| Quilhas | Numa onda |
|---|---|
| Uma quilha | Uma linha estável, lenta a curvar |
| Duas quilhas | Curvam depressa, seguram menos em ondas grandes |
| Três quilhas | Fazem tudo |
| Quatro quilhas | As mais rápidas e as que mais seguram, um pouco mais lentas a curvar |

### O que não serve

<img src="/shots/suit-too-thin.png" alt="Os avisos do ecrã: um fato demasiado fino e sem leash, para uma água a 14 graus">

Um sinal aparece na linha de uma peça que falta, que está gasta ou que é feita para outra água, e o ecrã diz o que isso te
custa. Podes ir surfar na mesma, a não ser que não tenhas nenhuma prancha. A linha em baixo dos outros separadores diz então
*Verifica o teu equipamento.*

## Para a água do dia

| Água | Fato |
|---|---|
| 20º ou mais | 2/2 mm |
| De 16º a 20º | 3/2 mm |
| De 13º a 16º | 4/3 mm |
| Menos de 13º | 5/4 mm |

| Água | Wax |
|---|---|
| Menos de 14º | Wax de água fria |
| De 13º a 18º | Wax de água fresca |
| De 17º a 21º | Wax de água morna |
| 20º ou mais | Wax tropical |

- **Fato demasiado fino**: ficas com frio. A tua resistência esvazia-se e descansar deixa de ajudar.
- **Fato demasiado grosso**: ficas com calor ao remar e cada braçada cansa-te mais.
- **Wax errado**: os teus pés agarram menos, quanto mais longe a água estiver da certa.

Na água, o [indicador de conforto](../03-surf/04-gauges.md#o-conforto) mostra para que lado estás a ir.

## O que se gasta

A barra de uma peça é o seu estado: cheia quando é nova.

| Peça | O que a gasta | No fim |
|---|---|---|
| Prancha | As quedas em ondas grandes e onde há pouca água | Mais lenta, depois partida: a sessão acabou |
| Quilhas | As quedas, sobretudo na areia | Perde-se uma quilha, depois outra |
| Leash | As quedas | Parte-se, e a prancha vai para a praia |
| Wax | Cada sessão na água | Acaba-se |
| Fato | O tempo na água | Deixa passar o frio |

Numa sessão, uma linha diz o que acontece ao teu equipamento, e a imagem acompanha: um surfista que perdeu a prancha nada sem
ela. A prancha mostra a forma, o comprimento, a cor e o material; o fato e as quilhas têm as cores que escolheste.

## O inventário

<img src="/shots/inventory.png" alt="O inventário: uma casa por peça, um visto no que vai para a próxima sessão, o estado da soft top escolhida e os botões de reparar e vender (texto em inglês)">

Há uma caixa para cada peça que tens; as iguais partilham uma caixa, com o seu número. Um visto marca o que vai para a próxima
sessão. Carrega numa caixa para saber o que a peça vale, depois em **Levar** ou **Deixar**. Carregar outra vez na caixa faz o
mesmo.

**Reparar** repõe nos 90% uma prancha ou um fato abaixo dos 90%, por metade do preço do que é recuperado. O leash, uma quilha perdida ou a cera gasta não se reparam. **Vender** paga 40% do preço de uma peça, multiplicado pelo seu estado; a loja pergunta primeiro. Não podes vender a tua última prancha nem o teu último fato.

## A loja de surf

<img src="/shots/shop.png" alt="A loja, prateleira das pranchas: nove pranchas com os preços, um sinal nas que passam o teu dinheiro, quatro materiais, seis cores e o que a prancha muda (texto em inglês)">

1. Escolhe uma secção, depois uma peça, o seu material e a sua cor. O ecrã diz o que muda na água, o seu preço e o dinheiro com
   que ficas.
2. Carrega em **Comprar**. Fica logo guardada e vai para a tua próxima sessão, a não ser um fato ou um wax para outra água.

Podes comprar a mesma peça várias vezes: guarda algumas barras de wax de reserva.

| Material | Pranchas e quilhas |
|---|---|
| Plástico | O mais barato e o mais lento; uma prancha estraga-se menos, mas uma quilha perde-se mais facilmente |
| Fibra de vidro | O habitual |
| Madeira | Um pouco mais rápida numa onda, mais lenta a curvar |
| Fibra de carbono | O mais caro: rápido e ágil, e as suas quilhas são as mais difíceis de perder |

A cor só muda o aspeto. Um preço com um sinal de aviso passa o teu dinheiro, que está em cima à direita: cada dia de trabalho paga 80. <kbd>Esc</kbd> volta à próxima sessão.
