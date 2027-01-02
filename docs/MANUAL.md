# Nexus • Manual do jogador • Dev.30 teste


## Aviso da prévia Dev.30-test.1 (02/01/2027)

Relatos conhecidos: racks modulares não se formam ou não se unem visualmente, porta de vidro não fecha, bandejas traseiras em módulo isolado, falta de interface dedicada. No estado atual, a formação requer um controlador server_rack/storage_rack no alto à esquerda visto de frente e 3/5 módulos compatíveis drive/storage_shelf/compute_shelf, mesma direção e dono; compute_shelf não forma storage. Esta é a regra implementada atual, **não** a solução final esperada pelo usuário. Não utilizar em mundos importantes. Livro e GUIs serão revisados, conforme [feedback e referências](evidencias/interfaces/feedback-dev30-test1.md).



## GAB-10 — Visual frontal (prévia)

A frente volta ao padrão de bandejas finas e alinhadas. Cada módulo de CPU, RAM ou GPU ocupa uma posição completa; as linhas inferiores dessa peça são ventilação/serviço, não slots independentes. As posições de armazenamento continuam com até oito SSDs. NIC e fontes são acessadas atrás, como antes. Aprovado visualmente pelo usuário em 02/01/2027.

## GAB-09 - Mapa das conexões (prévia em validação)

No gabinete 2×2 ou 2×3, DATA (verde-água) está nas duas tomadas superiores e nas duas tomadas traseiras da primeira fileira. Na segunda fileira traseira, use os dutos duplos PG25, azul/cobre, ou acople um dissipador/chiller local a uma tomada disponível. LINK (roxo) e FE (amarelo) ficam abaixo do compacto, ou atrás da terceira fileira do alto. Reserve passagem no piso para o compacto. A NIC acessa-se atrás na parte superior do controlador e as fontes nos dois compartimentos inferiores traseiros. Clique com mão vazia atrás para ver o painel, Shift e mão vazia para retirar a peça compatível. A formação incompleta desativa portas externas. Cabos antigos em faces que não têm tomada precisam ser reposicionados. Se desmontar um gabinete, desconecte também as linhas LINK/FE; as bandejas CPU/RAM/GPU soltas mantêm o acesso pela frente para recuperação dos componentes.

## GAB-08B - Quatro ou seis posições intercambiáveis

Monte um gabinete 2×2 ou 2×3, com controlador no alto à esquerda. Abra o vidro com Shift e mão vazia na frente. Qualquer posição aceita oito SSDs ou uma CPU, RAM ou GPU de qualquer nível; CPU e RAM em duas posições são obrigatórias, GPU opcional. As fontes e a NIC ficam atrás. O controlador pode armazenar SSDs e executar sua fila simultaneamente. Use a mão vazia atrás para consultar o diagnóstico e recuperar peças da configuração antiga que não couberam na nova montagem. Conclua/cancele os pedidos antes de retirar hardware; insira componentes faltantes em posições vazias. Configurações repetidas somam recursos. O mapa físico DATA/LINK/FE está definido na seção GAB-09.

## Histórico das revisões GAB-04 a GAB-08A

Os registros abaixo são históricos, não instruções da versão de teste atual. Use GAB-08B, GAB-09 e GAB-10 para a montagem e acesso físico.

### GAB-08A - Configuração de bandejas modulares (prévia)

Em um gabinete de processamento completo, abra as portas com Shift e mão vazia. Em cada bandeja drive, storage_shelf ou compute_shelf, instale até oito SSDs, **ou** um componente CPU, RAM ou GPU de qualquer nível; retire os SSDs antes de instalar hardware. Para retirar o módulo, use Shift e mão vazia na frente, sem pedidos ativos. O controlador ainda mantém suas três posições antigas, além de NIC e duas fontes na traseira. Não é o design final. A fila adicional histórica de compute_shelf ainda existe, apenas quando não há SSDs na bandeja; será retirada na revisão seguinte.

### GAB-08 - Aviso de desenvolvimento

A configuração totalmente intercambiável das quatro/seis posições frontais ainda não está disponível. A tentativa de implementação foi interrompida e o código voltou ao estado GAB-07 abaixo. As capacidades futuras de 16/32 SSDs (CPU e RAM mínimos) ou 8/24 SSDs (com GPU adicional) são metas do próximo modelo, não instruções da versão atual. Não use o patch de retomada como atualização jogável.

### GAB-07 - Instalação traseira de NIC e fontes (prévia)

Clique na traseira do controlador do gabinete com uma NIC no terço superior, uma fonte no terço intermediário ou uma segunda fonte no terço inferior. Cada compartimento aceita a sua peça; use Shift e mão vazia no respectivo compartimento para retirar. Não é necessário abrir as portas frontais para instalar hardware traseiro. Conclua ou cancele pedidos antes de retirar componentes. É permitido instalar uma peça faltante em compartimento vazio para recuperar um rack com pedido ativo. Verifique consumo/energia no painel. Nesta etapa os slots CPU/RAM/GPU do controlador ainda não foram convertidos para a posição frontal intercambiável; conexões DATA/LINK/FE também continuam em revisão.

### GAB-06 - Bandejas de expansão configuráveis (prévias)

Abra as duas folhas do gabinete completo com Shift e clique com a mão vazia. Na frente de uma bandeja de processamento (compute_shelf), use uma CPU, RAM ou GPU de qualquer nível para instalar uma peça. Repita o tipo em outras bandejas se quiser; use Shift e mão vazia na bandeja para retirar. Conclua ou cancele os pedidos ativos antes de alterar a configuração. Os níveis são somados no servidor, mas a NIC, as fontes, a energia e a refrigeração limitam o funcionamento. Nesta prévia existem ainda os compartimentos fixos do controlador; as quatro ou seis posições totalmente intercambiáveis e o acesso traseiro são o objetivo da próxima revisão, não uma configuração já disponível.

### GAB-05 - Posição das tomadas PG25

Na prévia em desenvolvimento, conecte o duto duplo atrás da segunda fileira do gabinete completo, tanto 2×2 quanto 2×3. Cada uma das duas tomadas transmite ida e retorno: pode utilizar qualquer uma ou prolongar o ramal pela outra. A proximidade de dois gabinetes não substitui a ligação física. Se o gabinete for desmontado, suas tomadas deixam de aceitar PG25. As tomadas DATA, LINK e FE ainda serão reposicionadas na próxima revisão.

### GAB-04 - Duas fontes (prévia de desenvolvimento)

A capacidade interna das fontes instaladas soma-se. Uma fonte de 48 FE/t e outra de 48 FE/t suportam até 96 FE/t de carga interna; o gabinete ainda precisa receber FE externamente. O painel da prévia indica consumo/capacidade e as duas fontes. Se restar potência insuficiente, o rack desliga. A posição definitiva dos compartimentos traseiros e conexões ainda será implementada; os controles atuais são temporários.

## TER-24 - Conexões térmicas traseiras

O duto duplo PG25 é uma única peça que transporta ida fria (azul) e retorno quente (laranja). Encaixe-o diretamente na tomada dupla em relevo atrás da torre e em uma das duas tomadas térmicas atrás da segunda fileira do gabinete completo. Não é necessário colocar dois tubos separados. Verde: reposição de PG25; amarelo: energia FE. As abraçadeiras e os cotovelos escuros fazem parte do modelo do duto; não exigem itens adicionais. O encaixe é visual, sem mudança nas regras de conexão.

## TER-22 - Torres PG25 em V (prévia)

A torre usa três tamanhos fixos. Recebe PG25 morno produzido pelo misturador e FE pelas respectivas conexões traseiras. O duto novo representa ida de PG25 frio e retorno quente; não utilize o tubo refrigerante antigo. Só o conector verde aceita reposição. A face frontal do controlador abre o painel com mão vazia.

| Variante | L × P × A | Vazão nominal experimental | Capacidade por estágio | Reserva elétrica |
|---|---|---:|---:|---:|
| Pequena | 3 × 2 × 2 | 2.500 mB/s | 16.000 mB | 120.000 FE |
| Média | 4 × 5 × 4 | 7.500 mB/s | 22.500 mB | 360.000 FE |
| Grande | 5 × 9 × 8 | 17.500 mB/s | 52.500 mB | 840.000 FE |

A autonomia de aproximadamente 30 segundos se refere a FE no regime nominal, com reposição de PG25 disponível; não à duração de refrigerante. O tanque de reposição separado tem 16.000 mB. O painel acompanha quente, morno, frio e circulação efetiva. Os modos limitam a vazão de cada etapa. Se faltar conexão não há circulação, mas as etapas internas podem preparar PG25 frio; se pausada, sem FE ou incompleta, não opera.

A revisão visual TER-23 usa malha 3D contínua, com quatro, seis e oito ventoinhas conforme o porte. As três tomadas e a montagem abaixo são as mesmas. A colisão por célula ainda não acompanha todas as inclinações do modelo.

### Montagem por camadas

Todas as peças devem ter o mesmo dono e estar voltadas para a mesma frente. Nas grades, a primeira linha é a frente e a última a traseira; colunas da esquerda para a direita vistas de trás. A camada 0 é a base. Legenda: C = carcaça, P = controlador do porte, R = reposição (verde), U = duto duplo, E = energia (amarela), . = espaço vazio obrigatório. As três tomadas ficam na camada 0, acessíveis pela traseira. Use o guia 3D do jogo para conferir a montagem.

**Pequena**

```text
Camada 0
CCC
RUE

Camada 1
CPC
CCC

```

**Média**

```text
Camada 0
CCCC
CC.C
CC.C
CCCC
RUCE

Camada 1
.PC.
.CC.
.CC.
.CC.
.CC.

Camada 2
CCCC
C..C
C..C
C..C
CCCC

Camada 3
CCCC
CCCC
CCCC
CCCC
CCCC

```

**Grande**

```text
Camada 0
CCCCC
C.C.C
C.C.C
CCCCC
C.C.C
C.C.C
CCCCC
C.C.C
RCUCE

Camada 1
.CPC.
.C.C.
.C.C.
.C.C.
.C.C.
.C.C.
.C.C.
.C.C.
.CCC.

Camada 2
.CCC.
.C.C.
.C.C.
.C.C.
.C.C.
.C.C.
.C.C.
.C.C.
.CCC.

Camada 3
.CCC.
.C.C.
.C.C.
.C.C.
.C.C.
.C.C.
.C.C.
.C.C.
.CCC.

Camada 4
CCCCC
C...C
C...C
C...C
C...C
C...C
C...C
C...C
CCCCC

Camada 5
CCCCC
C...C
C...C
C...C
C...C
C...C
C...C
C...C
CCCCC

Camada 6
CCCCC
C...C
C...C
C...C
C...C
C...C
C...C
C...C
CCCCC

Camada 7
CCCCC
CCCCC
CCCCC
CCCCC
CCCCC
CCCCC
CCCCC
CCCCC
CCCCC

```

## TER-18 — Misturador PG25 V8 (prévia local, design aprovado)

Monte 3 blocos de largura por 2 de profundidade e 2 de altura, todos orientados para a mesma frente. Use sete carcaças, um controlador no centro superior frontal e quatro portas na traseira:

| Vista pela frente | Esquerda | Centro | Direita |
| --- | --- | --- | --- |
| Traseira superior | Carcaça | Entrada FE amarela | Carcaça |
| Traseira inferior | Entrada água azul | Saída PG25 verde | Entrada concentrado roxa |

A frente tem cinco carcaças e o controlador. Conecte fluidos/FE às faces traseiras respectivas; abra o painel com mão vazia pela frente. 750 mB de água tratada + 250 mB concentrado + 4.000 FE produzem 1.000 mB de PG25. Se a máquina estiver incompleta, as portas e produção ficam bloqueadas; recomponha a estrutura sem quebrar o controlador para preservar os saldos. A pausa mantém o progresso e o estoque. O modo Auto tenta sete lotes/s (parâmetro experimental). A Dev.29 estável não contém essa máquina.

Design e painel aprovados pelo jogador em 01/01/2027. Torre em V e circuito integrados posteriormente (TER-22 a TER-24).

## LIV-30 • Livro visual e prévia V8

Abra a etapa 13 e escolha **Projeto V8**. Selecione a máquina e use Frente e Traseira. Versão jogável retorna ao exemplo legado. As imagens da V8 são estudos. As torres em V e o misturador PG25 agora têm montagem funcional na prévia atual; o modo conceitual é apenas uma visualização.

| Etapa | Operação prevista |
|---|---|
| Desmineralizador | Água comum → água tratada |
| Misturador de concentrado | Água tratada + açúcar, slime e redstone → concentrado |
| [Misturador de PG25](evidencias/livro/book-mixer.png) | 750 mB tratados + 250 mB de concentrado → 1.000 mB de PG25 morno |
| [Torre em V](evidencias/livro/book-cooler.png) | Radiador converte retorno quente em morno. O compressor converte morno em frio. A reposição entra no estágio morno |
| Racks | Recebem frio pelo duto duplo. O retorno é quente. A perda de 40% aplica-se uma vez à circulação efetiva |

Use Ctrl+F e digite parte do nome ou o ID. Role os resultados e pressione Enter para abrir o primeiro visível. Em **Exemplo**, use as setas para revisar uma etapa, Girar para ver outro lado e Continuar para retomar. Clique com o botão direito para voltar. Consulte [rack](evidencias/livro/book-scene-1.png), [RAM](evidencias/livro/book-scene-7.png) e [SSD](evidencias/livro/book-scene-8.png). As cenas usam os valores da implementação atual, inclusive RAM por etapas. A conversão futura em recursos continua pendente.

## UI-17 • Padrão térmico V8 em desenvolvimento

O desmineralizador, o misturador e a torre compartilham tanques graduados, FE âmbar, modos, botão de energia e gráfico dos últimos 48 segundos de tela aberta. O gráfico registra mB/s por amostra. O número abaixo de cada ingrediente agora é o estoque. Passe o mouse para consultar o custo. O botão Fluxo da torre continua em leitura. 35 GameTests e três cenas NEXUS_PANEL_TEST aprovados. Capturas em docs/evidencias/hud. Outras famílias de máquinas ainda exigem revisão.

## TER-16 • Painéis após Dev.29, em desenvolvimento

Com a mão vazia, clique no controlador da torre, no desmineralizador ou no misturador. O painel genérico interceptava essa ação. Corrigimos a rota em Device.use e passamos a testar por ela. A barra indica a fração do próximo lote e a pausa conserva essa fração ao salvar. Na primeira revisão, os ícones mostravam estoque e custo juntos. UI-17 substitui essa indicação. Os 35 GameTests passaram, incluindo thermalModes. NEXUS_PANEL_TEST passou nos três painéis ativos, verificou os limites de acesso, a torre formada e a sincronização. Falta reconexão real com dois clientes. A revisão do livro está registrada em LIV-30. A main continua na Dev.29.

## Produza seu primeiro balde de PG25

1. Alimente o desmineralizador com 1.000 mB de água e 2.000 FE. Retire 1.000 mB tratados. Um balde corresponde a 1.000 mB. Divida a água com tubulação ou tanques que aceitem volumes menores.
2. No misturador coloque 250 mB tratados, quatro açúcares, uma bola de slime e uma redstone. Com 1.000 FE saem 250 mB de concentrado. Para recuperar os sólidos restantes use Shift e mão vazia.
3. Monte o misturador PG25 V8 de 3×2×2 conforme o exemplo nativo do livro. Use as entradas físicas traseiras de água tratada e concentrado, a alimentação FE e a saída PG25. Para 1.000 mB de PG25, forneça 750 mB tratados, 250 mB de concentrado e 4.000 FE. Total da cadeia: 7.000 FE por balde. Para transferir só com baldes inteiros, multiplique tudo por quatro.
4. Clique com a mão vazia para abrir a máquina. Confira FE, tanques e modos; pausar interrompe a produção, não a movimentação externa de fluidos.
5. Escolha o tamanho fixo da torre de refrigeração de acordo com a carga: compacta 3×2×2, intermediária 4×5×4 ou máxima 5×9×8. O circuito usa duto duplo, ida fria e retorno quente. A reserva aproximada de 30 segundos refere-se apenas à energia em carga nominal.

**Se parar**, confira a montagem, insumos, FE e espaço da saída. Consulte Mistura de PG25 e Torres PG25 no livro. As capturas abaixo são históricas da Dev.29, não representam o layout final V8.

[Ver painel](evidencias/29/thermal-production.png) · [Ver circuito](evidencias/29/thermal-loop.png) · [Ver livro](evidencias/29/thermal-guide.png)


[GUIA-AUTOCRAFT](#ref-docs-guia-autocraft) · [Nexus-06-Guia](#ref-docs-nexus-06-guia)


<a id="ref-docs-guia-autocraft"></a>

# Autocraft do Nexus • Guia do jogador

[Próxima arquitetura aprovada](ENGENHARIA.md#ref-docs-gabinete-modular) • NIC e fontes terão compartimentos traseiros. Os valores e instruções deste guia descrevem a Dev.28.

Referência atualizada para a Dev.30 de teste; valores de balanceamento são experimentais. No livro do jogo, abra **Comparar níveis** no canto superior esquerdo. Use Anterior e Próxima para percorrer sete páginas. Este documento traz as tabelas completas e exemplos adicionais.

## Primeiro pedido em cinco minutos

O servidor organiza o trabalho. O provedor guarda o modo de fazer. O Fabricator executa receitas de bancada. O Drive guarda os materiais e recebe o resultado. O terminal é onde você dá a ordem.

```text
Gerador → Controlador compacto ── rede de dados ── Terminal
                                      ├── Drive com SSD
                                      ├── Mini Rack com servidor Basic
                                      └── Provedor │ Fabricator
                                                   ↑
                                           contato direto
```

1. Instale o controlador compacto, alimente-o e ligue o Drive, o terminal, o Mini Rack e o provedor na mesma rede. Confira os canais no analisador. Um cabo de cobre pode ficar pequeno para todos os equipamentos no mesmo ramal.
2. Coloque um SSD vazio no Drive. Instale o Servidor de cálculo Basic no Mini Rack 6U com o item na mão. Encoste um Fabricator Basic diretamente no provedor. Se usar o modelo de face, monte-o sobre o Fabricator e ligue o cabo atrás.
3. Guarde um tronco de carvalho e tenha dois padrões em branco. Abra Padrões. Ensine a receita de um tronco para quatro tábuas. Salve no provedor. Depois ensine duas tábuas na vertical para quatro gravetos. Salve o segundo padrão. Escolha as receitas que aceitam os materiais disponíveis.
4. No terminal, solicite quatro gravetos. Acompanhe a aba Fila. A rede planeja primeiro as tábuas, depois os gravetos. Com um Fabricator, são duas oportunidades de execução sucessivas.
5. Confira o saldo no Drive. Partindo apenas daquele tronco, devem restar quatro gravetos e duas tábuas. Se já havia tábuas suficientes, a rede pode consumi-las e preservar o tronco.

**Padrão e pedido são coisas diferentes.** Você ensina a receita uma vez. Depois pode pedir o produto várias vezes sem gastar outro padrão. A rede usa as receitas aprendidas para produzir intermediários. Descobrir que faltam tábuas não grava uma receita nova automaticamente.

## O que instalar e por quê

| Componente | Função e interação |
|---|---|
| Terminal geral ou de face | Consulta o estoque, abre Padrões e Fila e recebe pedidos. A grade de craft manual é separada. |
| Terminal de padrões | Edita a receita e escolhe o provedor. Use a transferência do visualizador compatível com a tela aberta ou monte a grade. Confira a saída antes de gravar. |
| Padrão em branco | É consumido ao gravar uma receita nova. A busca tenta primeiro o slot do terminal, depois os SSDs e por fim o inventário do jogador. |
| Padrão codificado | Representa uma receita já gravada. Para alterá-la na rede, abra o provedor na aba Padrões. Evite substituir a receita enquanto houver pedido dependente dela. |
| Provedor Basic em bloco | Guarda padrões e atende máquinas vizinhas por vários lados. A máquina precisa tocar o provedor. |
| Provedor de face | Atende só o alvo da frente. Entrada de cabo atrás. Útil para isolar duas máquinas próximas. |
| Fabricator Basic | Executa receitas internas como bancada, corte e transformação de ferraria compatível. Cada unidade só pode executar uma etapa a cada dez ticks. |
| Máquina externa | Faz seu próprio processamento e pode exigir energia, combustível, fluido ou químico. A rede envia insumos e aguarda os produtos configurados. |
| Drive e SSD | O Drive dá acesso a oito discos. O SSD guarda recursos. Reserve espaço de saída e tipos livres para intermediários, inclusive variantes com componentes diferentes. |
| SSD de fluido e SSD químico | Guardam recursos em discos separados. Use o tipo correspondente ao ingrediente registrado no padrão. |
| Mini Rack 6U | Com o servidor Basic instalado, ocupa dois canais e fornece uma fila de 256 etapas com uma via. É o começo mais simples. |
| Servidor de cálculo Basic | Módulo que ativa o Mini Rack. Um Mini Rack vazio não recebe pedidos. |
| Rack modular | Em gabinete completo, controla a rede e oferece sua própria fila. Instale CPU, RAM, NIC e fonte. A GPU é opcional. |
| Bandeja de processamento | Recebe módulos CPU/RAM/GPU e contribui para os recursos do gabinete formado. Uma fila nova pertence ao controlador; fila própria da bandeja é apenas legado. |
| Controlador compacto | Fornece controle de rede inicial. A fila de cálculo vem do Mini Rack ou de outro executor. O rack completo substitui o controlador compacto. |
| Cabos e switch DATA | Levam a rede aos dispositivos. O limite de um trecho pode impedir que o Fabricator entre na rede. Um switch distribui a capacidade recebida. |
| Central LINK | Agrupa até quatro racks. Cada rack conserva sua fila e seus limites. A central não combina a memória de quatro racks em um pedido gigante. |
| Analisador e módulo inteligente | Verifique a ocupação de canais e procure trechos saturados antes de trocar processadores. |

## Montagem do rack modular

Alinhe as frentes. Visto de frente, use o canto superior esquerdo para o rack. Complete duas colunas com duas ou três fileiras. Use Shift e mão vazia na frente para abrir o vidro. Instale as peças e confira o painel. Para fechar, mire na porta aberta ou na dobradiça.

Exemplos no gabinete alto, com um único controlador e fila (cada posição de SSD admite oito discos):

```text
Mais armazenamento       Mais vias de bancada
┌────────┬────────┐      ┌────────┬────────┐
│ CPU    │ RAM    │      │ CPU    │ RAM    │
├────────┼────────┤      ├────────┼────────┤
│ SSD    │ SSD    │      │ GPU    │ CPU    │
├────────┼────────┤      ├────────┼────────┤
│ SSD    │ SSD    │      │ SSD    │ SSD    │
└────────┴────────┘      └────────┴────────┘
32 SSDs e 1 fila          16 SSDs e 1 fila
```

O gabinete compacto 2×2 aceita 16 SSDs com CPU e RAM, ou 8 com GPU também. No alto 2×3 são 32 ou 24, respectivamente. Qualquer posição aceita uma bandeja, inclusive o controlador; as fontes e a NIC não ocupam essas posições. Para pedidos independentes, instale outro servidor. Repetir módulos somará seus recursos, não criará outra fila.

### Peças internas

- **CPU** determina o teto de canais e o máximo de vias de bancada por ciclo. Uma CPU melhor sozinha não cria vias adicionais se a GPU estiver ausente.
- **RAM** define quantas execuções cabem no plano completo de um pedido, incluindo intermediários. Cada nível acrescenta 256 etapas. Os GB são a identificação do item. Não são memória real do computador do jogador.
- **GPU** libera uma via adicional por nível, limitada pela CPU. Sem GPU há uma via. Cada via precisa de um Fabricator diferente, livre e alcançável pelo provedor da receita.
- **NIC** limita cada uma das quatro portas DATA. O teto do rack é o menor valor entre capacidade da CPU e soma das portas. Cabos e rotas podem reduzir o uso real.
- **Fonte** limita a potência interna admitida. Alimente o rack com FE. A fonte instalada não produz energia.
- **Refrigeração** remove calor. Sem refrigeração o rack não inicia. Se atingir 90 °C, a proteção térmica desarma. A trava é liberada ao esfriar até 55 °C, desde que as demais condições de funcionamento sejam atendidas.

### Comparação dos seis níveis

Uma **via** é a capacidade de executar uma etapa de bancada por janela de dez ticks. Um **pedido** possui sua própria sequência de etapas. Um rack com seis vias continua recebendo um pedido por vez. Para outro pedido independente, use outro executor.

| Nível | CPU • vias máximas | CPU • canais | RAM • capacidade do plano | GPU • vias com CPU VI | NIC • canais por porta × 4 | Fonte • FE/t internos |
|---|---:|---:|---|---:|---|---:|
| I Basic | 1 | 16 | 1 GB • 256 etapas | 2 | 16 × 4 = 64 | 48 |
| II Advanced | 2 | 64 | 4 GB • 512 etapas | 3 | 32 × 4 = 128 | 96 |
| III Elite | 3 | 128 | 16 GB • 768 etapas | 4 | 64 × 4 = 256 | 192 |
| IV Ultimate | 4 | 256 | 64 GB • 1.024 etapas | 5 | 128 × 4 = 512 | 384 |
| V Quantum | 5 | 1.024 | 128 GB • 1.280 etapas | 6 | 256 × 4 = 1.024 | 768 |
| VI Singularity | 6 | 2.048 | 256 GB • 1.536 etapas | 6 | 512 × 4 = 2.048 | 1.536 |

Leia a coluna de GPU mantendo a CPU VI fixa. Por exemplo, a GPU Basic libera uma via adicional, mas a CPU Basic limita o total a uma. O provedor usa os cartões da tabela abaixo em qualquer um dos seis níveis.

### Quantas vias a combinação libera?

| CPU ↓ / GPU → | Sem GPU | I | II | III | IV | V | VI |
|---|---:|---:|---:|---:|---:|---:|---:|
| I | 1 | 1 | 1 | 1 | 1 | 1 | 1 |
| II | 1 | 2 | 2 | 2 | 2 | 2 | 2 |
| III | 1 | 2 | 3 | 3 | 3 | 3 | 3 |
| IV | 1 | 2 | 3 | 4 | 4 | 4 | 4 |
| V | 1 | 2 | 3 | 4 | 5 | 5 | 5 |
| VI | 1 | 2 | 3 | 4 | 5 | 6 | 6 |

Para um módulo de cada tipo, o valor é o menor entre o nível da CPU e o nível da GPU mais um. Se repetir módulos, use a soma dos níveis de CPU e a soma dos níveis de GPU mais um. A RAM soma 256 etapas por nível; os canais de CPU somam até 2.048 e continuam limitados às quatro portas da NIC única. Cada via exige um Fabricator livre e um provedor capaz de enviar a etapa. A 20 ticks/s, uma via permite até duas execuções de bancada por segundo. Seis vias permitem até doze. A produção em itens depende do rendimento da receita.

### A RAM guarda blocos?

O SSD guarda blocos e itens. A RAM determina o número de execuções que o servidor consegue incluir no plano de um pedido. Cada vez que uma receita roda, conta uma etapa, mesmo que use nove ingredientes ou entregue vários itens.

| Pedido de 64 gravetos | Receita de tábuas | Receita de gravetos | Total |
|---|---:|---:|---:|
| Começando com 32 tábuas | 0 | 16 | 16 etapas |
| Começando com 8 troncos | 8 | 16 | 24 etapas |

Cada tronco rende quatro tábuas. Cada par de tábuas rende quatro gravetos. O resultado final é idêntico, mas o segundo plano exige oito execuções a mais. Um pedido com 300 etapas totais excede a RAM I e cabe na II, desde que respeite também o limite de 64 execuções finais e a profundidade de dependências.

### Como comparar provedores

Na Dev.28 há Provedor Basic em bloco e provedor de face. Ambos começam com 9 padrões, 4 despachos de bancada e 1 tentativa de avanço de máquina por janela. Os quatro espaços de melhoria são compartilhados. Cada cartão de capacidade soma 18 padrões. Cada acelerador soma um despacho e uma tentativa. Estas são as cinco combinações com os quatro espaços preenchidos.

| Capacidade | Aceleração | Padrões | Despachos de bancada por janela | Tentativas de avanço de máquina por janela |
|---:|---:|---:|---:|---:|
| 0 | 4 | 9 | 8 | 5 |
| 1 | 3 | 27 | 7 | 4 |
| 2 | 2 | 45 | 6 | 3 |
| 3 | 1 | 63 | 5 | 2 |
| 4 | 0 | 81 | 4 | 1 |

Um provedor com dois cartões de cada tipo guarda 45 receitas e admite seis despachos por janela. É um teto de envio. O de face atende um único vizinho e um Fabricator só pode trabalhar uma vez por janela. As tentativas de máquina só continuam enquanto houver progresso. O tempo de processamento da máquina externa continua valendo.

### Canais e energia

Com CPU VI e NIC II, as quatro portas de 32 limitam o total a 128 canais. Com CPU I e NIC VI, o rack para em 16 canais. Uma porta ainda depende do cabo conectado.

O consumo interno é 4 FE/t mais o custo individual de CPU, RAM, GPU e NIC. Cada peça instalada custa 8, 16, 32, 64, 128 ou 256 FE/t conforme o nível. Uma GPU ausente custa zero. Um conjunto VI completo soma 1.028 FE/t. A alimentação do rack também inclui 32 FE/t quando há refrigeração acima de 96 ou atendimento pela central. A fonte é avaliada sobre a carga interna.

**Exemplo de compra.** CPU IV e GPU II dão três vias. Com dois Fabricators, só duas podem trabalhar. Instale um terceiro antes de trocar a GPU. A CPU VI com GPU V já atinge seis vias. Na Dev.27 a GPU VI não libera a sétima via e consome mais energia. Esse é um ponto de balanceamento em aberto.

## Caminho de um pedido

1. O terminal converte a quantidade em execuções da receita final, arredondando para cima. Pedir dez gravetos a quatro por receita dispara três execuções e produz doze. O limite atual é 64 execuções finais por pedido.
2. A rede escolhe o executor livre e online com maior limite de etapas. Em empate, prefere mais vias. Se todos estão ocupados, aguarde uma fila ficar livre.
3. O planejador simula o estoque e desconta as necessidades de pedidos em andamento. Essa reserva lógica protege o planejamento concorrente. Não garante que um jogador não retire o material ou remova o SSD depois.
4. O planejador procura padrões para as dependências ausentes, verifica recursos e coloca os intermediários antes do produto final. Recusa ciclos entre padrões, caminhos com mais de 16 níveis e uma exploração que exceda o dobro do limite de etapas.
5. O pedido aceito ocupa uma fila. As etapas internas avançam em ordem. Em uma janela de dez ticks, o rack pode aproveitar várias vias, sempre com Fabricators distintos. O agendador alterna entre vizinhos disponíveis. Uma etapa bloqueada na frente pode impedir as seguintes.
6. O resultado volta ao armazenamento. Na aba Fila, acompanhe o executor e as etapas restantes. Pausar impede novos avanços da fila. Uma máquina externa já alimentada pode continuar trabalhando.

### Velocidade real

A 20 ticks de jogo por segundo há duas janelas de bancada por segundo. Uma via com um Fabricator oferece até duas execuções por segundo. Seis vias com seis Fabricators oferecem até doze, desde que o provedor e a rede acompanhem. Isso é um teto calculado para receitas internas, sem disputa ou falta de materiais. Não é uma medição de desempenho em modpack.

| Melhoria | O que muda |
|---|---|
| Cartão de capacidade no provedor | Começa em nove padrões. Cada cartão adiciona 18, até 81 com quatro. |
| Cartão de aceleração no provedor | O limite de despachos de bancada por janela passa de quatro para quatro mais o número de cartões. Para padrões de máquinas, há até uma mais o número de cartões tentativas de avanço por janela, enquanto houver progresso. |
| Cartão de energia | Com uma entrada de FE apropriada na rede, permite entregar energia à máquina pela conexão do provedor. Não substitui a fonte do rack. |
| Cartões de fluido e químico | Habilitam os recursos correspondentes em barramentos e acesso externo. O padrão define o que enviar no pedido. |
| Mais RAM | Permite planos maiores. Não diminui o tempo físico de uma fornalha. |
| Mais filas | Permitem pedidos independentes. Um pedido já aceito não é repartido entre quatro racks. |

## Processamento externo

**Fornalha.** Encoste a fornalha adequada no provedor, grave a receita de fundição e forneça combustível. A rede verifica a fornalha a cada 20 ticks, entrega o ingrediente e aguarda o resultado esperado. A fornalha comum, o alto-forno e o defumador precisam do tipo de receita correto. A GPU não altera o tempo de queima.

**Infusora dedicada.** Se a máquina já recebe o químico por tubulação, grave somente o item de entrada e o produto. Mantenha o tanque abastecido. Se o químico acabar, a fila aguardará a máquina.

**Infusora abastecida pelo pedido.** Registre também o químico e a quantidade exigida pela receita da instalação. O Nexus precisa encontrar esse químico disponível. Configure o lado do item, o lado do tanque e o retorno do produto. Confira se a máquina permite receber e extrair nesses lados. Uma face configurada no padrão não cria um acesso que a máquina não expõe.

**Várias entradas e saídas.** Selecione faces e slots compatíveis por ingrediente. Cadastre produtos e subprodutos que serão recolhidos. Ative o bloqueio para evitar uma nova remessa em uma máquina ocupada. Faça primeiro um pedido de uma execução. Observe o que entrou, o que saiu e se a fila encerrou. Só então aumente a quantidade.

**Cancelamento.** Se a etapa já foi enviada, o Nexus pode manter a etapa atual até o retorno e descartar as seguintes. Não desmonte a máquina nem repita o pedido antes de conferir o saldo. Uma entrega já processada externamente não pode ser simplesmente desfeita.

## Diagnóstico rápido

| Sintoma | Primeira verificação |
|---|---|
| Servidor de cálculo indisponível | Mini Rack com módulo, gabinete completo, energia, temperatura, canais e fila livre |
| Limite do servidor excedido | Reduza a quantidade. Se persistir, confira profundidade das receitas e RAM |
| Ciclo entre padrões | Uma receita depende de si própria. Troque uma das rotas ou abasteça o intermediário |
| Uma via apesar da GPU | Verifique a CPU, o número de Fabricators livres e o lado atendido pelo provedor |
| Máquina recebeu item e parou | Confira combustível, FE, químico dedicado, face, slot e saída livre |
| Produto pronto e pedido pendente | Verifique retorno de subprodutos, variante esperada, capacidade e espaço nos SSDs |
| Outros pedidos não entram | Verifique filas ocupadas ou pausadas. Acrescente uma bandeja se precisar de concorrência |

## Base da revisão

Leitura estática de ServerRack, Device, Grid, Manufacturing, TerminalMenu, Cabinet, MachinePattern e ThermalGrid. Consulte os testes anteriores da Dev.27, o guia de operação e a proposta térmica. Os exemplos de dimensionamento são cálculos do código. Esta revisão não executou um novo ensaio dentro do jogo.


<a id="ref-docs-nexus-06-guia"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# Nexus · Guia do jogador

**Edição 06 · Revisão A–F concluída · Projeto em desenvolvimento**

Para jogar com a versão atual, consulte o relatório e o tutorial da alfa. Este documento também descreve funcionalidades futuras.

Os exemplos descrevem o comportamento planejado. Capacidades, desempenho e integrações ainda dependem de testes no jogo.

Aprenda a conectar o primeiro baú, fabricar por encomenda e diagnosticar uma rede cheia. Se encontrar uma palavra nova, abra o [glossário com exemplos](#glossario). Para localizar uma peça, use Ctrl+F e digite o nome dela.

## Sumário


**Primeiros passos**

- [O que a rede conecta?](#g3)
- [Porta, face, slot e canal](#g4)
- [Ligue o primeiro baú](#g5)
- [Adicione um SSD e uma farm](#g6)
- [Como escolher o cabo](#g7)
- [Siga o canal até a origem](#g8)
- [CPU, NIC e orçamento local](#g9)
- [O switch na oficina](#g10)
- [Reserve canais por tier](#g11)
- [Use uma face ou um bloco](#g12)
- [Terminais de face e de bloco](#terminais)
- [Primeiro autocraft no Mini Rack e picareta de ferro](#g13)
- [Provedor de Padrões Inteligente](#provedor)

**Expansão e diagnóstico**

- [Canais, velocidade e energia](#g14)
- [Ligue dois servidores com fibra](#g15)
- [Quatro servidores em um cluster](#g16)
- [Ligue duas redes por Gateway](#g17)
- [Qual conexão devo usar?](#g18)
- [Encontre o primeiro gargalo](#g19)
- [Simule uma nova conexão](#g20)
- [Diagnóstico de campo](#g21)
- [Ejeção, discos duplicados e recuperação](#integridade)

**Catálogo de peças**

- [Gabinetes e servidores](#g23)
- [Peças instaláveis](#g24)
- [Discos e armazenamento](#g25)
- [Cabos e distribuição](#g26)
- [Interfaces e automação](#g27)
- [Fabricação e padrões](#g28)
- [Terminais do jogador](#g29)
- [Refrigeração e energia](#g30)
- [Controle e manutenção](#g31)
- [Cartões de expansão](#g32)
- [Processadores NX](#g33)
- [Placas de rede e switch central](#g34)
- [Cabos por capacidade](#g35)
- [Pentes de memória](#g36)
- [Paralelismo e switches](#g37)
- [SSDs de 1K a 64M](#g38)
- [Alta capacidade e energia](#g39)
- [Instalação dos cabos](#g40)
- [Clusters e acesso remoto](#g41)
- [Provedores de padrões](#g42)
- [Fabricators](#g43)
- [Importadores](#g44)
- [Exportadores](#g45)
- [Drives](#g46)
- [Acesso a baús e gavetas](#g47)
- [Interfaces de máquinas](#g48)
- [Servidores de cálculo](#g49)
- [Servidores de armazenamento](#g50)
- [Servidores químicos](#g51)
- [Peças de bancada](#g52)
- [Processadores e memória](#g53)
- [Produção avançada](#g54)
- [Módulos de face](#g55)
- [Versões de bloco](#g56)

**Funções e integrações**

- [Cinco referências, uma rede](#g57)
- [Rede e fabricação](#g58)
- [Interação com o mundo](#g59)
- [Processamento compartilhado](#g60)
- [Controle de estoque e armadura](#g61)
- [Automação e padrões em escala](#g62)
- [Matriz de fabricação](#g63)
- [Mídias de grande capacidade](#g64)
- [Mekanism e acesso a QIO](#g65)

**Consulta rápida**

- [Glossário com exemplos](#glossario)

<a id="g3"></a>

## O que a rede conecta?

Imagine dois baús, um forno e uma bancada em salas diferentes. O Nexus permite consultar as peças em um terminal e enviar ingredientes às máquinas. Primeiro identifique quatro funções.

```text
Controlador autoriza conexões → Cabo leva a rede → Drive guarda o SSD
  Outro ramal do mesmo controlador
Controlador → Cabo → Terminal mostra o estoque
```

### Controlador e caminho

O controlador mantém a lista de equipamentos. Cada porta fornece um caminho para a rede. O cabo estende esse caminho e tem sua própria capacidade.

### Estoque e acesso

O drive guarda os discos. Um terminal consulta o conteúdo disponível. Dois terminais no mesmo domínio podem mostrar o mesmo saldo. Retirar itens em um atualiza o outro.

### O que alimenta o conjunto?

A entrada FE fornece energia. Planeje a alimentação do controlador e das máquinas com consumo próprio. O conector de três contatos identifica a entrada elétrica.

> Confira no jogo · Deposite 16 pedras em um terminal e abra o outro. Você deve ver 16 disponíveis. Retire cinco e confirme o saldo de onze.

<a id="g4"></a>

## Porta, face, slot e canal

Quatro palavras aparecem na montagem. Cada uma responde a uma pergunta diferente. Comece olhando para a máquina e siga a conexão de volta até o controlador.

| Termo | O que observar | Exemplo |
|---|---|---|
| Porta | Encaixe que recebe uma conexão específica. | Uma NIC com duas portas de dados. |
| Face | Um lado físico do bloco. | O topo do forno recebe minério. |
| Slot | Posição de um inventário ou painel. | Uma baia de SSD ou espaço para cartão. |
| Canal | Reserva lógica ocupada por um equipamento. | Um provedor Elite ocupa quatro canais. |

### Uma porta pode atender vários aparelhos

Uma porta de 16 canais pode levar a um cabo de 16 e dali a dois provedores Ultimate de oito. Todos usam a mesma porta de origem. Cada aparelho ocupa sua cota no trecho comum.

### Um bloco pode ter vários slots

Um drive Advanced tem 16 baias e reserva dois canais. Encher ou esvaziar uma baia muda o estoque. A reserva permanece em dois.

> Confira no jogo · Um slot vazio indica espaço naquela máquina. Para instalar outra máquina, confira os canais livres da rota.

<a id="g5"></a>

## Ligue o primeiro baú

Separe um controlador compacto, alimentação FE, um terminal, um módulo de acesso externo, um baú e cabos de cobre. Para este exercício, use o baú como único estoque.

```text
Energia FE → Controlador 16 canais locais → Cobre 2 de 4
  O cabo se divide em dois braços
Braço A 1 canal → Terminal 1 canal
Braço B 1 canal → Acesso externo 1 canal → Baú inventário físico
```

### 1. Prepare o baú

Coloque 32 lingotes no baú. Deixe uma face acessível. Posicione o controlador perto da parede e conecte a energia no encaixe de cobre.

### 2. Monte a ligação

Leve um cabo comum da porta de dados até o terminal. Faça uma derivação para o baú. Na extremidade, instale o acesso externo com a base voltada ao baú. Ative leitura e retirada.

### 3. Verifique as duas pontas

Procure o lingote no terminal. Retire oito e confira o baú. Deve haver 24 dentro dele. A rede passou a apresentar o saldo físico do baú.

### 4. Faça o teste inverso

Ative depósito e devolva os oito pelo terminal. Se a tela permitir consulta mas recusar o depósito, confira o perfil de escrita e o espaço físico.

> Confira no jogo · Os braços usam um canal cada. O início do cabo registra dois. O baú recebe acesso por meio do módulo e não cobra uma segunda reserva.

<a id="g6"></a>

## Adicione um SSD e uma farm

Continue com a montagem anterior. O baú aparece no terminal, mas a farm precisa esvaziar o próprio inventário. Instale um drive, um SSD de 1K e um importador.

| Dispositivo | Onde os itens ficam? | Reserva |
|---|---|---|
| Terminal | Mostra o saldo. | 1 |
| Acesso externo | Mantém o saldo no baú. | 1 |
| Drive Basic | Guarda o saldo dos SSDs. | 1 |
| Importador Basic | Leva o produto da farm à rede. | 1 |

**1 + 1 + 1 + 1 = 4 canais · cobre cheio**

### Escolha o destino

Coloque o SSD no drive e marque o baú como somente leitura para esta experiência. No importador, aceite apenas ossos. O importador deve enviar os ossos da farm ao SSD. As demais saídas ficam no inventário da farm.

### Veja a diferença

Ejete o SSD pelo menu de manutenção. Os ossos somem do terminal, enquanto os lingotes continuam visíveis. Reinstale o disco e confira ambos os saldos.

> Confira no jogo · Um exportador Basic acrescentaria um canal. A CPU ainda tem 12 livres, mas o tronco de cobre está cheio. Troque o tronco ou abra um caminho por outra porta.

<a id="g7"></a>

## Como escolher o cabo

Selecione o perfil pela quantidade de canais que atravessa o trecho. Observe o conector e a seção do cabo. Qualquer perfil aceita as cores da paleta.

### Perto da porta

Some todas as máquinas que compartilham a linha. Reserve margem para o próximo aparelho que pretende instalar. Para 12 canais usados e mais um equipamento de oito, planeje 20. CAT 7 é o primeiro nível que comporta esse conjunto.

### Depois de uma derivação

O segmento que alimenta somente um drive Basic pode ser de cobre. O cabo que chega à divisão ainda precisa suportar a soma de todos os braços ativos.

### Pintura e manutenção

Use o mesmo tom para identificar as linhas do setor. Trocar de cor mantém os canais. Para separar fisicamente dois cabos adjacentes, desative a face com a chave de serviço.

> Confira no jogo · Um trecho de CAT 5 escondido na parede limita a rota a oito, mesmo entre dois trechos de fibra. Inspecione o caminho completo com o analisador.

<a id="g8"></a>

## Siga o canal até a origem

Agora use o controlador compacto de 16 com uma saída de 16 neste exemplo. Substitua o tronco de cobre por CAT 6. As quatro conexões da etapa anterior continuam reservadas.

```text
CPU 16 disponíveis → Porta 16 → CAT 6 9 usados de 16
  Três setores dividem o mesmo tronco
Estoque 4 canais → Terminal + baú + drive + farm
Fabricação 4 canais → Servidor 2 + Fabricator 1 + provedor 1
Fundição 1 canal → Interface Basic do forno
```

**4 + 4 + 1 = 9 usados · 16 − 9 = 7 livres**

### Por que o painel não soma os comprimentos?

O mesmo pedido de canal ocupa uma posição em cada cabo atravessado. A CPU contabiliza o equipamento uma vez. Se o terminal estiver a vinte blocos, ele ainda reserva um canal na CPU e um em cada trecho usado.

### Como conferir a soma?

Desconecte a interface do forno. O tronco deve cair de nove para oito. A linha do estoque permanece com quatro. Ligue a interface novamente e acompanhe a retomada.

> Confira no jogo · Um provedor Ultimate exige oito canais. Faltaria um no conjunto atual. Uma porta adicional só resolve se também houver capacidade local na CPU.

<a id="g9"></a>

## CPU, NIC e orçamento local

Em um servidor modular, a CPU estabelece o teto local e as placas de rede fornecem as portas. Comece pelo menor dos dois valores e depois examine cada saída.

| Montagem | Limite da CPU | Soma das portas | Oferta local |
|---|---|---|---|
| Elite + 1 Advanced | 128 | 64 | 64 |
| Elite + 1 Fiber | 128 | 128 | 128 |
| Elite + 2 Fiber | 128 | 256 | 128 |
| Ultimate + 2 Fiber | 256 | 256 | 256 |

### Quando melhorar a placa

Na primeira linha, a CPU teria espaço para mais 64 canais. Uma placa adicional compatível permite usar essa margem. Uma CPU ainda maior teria o mesmo resultado com as portas atuais.

### Quando melhorar a CPU

Na terceira linha, há quatro portas de 64. Se três já usam 40, cada uma tem folga física de 24. A CPU está em 120 de 128. A quarta porta consegue ativar no máximo oito novos canais.

### Quando trocar o cabo

Se uma porta livre de 64 alimentar um trecho CAT 6, a saída fica limitada pelos 16 do cabo. Uma atualização localizada pode liberar a capacidade necessária.

> Confira no jogo · Uma NIC Fiber com duas portas de 64 fornece dois caminhos separados. Um dispositivo único que exija uma rota de 128 precisa de uma porta compatível.

<a id="g10"></a>

## O switch na oficina

Use a entrada marcada com uma seta para dentro. As demais conexões são saídas e repartem o que chegou. O modelo de trabalho prevê uma entrada separada das saídas. Entre Enterprise, Optical e Quantum, escolha pelo número de ramais necessários, pois os três aceitam até 512 canais no total.

Com uma CPU Elite e uma NIC Fiber, dedique uma das duas portas de 64 à oficina. Use um switch com capacidade nominal de pelo menos 64 e três saídas. A porta de origem chega por CAT 8.

```text
Porta A 64 → CAT 8 52 de 64 → Switch 128 nominais
  Distribuição das três saídas
Saída 1 → CAT 7 • 32 → Montagem • 24
Saída 2 → CAT 6 • 16 → Discos • 16
Saída 3 → CAT 6 • 16 → Fornos • 12
```

| Trecho | Usados | Livres | Próximo aparelho |
|---|---|---|---|
| Principal | 52 de 64 | 12 | Um de 8 cabe no tronco. |
| Montagem | 24 de 32 | 8 | Aceita mais 8. |
| Discos | 16 de 16 | 0 | Precisa de outra rota. |
| Fornos | 12 de 16 | 4 | Aceita até 4. |

### Uma alteração por vez

Para somar quatro canais aos discos, troque o CAT 6 desse braço por um CAT 7 e confira a porta de saída do switch. A nova soma do tronco será 56, deixando oito livres. A CPU ainda precisa ter os quatro canais disponíveis.

> Confira no jogo · Mesmo que o painel do switch indique 128 como máximo de projeto, neste exemplo chegam apenas 64 pela entrada.

<a id="g11"></a>

## Reserve canais por tier

A máquina solicita uma reserva inteira quando é conectada. A reserva se mantém em repouso e durante o uso. O chassi de servidor já inclui o custo dos módulos internos.

| Tier | Máquina comum | Servidor de cálculo ou discos | Padrões por provedor |
|---|---|---|---|
| Basic | 1 | 2 | 9 |
| Advanced | 2 | 4 | 18 |
| Elite | 4 | 8 | 36 |
| Ultimate | 8 | 16 | 72 |
| Quantum | 16 | 32 | 144 |
| Singularity | 32 | 64 | 288 |

### Equipamentos comuns

Importadores, exportadores, acessos externos, interfaces, provedores, Fabricators e drives usam a coluna comum. Miniaturizar para face mantém o custo. Terminais usam um canal. Cabos e switches distribuem o orçamento.

### Comparação justa

Um provedor Singularity e 32 provedores Basic têm 288 posições e custam 32 canais. A versão concentrada libera espaço. As pequenas permitem distribuir as receitas em máquinas diferentes.

### Velocidade e custo

Um Fabricator Ultimate e dois Elite usam oito canais. No modelo proposto, o Ultimate faz oito operações em oito ticks. Os Elite fazem oito em doze ticks. Uma etapa que dependa de uma máquina externa ainda aguarda essa máquina.

### Espaço de estoque

Se o drive Advanced estiver vazio, continuará reservando dois. Adicionar um disco usa uma baia. Adicionar outro drive Advanced exige mais dois canais.

> Confira no jogo · Instale um provedor Quantum com uma receita. O painel deve mostrar 16 canais. Preencha as 144 posições e confirme a mesma reserva.

<a id="g12"></a>

## Use uma face ou um bloco

Para transferir itens, escolha primeiro a direção. Depois escolha o formato físico. Os perfis de face ocupam o espaço do cabo vizinho e deixam o restante da instalação acessível.

```text
Farm → Importador → → Estoque da rede
Estoque da rede → Exportador → → Fornalha
Gaveta → Acesso ↔ → Terminal
```

### Exemplo de forno

Ligue o exportador à entrada de minério e um importador à saída. No exemplo Basic são dois canais. Se a fornalha exigir combustível, use uma terceira linha ou uma fonte externa. Para produção sob pedido, prefira uma interface com receitas e devolução confirmada.

### Conversão de formato

Pause as transferências, use a chave e confira a caixa de prévia. A operação precisa de espaço para o bloco, preserva tier e filtros e aguarda a confirmação do servidor. Se outra face já usar o volume necessário, a interface indica o impedimento.

> Confira no jogo · Configure a retirada de lingotes na saída. Se a máquina receber de volta os mesmos lingotes, confira direção, faces e filtros. Um circuito de itens pode ficar ativo mesmo com canais suficientes.

<a id="terminais"></a>

## Terminais de face e de bloco

Um terminal de face é uma tela fina, de aproximadamente 2 a 3 pixels de espessura no modelo. Ele se prende diretamente a um lado livre do cabo. A versão de bloco ocupa um espaço inteiro e recebe a conexão por trás. Ambas têm a mesma velocidade, as mesmas funções e a mesma reserva de canais para o mesmo modelo.

| Tela fixa | Quando escolher | Marca visual proposta |
|---|---|---|
| Itens | Procurar e guardar materiais | Pilha de caixas |
| Bancada | Montar uma receita à mão | Grade 3 × 3 |
| Padrões | Ensinar uma receita à rede | Folha gravada |
| Editor em lote | Ensinar várias receitas relacionadas | Folhas ligadas por linhas |
| Tarefas | Descobrir por que uma encomenda parou | Lista com relógio |
| Console de servidores | Ver canais, calor e energia | Barras de carga |
| Fluidos | Consultar líquidos e encher recipientes | Gota graduada |
| Universal | Alternar entre as funções por abas | Abas sobrepostas |

O portátil fica no inventário. As oito telas fixas usam moldura grafite, símbolos distintos e iluminação discreta. Os formatos são variantes das mesmas fichas do catálogo.

```text
Vista de cima
                      cabo vindo do controlador
                                │
Terminal de itens ──────── [ trecho de cabo ] ─────── Terminal de bancada
                                │
                      Terminal de padrões
```

1. Passe o cabo pela parede e deixe o lado de leitura voltado para o jogador.
2. Selecione a face livre na prévia. Uma conexão de cabo ou outro módulo já instalado ocupa aquele lado.
3. Instale a tela. Use uma fachada nas áreas que deseja esconder, preservando a área de interação.
4. Verifique a reserva na origem. Três telas de 1 canal cada consomem 3 canais mesmo quando compartilham um cabo. Em um cabo de 4 antes vazio, sobra 1.
5. Para trocar o formato, retire a peça com a chave de serviço e converta na bancada. Preserve configurações, vínculo e permissões. Se a posição não comportar o bloco, reinstale em outro espaço.

**Duas escolhas diferentes.** A face do terminal determina onde fica a tela. A face de entrada de uma receita determina por onde o ingrediente entra na máquina. Mudar a posição da tela não altera o padrão.

<a id="g13"></a>

## Primeiro autocraft no Mini Rack

Para guardar itens ou usar a bancada manualmente, basta a rede compacta. Para encomendar receitas, adicione uma bandeja de cálculo. O Mini Rack de um bloco é o menor gabinete compatível. Um gabinete modular completo com CPU, RAM, NIC, fonte, energia e refrigeração também executa pedidos.

```text
Controlador compacto · 16 canais
  └─ CAT 6
       ├─ Drive Basic com SSD 1K                  1
       ├─ Terminal de bancada                     1
       ├─ Terminal de padrões                     1
       ├─ Mini Rack [Servidor de cálculo Basic]   2
       ├─ Provedor Basic                          1
       └─ Fabricator Basic junto ao provedor      1
                                       Total   7 de 16
```

1. Instale o servidor de cálculo no Mini Rack. Ele ocupa as 6U. A fonte e a ventilação já vêm no gabinete. Conecte energia FE e dados. O controlador compacto continua no lugar.
2. Guarde um tronco no SSD. Grave a receita de quatro tábuas da mesma madeira em um padrão em branco e instale o padrão no provedor.
3. Solicite quatro tábuas pelo terminal de bancada. O servidor planeja, o provedor envia o tronco e o Fabricator produz as tábuas. O resultado volta à rede sem importador ou exportador.
4. Verifique o estoque. O tronco deve ter sido consumido uma vez e as quatro tábuas devem estar disponíveis. Sobram 9 canais no controlador.

O Mini Rack não exige uma NIC avulsa, um servidor de rede, uma central LINK ou refrigeração líquida. Se faltar o servidor de cálculo, o terminal deve continuar permitindo a fabricação manual e indicar qual peça falta ao solicitar produção automática.

### Agora fabrique uma picareta de ferro

Neste segundo exemplo, parta da oficina expandida, com acesso externo e importador no lugar do terminal de padrões. Com a interface de forno são nove canais. A oficina já tem Fabricator, provedor e interface de forno. Acrescente um terminal de padrões em lote. Agora o tronco usa dez de 16. Mantenha o graveto como insumo em estoque para o primeiro ensaio.

```text
3 ferros brutos → Fornalha → 3 lingotes
3 lingotes + 2 gravetos → Fabricator → 1 picareta
  Dois padrões novos · duas máquinas de destino
```

### 1. Grave as receitas

Busque a picareta e abra a aba do lingote. Escolha fundição. Marque ferro bruto e graveto como estoque. Selecione o provedor da bancada e a interface do forno. O editor pede dois padrões vazios, um para cada receita.

### 2. Escolha a origem

Use o slot do terminal, a rede ou a mochila. No automático, o editor tenta as origens nessa ordem. Confira os espaços no destino. O padrão do lingote ensina uma receita executada três vezes.

### 3. Acompanhe a fila

A CPU prepara o plano. A RAM guarda as reservas. A GPU envia as tarefas que podem começar. A interface aguarda o retorno dos lingotes e o Fabricator monta a picareta. O resultado volta ao estoque.

### 4. Repita o pedido

O segundo pedido reaproveita as receitas gravadas. Se já houver três lingotes, o planejador pode ignorar a fundição. O console deve apresentar as etapas realmente necessárias.

> Confira no jogo · Se o pedido parar em dois de três lingotes, confira entrada, combustível e caminho de retorno antes de pedir mais minério.

<a id="provedor"></a>

## Provedor de Padrões Inteligente

Imagine uma máquina que recebe o primeiro ingrediente por cima e o segundo pela esquerda. Um único provedor pode atender aos dois lados quando a máquina permite esse acesso. O jogador salva a entrada de **cada ingrediente** no padrão de processamento. O provedor fica junto à máquina e executa essas instruções.

A função faz parte dos provedores existentes, nas versões de face e de bloco. Cada tier tem reserva fixa, mesmo com o inventário vazio. A quantidade de ingredientes ou de faces selecionadas não aumenta essa reserva.

| Tier | Padrões | Canais | O que permite configurar |
|---|---:|---:|---|
| Basic | 9 | 1 | Envio e coleta na face conectada |
| Advanced | 18 | 2 | Face por ingrediente e face de retorno |
| Elite | 36 | 4 | Face e slot exposto pela máquina |
| Ultimate | 72 | 8 | Também ordem, condições, catalisadores e etapas sequenciais |
| Quantum | 144 | 16 | Mesmas opções do Ultimate, maior capacidade e ritmo de envio |
| Singularity | 288 | 32 | Mesmas opções do Ultimate, maior capacidade e ritmo de envio |

Todo provedor pode aguardar o resultado e recolher o produto esperado se a máquina permitir acesso. No Basic, use a face conectada. A partir do Advanced, selecione a face de saída. Quando a máquina não permite coleta, configure a ejeção ou uma interface de retorno.

### Como ler o modelo 3D

Abra **Padrões → Processamento → Detectar entradas**. O editor mostra uma prévia rotacionável da máquina selecionada. Clique em uma linha de ingrediente e depois na face desejada. Girar a câmera muda o ponto de vista. A seta de frente permanece presa à máquina.

```text
Faces abertas em cruz                  Exemplo de leitura
              [ Superior ]             Frente do bloco aponta ao norte
[ Esquerda ]  [ Frente   ]  [ Direita ]  [ Traseira ]
              [ Inferior ]             Superior continua sendo o topo
```

Esquerda e direita são as de quem olha a frente da máquina. Se a frente aponta ao norte, o jogador olha para o sul e a esquerda corresponde ao leste. Se o bloco girar, recalcule o lado a partir da frente. Se o mod não informar orientação, mostre norte, sul, leste e oeste e peça uma nova conferência ao copiar.

| Sinal proposto | Significado | Ação |
|---|---|---|
| Verde, seta para dentro | Entrada de itens | Escolha um ingrediente |
| Azul, seta para fora | Saída de itens | Indique o produto |
| Laranja, seta dupla | Entrada e saída | Separe filtros de ida e volta |
| Ciano, gota | Fluido | Escolha tanque, sentido e volume |
| Roxo, frasco | Químico | Escolha o recurso e a unidade indicada |
| Vermelho, cruz | Operação recusada | Troque de lado ou configure a máquina |
| Cinza, traço | Face desativada | Habilite na máquina |
| Interrogação | Função desconhecida | Faça um teste manual |

Se houver mais de um recurso no mesmo lado, mostre os símbolos juntos. A chave de serviço ativa a mesma legenda no mundo enquanto a máquina estiver selecionada.

### O que salvar no padrão

- **Ingrediente** — recurso, quantidade e variante aceita. Dois ingredientes iguais enviados a lados diferentes permanecem em linhas separadas.
- **Destino** — função da entrada, lado relativo ou absoluto, slot ou tanque. “Automático” deixa a máquina escolher uma entrada válida.
- **Etapa** — ordem, condição para começar e confirmação para avançar. Use sinal de redstone, espaço livre ou mudança verificável de estado.
- **Uso** — consumível ou catalisador reutilizável. Se o molde já estiver instalado, verifique sua presença quando possível e evite enviar outro a cada lote.
- **Saída** — produto, quantidade, subprodutos, lado de coleta e retorno manual ou automático.
- **Bloqueio** — aguardar a conclusão antes do próximo lote. Evita misturar ingredientes de dois pedidos.

A ligação física com uma máquina específica pertence ao provedor. O padrão guarda as instruções reutilizáveis. Ao mover o padrão para outra máquina, valide as entradas novamente.

### Detecção e integração

A leitura genérica consulta os acessos que a máquina oferece para automação. Um inventário visível pode estar cheio, ter filtros ou compartilhar os mesmos slots em vários lados. Só exiba o nome de uma função como “entrada de frascos” quando houver informação suficiente. Não deduza essa função pelo número do slot.

| Integração planejada | O que o adaptador deve identificar |
|---|---|
| Mekanism | Configuração lateral, itens, fluidos e químicos |
| Mekanism: More Machine | Entradas da Stamper, versões de fábrica e receitas do pacote |
| Industrial Foregoing | Frascos, ingredientes, tanque e etapas da Potion Brewer |
| AE2 | Entradas da prensa e componentes de processadores |
| Thermal Series | Entradas, saídas e catalisadores |
| Create | Depósitos e etapas de processamento |
| Immersive Engineering | Portas reais da estrutura montada |
| Modern Industrialization | Entradas e saídas das máquinas industriais |
| Minecraft | Fornalhas e suportes de poções |

São metas de compatibilidade. Para máquinas com várias portas em blocos distintos, selecione a porta física autorizada. Se não houver acesso ao lado ou ao slot, use uma interface auxiliar ou outra montagem. O Nexus deve respeitar os filtros e as permissões do destino.

### Gravar várias receitas de uma vez

No editor em lote, escolha o produto final. Abra uma aba por ingrediente, aproveite padrões existentes e selecione entre as receitas disponíveis. Para cada processo, escolha uma máquina cadastrada, confira as faces sugeridas e simule a inserção sem consumir recursos. A simulação verifica acesso naquele momento e não garante o resultado da receita.

Revise as linhas pendentes e os espaços nos provedores. Se houver quatro receitas e uma já estiver cadastrada, são necessários três padrões em branco. Use os slots de entrada e saída, com reposição pela rede ou pelo inventário conforme a preferência. Confirme o lote uma vez. Mostre o destino de cada padrão gravado e conserve as escolhas das abas que precisarem de correção.

### Oficina 1 · Uma poção de força

Use um Ultimate e uma Potion Brewer do Industrial Foregoing. Este exercício ilustra a ordem de uma receita. Confira no visualizador do pacote se a máquina aceita frascos vazios e água, ou se precisa de frascos de água prontos. Os nomes das entradas abaixo são funções a localizar na sua instalação.

```text
Água → tanque ──────────┐
Frascos → entrada ──────┴→ base com água
                            ↓ fungo do Nether
                         poção estranha
                            ↓ pó de blaze
                         poção de força → retorno filtrado
```

1. Comece com uma máquina vazia, confira energia e reserve espaço para a saída. Escolha a receita e use a quantidade de frascos indicada por ela.
2. Localize a entrada de frascos. Se a máquina encher frascos, configure também o abastecimento de água. Se receber frascos já cheios, pule o tanque.
3. Se houver posições ordenadas para ingredientes, coloque primeiro o fungo do Nether e depois o pó de blaze. Se houver uma única entrada sequencial, só libere o pó após confirmar a primeira transformação.
4. Se o estado intermediário não puder ser observado, divida o processo em dois padrões e recolha a poção intermediária entre eles. Se a máquina também não a devolver, use estações separadas compatíveis.
5. Filtre o resultado pela poção exata. Um filtro que aceita qualquer frasco de poção pode recolher a etapa intermediária antes da hora.
6. Ative o bloqueio e peça um lote. Confira a quantidade final no terminal antes de liberar novos pedidos.

**Se travar**, confira primeiro se a água foi aceita, depois a ordem dos ingredientes e por último o filtro de saída. Antes de reenviar, veja o que já está dentro da máquina.

### Oficina 2 · Um processador na Stamper

No Mekanism: More Machine, abra as receitas da Stamper e procure o produto do AE2 que deseja fabricar. Um circuito impresso e um processador montado são produtos diferentes. O exemplo abaixo só vale se a versão instalada oferecer essa montagem.

| Linha do padrão | Exemplo de destino a testar | Como conferir |
|---|---|---|
| Circuito lógico impresso | Superior | A entrada aceita o circuito correto |
| Redstone | Esquerda | O recurso chega ao compartimento de material |
| Silício impresso | Inferior | A máquina reconhece o terceiro componente |
| Processador lógico | Direita, saída | O produto volta ao terminal |

As faces são um exercício, não um mapeamento confirmado. Se todas as entradas forem acessíveis pelo mesmo lado, selecione esse lado e use a seleção automática ou os slots expostos. Se a receita disponível for apenas para imprimir o circuito, cadastre essa etapa e encaminhe a montagem final a uma máquina compatível.

**Qual provedor usar?** Se você só precisa escolher três faces e já tem um importador para o retorno, o Advanced atende. Se precisa escolher slots, use o Elite. Para coordenar etapas e recolher diretamente o resultado, use o Ultimate.

**Teste de cópia.** Gire uma segunda máquina, copie o padrão e confira a seta de frente. Envie um único lote. Se apenas a primeira funcionar, revise a orientação e as permissões laterais da segunda antes de aumentar a velocidade.

<a id="g14"></a>

## Canais, velocidade e energia

Uma máquina pode ter todos os canais e trabalhar devagar. Consulte a etapa que está aguardando. Cada coluna do painel responde a uma pergunta diferente.

| Indicador | O que mede | Ação quando chega ao limite |
|---|---|---|
| Canais | Permissão para ligar aparelhos. | Ampliar o segmento ou redistribuir a rota. |
| FE/t | Energia consumida a cada tick. | Verificar fonte, cabos de energia e bateria. |
| Temperatura | Calor acumulado no módulo. | Conferir ventilação, fluxo e retorno. |
| Linhas | Trabalhos independentes em execução. | Conferir CPU, GPU e máquina de destino. |
| TPS | Ticks executados por segundo. | Medir o servidor sob carga. |

**32 linhas ÷ 4 ticks = 8 crafts por tick**

### Exemplo Singularity

Enviar é entregar os ingredientes. Fabricar é executar a receita. Guardar é devolver os produtos ao estoque. Um tronco enviado pode virar quatro tábuas em uma execução. Quando a saída enche, a linha aguarda espaço.

Com 20 TPS, o teto previsto é 160 execuções por segundo. Uma receita que produz quatro tábuas por execução poderia entregar até 640 tábuas por segundo. Com 15 TPS, a mesma máquina teria teto de 120 execuções por segundo.

### Limite compartilhado

O controle híbrido parte de 32 execuções por tick por cluster e pode crescer até 64. A 20 TPS isso representa 640 e 1.280 execuções por segundo. Um Fabricator Singularity mantém o teto individual de 8 por tick, ou 160 por segundo. Quatro unidades podem atingir 640. Oito podem atingir 1.280 com folga. A nona divide a mesma capacidade.

O agendador deve observar médias de MSPT e do tempo gasto pelo próprio Nexus. Reduzir o ritmo mais rapidamente se o mod ultrapassar seu orçamento e recuperá-lo gradualmente. Reservar tempo para devoluções e recuperação. Dividir o orçamento global entre redes ativas sem premiar a criação de clusters extras. Em situação crítica, suspender novas admissões mantendo os trabalhos e os canais reservados. Os números são metas ajustáveis pelo administrador. O código de domínio ensaia transições de orçamento. A instrumentação global e o painel de desempenho ainda precisam de integração no jogo.

### Como interpretar o número

Esses valores são limites calculados. Buscas externas, receitas com componentes especiais, máquinas sem espaço e o tempo do servidor afetam a produção sustentada.

> Confira no jogo · Meça o tempo para concluir 1.600 receitas simples com entradas preparadas. A 160 por segundo seriam dez segundos em regime ideal. Anote também o tempo de partida e a fila de saída.

<a id="g15"></a>

## Ligue dois servidores com fibra

**Um único servidor já funciona sozinho.** Você só precisa da central quando quiser juntar servidores. Não é necessário configurar endereços ou fabricar um cabo especial.

1. Instale a central e ligue a energia. Cada servidor tem uma porta **LINK** com símbolo de corrente. A central tem quatro.
2. Ligue cada servidor diretamente a uma porta livre da central com a fibra que já tiver. Fibra óptica, avançada e quântica funcionam igualmente em LINK. O painel reconhece os servidores automaticamente.
3. Ligue as máquinas, terminais e switches às portas **DATA** da placa de rede. Nessas portas, a capacidade do cabo continua valendo.

```text
Oficina ← DATA [Servidor A · 128] LINK ── fibra ── LINK 1 ┐
                                                          ├─ Central
Estoque ← DATA [Servidor B · 256] LINK ── fibra ── LINK 2 ┘
                                  LINK 3 e 4 livres
```

O painel mostra **384 canais no conjunto**. A oficina continua com 128 e o estoque com 256. Se os 128 da oficina acabarem, leve o novo aparelho a uma saída DATA com capacidade disponível no servidor B.

**Se não conectar**, confira os símbolos nas duas pontas. Use uma linha de fibra direta por servidor, sem ramificações nem switches. O cabo pode fazer curvas e ter qualquer cor. A mesma regra vale dentro e fora do rack.

Se a fibra LINK for cortada, a rede local continua funcionando enquanto tiver energia e caminho DATA. Os recursos remotos ficam indisponíveis. Recoloque a fibra para recuperar a conexão. Nenhum item precisa ser movido.

<a id="g16"></a>

## Quatro servidores em um cluster

O teto de 8.192 canais exige quatro controladores Singularity de 2.048 com placas suficientes. No exemplo, cada servidor tem uma NIC Quantum de quatro portas de 512.

| Servidor | Portas comuns | Oferta | Setor |
|---|---|---|---|
| A | 4 × 512 | 2.048 | Fabricators |
| B | 4 × 512 | 2.048 | Farms |
| C | 4 × 512 | 2.048 | Armazenamento |
| D | 4 × 512 | 2.048 | Máquinas externas |

**4 servidores × 4 portas × 512 = 8.192 canais**

### Como distribuir 8.192 canais com switches de 512

A central reúne quatro servidores pelas portas LINK. Cada servidor tem uma CPU Singularity e uma placa Quantum com quatro saídas DATA. Cada saída pode levar uma fibra quântica de 512 canais a um switch independente. Os números S01 a S16 identificam os switches neste exemplo.

```text
Central          Servidores       DATA 1   DATA 2   DATA 3   DATA 4    Total
LINK 1 ─ fibra ─ A                 S01      S02      S03      S04      2.048
LINK 2 ─ fibra ─ B                 S05      S06      S07      S08      2.048
LINK 3 ─ fibra ─ C                 S09      S10      S11      S12      2.048
LINK 4 ─ fibra ─ D                 S13      S14      S15      S16      2.048
                                 Cada S recebe até 512 canais          8.192
```

**Não é preciso fabricar 16 switches.** Use um switch apenas quando precisar dividir uma saída entre vários ramais. O total vem das 16 portas DATA das placas. Os quatro cabos LINK fazem a coordenação e não entram na conta.

Exemplo em uma sala, com apenas uma das quatro saídas do servidor A em uso.

```text
A · DATA 1 ── fibra quântica ── S01 ┬── 256 canais para fabricação
                                    ├── 128 canais para fornos
                                    └── 128 canais para estoque
A · DATA 2 ── livre para outra linha de até 512 canais
```

Se S01 estiver cheio, conectar um switch depois dele mantém o mesmo limite. Ligue a próxima linha à DATA 2. Uma sala que precisa de 700 canais pode usar 512 na primeira linha e 188 na segunda. Cada equipamento individual fica inteiro em uma das linhas.

**Confira a diferença.** Com um único switch de 512 por servidor e as outras portas vazias, chegam às máquinas no máximo 4 × 512 = 2.048 canais. Para aproveitar os 8.192, distribua a carga pelas quatro saídas dos quatro servidores. A CPU, as placas e todos os cabos do percurso precisam comportar a carga.

### Distribuir a carga

Cada saída pode alimentar uma fibra quântica de 512. Para ligar 20 Fabricators Singularity a A, a conta é 20 × 32 = 640 canais. Separe 16 máquinas na saída 1 e quatro na saída 2. Uma única saída de 512 aceita até 16.

### Falha de um servidor

Se D ficar indisponível, a oferta total cai a 6.144. Os equipamentos fisicamente ligados apenas a D aguardam reconexão. Antes de mover uma linha, verifique porta, caminho e saldo da CPU de destino.

### O que acontece no quinto servidor?

Inicie outro cluster independente e use um Gateway para compartilhar recursos. A central original continua com quatro membros. A velocidade de produção permanece sujeita aos limites por tick.

> Confira no jogo · Calcule a diferença entre canais agregados e vagas da porta. Se A usa 640, restam 1.408 no servidor. Na saída 1, a margem é zero.

<a id="g17"></a>

## Ligue duas redes por Gateway

A fábrica de componentes fica no cluster A. A mineração fica no B. Você quer consumir o ferro de B em A, mantendo as reservas de canais e as permissões de cada lado.

```text
A • Oficina 128 canais → Gateway A 4 canais → Gateway B 4 canais → B • Mina 64 canais
  Exemplo Basic · até 64 itens/t de transferência no enlace
```

| Situação | Oficina A | Mina B |
|---|---|---|
| Antes do Gateway | 83 de 128 | 35 de 64 |
| Depois do Gateway | 87 de 128 | 39 de 64 |

### Reserve as duas pontas

A oficina passa de 83 a 87 canais usados e a mina de 35 a 39. Restam 41 em A e 25 em B. Um novo aparelho em A precisa de uma rota dentro de A.

### Defina a quantidade publicada

A mina tem 500 lingotes e mantém 200 para uso local. Ela anuncia 300. A oficina retira 80 e o saldo físico de B cai para 420, dos quais 220 ainda podem ser compartilhados.

### Controle a volta

Se a ligação cair após o envio, use o identificador do pedido para consultar a entrega. Uma retransmissão automática sem conferir o registro poderia cobrar duas vezes. O estoque remoto mantém a identidade de origem.

> Confira no jogo · Abra duas rotas até a mina. O saldo publicado de 220 precisa continuar aparecendo uma única vez. Desligue uma rota e confirme que o valor não muda.

<a id="g18"></a>

## Qual conexão devo usar?

Identifique o problema antes de fabricar um equipamento. Interligar salas, controladores e redes independentes são tarefas diferentes.

| Quero… | Use | O que conferir |
|---|---|---|
| Ligar outra fileira de máquinas. | Cabo e switch. | Saldo disponível no caminho inteiro. |
| Levar uma conexão por uma rota compartilhada. | Túnel ponto a ponto. | Tipo, frequência e capacidade de transporte. |
| Acessar o estoque segurando um tablet. | Antena e terminal portátil. | Permissões, alcance e carga. |
| Estender a rede sem cabo longo. | Par de rádios direcionais. | Alcance, energia e limite do segmento. |
| Ligar setores em dimensões diferentes. | Ponte dimensional. | Pares compatíveis, canais e energia em ambos os lados. |
| Somar servidores de rede. | Portas LINK. | Uma fibra direta por servidor, até quatro. |
| Compartilhar recursos entre clusters. | Gateway. | Reserva local, filtros e permissões de cada ponta. |

### Exemplo combinado

Uma mina em outra dimensão pode ser um setor da própria rede por uma ponte. Se a mina já possui outro cluster, o compartilhamento passa pelo Gateway e pela ligação de transporte compatível. O Gateway regula o que pode atravessar.

### Evite um erro comum

Uma antena atende terminais. Um rádio direcionado une segmentos. O painel deve mostrar se o vínculo é com um jogador, um setor ou outro domínio.

> Confira no jogo · Escolha o equipamento pela função. A presença de dois conectores pareados, por si só, não informa se os dois lados compartilham a mesma cota.

<a id="g19"></a>

## Encontre o primeiro gargalo

Comece no aparelho que aguarda e siga o cabo em direção à porta de origem. Anote a capacidade e as reservas que já existem em cada trecho. O menor saldo determina se a máquina pode entrar.

```text
CPU 128 − 80 = 48 → Porta 64 − 28 = 36 → CAT 7 32 − 28 = 4 → Switch 128 − 28 = 100
  Pedido de um provedor Ultimate • 8 canais
Saldo mínimo • 4 → Faltam 4 → Trocar CAT 7 por CAT 8
```

### 1. Leia a reserva pedida

O provedor Ultimate precisa de oito canais, mesmo vazio. O switch tem cem disponíveis. Anote os oito do pedido e compare com o saldo de cada componente anterior.

### 2. Identifique o trecho

A CPU teria 48 e a porta 36. A linha CAT 7 tem capacidade para 32 e já carrega 28. Quatro livres não atendem ao pedido. Aumentar a CPU manteria a restrição no mesmo ponto.

### 3. Corrija e valide

Depois de trocar a linha inteira por CAT 8, o saldo passa a 36. O provedor entra. Agora há 36 ocupados na linha e 88 na CPU. A margem final nesse caminho é 28.

### 4. Se continuar parado

Confira o filtro de redstone, energia, autenticação do equipamento, caminho de retorno e destino. Estar conectado é apenas uma das condições para trabalhar.

> Confira no jogo · Troque apenas metade do trecho. Se houver um segmento CAT 7 remanescente, a mesma restrição continua ativa.

<a id="g20"></a>

## Simule uma nova conexão

Este exercício acompanha um ramal existente. Os valores usados já incluem as máquinas online. A CPU pode atender outros ramais. A carga do cabo e da porta é a mesma neste exercício.

```text
CPU → Porta da NIC → Cabo → Novo aparelho
```

### Exemplo resolvido

1. Subtraia o uso da capacidade em cada ponto. A CPU tem 128 − 80 = 48 canais livres. A porta tem 64 − 28 = 36. O cabo tem 32 − 28 = 4.
2. Escolha o menor saldo, 4. O novo provedor precisa de 8, então faltam 4.
3. Substitua o cabo por um de 64. A nova margem do caminho é o menor valor entre 48, 36 e 36.
4. Desconte a reserva de 8 uma vez em cada ponto. Sobram 40 na CPU, 28 na porta e 28 no cabo. O próximo pedido nesse caminho pode usar até 28.

### Conta para fazer no papel

Anote o menor valor entre CPU livre, porta livre e cabo livre. Subtraia o pedido. Repita a verificação para os demais trechos, caso a instalação tenha switches ou outros cabos com cargas diferentes.

| Cenário | CPU livre | Porta livre | Cabo livre | Pedido | Resultado |
|---|---|---|---|---|---|
| CAT 7 | 48 | 36 | 4 | 8 | Faltam 4 |
| CAT 8 | 48 | 36 | 36 | 8 | Sobram 28 |
| Porta de 32 e CAT 8 | 48 | 4 | 36 | 8 | Faltam 4 |
| CPU com 125 usados | 3 | 36 | 36 | 8 | Faltam 5 |

### Exercício

Uma linha de 64 já usa 52. Você precisa conectar uma máquina de 16. A CPU tem 40 livres. A porta é de 128. Quantos canais faltam? Qual peça trocar?

> Confira no jogo · Faltam quatro. Se o cabo for o único trecho de 64, troque-o pela fibra de 128. A margem depois da instalação será 24, limitada pela CPU.

<a id="g21"></a>

## Diagnóstico de campo

O console deve informar qual condição impede o próximo passo. Use esta ordem para decidir se vale mexer na rede, no armazenamento ou na máquina.

| Sintoma | Primeira verificação | Teste curto |
|---|---|---|
| Terminal apagado | Energia do controlador e alcance da rede. | Ligar o terminal por um cabo curto em uma porta livre. |
| Terminal sem itens | Origem publicada, permissão e filtros. | Consultar uma baia conhecida e limpar o filtro visual. |
| Aguardando canais | Cota fixa e menor saldo da rota. | Usar o analisador antes e depois da derivação. |
| Só algumas pilhas entram | Limite de tipos do SSD e regras de partição. | Inserir uma cópia de item existente e uma variante nova. |
| Máquina começa e para | Combustível, fluido de entrada e saída cheia. | Testar uma unidade com a produção automática pausada. |
| Craft não termina | Face de retorno e subprodutos. | Seguir o identificador do lote até o buffer. |
| Queda de produção | Temperatura, vazão, energia e TPS. | Comparar máquina isolada e conjunto sob carga. |
| Gateway sem saldo | Frequência, autorização e reserva mínima. | Publicar um item de teste e consultar a outra ponta. |
| Após uma falha | Estado do último lote confirmado. | Conferir saldos antes de repetir a solicitação. |

### Registre a causa

Anote coordenadas, nome do setor, primeiro limitador e valor antes da correção. Altere uma variável de cada vez e compare o resultado. Se precisar retirar um SSD, use o modo de manutenção.

> Confira no jogo · Para encerrar a oficina, desligue e religue um ramal de teste. Verifique se o saldo original volta uma vez e se as reservas permanecem coerentes.

<a id="integridade"></a>

## Ejeção, discos duplicados e recuperação

Imagine que você pediu mil circuitos e quer levar o SSD de ouro para outra base. Abra o drive, escolha a baia e selecione **Ejetar**. A tela informa quanto ouro ainda está reservado e o que já saiu do disco.

| Escolha | Quando usar | O que acontece |
|---|---|---|
| Aguardar | A produção está quase pronta | O drive recusa novas reservas e espera as tarefas atuais |
| Realocar | Há ouro equivalente em outro disco ou espaço para transferir | A rede garante o novo destino antes de liberar a reserva |
| Ejetar e pausar | Você precisa do disco agora | O pedido conserva as etapas feitas e aguarda apenas os materiais restantes |

Ao receber a confirmação, leve o SSD para outro drive do mesmo mundo. O saldo deve sumir da rede antiga e aparecer na nova apenas depois da montagem autorizada.

### Como a recuperação deve funcionar

- **Automática.** O buffer local mantém as sobras quando o destino enche. A fabricação aguarda energia, região carregada ou conexão. Cancelar devolve apenas o que continua sob custódia da rede.
- **Assistida.** Quando há alternativas seguras, mostrar a quantidade entregue, a retida e as opções de tentar novamente, mudar o destino ou devolver o saldo conhecido.
- **Administrativa.** Uma entrega incerta, cópia de disco ou corrupção exige conferência. Um item desconhecido ocupa espaço em quarentena até leitura compatível.

O cofre de recuperação é uma aba do terminal para situações excepcionais. Só recebe valores comprovados sem destino seguro, por exemplo um buffer órfão após quebra de servidor. Sem depósitos manuais, automação, descarte por tempo ou canais adicionais. A preservação dos registros independe de energia. A capacidade é limitada e configurável. Ao lotar, suspender novas entradas que dependam do cofre e reter o material na última origem segura. O cofre e o console administrativo ainda são funcionalidades planejadas.

### O que significa o aviso?

| Mensagem | O que está acontecendo | Próxima ação |
|---|---|---|
| Saldo reservado | Outro jogador ou tarefa já comprometeu parte do estoque | Consulte **Disponível** antes de repetir |
| Disco em uso em outra baia | Duas peças apontam para o mesmo registro | Localize e ejete a montagem válida. Só inicialize a cópia se quiser um disco vazio |
| Disco sem registro | O SSD pode ter vindo de outro mundo | Confira a origem e o backup antes de qualquer alteração |
| Máquina ausente | O destino foi retirado ou a região descarregada | Confira a posição. Ao voltar, a máquina será validada novamente |
| Entrega incerta | O servidor não conseguiu comprovar se a transferência terminou | Consulte o histórico e confira o destino. Evite repetir o lote manualmente |
| Variante em quarentena | Falta um mod ou componente para ler o item | Reinstale a versão compatível numa cópia do mundo e tente recuperar. Bytes e tipos continuam ocupados |
| Formato incompatível | A versão atual não sabe ler o salvamento | Preserve o mundo completo e confira as versões antes de restaurar |

**Exemplo de recuperação.** Um provedor oferece 64 ferros. A máquina confirma 40 e devolve 24. Se ela quebrar depois desse registro, a central pode devolver os 24 que ficaram no buffer. Se nenhuma resposta tiver sido registrada, o Nexus pode precisar bloquear os 64 para conferência.

Na primeira versão, procure o aviso no drive ou terminal. Mais adiante, o console de servidores reunirá esses registros na aba **Integridade**. Ela não funciona como espaço extra para guardar itens. Veja as [regras técnicas de recuperação](ENGENHARIA.md#ref-docs-persistencia-e-integridade).

<a id="g23"></a>

## Gabinetes e servidores

- Mini Rack: executor inicial de um bloco, independente do gabinete modular.
- Rack de processamento compacto 2×2: quatro posições frontais intercambiáveis.
- Rack de processamento alto 2×3: seis posições frontais intercambiáveis.
- Controle: bloco server_rack no alto à esquerda, demais posições drive/storage_shelf/compute_shelf alinhadas. O controlador pode conter SSDs ou CPU/RAM/GPU sem perder a lógica de rede e fila.
- Uma NIC traseira e duas fontes aditivas. Use o mapa GAB-09 para as conexões. As designações antigas de 12U, 24U e 42U de conceito não correspondem a gabinetes jogáveis da prévia.

## Peças instaláveis

Os componentes ficam visíveis através da frente do rack. A interface indica por que uma peça é incompatível e mostra o efeito previsto de cada troca antes da confirmação.

**Placa-mãe**\
Determina a geração do soquete, os slots de memória e as posições PCIe. Instale antes das placas.

**Processador NX**\
Gerencia canais no controlador ou calcula dependências no servidor de fabricação. Confira o limite da placa-mãe.

**Pente de RAM**\
Amplia o espaço de planejamento e de cache. Os limites de tipos pertencem aos discos. Se faltar memória, divida o pedido.

**Placa de vídeo**\
Aumenta o número de operações que o servidor consegue despachar em paralelo. Use no servidor de cálculo.

**Placa de rede NIC**\
Adiciona portas físicas com limites individuais de canais. Verifique o cabo de cada saída.

**Fonte de alimentação**\
Limita a potência simultânea das peças. A interface avisa quando a carga supera a fonte. Some o pico dos componentes.

**Bateria UPS · 2U**\
Mantém o rack durante quedas curtas de energia e permite pausar pedidos. Confira carga e autonomia.

**SSD de cache**\
Reserva espaço temporário para ingredientes vinculados aos pedidos em andamento. Confira bytes e tipos.

**Coprocessador quântico**\
Acelera o planejamento de lotes extensos no estágio final. Eleva o calor gerado. Teste com pedidos longos.

<a id="g25"></a>

## Discos e armazenamento

O SSD é removível. Ao mudar de rede no mesmo mundo, o jogador leva o conteúdo, os filtros e o saldo do disco. A identificação persistente precisa impedir que duas cópias movimentem o mesmo saldo.

**Drive compacto**\
Versão Basic com oito baias e reserva fixa de um canal. A atividade dos discos varia com a carga. Confira a ocupação por baia.

**SSD padrão**\
Guarda itens diferentes até atingir a capacidade em bytes ou o limite de tipos. Confira bytes e tipos.

**SSD de volume**\
Aceita uma única variante. Capacidade proposta de 64 vezes a linha padrão. Reserve para um recurso abundante.

**SSD de fluidos**\
Armazena líquidos. O terminal apresenta o saldo em mB e baldes. Confira a unidade em mB.

**SSD químico**\
Guarda produtos químicos por identidade, mediante integração com Mekanism. Exige o adaptador de Mekanism.

**SSD de compressão**\
Agrupa conversões reversíveis aprovadas, como nove lingotes por bloco. Confira a conversão inversa.

**SSD universal**\
Compartilha capacidade entre itens, fluidos e químicos com cotas configuráveis.

**SSD de equipamentos**\
Prioriza variedade e guarda os atributos completos. Mantém um teto de dados reais. Filtre por atributos.

**SSD criativo**\
Fonte de teste para itens configurados. Restrito ao modo criativo. Use em testes isolados.

<a id="g26"></a>

## Cabos e distribuição

O trecho mais estreito limita o caminho. Um switch divide os canais recebidos. Uma placa de quatro portas não multiplica a capacidade da CPU. A expansão exige outro controlador com hardware próprio.

**Switch · 1U**\
Distribui canais entre portas e reserva capacidade por setor. Modelos de 4 a 48 saídas. Verifique a entrada antes de expandir.

**Patch panel · 1U**\
Organiza os pontos de conexão e identifica a origem de cada linha.

**Roteador de setores**\
Define rotas entre segmentos e mostra gargalos no caminho escolhido.

**Porta LINK do servidor**\
Conector integrado com símbolo de corrente. Use qualquer fibra até a central. Uma porta por servidor.

**Cabo inteligente**\
Exibe a ocupação do segmento com barras e alerta de saturação.

**Cordão de conexão**\
Trecho curto entre portas dos racks. O alcance e o traçado são propostas.

**Fachada**\
Oculta o cabo sob o acabamento escolhido para a parede.

**Túnel ponto a ponto**\
Vincula entrada e saída distantes. Reserva capacidade na infraestrutura de transporte. Use frequências distintas.

**Antena sem fio**\
Oferece acesso remoto aos terminais pareados, dentro do alcance energizado. Pareie o terminal.

<a id="g27"></a>

## Interfaces e automação

As faces indicam o sentido da transferência. A rede reserva todos os canais do tier na conexão e confirma espaço antes de retirar os itens.

**Importador**\
Move itens do inventário vizinho para a rede, respeitando os filtros. Instale na origem.

**Exportador**\
Mantém insumos na máquina de destino até a quantidade configurada. Instale no destino.

**Acesso externo**\
Publica os itens de baús, barris e gavetas no terminal. O conteúdo fica no inventário original. Confira a permissão de escrita.

**Interface de máquina**\
Configura por face o envio de ingredientes, a retirada de resultados e o bloqueio por lote. Configure o retorno.

**Interface de fluidos**\
Lê tanques e movimenta líquidos pelas faces habilitadas.

**Interface química**\
Conecta reservatórios e máquinas compatíveis com a integração química.

**Emissor de nível**\
Emite redstone ao cruzar o limite de estoque definido pelo jogador.

**Monitor de estoque**\
Exibe um recurso escolhido e sua quantidade diretamente na parede.

**Ponte dimensional**\
Interliga duas dimensões. Cada ponta paga sua reserva local de canais. Alimente as duas pontas.

<a id="g28"></a>

## Fabricação e padrões

O servidor planeja. O Fabricator executa receitas de bancada. As máquinas externas processam os demais materiais. A rede conclui cada etapa após receber o resultado esperado.

**Fabricator**\
Executa a grade 3 × 3. Uma fila distribui trabalhos entre unidades disponíveis. Recebe pedidos do provedor.

**Fabricator avançado**\
Executa várias grades em paralelo quando a GPU sustenta o envio de tarefas. Confira as linhas da GPU.

**Provedor de padrões**\
Disponibiliza receitas para as máquinas conectadas e recebe os produtos. Escolha a máquina de destino.

**Provedor expandido**\
Amplia a biblioteca de receitas e permite agrupar destinos por processo.

**Padrão em branco**\
Consumido uma vez por nova receita. Pode vir do slot, da rede ou do inventário. Coloque no slot de entrada.

**Padrão de bancada**\
Registra posições na grade, variantes aceitas e quantidade produzida. Instale no provedor.

**Padrão de processo**\
Declara insumos, saídas e faces da máquina. Inclui fundição e processamento externo. Defina o retorno esperado.

**Transferência entre baias do drive**\
Migra estoques entre discos. Interrompe quando falta espaço ou variedade.

**Buffer de retorno**\
Separa produtos em trânsito e retém resultados quando o destino enche.

<a id="g29"></a>

## Terminais do jogador

A tela universal reúne abas. Terminais especializados dão acesso direto a uma tarefa. O acesso sem fio respeita o vínculo com a rede, a cobertura da antena e as permissões do jogador.

**Terminal de itens**\
Pesquisa por nome ou mod e permite retirar, depositar e ordenar pilhas.

**Terminal de bancada**\
Combina grade 3 × 3 e estoque. Repõe ingredientes disponíveis na rede.

**Terminal de padrões**\
Codifica uma receita e exibe slots para o padrão vazio e o resultado.

**Editor em lote**\
Mostra a árvore, abas por ingrediente e provedores de destino. Detecta ciclos.

**Terminal de tarefas**\
Exibe a fila, os itens em falta e o motivo de uma pausa.

**Console de servidores**\
Mostra carga das GPUs, RAM livre, energia, canais e temperatura.

**Terminal de fluidos**\
Exibe tanques e permite transferir volumes em recipientes compatíveis.

**Terminal portátil**\
Acessa a rede pareada a partir do inventário. Consome carga durante o uso.

**Terminal universal**\
Integra estoque, fabricação, padrões e diagnósticos com navegação por abas.

<a id="g30"></a>

## Refrigeração e energia

A carga das placas produz calor. O fluido frio atravessa o bloco térmico e volta quente ao radiador ou chiller. A bomba mantém o fluxo e o reservatório compensa variações de volume.

**Dissipador**\
Remove calor passivamente em configurações pequenas.

**Ventoinha**\
Aumenta a troca de calor com o ar. Pode ocupar uma bandeja de 2U.

**Bloco térmico**\
Transfere calor da CPU ou GPU para o circuito de líquido.

**Tubo refrigerante**\
Separa alimentação fria e retorno quente por conexão e marcador.

**Bomba**\
Mantém a circulação enquanto recebe energia. Informa a vazão do circuito. Ligue antes da carga térmica.

**Reservatório**\
Mostra o nível de líquido e permite abastecimento do circuito.

**Radiador**\
Dissipa o calor do retorno com uma fileira de ventoinhas.

**Chiller industrial**\
Resfria o fluido com gasto de energia. Atende vários racks de alta densidade.

**Torre de resfriamento**\
Estrutura multibloco para rejeitar o calor acumulado em grandes instalações.

<a id="g31"></a>

## Controle e manutenção

As ferramentas permitem diagnosticar o caminho de um canal, copiar configurações e isolar equipamentos de farms. Alterações que afetam outros jogadores dependem das permissões da rede.

**Chave de serviço**\
Desconecta uma face, gira periféricos e permite retirar blocos configurados.

**Analisador de rede**\
Exibe os canais livres ao longo do caminho e identifica a primeira saturação.

**Copiador de ajustes**\
Replica filtros, faces e prioridades entre máquinas compatíveis.

**Estação de segurança**\
Atribui direitos de leitura, retirada e configuração por jogador ou equipe.

**Filtro avançado**\
Seleciona itens por mod, tags, dano e componentes. A integração lê raridades do Apotheosis. Confira o destino de rejeição.

**Depósito de excedentes**\
Recebe itens rejeitados. Se estiver cheio, o importador deixa o item na origem.

**Bancada de configuração**\
Particiona discos, escolhe prioridades e limita o que cada unidade aceita.

**Módulo criogênico**\
Último estágio térmico para servidores quânticos, com alto custo energético.

**Recuperador de calor**\
Aproveita parte do calor de retorno para gerar energia, com perdas obrigatórias.

<a id="g32"></a>

## Cartões de expansão

Cada equipamento mostra os slots disponíveis e os cartões aceitos. O efeito de velocidade depende do destino, da energia e do orçamento de operações por tick.

**Velocidade**\
Aumenta a frequência de transferência dentro dos limites do servidor.

**Capacidade**\
Amplia o número de filtros disponíveis em um periférico.

**Redstone**\
Habilita controle por sinal contínuo, invertido ou por pulso.

**Comparação flexível**\
Permite ignorar dano na seleção. O armazenamento preserva o item exato.

**Solicitação automática**\
Pede fabricação quando o estoque configurado fica abaixo do mínimo.

**Inversão**\
Transforma uma lista de permissões em uma lista de bloqueios.

**Distribuição**\
Reserva espaço por recurso em discos particionados.

**Alcance**\
Amplia a cobertura da antena com custo de energia adicional.

**Chave de pareamento**\
Vincula o terminal à rede. A estação de segurança valida as permissões.

<a id="g33"></a>

## Processadores NX

A CPU limita os canais locais. Uma placa de rede com menos portas disponíveis pode reduzir a oferta real. A bandeja do processador usa grade dupla e três aletas centrais.

**NX Basic**\
16 canais por servidor. Até 64 canais com quatro iguais e conectividade suficiente. O teto depende também das NICs.

**NX Improved**\
32 canais por servidor. Até 128 canais com quatro iguais e conectividade suficiente. O teto depende também das NICs.

**NX Advanced**\
64 canais por servidor. Até 256 canais com quatro iguais e conectividade suficiente. O teto depende também das NICs.

**NX Elite**\
128 canais por servidor. Até 512 canais com quatro iguais e conectividade suficiente. O teto depende também das NICs.

**NX Ultimate**\
256 canais por servidor. Até 1.024 canais com quatro iguais e conectividade suficiente. O teto depende também das NICs.

**NX Extreme**\
512 canais por servidor. Até 2.048 canais com quatro iguais e conectividade suficiente. O teto depende também das NICs.

**NX Quantum**\
1.024 canais por servidor. Até 4.096 canais com quatro iguais e conectividade suficiente. O teto depende também das NICs.

**NX Singularity**\
2.048 canais por servidor. Até 8.192 canais com quatro iguais e conectividade suficiente. O teto depende também das NICs.

**Gerador de partida**\
Queima carvão para abastecer a primeira rede. A potência exata depende de testes de carga.

<a id="g34"></a>

## Placas de rede e switch central

Cada conector usa a capacidade da sua porta. Duas portas de 8 canais permitem dois ramais de 8. Uma ligação única continua limitada a 8.

**Copper**\
1 × 8 canais · 8 ao todo Verifique o cabo de cada saída.

**Dual Copper**\
2 × 8 canais · 16 ao todo Verifique o cabo de cada saída.

**Gigabit**\
2 × 16 canais · 32 ao todo Verifique o cabo de cada saída.

**Advanced**\
2 × 32 canais · 64 ao todo Verifique o cabo de cada saída.

**Fiber**\
2 × 64 canais · 128 ao todo Verifique o cabo de cada saída.

**Enterprise**\
4 × 64 canais · 256 ao todo Verifique o cabo de cada saída.

**Optical**\
4 × 128 canais · 512 ao todo Verifique o cabo de cada saída.

**Quantum**\
4 × 512 canais · 2.048 ao todo Verifique o cabo de cada saída.

**Switch Quantum**\
1 entrada DATA e 48 saídas · até 512 canais compartilhados. Verifique a entrada antes de expandir.

<a id="g35"></a>

## Cabos por capacidade

Compare os oito perfis na mesma cor. A geometria identifica o cabo mesmo após a pintura. As quatro portas da NIC superior aceitam quatro fibras quânticas de 512 canais.

**Cobre**\
4 canais · Fio único fino, ponta de cobre e isolador curto.

**CAT 5**\
8 canais · Par paralelo achatado com plugue duplo.

**CAT 6**\
16 canais · Três vias sob uma cinta metálica central.

**CAT 7**\
32 canais · Trança cruzada e terminais com trava.

**CAT 8**\
64 canais · Duto blindado quadrado com quatro placas.

**Fibra óptica**\
128 canais · Fibra de núcleo único dentro de uma capa translúcida.

**Fibra avançada**\
256 canais · Duas fibras separadas por espaçadores em H.

**Fibra quântica**\
512 canais · Quatro condutores, aros octogonais e terminal reforçado.

**Porta DATA da placa de rede**\
Ligue máquinas, terminais e switches aqui. O cabo, a porta e a CPU limitam os canais disponíveis.

<a id="g36"></a>

## Pentes de memória

A RAM armazena o plano de execução e o cache. Os valores em GB representam atributos de jogo. As GPUs distribuem operações independentes entre máquinas livres.

**RAM 1 GB**\
1 GB de memória virtual para planos e cache. Instalação na placa-mãe. Se faltar memória, divida o pedido.

**RAM 2 GB**\
2 GB de memória virtual para planos e cache. Instalação na placa-mãe. Se faltar memória, divida o pedido.

**RAM 4 GB**\
4 GB de memória virtual para planos e cache. Instalação na placa-mãe. Se faltar memória, divida o pedido.

**RAM 8 GB**\
8 GB de memória virtual para planos e cache. Instalação na placa-mãe. Se faltar memória, divida o pedido.

**RAM 16 GB**\
16 GB de memória virtual para planos e cache. Instalação na placa-mãe. Se faltar memória, divida o pedido.

**RAM 32 GB**\
32 GB de memória virtual para planos e cache. Instalação na placa-mãe. Se faltar memória, divida o pedido.

**RAM 64 GB**\
64 GB de memória virtual para planos e cache. Instalação na placa-mãe. Se faltar memória, divida o pedido.

**RAM 128 GB**\
128 GB de memória virtual para planos e cache. Instalação na placa-mãe. Se faltar memória, divida o pedido.

**RAM 256 GB**\
256 GB de memória virtual para planos e cache. Instalação na placa-mãe. Se faltar memória, divida o pedido.

<a id="g37"></a>

## Paralelismo e switches

O limite efetivo de trabalho depende das máquinas disponíveis. Switches organizam portas e dividem o enlace recebido. O chassi quântico ocupa uma bandeja maior.

**GPU Basic**\
1 operação · 40 FE/t Use no servidor de cálculo.

**GPU Advanced**\
4 operações · 160 FE/t Use no servidor de cálculo.

**GPU Elite**\
16 operações · 640 FE/t Use no servidor de cálculo.

**GPU Ultimate**\
64 operações · 2.560 FE/t Use no servidor de cálculo.

**GPU Quantum**\
256 operações · 10.240 FE/t Use no servidor de cálculo.

**Switch Basic**\
1 entrada DATA e 4 saídas · até 32 canais compartilhados. Verifique a entrada antes de expandir.

**Switch Advanced**\
1 entrada DATA e 8 saídas · até 128 canais compartilhados. Verifique a entrada antes de expandir.

**Switch Enterprise**\
1 entrada DATA e 16 saídas · até 512 canais compartilhados. Verifique a entrada antes de expandir.

**Switch Optical**\
1 entrada DATA e 24 saídas · até 512 canais compartilhados. Verifique a entrada antes de expandir.

<a id="g38"></a>

## SSDs de 1K a 64M

K e M representam potências de 1.024 bytes virtuais. A capacidade em bytes determina quanto cabe. O limite de tipos determina quantas variantes diferentes podem compartilhar o disco.

| SSD convencional | Tipos por disco |
|---|---:|
| 1K, 4K, 16K e 64K | 63 |
| 256K, 1M e 4M | 127 |
| 16M, 64M e 256M | 255 |

**Exemplo de armazém externo.** Com 127 tipos em um SSD de 4M, mais ferro já cadastrado ainda cabe se restarem bytes. Uma espada inédita precisa de outro destino. Conecte um baú ou armário por acesso externo e dê prioridade a ele para equipamentos. Use gavetas para materiais repetidos. O terminal mostra o estoque sem ocupar tipos no SSD. Se nenhum destino aceitar a espada, mantenha o item na origem.

**SSD 1K**\
63 tipos · 8 B por tipo. Até 8.128 itens de um tipo. Confira bytes e tipos.

**SSD 4K**\
63 tipos · 32 B por tipo. Até 32.512 itens de um tipo. Confira bytes e tipos.

**SSD 16K**\
63 tipos · 128 B por tipo. Até 130.048 itens de um tipo. Confira bytes e tipos.

**SSD 64K**\
63 tipos · 256 B por tipo. Até 522.240 itens de um tipo. Confira bytes e tipos.

**SSD 256K**\
127 tipos · 512 B por tipo. Até 2.093.056 itens de um tipo. Confira bytes e tipos.

**SSD 1M**\
127 tipos · 1.024 B por tipo. Até 8.380.416 itens de um tipo. Confira bytes e tipos.

**SSD 4M**\
127 tipos · 2.048 B por tipo. Até 33.538.048 itens de um tipo. Confira bytes e tipos.

**SSD 16M**\
255 tipos · 4.096 B por tipo. Até 134.184.960 itens de um tipo. Confira bytes e tipos.

**SSD 64M**\
255 tipos · 8.192 B por tipo. Até 536.805.376 itens de um tipo. Confira bytes e tipos.

<a id="g39"></a>

## Alta capacidade e energia

### Transferir itens de um SSD para outro

1. Clique no drive Basic com os SSDs para instalá-los em duas baias. Para mover discos de outro drive, ejete-os antes.
2. Abra o drive com a mão vazia. Clique primeiro no SSD de origem, marcado em laranja, depois no destino, em verde.
3. Passe o mouse sobre o papel no meio para conferir quantos itens vão mudar de disco e quantos ficam na origem. Para voltar, clique no botão vermelho.
4. Clique no botão verde para confirmar. A falta de espaço deixa o excedente no disco de origem. Se um saldo mudar, faça uma nova seleção.
5. Use Shift + clique na baia para ejetar. Para recuperar núcleo e carcaça de um disco vazio, selecione somente essa baia e confirme duas vezes no ícone de picareta. Libere dois espaços no inventário.

O drive prioriza tipos que já existem no destino. Por exemplo, um SSD de 1K cheio de 63 tipos pode receber mais ferro já cadastrado se ainda houver bytes, mas uma espada inédita fica na origem. São necessários dois discos distintos no mesmo drive. Não há máquina extra, importador, cabo ou canal adicional para a transferência local.

### Disco final e energia

O 256M encerra os SSDs convencionais. Para ampliar o estoque, use mais baias ou inventários externos.

**SSD 256M**\
255 tipos · 16.384 B por tipo. Até 2.147.352.576 itens de um tipo. Confira bytes e tipos.

**Entrada de energia FE**\
Recebe energia externa e abastece o barramento do rack. Procure os três contatos.

**Painel térmico**\
Exibe temperaturas de ida e retorno e emite alerta de falha da bomba.

<a id="g40"></a>

## Instalação dos cabos

As linhas podem acompanhar paredes, teto e piso. As bandejas acomodam vários circuitos e os abraçadores mantêm o feixe alinhado. A pintura é independente do nível do cabo.

**Bandeja metálica**\
Guia aberta para levar cabos em paralelo pelo alto da sala.

**Suporte de teto**\
Fixa a bandeja abaixo das vigas e mantém passagem livre.

**Abraçadeira**\
Prende o feixe à parede ou ao piso em intervalos regulares.

**Curva de 90°**\
Preserva a ordem das linhas em uma mudança de direção.

**Descida de bandeja**\
Leva os cabos do percurso superior até a altura das portas.

**Caixa de transição**\
Conecta um trecho organizado em bandeja a uma descida de parede.

**Derivação**\
Abre um ramal lateral que compartilha os canais a montante.

**Tomada de rede**\
Encaminha o trecho embutido até a porta de uma máquina.

**Válvula do circuito**\
Isola o fluxo de refrigeração para manutenção de um setor.

<a id="g41"></a>

## Clusters e acesso remoto

Cada domínio controla seus canais. Os Gateways expõem apenas recursos autorizados. Os limites de vazão e o custo das duas pontas são propostas para testes.

**Gateway Basic**\
Duas redes. 4 canais por ponta e até 64 itens por tick no enlace. Reserve as duas pontas.

**Gateway Advanced**\
Até 4 redes. 8 canais por ponta e até 128 itens por tick. Reserve as duas pontas.

**Gateway Elite**\
Até 8 redes. 16 canais por ponta e até 256 itens por tick. Reserve as duas pontas.

**Gateway Quantum**\
Até 16 redes. 32 canais por ponta e até 512 itens por tick. Reserve as duas pontas.

**Console do data center**\
Um canal. Exibe clusters, temperatura, filas e utilização por setor.

**Servidor químico**\
Controla receitas com produtos químicos. Usa a reserva fixa da linha de servidores.

**Antena de setor**\
Recebe terminais pareados. O alcance varia com energia e cartão instalado. Pareie o terminal.

**Ponte entre dimensões**\
Um par troca dados entre setores carregados. O painel exibe a reserva em cada ponta. Alimente as duas pontas.

**Painel LINK da central**\
Quatro entradas integradas, uma por servidor. O painel reconhece automaticamente os servidores ligados.

<a id="g42"></a>

## Provedores de padrões

O servidor de cálculo planeja o pedido. A GPU limita o paralelismo. O provedor alterna os destinos disponíveis em rodízio, pula máquinas ocupadas e tem capacidade nominal para quatro Fabricators equivalentes. Um lote interno só agrupa execuções independentes seguras. Em máquinas externas, preservar as quantidades e a ordem do padrão e conferir o conjunto de saídas.

| Tier | Um Fabricator, execuções/s | Um provedor, execuções/s para quatro máquinas |
|---|---:|---:|
| Basic | 1 | 4 |
| Advanced | 2,5 | 10 |
| Elite | 6,67 | 26,67 |
| Ultimate | 20 | 80 |
| Quantum | 53,33 | 213,33 |
| Singularity | 160 | 640 |

Médias a 20 TPS. Canais e quantidade de padrões não mudam. Para alimentar oito Singularity no pico, dimensione dois provedores equivalentes. Um resultado com quatro unidades continua representando uma única execução.

O provedor seleciona a receita, confere o destino e despacha um lote de ingredientes. A máquina de destino determina o tempo de execução. Também disponível em bloco.

**Provedor Basic**\
1 canal fixo · 9 padrões · até 4 execuções/s distribuídas. Escolha a máquina de destino.

**Provedor Advanced**\
2 canais fixos · 18 padrões · até 10 execuções/s distribuídas. Escolha a máquina de destino.

**Provedor Elite**\
4 canais fixos · 36 padrões · até 26,67 execuções/s distribuídas. Escolha a máquina de destino.

**Provedor Ultimate**\
8 canais fixos · 72 padrões · até 80 execuções/s distribuídas. Escolha a máquina de destino.

**Provedor Quantum**\
16 canais fixos · 144 padrões · até 213,33 execuções/s distribuídas. Escolha a máquina de destino.

**Provedor Singularity**\
32 canais fixos · 288 padrões · até 640 execuções/s distribuídas. Escolha a máquina de destino.

<a id="g43"></a>

## Fabricators

A bancada automática mantém uma fila por posição. Os tempos se aplicam à receita de referência sob carga normal. Os valores em crafts/s assumem 20 TPS e alimentação contínua.

**Fabricator Basic**\
1 canal fixo · 1 em paralelo · 20 ticks por receita. Até 1 crafts/s. Recebe pedidos do provedor.

**Fabricator Advanced**\
2 canais fixos · 2 em paralelo · 16 ticks por receita. Até 2,5 crafts/s. Recebe pedidos do provedor.

**Fabricator Elite**\
4 canais fixos · 4 em paralelo · 12 ticks por receita. Até 6,67 crafts/s. Recebe pedidos do provedor.

**Fabricator Ultimate**\
8 canais fixos · 8 em paralelo · 8 ticks por receita. Até 20 crafts/s. Recebe pedidos do provedor.

**Fabricator Quantum**\
16 canais fixos · 16 em paralelo · 6 ticks por receita. Até 53,33 crafts/s. Recebe pedidos do provedor.

**Fabricator Singularity**\
32 canais fixos · 32 em paralelo · 4 ticks por receita. Até 160 crafts/s. Recebe pedidos do provedor.

<a id="g44"></a>

## Importadores

Retiram recursos de inventários externos. Uma seta para dentro identifica a direção. Operações em lote respeitam o tamanho de pilha e a capacidade disponível. Também disponível em bloco.

**Importador Basic**\
1 canal fixo · 9 filtros · até 8 itens/t. Instale na origem.

**Importador Advanced**\
2 canais fixos · 18 filtros · até 16 itens/t. Instale na origem.

**Importador Elite**\
4 canais fixos · 36 filtros · até 32 itens/t. Instale na origem.

**Importador Ultimate**\
8 canais fixos · 72 filtros · até 64 itens/t. Instale na origem.

**Importador Quantum**\
16 canais fixos · 144 filtros · até 128 itens/t. Instale na origem.

**Importador Singularity**\
32 canais fixos · 288 filtros · até 256 itens/t. Instale na origem.

<a id="g45"></a>

## Exportadores

Enviam recursos da rede a destinos externos. A seta aponta para fora. O envio para quando o estoque-alvo ou o limite de operações é atingido. Também disponível em bloco.

**Exportador Basic**\
1 canal fixo · 9 filtros · até 8 itens/t. Instale no destino.

**Exportador Advanced**\
2 canais fixos · 18 filtros · até 16 itens/t. Instale no destino.

**Exportador Elite**\
4 canais fixos · 36 filtros · até 32 itens/t. Instale no destino.

**Exportador Ultimate**\
8 canais fixos · 72 filtros · até 64 itens/t. Instale no destino.

**Exportador Quantum**\
16 canais fixos · 144 filtros · até 128 itens/t. Instale no destino.

**Exportador Singularity**\
32 canais fixos · 288 filtros · até 256 itens/t. Instale no destino.

<a id="g46"></a>

## Drives

Uma baia recebe um SSD. As fileiras na frente indicam bancos de discos. O painel de controle mostra cada baia individualmente. A cota de canais vale até com o drive vazio.

**Drive Basic**\
1 canal fixo · 8 baias · até 8 itens/t em transferências locais. Confira a ocupação por baia.

**Drive Advanced**\
2 canais fixos · 16 baias · até 16 itens/t em transferências locais. Confira a ocupação por baia.

**Drive Elite**\
4 canais fixos · 32 baias · até 32 itens/t em transferências locais. Confira a ocupação por baia.

**Drive Ultimate**\
8 canais fixos · 64 baias · até 64 itens/t em transferências locais. Confira a ocupação por baia.

**Drive Quantum**\
16 canais fixos · 128 baias · até 128 itens/t em transferências locais. Confira a ocupação por baia.

**Drive Singularity**\
32 canais fixos · 256 baias · até 256 itens/t em transferências locais. Confira a ocupação por baia.

<a id="g47"></a>

## Acesso a baús e gavetas

Publica inventários externos. As opções de leitura, escrita e prioridade pertencem à conexão. A indexação acompanha mudanças e respeita a cota de trabalho do servidor. Também disponível em bloco.

**Acesso Basic**\
1 canal fixo · 9 filtros · até 8 itens/t. Confira a permissão de escrita.

**Acesso Advanced**\
2 canais fixos · 18 filtros · até 16 itens/t. Confira a permissão de escrita.

**Acesso Elite**\
4 canais fixos · 36 filtros · até 32 itens/t. Confira a permissão de escrita.

**Acesso Ultimate**\
8 canais fixos · 72 filtros · até 64 itens/t. Confira a permissão de escrita.

**Acesso Quantum**\
16 canais fixos · 144 filtros · até 128 itens/t. Confira a permissão de escrita.

**Acesso Singularity**\
32 canais fixos · 288 filtros · até 256 itens/t. Confira a permissão de escrita.

<a id="g48"></a>

## Interfaces de máquinas

O jogador escolhe as faces de entrada e saída. A interface bloqueia entradas incompatíveis e monitora o retorno. O processamento segue o ritmo da máquina externa. Também disponível em bloco.

**Interface Basic**\
1 canal fixo · 9 filtros · até 8 itens/t. Configure o retorno.

**Interface Advanced**\
2 canais fixos · 18 filtros · até 16 itens/t. Configure o retorno.

**Interface Elite**\
4 canais fixos · 36 filtros · até 32 itens/t. Configure o retorno.

**Interface Ultimate**\
8 canais fixos · 72 filtros · até 64 itens/t. Configure o retorno.

**Interface Quantum**\
16 canais fixos · 144 filtros · até 128 itens/t. Configure o retorno.

**Interface Singularity**\
32 canais fixos · 288 filtros · até 256 itens/t. Configure o retorno.

<a id="g49"></a>

## Servidores de cálculo

Proposta de seis chassis. A reserva inclui os módulos instalados. Uma troca de CPU, GPU ou RAM mantém o custo de conexão do chassi. As posições internas aparecem no painel do rack.

**Cálculo Basic**\
2 canais fixos · 1 fila de planejamento. Ligue-o ao domínio do Fabricator.

**Cálculo Advanced**\
4 canais fixos · 2 filas de planejamento. Ligue-o ao domínio do Fabricator.

**Cálculo Elite**\
8 canais fixos · 4 filas de planejamento. Ligue-o ao domínio do Fabricator.

**Cálculo Ultimate**\
16 canais fixos · 8 filas de planejamento. Ligue-o ao domínio do Fabricator.

**Cálculo Quantum**\
32 canais fixos · 16 filas de planejamento. Ligue-o ao domínio do Fabricator.

**Cálculo Singularity**\
64 canais fixos · 32 filas de planejamento. Ligue-o ao domínio do Fabricator.

<a id="g50"></a>

## Servidores de armazenamento

Proposta de seis chassis. A reserva inclui os módulos instalados. Uma troca de CPU, GPU ou RAM mantém o custo de conexão do chassi. As posições internas aparecem no painel do rack.

**Discos Basic**\
2 canais fixos · 16 baias de SSD. Ejete o SSD antes da troca.

**Discos Advanced**\
4 canais fixos · 32 baias de SSD. Ejete o SSD antes da troca.

**Discos Elite**\
8 canais fixos · 64 baias de SSD. Ejete o SSD antes da troca.

**Discos Ultimate**\
16 canais fixos · 128 baias de SSD. Ejete o SSD antes da troca.

**Discos Quantum**\
32 canais fixos · 256 baias de SSD. Ejete o SSD antes da troca.

**Discos Singularity**\
64 canais fixos · 512 baias de SSD. Ejete o SSD antes da troca.

<a id="g51"></a>

## Servidores químicos

Proposta de seis chassis. A reserva inclui os módulos instalados. Uma troca de CPU, GPU ou RAM mantém o custo de conexão do chassi. As posições internas aparecem no painel do rack.

**Química Basic**\
2 canais fixos · 1 fila de processamento químico.

**Química Advanced**\
4 canais fixos · 2 filas de processamento químico.

**Química Elite**\
8 canais fixos · 4 filas de processamento químico.

**Química Ultimate**\
16 canais fixos · 8 filas de processamento químico.

**Química Quantum**\
32 canais fixos · 16 filas de processamento químico.

**Química Singularity**\
64 canais fixos · 32 filas de processamento químico.

<a id="g52"></a>

## Peças de bancada

A primeira linha usa materiais comuns. Os moldes voltam ao inventário após cada operação. A prensa e o forno aceitam alimentação manual. O jogador pode montar cada etapa antes de ligar o primeiro controlador.

**Chassi grafite**\
Forma a estrutura das primeiras máquinas. 4 ferros + 2 pedras lisas + 1 carvão → 1 chassi na bancada.

**Placa virgem**\
Recebe os componentes de cada circuito. 2 cobres + 1 vidro + 1 redstone → 2 placas de circuito na bancada.

**Pastilha de silício**\
Une o circuito à redstone para formar o processador. 1 quartzo do Nether → 1 pastilha no forno.

**Matriz de precisão**\
Dá forma às peças na prensa e pode ser reutilizada. 4 ferros + 1 ouro + 1 quartzo → 1 matriz reutilizável na bancada.

**Prensa de circuitos**\
Estampa contatos, circuitos e processadores. 1 chassi + 2 pistões + 1 matriz + 2 redstones → 1 prensa na bancada.

**Circuito lógico**\
Define a função do processador lógico. Na prensa, 1 placa virgem + 1 ouro → 1 circuito lógico.

**Circuito de cálculo**\
Habilita o planejamento no processador de cálculo. Na prensa, 1 placa virgem + 1 quartzo → 1 circuito de cálculo.

**Circuito de engenharia**\
Prepara o processador usado na fabricação de precisão. Na prensa, 1 placa virgem + 1 diamante → 1 circuito de engenharia.

**Contato de rede**\
Forma os terminais do soquete NX e da carcaça de SSD. Na prensa, 1 cobre + 1 ouro → 4 contatos.

<a id="g53"></a>

## Processadores e memória

A prensa une um circuito, uma pastilha de silício e uma redstone por processador. O circuito define o papel da peça. Essas peças de fabricação entram nas receitas dos equipamentos e das CPUs instaláveis.

**Processador lógico**\
Usa circuito lógico. Alimenta o reconhecimento de padrões e a indexação dos SSDs.

**Processador de cálculo**\
Usa circuito de cálculo. Serve ao planejamento de receitas e à memória.

**Processador de engenharia**\
Usa circuito de engenharia. Controla o Fabricator e as etapas de precisão.

**Célula de memória**\
Compõe a memória dos módulos de RAM. 2 pastilhas + 1 processador de cálculo + 2 cobres → 1 célula na bancada.

**Núcleo de 1K**\
Define a capacidade do SSD inicial. 1 processador lógico + 2 quartzos + 4 redstones → 1 núcleo na bancada.

**Carcaça de SSD**\
Protege o núcleo e encaixa o disco no drive. 2 ferros + 1 vidro + 1 contato → 1 carcaça na bancada.

**Filamento óptico**\
Conduz luz nas fibras e nos circuitos fotônicos. 2 vidros + 1 quartzo → 4 filamentos na prensa.

**Soquete NX**\
Recebe a CPU na placa-mãe. 4 contatos + 1 placa virgem + 1 ferro → 1 soquete na prensa.

**Base de padrão**\
Recebe a pastilha para virar um padrão gravável. 1 vidro + 1 cobre + 1 redstone → 2 bases. Cada base com 1 pastilha gera 1 padrão vazio.

<a id="g54"></a>

## Produção avançada

Estas máquinas têm entrada manual e aceitam automação pelas interfaces. Os insumos especiais pertencem ao Nexus. A receita de uma estação só usa produtos de estações anteriores.

**Forno de liga**\
Funde metais e estabiliza cristais. 1 forno de fundição + 1 chassi + 2 processadores de engenharia → 1 forno na bancada.

**Liga condutora**\
Forma as trilhas do gravador óptico. 2 cobres + 1 ouro + 1 redstone → 2 lingotes no forno de liga.

**Cristal estabilizado**\
Serve de base para gravar o circuito fotônico. 1 ametista + 2 quartzos + 1 pó de pedra luminosa → 1 cristal no forno de liga.

**Gravador óptico**\
Grava trilhas fotônicas no cristal estabilizado. 1 chassi + 2 ligas + 2 filamentos + 1 processador de cálculo → 1 gravador na bancada.

**Circuito fotônico**\
Entra na câmara criogênica e no núcleo quântico. 1 cristal estabilizado + 2 filamentos + 1 processador lógico → 1 circuito no gravador.

**Câmara criogênica**\
Produz cerâmica fria, núcleos e matrizes. 1 chassi + 2 circuitos fotônicos + 2 ligas + 2 gelos compactados → 1 câmara na bancada.

**Cerâmica fria**\
Isola o núcleo durante a montagem criogênica. 2 fragmentos de prismarinho + 1 gelo compactado + 1 liga → 2 placas na câmara.

**Núcleo quântico**\
Alimenta a fabricação da matriz singular. 2 circuitos fotônicos + 2 cerâmicas + 1 pérola do End + 1 processador de engenharia → 1 núcleo na câmara.

**Matriz singular**\
Componente final para os equipamentos Singularity. 4 núcleos quânticos + 1 barra de netherita + 1 estrela do Nether + 2 cristais estabilizados → 1 matriz na câmara.

<a id="g55"></a>

## Módulos de face

Instale a peça na ponta do cabo, voltada para o inventário. Cada face recebe uma função. A ponta ocupa apenas parte do espaço do cabo.

**Importador · face**\
A seta entra na rede. Retira itens do baú tocado pela base. Instale na origem.

**Exportador · face**\
A seta sai da rede. Abastece o inventário da máquina. Instale no destino.

**Acesso externo · face**\
O elo duplo publica o estoque do bloco vizinho. Confira a permissão de escrita.

**Interface · face**\
Separa a entrada e o retorno de lotes na face conectada. Configure o retorno.

**Porta de fluido · face**\
Conecta a rede ao bocal de um tanque.

**Porta química · face**\
Publica o conteúdo de um reservatório químico.

**Provedor · face**\
Expõe padrões ao Fabricator encostado nesta face. Escolha a máquina de destino.

**Emissor de nível · face**\
Emite redstone quando o estoque cruza o limite.

**Monitor · face**\
Exibe na parede a quantidade do recurso escolhido.

<a id="g56"></a>

## Versões de bloco

O corpo integral possui conexões nas faces disponíveis. Converter entre formatos preserva o tier, a reserva fixa e a configuração compatível.

**Importador · bloco**\
A seta entra na rede. Retira itens do baú tocado pela base. Instale na origem.

**Exportador · bloco**\
A seta sai da rede. Abastece o inventário da máquina. Instale no destino.

**Acesso externo · bloco**\
O elo duplo publica o estoque do bloco vizinho. Confira a permissão de escrita.

**Interface · bloco**\
Separa a entrada e o retorno de lotes na face conectada. Configure o retorno.

**Porta de fluido · bloco**\
Conecta a rede ao bocal de um tanque.

**Porta química · bloco**\
Publica o conteúdo de um reservatório químico.

**Provedor · bloco**\
Expõe padrões ao Fabricator encostado nesta face. Escolha a máquina de destino.

**Emissor de nível · bloco**\
Emite redstone quando o estoque cruza o limite.

**Monitor · bloco**\
Exibe na parede a quantidade do recurso escolhido.

<a id="g57"></a>

## Cinco referências, uma rede

O objetivo é permitir que o jogador construa no Nexus as automações que usaria com os cinco mods de referência. Os capítulos seguintes especificam as operações esperadas, os limites e os testes a executar no Minecraft 1.21.1.

| Referência | Entregas previstas |
|---|---|
| AE2 | Rede, armazenamento, filtros, fabricação, terminais, acesso remoto, periféricos de mundo e ferramentas manuais. |
| AdvancedAE | Cálculo compartilhado, controle de estoque, monitoramento de vazão, processamento de alta energia e armadura conectada. |
| ExtendedAE | Operações em lote, máquinas paralelas, matriz de montagem e automação precisa de interfaces e recipientes. |
| MEGA Cells | Grandes capacidades, mídias portáteis, compressão reversível, armazenamento de um recurso e energia de alta densidade. |
| Applied Mekanistics | Químicos, receitas mistas, acesso a QIO, túneis e tanques externos com regras de compatibilidade. |

### Limites definidos pelo jogador

Ficam fora do projeto o armazenamento espacial de regiões e a troca automática de ferramentas. A ponte dimensional conecta redes a distância. A chave de serviço, o analisador e o copiador continuam sob controle manual.

### O que conta como equivalente

O jogador precisa obter o mesmo resultado na tarefa de referência, inclusive quando o destino enche ou a rede perde energia. O Nexus usa equipamentos próprios, reservas fixas por tier, até quatro servidores por cluster e componentes instalados pela interface do rack.

> Esta matriz amplia o escopo da edição anterior. As fichas a seguir descrevem metas de projeto. O catálogo reúne os conceitos visuais existentes. As novas funções ainda precisam de implementação, arte complementar e testes por versão.

<a id="g58"></a>

## Rede e fabricação

O mesmo terminal consulta saldos locais, remotos e externos. O jogador escolhe onde guardar, para onde enviar e como fabricar. A reserva por tier continua ativa enquanto o dispositivo estiver conectado.

| Função | Comportamento previsto no Nexus | Como verificar |
|---|---|---|
| Armazenamento | Drive, baia de leitura de um disco, bancada de partição, migração de saldos e filtros de visualização por terminal. | Ocultar minérios em um terminal e conferir o mesmo saldo no segundo. |
| Sub-redes | Isolador de dados permite alimentar um setor separado. Um interruptor de rede controla a conexão por redstone. | Abrir o interruptor e confirmar que o trecho isolado perde o acesso ao estoque principal. |
| Túneis | Vincular entradas e saídas por frequência e tipo de recurso. Prever dados, itens, fluidos, energia e redstone. | Parear duas linhas distintas, mudar uma frequência e verificar o isolamento. |
| Receitas | Codificar bancada, corte de pedra, ferraria e processamento externo. Preservar moldes, componentes e recipientes conforme a receita. | Conferir o resultado de uma melhoria de ferramenta e o consumo de cada ingrediente. |
| Reposição | A interface mantém uma quantidade alvo. A rede solicita só a diferença entre meta, saldo e lotes pendentes. | Com 40 no estoque e 8 a caminho, pedir apenas 16 para atingir 64. |
| Acesso sem fio | Parear terminais, ampliar cobertura por cartões e invalidar chaves revogadas. | Sair do alcance e reconectar sem repetir o pedido. |

> O editor em lote agrupa receitas repetidas e deixa o jogador escolher rotas alternativas. O consumo do provedor permanece fixo mesmo quando parte dos padrões está desativada.

Referência funcional · [AE2](https://guide.appliedenergistics.org/1.21/). Especificação para desenvolvimento. Validação em jogo pendente.

<a id="g59"></a>

## Interação com o mundo

Os dois planos são periféricos de face com desenho próprio. A colocação usa uma moldura aberta com quatro guias. A coleta usa uma boca recuada com lâminas voltadas para dentro.

| Função | Comportamento previsto no Nexus | Como verificar |
|---|---|---|
| Plano de colocação | Recebe itens encaminhados à face. O modo escolhido posiciona o bloco no espaço adjacente ou solta a unidade no mundo. | Bloquear o espaço dianteiro. O item deve continuar na origem até haver lugar. |
| Plano de coleta | Quebra o bloco à frente e captura itens que tocam a face. Confere proteção da área e destino dos produtos. | Encher o destino antes da operação. O bloco deve permanecer no mundo. |
| Encantamentos | A coleta considera Fortuna ou Toque Suave conforme o equipamento. Quando houver resultado variável, usar um buffer reservado antes da quebra. | Validar o saldo com drops múltiplos, sem repetir o sorteio durante uma tentativa. |
| Materiais | Cristais próprios, crescimento acelerado, carga elétrica de componentes e condensação de excedentes autorizados. | Produzir um cristal avançado e validar o filtro do condensador com itens protegidos. |
| Ferramentas | Pintor de cabos, chave, analisador e cópia de configuração acionados manualmente. | Pintar duas linhas do mesmo tier e conferir que mantêm os canais. |
| Áreas ativas | Âncora opcional de atividade sujeita às permissões e limites do servidor. | Negar a carga da área e conferir que os pedidos ficam suspensos. |

> Exemplo de automação · um plano coloca minério e o outro recolhe os produtos. A rede deve separar a origem do minério do destino dos drops para evitar recirculação.

Referência funcional · [AE2](https://guide.appliedenergistics.org/1.21/). Especificação para desenvolvimento. Validação em jogo pendente.

<a id="g60"></a>

## Processamento compartilhado

Servidores de cálculo compartilham filas, RAM de planejamento e capacidade de despacho dentro do mesmo cluster. O Fabricator ou a máquina externa continua executando a receita física.

| Função | Comportamento previsto no Nexus | Como verificar |
|---|---|---|
| Computador quântico | Vários pedidos concorrem pelo conjunto de memória e coprocessadores. O agendador concede tempo a cada fila elegível. | Enviar um lote longo e três curtos. Registrar o avanço das quatro filas. |
| Ampliação | Módulos de memória e paralelismo ampliam a capacidade útil do rack. Multiplicadores de até 4× ficam sujeitos ao orçamento térmico e aos testes. | Trocar o módulo e conferir filas, energia e temperatura. Os canais seguem o chassi. |
| Receita por face | Cada ingrediente guarda destino e lado de entrada. O retorno pode usar outra face. | Enviar minério por cima e combustível pela lateral com um único padrão. |
| Fabricação contínua | Um módulo de reposição consulta o estoque e alimenta o Fabricator até alcançar a meta. Reutiliza a reserva de ingredientes do planejador. | Manter 64 placas e confirmar a interrupção ao atingir a meta. |
| Câmara de reação | Estação específica para processos de alta energia com entradas sólidas e fluidas. Separar o programa de reação do resfriamento criogênico. | Retirar energia a meio ciclo e retomar a mesma operação. |

> A quantidade de pedidos abertos depende da memória e das filas. As conclusões continuam limitadas por tick. O teste de referência é a vazão sustentada e a integridade dos saldos.

Referência funcional · [AdvancedAE](https://www.curseforge.com/minecraft/mc-mods/advancedae). Especificação para desenvolvimento. Validação em jogo pendente.

<a id="g61"></a>

## Controle de estoque e armadura

O jogador escolhe modos no módulo de face ou no bloco integral. O visor do console informa o fluxo efetivo, incluídas as devoluções.

| Função | Comportamento previsto no Nexus | Como verificar |
|---|---|---|
| Exportação por meta | Completar apenas o que falta em cada posição, respeitando os limites da máquina. | Com 60 lingotes e meta de 64, enviar quatro. |
| Entrada e saída | Alimentar posições configuradas e recolher produtos de saída. Bloquear o retorno imediato de um ingrediente necessário. | Manter dois insumos enquanto o resultado volta ao drive. |
| Regulação | Combinar reposição com retirada de excedentes. Usar margem configurável para evitar oscilações. | Com meta de 64 e saldo de 80, devolver 16 quando a margem for zero. |
| Vazão | Registrar entradas, saídas e saldo líquido por tick, segundo ou minuto para itens e fluidos. Energia depende de uma fonte de medição compatível. | Inserir 100 e retirar 30. Mostrar entradas 100, saídas 30 e saldo +70. |
| Conjunto conectado | Capacete, peitoral, calças e botas vinculados à rede. Planejar visão noturna, voo com frenagem e abastecimento autorizado pela bateria. | Sair da cobertura. O equipamento usa a reserva local e sinaliza a perda do vínculo. |
| Controle de uso | A interface mostra carga, alcance, módulos habilitados e consumo estimado. Voo requer reserva para pouso. | Simular queda de energia em voo e verificar a transição para descida controlada. |

> A armadura depende de pareamento e permissões individuais. As ações sobre ferramentas continuam manuais.

Referência funcional · [AdvancedAE](https://www.curseforge.com/minecraft/mc-mods/advancedae). Especificação para desenvolvimento. Validação em jogo pendente.

<a id="g62"></a>

## Automação e padrões em escala

O objetivo é reduzir operações repetitivas sem reduzir o custo fixo das máquinas. As mesmas funções devem aparecer na versão de face quando houver espaço físico compatível.

| Função | Comportamento previsto no Nexus | Como verificar |
|---|---|---|
| Editor remoto | Ler, mover, clonar e alterar vários padrões a partir do terminal local ou portátil. Exibir prévia e vagas antes de aplicar. | Mudar uma entrada em 36 padrões e rever os afetados. Clones consomem padrões vazios. |
| Provedor e interface | O tier Elite oferece 36 posições em quatro canais. Distribuir o conjunto por destino e aplicar configurações em massa. | Com 35 posições usadas, inserir uma receita e recusar a seguinte. |
| Transferência | Seleção por tag ou mod, exportação por slot e importação acelerada. Ultimate prevê 64 itens/t frente a 8 no Basic. | Enviar apenas ao segundo slot e conferir taxa e sobras. |
| Plano ativo | Em modo pulso, posicionar um bloco por borda de subida de redstone. | Manter o sinal alto durante vinte ticks. Posicionar uma vez. |
| Fontes dedicadas | Módulos de água e pedregulho produzem sob demanda com limites por tick. O catálogo expõe uma fonte por recurso. | Pedir água com tanque cheio. Parar a produção até receber espaço. |
| Ligação remota | Um par de rádios direcionais prolonga o segmento na mesma dimensão. Reserva de canais e limites de alcance continuam valendo. | Desligar uma ponta e verificar a recuperação da rota. |

> A prévia do editor valida os ingredientes substituídos na receita de destino. Um padrão inválido fica marcado sem consumir o material do novo padrão.

Referência funcional · [ExtendedAE](https://www.curseforge.com/minecraft/mc-mods/ex-pattern-provider). Especificação para desenvolvimento. Validação em jogo pendente.

<a id="g63"></a>

## Matriz de fabricação

Uma matriz reúne bandejas de fabricação, provedores e núcleos de despacho numa estrutura gerenciada por um console. Ela compartilha as máquinas e suas filas dentro da rede.

| Função | Comportamento previsto no Nexus | Como verificar |
|---|---|---|
| Montagem | Montar a estrutura, encaixar pelo menos um módulo de receita e um de fabricação e ligar a alimentação. | Remover o núcleo de receitas. A prévia indica a peça ausente. |
| Reserva | Cada módulo conserva a reserva fixa do equipamento equivalente. A matriz calcula o total antes de ativar os módulos. | Dois Fabricators Elite e um provedor Elite devem ocupar 12 canais. |
| Ritmo | Um Singularity tem 32 linhas, ciclo de quatro ticks e alvo de oito conclusões por tick. Quatro unidades chegam a 32 conclusões/t e oito a 64/t com folga. | A 20 TPS, medir até 160, 640 e 1.280 crafts/s em condições ideais. Conferir também a latência do primeiro resultado. |
| Prensa e carregador | Bandejas paralelas permitem imprimir circuitos e carregar várias peças em ciclos independentes. | Interromper uma saída e manter as demais linhas ativas. |
| Cristais | Módulo de crescimento e restauração para os cristais próprios do Nexus. | Restaurar uma semente danificada e confirmar os custos de material e energia. |
| Envasadora | Encher e esvaziar recipientes, com saídas separadas para o recipiente e o conteúdo. | Esvaziar quatro baldes de água. Confirmar quatro vazios e 4.000 mB no tanque. |

> Os valores do Singularity são metas de projeto. A igualdade proposta com o Extended Molecular Assembler se refere ao teto de vazão. O desempenho do Nexus ainda precisa ser medido.

Referência funcional · [ExtendedAE](https://www.curseforge.com/minecraft/mc-mods/ex-pattern-provider). Especificação para desenvolvimento. Validação em jogo pendente.

<a id="g64"></a>

## Mídias de grande capacidade

A linha de discos inclui as faixas de 1M a 256M para itens, fluidos e químicos. O custo em bytes do disco de itens e os tipos progressivos seguem a tabela do Nexus.

| Função | Comportamento previsto no Nexus | Como verificar |
|---|---|---|
| Disco portátil | Uma carcaça com interface e bateria aceita um núcleo. O jogador abre o inventário do disco diretamente na mão. | Levar um disco a outro setor sem cobertura e retirar itens com a bateria carregada. |
| Volume extremo | Além do SSD de volume de 64×, prever um cofre para uma única variante com contador de precisão arbitrária e limite prático de persistência. | Ultrapassar 2³¹ unidades e validar inserção, retirada e recarga do mundo. |
| Compactação | Grupos de conversão reversível compartilham um saldo na menor unidade. Um adaptador oferece as formas descompactadas ao autocraft. | Com 81 pepitas, pedir um bloco. O saldo deve chegar a zero em todas as visualizações. |
| Memória de fabricação | Bancos de 1M a 256M de planejamento, módulo de quatro vias e monitor de tarefas. | Dividir um pedido entre quatro vias e comparar o saldo total reservado. |
| Provedor ampliado | O Advanced aceita 18 padrões em dois canais. Os demais tiers crescem até 288 por bloco. | Verificar que o último padrão e o primeiro custam a mesma reserva do tier. |
| Energia densa | Bateria estacionária de grande capacidade e cartão para ampliar a carga de terminais e mídias portáteis. | Retirar o cartão com carga alta. Impedir a perda silenciosa do excedente. |

> A proposta de cofre trabalha com uma identidade de item. O limite de tipos dos SSDs convencionais permanece em vigor. Conversões com perda ou componentes incompatíveis exigem receitas separadas.

Referência funcional · [MEGA Cells](https://www.curseforge.com/minecraft/mc-mods/mega-cells). Especificação para desenvolvimento. Validação em jogo pendente.

<a id="g65"></a>

## Mekanism e acesso a QIO

A instalação do Mekanism habilita o adaptador químico. Acesso externo à frequência QIO e armazenamento químico interno têm finalidades distintas.

| Função | Comportamento previsto no Nexus | Como verificar |
|---|---|---|
| Disco químico | Carcaça de ósmio para componentes de 1K, 4K, 16K e 64K, com expansão pela linha de alta capacidade. | Inserir dois químicos comuns, ejetar o SSD e verificar os saldos ao reinstalá-lo. |
| Tanques e tubos | Importador, exportador e acesso externo usam os lados autorizados do reservatório. A interface aceita tubo pressurizado compatível. | Ler o tanque pela face permitida e bloquear a face desabilitada. |
| Substâncias restritas | Recusar químicos radioativos nos SSDs. Expor o saldo de um recipiente externo apenas pelas operações que ele permitir. | Verificar que uma transferência rejeitada conserva o conteúdo no recipiente original. |
| Túnel químico | Vincular pontas por frequência, limitar a vazão pelo destino e impedir mistura de substâncias incompatíveis. | Alternar o destino entre dois tanques e conferir o saldo residual no percurso. |
| Receita mista | Registrar entradas de itens e químicos com unidades explícitas. Reservar cada recurso antes do envio. | Esgotar um reagente e verificar a pausa antes do consumo do segundo. |
| QIO | Acoplar o acesso externo ao QIO Dashboard. Respeitar frequência e permissões. Evitar dupla contagem quando houver dois painéis da mesma origem. | Publicar 100 itens por dois painéis. Exibir 100, retirar 30 e verificar 70 na frequência. |

> Sem o adaptador, os registros químicos ficam preservados para recuperação. A validação precisa usar a versão do Mekanism do modpack escolhido.

Referência funcional · [Applied Mekanistics](https://www.curseforge.com/minecraft/mc-mods/applied-mekanistics). Especificação para desenvolvimento. Validação em jogo pendente.

<a id="glossario"></a>

## Glossário com exemplos

São 131 verbetes. Procure pelo nome ou use Ctrl+F para localizar uma sigla ou sinônimo. Volte ao [primeiro exercício](#g5) para usar os conceitos na prática.

**Para começar** · O cabo entra na **porta**. A tela prende-se à **face** do cabo. O terminal ocupa um **canal**. O disco encaixa na **baia** do drive. Um **slot** é uma posição individual, por exemplo o espaço onde você coloca um padrão em branco.

[A](#letra-a) · [B](#letra-b) · [C](#letra-c) · [D](#letra-d) · [E](#letra-e) · [F](#letra-f) · [G](#letra-g) · [I](#letra-i) · [J](#letra-j) · [K](#letra-k) · [L](#letra-l) · [M](#letra-m) · [N](#letra-n) · [O](#letra-o) · [P](#letra-p) · [Q](#letra-q) · [R](#letra-r) · [S](#letra-s) · [T](#letra-t) · [U](#letra-u) · [V](#letra-v)

<a id="letra-a"></a>

### A · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Acesso externo ou barramento de armazenamento** | Conector que permite consultar recursos no recipiente original. | Ao desligar o acesso, o ferro desaparece do terminal, mas permanece no baú. |
| **Adaptador de integração** | Código que traduz as funções específicas de outro mod para o Nexus. | O adaptador pode identificar qual tanque recebe água. |
| **Afixo** | Propriedade especial que modifica um equipamento. | Duas espadas do Apotheosis podem ter bônus de dano diferentes. |
| **Árvore de receitas** | Lista organizada das dependências de um produto. | Picareta precisa de gravetos, que precisam de tábuas, que vêm de troncos. |
| **Autocraft ou fabricação automática** | Execução de receitas ensinadas à rede mediante pedido. | Encomende uma picareta e deixe a rede fazer os gravetos que faltam. |

<a id="letra-b"></a>

### B · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Baia** | Espaço físico onde se encaixa uma unidade removível, geralmente um disco. | Um drive de 8 baias com 3 SSDs instalados aceita mais 5 discos. |
| **Bandeja** | Suporte removível para um conjunto de peças. | Abra o vidro para conferir em qual bandeja está a CPU. |
| **Bloco integral** | Versão do aparelho que ocupa um cubo inteiro do mundo. | Embutir o terminal no lugar de um bloco da parede. |
| **Bloqueio por lote** | Regra que impede o envio de uma rodada antes da conclusão da anterior. | Espere as poções prontas antes de enviar novos frascos. |
| **Buffer** | Espaço de espera entre duas operações. | Se o destino encher, o buffer segura o lote até haver espaço. |
| **Byte ou B** | Unidade de espaço virtual cobrada pelo armazenamento. | No SSD de 1K, cadastrar um tipo custa 8 B e guardar as primeiras oito unidades custa mais 1 B. |

<a id="letra-c"></a>

### C · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Cache** | Cópia temporária de informações usadas com frequência. | O terminal reaproveita uma consulta recente em vez de reler os baús toda vez. |
| **Canal** | Unidade da capacidade de conexão da rede. Fica reservada enquanto o aparelho está conectado, mesmo parado. | Um cabo de 8 com um provedor Elite de 4 ainda comporta quatro aparelhos de 1. |
| **Capability** | Interface técnica pela qual outro mod informa operações de automação disponíveis. | Um baú permite consultar seus slots pelo lado acessível. |
| **Carga térmica** | Calor produzido pelos equipamentos em funcionamento. | Dois servidores trabalhando podem exigir mais refrigeração que apenas um. |
| **CAT** | Nome de uma classe de cabo do Nexus. Os números de canais seguem as regras do jogo. | CAT 6 transporta 16 canais e CAT 7 transporta 32. |
| **Catalisador ou molde reutilizável** | Peça exigida pela máquina que permanece disponível após o processo. | Uma matriz de precisão permanece na prensa após estampar uma peça. |
| **Chiller** | Máquina que usa energia para resfriar o fluido do circuito. | Ligue o chiller quando o radiador já não conseguir manter a temperatura prevista. |
| **Chunk** | Região do mundo que o jogo carrega e descarrega em conjunto. | Se a máquina estiver em uma região descarregada, o pedido pode precisar aguardar. |
| **Ciclo de receitas** | Dependência que retorna ao próprio ponto de partida sem produzir o que falta. | Sem ferro inicial, tentar obter um bloco de lingotes e os lingotes desse mesmo bloco gera um ciclo. |
| **Cluster** | Conjunto de até quatro servidores de rede ligados à mesma central. | Quatro servidores com 2.048 canais cada totalizam até 8.192, respeitando os limites locais. |
| **Codificar ou gravar** | Salvar os ingredientes, as quantidades e o resultado em um padrão. | Grave a receita de um lingote a partir do minério. |
| **Comparação flexível** | Regra que ignora certas diferenças apenas ao selecionar itens. | Filtre espadas com qualquer desgaste sem apagar a durabilidade de cada uma. |
| **Componentes de dados ou NBT** | Informações que descrevem detalhes de uma unidade. O formato depende da versão e do mod. | Ao retirar uma espada, preserve nome, desgaste, gemas e encantamentos. |
| **Compressão** | Conversão reversível entre unidades e formas compactas de um recurso. | Se a receita permitir, nove lingotes viram um bloco e podem voltar a nove lingotes. |
| **Controlador** | Equipamento que administra conexões e autoriza o funcionamento da rede. | O compacto fornece até 16 canais se as conexões permitirem. |
| **Coprocessador** | Componente auxiliar que ajuda a coordenar trabalhos simultâneos. | Planeje a fabricação de fios enquanto outra máquina prepara placas. |
| **CPU ou processador NX** | Peça que define, no servidor de rede, o teto de canais locais. | Uma CPU de 128 com uma única saída de 64 deixa parte da capacidade sem acesso. |
| **Craft ou fabricação** | Transformação de ingredientes em um produto. | Transforme tábuas em gravetos na bancada. |

<a id="letra-d"></a>

### D · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **DATA** | Porta da placa de rede para aparelhos. | Conecte o terminal ou o switch à saída DATA. |
| **Déficit** | Quantidade que falta para atender ao pedido. | Um aparelho de 8 encontra 5 livres. Faltam 3. |
| **Dependência** | Ingrediente ou etapa necessária antes de outra tarefa. | O vidro precisa estar pronto antes da fabricação de frascos. |
| **Derivação** | Ponto em que um caminho se divide. | Uma peça em T leva o cabo para dois corredores. |
| **Dissipador** | Peça que facilita a saída de calor de um componente. | Use um dissipador em um servidor de baixa carga térmica. |
| **Domínio** | Grupo administrado em conjunto, com regras próprias de acesso e conexão. | A mina pode compartilhar carvão com a oficina sem entregar o controle de seus canais. |
| **Drive** | Aparelho com baias que conecta discos à rede. | Um drive vazio está conectado, mas ainda precisa de um SSD para guardar itens. |

<a id="letra-e"></a>

### E · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Editor em lote** | Tela que reúne várias receitas relacionadas para aprovação conjunta. | Escolha a madeira em uma aba e o tipo de graveto em outra antes de gravar. |
| **Emissor de nível** | Dispositivo que produz sinal conforme a quantidade em estoque. | Ligue a produção quando houver menos de 100 lingotes. |
| **Enlace** | Ligação entre dois pontos de rede. | O cabo que liga dois gabinetes forma um enlace. |
| **Estoque disponível** | Parcela que pode ser usada depois de descontar as reservas. | Há 30 lingotes, mas 12 já estão comprometidos. Restam 18 para outro pedido. |
| **Exportador** | Peça que envia recursos da rede para outro inventário. | Abasteça uma fornalha com carvão guardado no SSD. |

<a id="letra-f"></a>

### F · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Fabricator ou montador** | Máquina que efetivamente executa as receitas de bancada. | O servidor calcula a quantidade de gravetos. O Fabricator fabrica os gravetos. |
| **Face** | Um dos seis lados de um bloco. | O topo de um forno é uma face. A parte de trás é outra. |
| **Face absoluta** | Lado definido pelos pontos cardeais do mundo. | Uma saída a norte permanece a norte após girar a máquina. |
| **Face relativa** | Lado definido pela frente do equipamento. | Ao girar a máquina, a entrada esquerda gira com ela. |
| **Fachada** | Revestimento que disfarça uma instalação. | Cubra um cabo com pedra para combinar com a parede. |
| **Farm** | Instalação que produz recursos repetidamente. | Uma farm de esqueletos fornece ossos e flechas. |
| **FE** | Unidade de energia usada pela instalação. | Uma bateria com 1.000 FE pode sustentar um consumo de 10 FE por tick durante 100 ticks, sem perdas. |
| **FE/t** | Quantidade de energia produzida ou consumida em cada atualização do jogo. | Duas máquinas de 40 FE/t exigem juntas 80 FE/t enquanto trabalham. |
| **Fibra óptica** | Família de cabos com maior capacidade. | Troque o CAT 8 de 64 pela fibra de 128 se a porta também comportar a carga. |
| **Fila** | Lista de pedidos que aguardam atendimento. | Uma segunda espada aguarda o Fabricator ocupado terminar a primeira. |
| **Filtro** | Regra que permite ou bloqueia determinados recursos. | Autorize apenas ossos no importador da farm. |
| **Frequência** | Identificador que associa pontos de comunicação. | Selecione a mesma frequência nas duas pontas do túnel de minério. |

<a id="letra-g"></a>

### G · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Gargalo** | Parte que mais restringe o conjunto. | A CPU tem 40 livres, mas o cabo só tem 2. O cabo impede instalar um aparelho de 4. |
| **Gateway** | Equipamento que permite compartilhar recursos autorizados entre redes independentes. | A oficina usa o ferro da mina, mas os canais da mina continuam lá. |
| **GB de RAM** | Medida da memória virtual do servidor montado no jogo. | Um pente de 4 GB aumenta a capacidade de planejamento do rack, sem instalar memória no computador real. |
| **GPU ou placa de vídeo** | No Nexus, componente que distribui operações simultâneas de fabricação. | Duas máquinas livres podem receber etapas independentes se houver capacidade de cálculo. |

<a id="letra-i"></a>

### I · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Importador** | Peça que move recursos de fora para dentro da rede. | Recolha pedras de um baú da pedreira para um SSD. |
| **Insumo** | Material usado durante uma operação. | A areia é o insumo da receita de vidro. |
| **Interface** | Ponto de troca configurável entre uma máquina e a rede. | Deixe ferro disponível para uma máquina e recolha o produto por outro caminho. |
| **Inventário** | Conjunto de posições disponíveis para guardar ou processar itens. | O baú tem um inventário. O jogador tem outro. |

<a id="letra-j"></a>

### J · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **JEI ou EMI** | Mod de consulta de itens e receitas. | Abra a receita de um circuito para descobrir qual prensa aceita os ingredientes. |

<a id="letra-k"></a>

### K · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **K e M** | Escalas de capacidade dos discos. Cada passo multiplica o anterior por 1.024. | 1K representa 1.024 B. Um SSD de 1M oferece 1.024 vezes a capacidade de um de 1K. |

<a id="letra-l"></a>

### L · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Limite de tipos** | Máximo de variantes distintas que o disco pode cadastrar. | Com 63 tipos no SSD de 16K, ainda cabe mais pedra já cadastrada se sobrarem bytes. |
| **LINK** | Porta integrada que reúne servidores na central. | Use uma fibra por servidor. A conexão é automática. |
| **Lote** | Conjunto de materiais enviado para uma rodada de produção. | Entregue os frascos e ingredientes de uma rodada antes de iniciar outra. |

<a id="letra-m"></a>

### M · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **mB ou milibalde** | Unidade de volume de fluido. Um balde comum equivale a 1.000 mB. | Quatro porções de 250 mB enchem um balde. |
| **Modpack** | Pacote de mods e configurações usados juntos. | O ATM10 pode definir receitas específicas para as máquinas da base. |
| **MSPT** | Tempo médio de trabalho do servidor em milissegundos por tick. | A 60 ms por tick de forma contínua, o servidor não consegue sustentar 20 TPS. |
| **Multibloco** | Máquina formada por vários blocos montados em uma estrutura. | Uma estrutura pode ter uma porta de entrada separada da parede do gabinete. |

<a id="letra-n"></a>

### N · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **NeoForge** | Plataforma usada para carregar mods e fornecer integrações no jogo. | O Nexus é planejado para Minecraft 1.21.1 com NeoForge. |
| **NIC ou placa de rede** | Peça que fornece portas de dados e limita cada ligação. | Duas portas de 8 atendem dois ramais de 8. Uma saída sozinha continua em 8. |

<a id="letra-o"></a>

### O · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Orçamento por tick** | Limite de trabalho permitido em uma atualização para manter a estabilidade. | Se houver mais transferências que o limite, deixe o restante para os próximos ticks. |

<a id="letra-p"></a>

### P · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Padrão de bancada** | Receita que pode ser executada na grade de fabricação. | Registre a posição das tábuas e dos gravetos para fazer uma ferramenta. |
| **Padrão de processamento** | Instrução de envio a uma máquina, com o resultado esperado. | O provedor envia areia ao forno e aguarda vidro. |
| **Padrão em branco** | Peça ainda sem receita que o editor pode gravar. | Para ensinar duas receitas novas, separe dois padrões em branco. |
| **Padrão, molde ou pattern** | Item que registra uma receita para uso posterior. | Um padrão de gravetos ensina a rede a transformar tábuas em gravetos. |
| **Paralelismo** | Capacidade de executar trabalhos independentes ao mesmo tempo. | Dois fornos podem fundir ferro e ouro simultaneamente. |
| **Pareamento** | Registro de um vínculo entre dispositivos. | Vincule o terminal portátil à antena autorizada antes de sair da base. |
| **Particionamento** | Restrição dos recursos que podem entrar em uma mídia. | Reserve um SSD apenas para minério de ferro. |
| **Patch panel** | Painel que reúne e organiza conexões físicas. | Identifique a tomada 3 como a linha que segue ao armazém. |
| **Permissão** | Direito concedido a um jogador ou equipe para realizar determinada ação. | Um visitante pode consultar o estoque sem poder retirar diamantes. |
| **Pilha ou stack** | Grupo de unidades iguais que dividem uma posição. | Uma pilha de 64 pedras usa um slot no baú e continua sendo um tipo no SSD. |
| **Placa-mãe** | Base que conecta os componentes internos do servidor. | Encaixe nela os módulos de memória. |
| **Plano de aniquilação** | Peça que recolhe para a rede recursos retirados do mundo. | Recolha a pedra que surge diante do plano se houver espaço no destino. |
| **Plano de formação** | Peça que coloca no mundo blocos ou recursos enviados pela rede. | Coloque pedra no espaço livre diante da face ativa. |
| **Ponte dimensional** | Ligação entre redes em dimensões diferentes. | Conecte uma base no mundo normal à estação do Nether. |
| **Porta** | Ponto de conexão de um aparelho. No gabinete, a palavra também pode indicar a tampa de vidro. | A NIC tem duas portas para cabos. Abrir a porta de vidro não desconecta nenhuma delas. |
| **Porta de retorno** | Conexão reservada à coleta de resultados. | Configure a saída inferior para recolher vidro pronto. |
| **Potion Brewer** | Máquina de preparo de poções do Industrial Foregoing. | Confira por onde ela aceita os frascos antes de programar uma poção. |
| **Prioridade** | Regra que determina qual opção válida é atendida primeiro. | Prefira guardar pedra na gaveta antes de usar o disco. |
| **Provedor de padrões ou Pattern Provider** | Aparelho que guarda receitas e envia os ingredientes para execução. | O provedor entrega os ingredientes da picareta ao Fabricator. |

<a id="letra-q"></a>

### Q · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **QIO** | Sistema de armazenamento do Mekanism que o Nexus pretende consultar mediante integração. | Consulte o estoque autorizado de uma frequência QIO pela ponte correspondente. |
| **Químico** | Recurso tratado por uma interface específica do Mekanism. | Use uma porta química compatível para hidrogênio em vez de presumir que o tanque de água serve. |

<a id="letra-r"></a>

### R · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Rack ou gabinete** | Estrutura que abriga servidores e acessórios. | Monte um servidor de discos e outro de cálculo no mesmo rack. |
| **RAM** | Memória de trabalho que guarda planos de tarefas em andamento. | Uma receita com muitas etapas pode exigir mais RAM mesmo com discos vazios. |
| **Ramal** | Caminho que sai da linha principal para atender parte dos aparelhos. | O cabo que vai só às fornalhas é um ramal. |
| **Rede** | Conjunto de equipamentos que trocam informações e recursos por caminhos autorizados. | Um terminal mostra o ferro de um baú ligado à rede. |
| **Redstone** | Sinal do Minecraft usado para ativar ou controlar aparelhos. Também existe como ingrediente. | Uma alavanca habilita o exportador. Já o pó enviado à prensa é material. |
| **Refrigerante** | Fluido que transporta calor entre o equipamento e o sistema de resfriamento. | A bomba envia o fluido ao rack e ele volta aquecido ao radiador. |
| **Reserva fixa ou cota** | Número de canais exigidos pelo modelo, independentemente de quanto trabalha. | Um provedor Ultimate vazio ocupa os mesmos 8 canais que um cheio. |
| **Retorno** | Caminho de volta para o produto da máquina. | O vidro sai do forno e entra na rede por um importador. |
| **Rota** | Caminho completo entre a origem da conexão e o aparelho. | CPU, porta, cabo, switch, ramal e provedor formam uma rota. |
| **Roteador de setores** | Equipamento que controla quais caminhos ligam partes da instalação. | Separe a rota de estoque da rota da linha de montagem. |

<a id="letra-s"></a>

### S · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Saldo ou margem** | Capacidade que ainda está livre. | Uma porta de 64 com 52 em uso tem margem de 12. |
| **Saturação** | Estado em que toda a capacidade está ocupada. | Um painel com 16 de 16 canais indica uma linha saturada. |
| **Servidor de cálculo** | Módulo que planeja as etapas e coordena os pedidos. | Para fazer uma espada, verifique primeiro se é preciso fabricar gravetos. |
| **Servidor de rede** | Módulo do rack que administra as conexões locais. | Instale a CPU e a NIC para atender à oficina. |
| **Servidor do jogo** | Programa que mantém o mundo e executa a simulação. É diferente do servidor construído no rack. | Ao reiniciar o mundo, os pedidos salvos do rack precisam ser recuperados. |
| **Setor** | Parte da instalação organizada por função ou localização. | Pinte de amarelo os cabos do setor de fornos. |
| **Simulação de inserção** | Consulta sobre o que uma entrada aceitaria naquele momento, sem mover recursos. | Ao testar 10 itens, o destino informa que só cabem 6. |
| **Sincronização** | Atualização das informações compartilhadas entre servidor e tela do jogador. | Após retirar cinco lingotes, o outro terminal deve mostrar o novo saldo. |
| **Slot** | Posição individual que recebe um item, módulo ou pilha. | Dois slots podem conter uma pilha de ferro e outra de ouro na mesma máquina. |
| **Soquete** | Encaixe com formato próprio para uma peça. | O soquete NX recebe o processador. |
| **SSD ou disco** | Peça removível que leva os recursos gravados nela. | Retire o SSD com 200 pedras e insira em outro drive para acessar as pedras. |
| **Stamper** | Prensa do Mekanism: More Machine. | Confira no pacote se ela tem a receita do circuito que deseja. |
| **Subproduto** | Resultado adicional de uma receita. | Se o processo também devolver um recipiente vazio, reserve lugar para ele. |
| **Switch** | Distribuidor que reparte uma conexão entre várias saídas. | Uma entrada de 32 pode alimentar quatro ramais usando 8 cada. Adicionar outro switch não cria canais. |

<a id="letra-t"></a>

### T · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Tag** | Etiqueta compartilhada por recursos que pertencem a uma categoria. | Uma receita pode aceitar tábuas de várias madeiras pela mesma etiqueta. |
| **Tanque** | Recipiente que armazena fluido ou outro recurso compatível. | Confira o tanque de água da máquina antes de enviar frascos. |
| **Terminal de face** | Tela fina que usa um lado do cabo. | Instale a tela na frente e leve o cabo pela parte traseira. |
| **Tick** | Um passo da simulação do jogo. | A 20 ticks por segundo, 40 ticks duram dois segundos. |
| **Tier** | Nível de um equipamento na progressão. | Um provedor Basic guarda 9 padrões. O Advanced guarda 18 e exige mais canais. |
| **Tipo ou variante** | Conjunto de unidades que a rede considera idênticas, inclusive pelos dados do item. | Mil pedras iguais contam como um tipo. Duas espadas com encantamentos diferentes contam como dois. |
| **TPS** | Quantidade de ticks que o servidor consegue executar por segundo. | Se cair de 20 para 10 TPS, uma tarefa de 40 ticks passa de dois para quatro segundos. |
| **Trecho** | Parte de uma rota com capacidade e carga próprias. | Um único trecho de 8 no meio de uma rota de 32 limita a passagem a 8. |
| **Tronco** | Linha principal que transporta a soma de vários ramais. | Dois ramais usando 6 e 8 ocupam 14 no tronco comum. |
| **Túnel ponto a ponto ou P2P** | Par de pontos que encaminha uma ligação por outro caminho. | Identifique as duas pontas da linha que atravessa o corredor central. |

<a id="letra-u"></a>

### U · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **U** | Unidade de altura dentro do rack. | Um módulo de 4U em um rack livre de 12U deixa 8U disponíveis. |
| **UPS ou nobreak** | Reserva de energia para interrupções curtas. | Durante uma queda, o rack usa a bateria para manter o serviço pelo tempo disponível. |

<a id="letra-v"></a>

### V · [Voltar ao glossário](#glossario)

| Termo | O que significa | Exemplo no jogo |
|---|---|---|
| **Vazão** | Quantidade transferida ou produzida em um intervalo. | Uma máquina que entrega 30 peças em 10 segundos produz 3 peças por segundo. |
