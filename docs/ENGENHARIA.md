# Nexus • Engenharia • Dev.29 alfa


## Regressões prioritárias da prévia Dev.30-test.1

Ver [diagnóstico, critérios e referências](evidencias/interfaces/feedback-dev30-test1.md). A formação atual exige controlador e módulos compatíveis alinhados; a expectativa do usuário é formação intuitiva com racks modulares e união visual de vizinhos. Não confundir vizinhança visual com união lógica da rede. Corrigir interação da porta aberta e projeção traseira indevida das bandejas; preservar geometria 3D, fontes/NIC traseiras e portas aprovadas. GUI dedicada e livro com catálogo navegável, fichas, receitas, cadeia de produção e progresso real são requisitos pendentes de implementação/aprovação. Segurança P4-03 tem 50 testes do servidor, mas falha de cliente ainda aberta ([evidência](evidencias/p4/seguranca.md)).



## GAB-10 — Padrão visual frontal

Os painéis de CPU/RAM/GPU devem reproduzir a escala estreita, repetição horizontal e densidade do gabinete original. Em uma posição configurada como módulo existe uma única peça funcional; a linha superior contém o componente, e as três demais são a carcaça de ventilação/serviço da mesma peça, não baias de SSD nem novos slots. Somente a alternativa SSD possui oito posições de disco visíveis e tags de presença. NIC e duas fontes permanecem na traseira; não modificar mapa de conexões, hitboxes, persistência ou capacidade por causa dessa revisão visual. Aprovação do usuário em 02/01/2027.

## GAB-09 - Contrato físico de rede e energia

A geometria usa quatro tomadas DATA (duas acima e duas atrás da primeira fileira), duas PG25 duplas atrás da segunda fileira, LINK à esquerda e FE à direita da base, na face de baixo do compacto ou na face de trás da terceira fileira no alto. Lado esquerdo/direito é considerado olhando a frente. A propriedade net_port descreve o modelo (0 sem, 1 DATA, 2 LINK baixo, 3 FE baixo, 4 LINK atrás, 5 FE atrás), e psu_installed representa fonte na posição inferior. O controlador físico só usa net_port 0/1. A lógica deve resolver formação, proprietário, orientação e posição por entidades reais, não confiar em estado de renderização. Inventários traseiros continuam centralizados no controlador, com acesso à NIC superior e fontes na última fileira; se incompleto, acesso de recuperação no controlador. A projeção de arestas DATA/LINK deve ser simétrica, evitar caminhos por faces erradas e impedir que o cabo FE adjacente ramifique LINK. Capacidade FE externa somente na face correta, com revalidação a cada operação contra referências salvas quando a estrutura muda. O dissipador/chiller ou tubo do circuito anterior podem usar a face térmica traseira da segunda fileira, em vez de um cabo PG25 naquela mesma tomada; não criar uma tomada extra nem somar dissipadores locais, mantendo a maior capacidade local. A visualização de tomadas deve coincidir com a função física e as cavidades precisam estar no centro das linhas de cabo. Uma bandeja drive que contém CPU/RAM/GPU continua sendo prateleira quando desformada, sem o conector DATA genérico; sua retirada permanece pela frente. Uma drive vazia independente mantém a função normal, por isso não deve ser deixada conectada em uma linha LINK desativada.

## GAB-08B - Controlador e fila independente da bandeja

A frente do controlador usa o mesmo estado hardware 0–3 das demais posições e a máscara de oito SSDs. A rede, fila, energia e inventário traseiro pertencem ao controlador independentemente do módulo instalado. Com CPU e RAM mínimos, o 2×2 comporta 16 SSDs e o 2×3 comporta 32 SSDs; com GPU adicional, 8 e 24. Módulos repetidos somam recursos, respeitando a NIC, CPU, fonte e refrigeração. Todas as bandejas não controladoras custam um canal; a antiga sobrecarga térmica de compute_shelf só persiste enquanto houver pedido legado. O controlador mantém custo próprio zero.

No NBT antigo, as peças válidas das três baias fixas passam para a lista hardwareRecovery. Se não houver SSD ou módulo na frente, uma peça pode permanecer instalada. Recuperação não conta para recursos; a interface traseira do proprietário permite recuperar itens mesmo offline, e desmontagem devolve itens restantes uma vez. A leitura não acessa vizinhos nem move SSD. O limite persistido de totalSteps do controlador suporta até 9.216 etapas como teto de representação (a operação exige CPU, portanto o máximo efetivo de RAM é 5×6 níveis = 7.680 etapas); limites de NIC/capacidade são verificados durante execução. Pedidos legados podem finalizar ou cancelar, sem novos pedidos nessa entidade. Remoção de hardware continua bloqueada em pedidos ativos e instalação em posição vazia é permitida. A interface de SSD e o diagnóstico traseiro são modos distintos, inclusive quando o controlador está em modo SSD.

## GAB-08A - Intercambiabilidade das bandejas não controladoras

Todos os três IDs existentes de bandeja (drive, storage_shelf, compute_shelf) usam a propriedade de bloco hardware 0–3: SSD/vazia, CPU, RAM, GPU. A troca exige gabinete de processamento formado e ausência de SSD, reservatório antigo, componente ou fila da bandeja para instalar um módulo. A extração verifica a fila do gabinete e da bandeja; o componente pode ser recuperado após desmontar. A instalação de SSD normal e especializado usa a mesma condição de modo armazenamento. Dados existentes permanecem no inventário dos blocos, com identidades e metadados preservados. O controlador continua com as três posições frontais fixas nesta etapa, e os componentes das bandejas se somam aos dele.

A máscara de ocupação SSD é sincronizada nos três IDs; os modelos compartilham o painel de oito baias, expansões, vidro e tomadas PG25, e o verificador cobre 512 combinações por ID. O armazenamento independente não aceita bandejas com hardware de processamento. A fila legada de compute_shelf continua temporariamente, mas não executa com SSDs na bandeja, e pedidos ativos impedem instalação de SSD. Os custos legados de canais e calor por ID permanecem até a remoção da antiga função de fila. Nenhum novo ID ou dependência. A etapa seguinte substitui a posição fixa do controlador e elimina a diferença funcional legada entre IDs.

## GAB-08 - Contrato de implementação e testes

**Planejamento, ainda não disponível no jogo.** A revisão seguinte substituirá as posições de hardware fixas do controlador e unificará as bandejas frontais de gabinetes de processamento. O armazenamento independente não deve perder funcionalidades. Conservar IDs de blocos e SSDs e evitar modos paralelos duradouros.

- Gabinete 2×2 ou 2×3: quatro ou seis posições físicas, cada uma suporta um componente CPU/RAM/GPU ou até oito SSDs; não permitir ocupação simultânea. Com CPU e RAM mínimos, sobram 16 ou 32 baias SSD; com GPU adicional, 8 ou 24. Em estado vazio deve ser possível instalar qualquer modalidade.
- NIC única e duas fontes aditivas na traseira, sem ocupar uma posição frontal. O controlador contém a lógica de rede, energia e fila independentemente da função escolhida para sua posição frontal. Repetições somam recursos dentro dos limites já definidos em GAB-06.
- Preservar os SSDs registrados, sua identidade e conteúdo. Para saves do controlador anterior, avaliar a migração das peças CPU/RAM/GPU: uma permanece instalada, demais ficam recuperáveis uma única vez pelo proprietário, inclusive offline, ou caem uma única vez ao desmontar. Não contar componentes em recuperação no cálculo de recursos.
- Mudanças devem atualizar sincronização de modelo e capacidade da rede. A fila nova é do controlador; pedidos legados em bandeja precisam finalizar ou ser cancelados sem perda de recursos. Não retirar hardware durante pedidos ativos; inserir peças faltantes em posições vazias deve continuar possível.
- Recursos visuais devem acompanhar a ocupação real: uma posição frontal única por bloco, SSDs visíveis por máscara de oito baias, estado CPU/RAM/GPU e máscara traseira independente. Eliminar o estado frontal antigo instalado somente quando Java, modelos, gerador e verificador estiverem alinhados.
- Portas: preservar as duas PG25 físicas e seu duto pareado. No compacto, duas DATA traseiras, duas DATA superiores, LINK e FE na base. Confirmar os endereços do tamanho intermediário com o registro de decisões e o mapa de conexões antes de fixar os modelos.

**Regressões obrigatórias:** duas configurações por porte (mínima e GPU), repetição de módulos de níveis diferentes, troca hardware/SSD com bloqueio de coexistência, persistência e recuperação sem duplicação, desmontagem, perda de uma fonte sob diferentes cargas, rede e canais, fila ativa e recuperação de energia, PG25, portas corretas e incorretas, sincronização de portas/vidros e máscara visual após recarregar. Adaptar as fixtures de testes que instalavam CPU/RAM/GPU nas baias fixas; não reduzir a cobertura para fazê-las passar. Testar recursos, GameTests e cliente real antes de solicitar aprovação. O [patch interrompido](evidencias/gabinetes/gab08-interrompido.patch) é apenas referência, não implementação validada.

## GAB-07 - Separação do inventário traseiro

O controlador mantém NIC e duas fontes em inventário traseiro próprio, independente das futuras baias SSD. As posições são NIC no terço superior, fonte 1 no intermediário e fonte 2 no inferior da face traseira do controlador. A máscara rear_installed usa bits 0/1/2 para representar presença, sem conectar portas de rede fictícias. As peças antigas migram automaticamente do inventário anterior, preservando NBT, sem operação paralela de hardware antigo. O acesso frontal não instala nem retira NIC/fontes; em pedidos ativos, a retirada é bloqueada, mas a instalação em compartimento vazio é permitida para recuperação. As duas fontes continuam somando apenas o teto de consumo interno; FE externo permanece obrigatório. O mapa aprovado de DATA/LINK/FE ainda precisa substituir o endereçamento anterior. A conversão final do controlador para uma posição frontal livre será feita junto com a preservação e devolução dos componentes excedentes de mundos antigos.

Para a próxima etapa, a análise de impacto recomenda usar `module` para um único CPU/RAM/GPU por posição e `bays[0..7]` apenas para SSD quando não houver componente de processamento. A migração não deve gravar em vizinhos durante a leitura de NBT, nem alterar identidade/posição/baias dos SSDs. Componentes que não couberem devem ficar em recuperação local persistida, acessível inclusive offline, sem contribuir para recursos nem duplicar drops. Não apagar pedidos já salvos; permitir repor hardware necessário para recuperar a operação, mantendo o bloqueio de retirada em pedidos ativos. Os testes que simulavam 3 drives e CPU/RAM/GPU no mesmo 2×2 precisam ser remontados com quatro posições reais. Revisar o limite NBT de totalSteps antes de agregar RAM acima de 1.536 etapas.

Para as portas distribuídas, manter um controlador lógico por gabinete, projetando as arestas DATA/LINK válidas a partir da posição física. Revalidar a capacidade externa NeoForge e o cache EnergyRoute ao desformar; não aceitar antigas conexões em faces sem tomada. Evitar tratar prateleiras internas como portas DATA externas e não duplicar canais por múltiplos caminhos. No compacto, a posição FE/LINK na base deve ser validada junto do dissipador/chiller existente; cabeamento FE e LINK lado a lado não pode acidentalmente unir os dois caminhos.

## GAB-06 - Agregação de hardware instalado

A decisão exige posições frontais intercambiáveis e repetição livre; as limitações não são quantidades fixas por tipo, mas quantidade de posições, nível, NIC, FE e refrigeração. No subpasso atual, ServerRack soma as bandejas compute_shelf pertencentes ao mesmo gabinete completo (Cabinet.attach/head), usando o ItemStack module já persistido por Device. O estado hardware=0/1/2/3 representa vazio/CPU/RAM/GPU; a remoção reaproveita o retorno do item e a quebra reaproveita o drop existente. Uma expansão ocupa uma bandeja, não aceita NIC ou fonte e bloqueia alterações durante pedidos ativos no gabinete. O controlador não soma peças externas à estrutura e reinvalida a rede após alterações. CPU nominal é limitada a 2.048 e à NIC, RAM agrega níveis em 256 etapas por nível e GPU aumenta vias até o limite de CPU. O consumo agrega WATTS por componente; o calor inclui esse consumo. Fórmulas provisórias até prioridade 5. A fila genérica sem módulo e os slots fixos do controlador persistem apenas durante a transição; substituir pela arquitetura definitiva antes de aprovar o gabinete.

## GAB-05 - Conexões PG25 do gabinete completo

`Cabinet.thermalPorts` resolve as duas peças da segunda fileira (independentemente de altura 2 ou 3); `thermalHead` exige gabinete completo e a face traseira. Chassis.Shelf recebe a propriedade de estado thermal_port, recalculada junto ao frame ao montar, desmontar e carregar, para que apenas a posição válida apresente a flange de conexão. `CoolantPipe` usa essa propriedade para formar o braço visual PG25; a rede lógica valida o dono e a formação em tempo de consulta. ThermalGrid usa percurso físico V8 e não segue a adjacência como ligação; a adjacência calcula bônus entre racks efetivamente alcançados pelo duto. Os circuitos antigos de chiller/central permanecem como equipamentos existentes durante a transição, não como um segundo modo de gabinete. A migração da arquitetura é direta, sem modos de rack legado.

## GAB-04 - Potência aditiva e contrato de portas do gabinete

As duas fontes devem somar o teto de potência interno; não geram FE. A fonte de um save anterior continua no bay4; o bay5 é opcional, persistido pelo mecanismo existente de oito baias. A primeira ou a segunda funciona sozinha; remoção reavalia a disponibilidade; a retirada continua bloqueada com pedidos ativos. A NIC permanece única. A revisão física projetada ocupa duas DATA no topo, duas DATA atrás no alto, duas tomadas térmicas atrás na fileira intermediária/inferior; no 2×2 LINK e FE ficam na base, no 2×3 na fileira inferior traseira. Não modelar tomadas sem mapear a operação correspondente. Até integrar as portas e bandejas modulares, a geometria existente é mantida e não representa o desenho final.

## TER-24 - Geometria das tomadas e do duto duplo

O gerador `tools/infra.py` centraliza a flange de conexão em thermal_socket: o encaixe chega a z=17,2 (1,2 unidade além da face de 16), com a moldura e cavidade em relevo. A mesma peça serve às três tomadas da torre e à conexão traseira do controlador do rack. O duto usa dois perfis quadrados de 1,5 unidade, separados por 0,5; abraçadeira comum de 3,7. Nas linhas horizontais, azul acima de laranja; em linhas verticais ficam lado a lado, com transição escondida na junção escura. Um único modelo central por máscara de conexão: passagem contínua nos três eixos e acoplamento nos demais casos. Sem alteração na lógica de rede nem colisões. O teste de cliente forma duas unidades completas, verifica braços conectados e fornecimento térmico a ambas; o JAR é validado nas 64 máscaras e quatro orientações do rack.

## TER-23 - Geometria OBJ das torres PG25

O modelo original em `tools/torre_v6.py` é importável, sem gerar imagens na importação. `tools/tower_mesh.py` recorta os polígonos por coordenadas de célula, atribui cada fragmento ao bloco montado correspondente (ou ao vizinho mais próximo se a forma original atravessa um vazio), conserva a paleta conceitual e exporta OBJ/MTL para `assets/nexus/models/block/tower_mesh`. `tools/infra.py` gera as JSON que usam `neoforge:obj`, com culling automático desligado, para que o mesh conserve a superfície inclinada. O modelo ocupa a extensão aprovada; fragmentos locais ficam entre -1 e 2 unidades de bloco. 273 seções possuem faces; quatro seções lógicas da torre grande não têm faces próprias (não remover: ainda exigidas pela formação). Sem nova dependência: NumPy e Pillow já estão em requirements-dev.txt. A colisão ainda é cúbica, uma aproximação da geometria real. A fonte antiga de conceito mantém a opção de quatro tomadas na renderização histórica; o modo nativo usa três tomadas físicas com o duto duplo. `tools/verify_models.py` confere os arquivos OBJ, os índices, limites e materiais no JAR. Nenhum código do circuito foi alterado.

## TER-22 - Adaptador de mundo PG25 V8

`Pg25Tower.Layout` é a fonte da formação por porte: largura, profundidade, altura, taxa e deslocamento de seção. `Pg25Tower.formed` requer chunks carregados, peças do mesmo dono/orientação e espaços vazios. A matriz base e as seções de `tools/infra.py` usam os mesmos índices; colisão de carcaças ainda ocupa bloco inteiro. Os oito novos IDs não alteram os contratos antigos. Portas delegam a cada operação e bloqueiam cache após desmontagem. Duto duplo nativo não é IFluidHandler, liga apenas traseira da torre e lados térmicos permitidos dos gabinetes. `ThermalGrid` rejeita duas torres, rede mista legada, excesso de 256 dispositivos e conexão conhecida por chunk descarregado; não abre tickets. A vazão efetiva do ciclo limita a refrigeração compartilhada. Apenas gabinetes completos recebem calor no circuito novo. Mantém-se a perda explícita de 40% da circulação e os três saldos no `Pg25Controller`. Desconectar impede perda por circulação; etapas internas podem continuar se houver energia.

Valores experimentais por porte: taxa 2.500/7.500/17.500 mB/s, capacidade por etapa 16.000/22.500/52.500 mB, tanque separado de reposição 16.000 mB, FE 120.000/360.000/840.000. Custo 1 FE/mB por etapa (radiador e compressor). Em regime estável com reposição, compressor processa 100% e radiador 60% da taxa; a reserva cobre 30 ciclos de 1 s. Transientes com dois estágios no máximo reduzem essa duração. Modo Auto tenta o máximo dentro da demanda; demais modos limitam taxa em 25/50/75/100%. Relação experimental de 2 mB por 3 unidades de calor. Nenhuma promessa de autonomia de fluido. Ainda falta validar a carga de quatro clusters reais, desempenho com ATM10 e recuperação real de chunks. Nenhuma migração de dados do circuito legado.

## TER-21 — Dimensionamento da autonomia de FE

A meta é ~30 s sem entrada externa de energia, para cada porte da torre sob carga de projeto. Não confundir FE com refrigerante: a perda de 40% e o suprimento de PG25 continuam regidos pela circulação efetiva. Para dimensionamento use capacidade FE = consumo FE/s em regime × 30 s. Com a referência experimental de 1 FE/mB por etapa, 15.750 mB/s no compressor e 9.450 mB/s no radiador exigem 756.000 FE; a vazão nominal máxima de 17.500 mB/s com retorno de 10.500 mB/s exige 840.000 FE. Transientes com ambos os estágios a 17.500 mB/s exigem até 35.000 FE/s (1.050.000 FE para 30 s). Balancear e testar os valores antes de fixar a capacidade real. O tempo não se aplica aos tanques de PG25, nem altera máquinas legadas.

## TER-19 — Apoios traseiros do PG25

A geometria em `tools/infra.py` divide as travessas, apoios e flanges pelas células da estrutura existente de 48 × 32 × 32 unidades. Os quatro conectores permanecem na mesma posição, com acesso pela face traseira. Nenhuma mudança de contrato funcional.

## TER-18 — Misturador PG25 (implementação experimental)

`Pg25Mixer` exige 12 blocos carregados, da mesma orientação e dono. Frente: controlador no meio superior. Traseira inferior, da esquerda à direita **vista pela frente**: água (azul), PG25 (verde), concentrado (roxo); FE no centro superior. As outras sete posições são carcaças. O controlador mantém todos os saldos, as portas delegam operações sempre revalidando a estrutura (inclusive capacidades em cache); não expõem entrada/saída em outras faces. A carcaça assume a seção visual ao formar. As colisões continuam por célula inteira nesta prévia.

Reutiliza `ThermalProcess` e o NBT já empregado, sem alterar IDs antigos. 7 lotes/s em Auto e 100%, modos fracionados com progresso persistido, tanque de 16.000 mB por líquido. O valor mostrado por segundo é produção efetiva, portanto 25% alterna lotes inteiros com média de 1.750 mB/s sob alimentação contínua. 4.000 FE/1.000 mB. A capacidade, receita de montagem e vazão são experimentais; falta dimensionar no circuito real. A saída é o mesmo fluido PG25 existente: estágio morno na arquitetura V8, sem migração implícita. Não há integração com a torre V8 nem autocraft multiporta ainda. O desenho final com apoios traseiros e o painel foram aprovados em 01/01/2027; o balanceamento continua experimental. [Validação](evidencias/pg25/ter18.txt).

## TER-17 — Contrato de reposição PG25

`Pg25Controller.advance` recebe o tanque interno de reposição explicitamente conectado (ou `null` se ausente). Apenas PG25 é aceito; o volume removido da origem corresponde a `Pg25Loop.Result.freshAccepted`, sem débito quando pausado ou cheio. A política de energia e os três saldos permanecem separados do tanque legado. A chamada é destinada ao adaptador de mundo no servidor, que ainda não está ligado ao tick. Não selecionar como origem um tanque legado de forma implícita. Validação: [35 GameTests aprovados](evidencias/pg25/ter17.txt), com saldo aceito, origem preservada na pausa e NBT legado separado.

O usuário aprovou a geometria geral 3 × 2 × 2 do novo misturador PG25. Manter controlador independente e a frente/traseira do projeto V8; portas de entrada de água tratada e concentrado, saída de PG25 e FE. Dimensões externas decididas; balanceamento de capacidade, energia, vazão e progressão ainda precisa de ensaio. O ID `pg_mixer` continua reservado à máquina de concentrado.

## Ambiente portátil e dependências

### Pré-requisitos

- Git, internet para a primeira resolução e JDK 21 recomendado. O Gradle Wrapper 9.3.0 inicia com um Java compatível (17 a 25) e usa o resolvedor Foojay para localizar ou provisionar a toolchain 21. Se não houver Java para iniciar o Wrapper, instale o JDK 21 pelo gerenciador local ou pela distribuição oficial do fornecedor. Não é necessário instalar Gradle à parte.
- Python 3.11 a 3.13 para os scripts de verificação e geração. Instale Pillow e NumPy somente para criar/atualizar arte: `python -m pip install -r requirements-dev.txt` dentro de um ambiente virtual. No Linux/macOS, use `python3` quando `python` não estiver disponível.
- Os recursos já gerados fazem parte do Git. A compilação do mod não depende dos scripts de arte, de Blockbench nem de plugins da IA. As prévias renderizadas escolhem uma fonte disponível no sistema, com fallback do Pillow; a tipografia pode variar entre sistemas.

### Primeiro clone

Clone o [repositório Nexus](https://github.com/eliesiojr/Projeto-Nexus), entre na pasta, confira `git status -sb`, leia os documentos de orientação e siga o fluxo de branches. Rode inicialmente **sem `--offline`**. No Windows: `.\gradlew.bat :core:verifyRules build runGameTestServer`; no Linux/macOS: `./gradlew :core:verifyRules build runGameTestServer`. Use `javaToolchains` com o Wrapper para diagnosticar a seleção do Java. O JAR compilado está em `build/libs/`; não confunda o resultado de desenvolvimento com um release publicado. Em uma distribuição com JARs oficiais locais, escolha outro `-PmodVersion=...-preview` para evitar sobrescrever o nome da produção. Em clone limpo execute `python tools/verify_handoff.py --source-only` e, após build com a versão padrão, `python tools/verify_models.py`.

Para executar o cliente descartável, use `runClient` pelo Wrapper. O cliente mantém a configuração de áudio nulo já existente. Depois da primeira compilação bem sucedida, `--offline` pode ser usado se todas as suas dependências estiverem no cache. Não copie `.gradle/`, `build/`, `run/` nem `viewer-libs/` para o Git.

### Ambientes com permissões restritas

Em Codex ou CI, use o diretório de trabalho autorizado e, se o diretório global do Gradle não puder ser escrito, defina `GRADLE_USER_HOME` para uma pasta gravável relativa ao clone, por exemplo `.gradle-user-home` (ignorada pelo Git). Em PowerShell: `$env:GRADLE_USER_HOME = Join-Path $PWD '.gradle-user-home'`; em Bash: `export GRADLE_USER_HOME="$PWD/.gradle-user-home"`. Se o Java 21 já existir mas não for detectado, configure `JAVA_HOME` no processo para o caminho real dessa máquina, sem gravá-lo no projeto. Não use cache compartilhado somente leitura para downloads ou recompilação. O primeiro preparo completo do NeoForge pode demorar minutos e requer rede, espaço e RAM. Se a etapa `createMinecraftArtifacts` falhar, registre o erro e repita num cache gravável e com o Java 21; não declare o mod validado antes de compilar e executar os GameTests.

### Integrações opcionais

O build base resolve NeoForge, Mekanism (API de compilação), JEI e EMI pelos repositórios Maven configurados, sem copiar JARs de outro PC. `-Pmek` e `-Pviewer=jei,emi` ativam as integrações escolhidas; o Gradle tenta Maven quando o arquivo local correspondente não estiver disponível. `-Pcompat` exige as fixtures abaixo, obtidas de fontes oficiais/licenciadas pelo responsável; não são distribuídas neste repositório. A execução com `-Pextra` ainda precisa de seus complementos locais em `viewer-libs/extra` e `-Pgt` dos arquivos identificados em `build.gradle`.

| Nome local em viewer-libs | Mod / versão de referência |
|---|---|
| ae2.jar | Applied Energistics 2 19.2.20 |
| Ck4E7v7R.jar | GuideME 21.1.22 |
| 9s6osm5g.jar | Cloth Config 15.0.166 |
| flux.jar | Flux Networks 8.0.0 |
| powah.jar | Powah 6.2.10 |
| modern-industrialization.jar | Modern Industrialization 2.5.14 |
| iron-furnaces.jar | Iron Furnaces 4.3.2 |
| mekanism.jar | Mekanism 10.7.19 |

Um erro de fixture ausente só afeta o teste de compatibilidade solicitado e não o build base. Nunca publique os JARs de terceiros, caches, mundos ou credenciais.

**Validação ENV-01:** [relatório](evidencias/ambiente/validacao.txt). A compilação, o JAR, a verificação de modelos e os 35 GameTests passaram em uma cópia limpa do código versionado, com reaproveitamento apenas do cache global Gradle preparado durante a sessão. O ambiente real Linux/macOS e a matriz de integrações opcionais ainda precisam de execução. Para preparar a arte sem alterar Python global, no Windows use `python -m venv .venv` e `.venv\Scripts\python.exe -m pip install -r requirements-dev.txt`; no Linux/macOS, use `python3 -m venv .venv` e `.venv/bin/python -m pip install -r requirements-dev.txt`.

## LIV-30 • Livro visual e prévia V8

GuideScene desenha modelos de blocos locais sem alterar o mundo. GuideScreen usa uma área lógica de 424 × 222 e converte cliques pela escala da tela. As vistas estáticas de V8 usam os modelos geométricos do projeto em tools/torre_v6.py e tools/misturador_pg25.py. Não são renderizadores dos multiblocos no mundo. TerminalSmoke verifica nove exemplos, etapas manuais, rotação, busca, prévia e retorno. As telas térmicas continuam usando os tanques existentes. Não vincular o novo misturador ao ID pg_mixer, reservado ao concentrado. Antes de mudar mixing_tower ou cooling_plant, testar migração de NBT e preservação de FE e fluidos.

## UI-17 • Padrão térmico V8 em desenvolvimento

O desmineralizador, o misturador e a torre compartilham tanques graduados, FE âmbar, modos, botão de energia e gráfico dos últimos 48 segundos de tela aberta. O gráfico registra mB/s por amostra. O número abaixo de cada ingrediente agora é o estoque. Passe o mouse para consultar o custo. O botão Fluxo da torre continua em leitura. 35 GameTests e três cenas NEXUS_PANEL_TEST aprovados. Capturas em docs/evidencias/hud. Outras famílias de máquinas ainda exigem revisão.

## TER-16 • Painéis após Dev.29, em desenvolvimento

Com a mão vazia, clique no controlador da torre, no desmineralizador ou no misturador. O painel genérico interceptava essa ação. Corrigimos a rota em Device.use e passamos a testar por ela. A barra indica a fração do próximo lote e a pausa conserva essa fração ao salvar. Na primeira revisão, os ícones mostravam estoque e custo juntos. UI-17 substitui essa indicação. Os 35 GameTests passaram, incluindo thermalModes. NEXUS_PANEL_TEST passou nos três painéis ativos, verificou os limites de acesso, a torre formada e a sincronização. Falta reconexão real com dois clientes. A revisão do livro está registrada em LIV-30. A main continua na Dev.29.

## Contrato atual e destino aprovado

A produção de ThermalProcess é avaliada a cada 20 ticks. ThermalMenu separa inteiros de FE e volumes do circuito em dois campos de 16 bits. Ações de 0 a 5 passam por stillValid. O cliente não escreve volumes. ThermalScreen desenha o circuito em leitura. O campo thermalOff ausente mantém mundos antigos ligados e thermalMode ausente seleciona Auto. O modo de operação atual regula a fabricação, sem chamar Pg25Controller.advance no tick.

A topologia aprovada é externa, duto duplo C em paralelo, um ponto por conjunto modular. O misturador futuro repõe PG25 morno, os racks recebem frio e devolvem quente. Radiador quente → morno, compressor morno → frio. Não aplicar perda a estoque parado. Para quatro clusters cheios o alvo de vazão é 90% da capacidade máxima. Referência experimental em mB/s: 17.500 × 0,9 = 15.750 em circulação, 9.450 retornam e 6.300 precisam de reposição por segundo. Misturador de referência 7.000. TER-21 retifica a reserva: a autonomia desejada é exclusivamente elétrica, cerca de 30 segundos sob carga; os tanques não precisam sustentar circulação por esse período sem reposição. Não tomar esses números como configuração já aplicada.

Prioridade de interpretação: [estado atual](../RETOMADA.md), [decisões](RASTREABILIDADE.md), V8, estudos anteriores. As especificações antigas abaixo são requisitos históricos, não confirmação de entrega.

[PG25-NUCLEO](#ref-docs-pg25-nucleo) · [GABINETE-MODULAR](#ref-docs-gabinete-modular) · [TERMICA](#ref-docs-termica) · [LEIA-ME](#ref-rev8-leia-me) · [LEIA-ME](#ref-rev7-leia-me) · [Arquitetura-Tecnica](#ref-docs-arquitetura-tecnica) · [Persistencia-e-Integridade](#ref-docs-persistencia-e-integridade) · [Nexus-06-Projeto](#ref-docs-nexus-06-projeto)


<a id="ref-docs-pg25-nucleo"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# PG25 no ATM10 • primeira etapa de implementação



O alvo permanece Minecraft 1.21.1 com NeoForge 21.1.269. A linha térmica jogável da Dev.28 segue como referência. Esta etapa implementa a contabilidade do novo circuito no módulo Java do Nexus.

- [Pg25Loop](../core/src/main/java/dev/nexusstorage/core/Pg25Loop.java) calcula um passo a partir dos tanques quente, morno e frio, dos limites de vazão e da confirmação de retorno fechado. Devolve a quantidade reposta, circulada, perdida e processada por estágio.
- O compressor usa o estoque morno existente. O radiador abastece esse estoque depois do compressor. A reposição aceita entra no tanque morno e fica disponível no próximo passo.
- A perda de 40% incide sobre o volume efetivamente enviado. Um resto inteiro preserva a proporção em vazões pequenas. O volume enviado é limitado pelo espaço disponível no retorno.
- Sem circuito fechado, o fluxo para os racks fica em zero. A torre ligada pode continuar resfriando o fluido já armazenado. Desligar suspende ambos os estágios e a reposição nesta primeira implementação. A política de abastecimento com a torre desligada será tratada no adaptador de portas.
- A fabricação permanece uma operação separada do resfriamento. O núcleo informa quanto PG25 novo coube no tanque morno. O adaptador deverá retirar somente esse volume do misturador ou tanque de origem.

## Validação

Executado com Java 21 e `gradlew.bat --offline :core:verifyRules`. Resultado observado `PG25_PASS sequence, 180s steady flow, open path, off, capacity and fractional loss`.

Os [testes](../core/src/rules/java/dev/nexusstorage/core/Pg25Checks.java) confirmam quente → morno → frio em passos distintos, 180 segundos simulados com 15.750 mB/s de ida, 9.450 mB/s recuperados e 6.300 mB/s repostos, retorno aberto, desligamento, limite de tanque e perda acumulada em fluxo de 1 mB. As verificações existentes de rede e persistência passaram na mesma execução.

## Continuidade

Ligar o núcleo ao controlador de torre no servidor. Persistir os três saldos e o resto da perda. Usar a validação das duas vias do duto para informar a presença de retorno. Adaptar o misturador, respeitando capacidade e retirada segura. Validar energia, portas, recuperação após descarga de chunk, migração e interface com GameTests e cliente isolado. Nenhum JAR novo foi publicado nesta etapa.

[Projeto V8](ENGENHARIA.md#ref-rev8-leia-me) · [Rastreabilidade](RASTREABILIDADE.md#ref-docs-rastreabilidade)

## Integração parcial no controlador

Pg25Controller persiste os três tanques e o resto da perda no NBT do controlador da torre. O avanço recebe limites da futura rede térmica e restringe os estágios pela energia disponível. O teste pg25ControllerPersistence verificou reposição morna, bloqueio sem FE, orçamento em FE e recuperação dos saldos após salvar e carregar. A rotina legada da torre continua ativa. A nova rotina foi chamada pelo teste, ainda sem ligação ao tick, às portas ou ao duto.

Servidor NeoForge local com Java 21, gradlew.bat --offline runGameTestServer. Passaram 34 testes obrigatórios. Nenhum JAR novo foi publicado.


<a id="ref-docs-gabinete-modular"></a>

# Gabinetes • revisão da arquitetura

[Vista dos gabinetes](visual/gabinete-c/gabinetes.png) · [Arquivos OBJ] (Gabinetes-C.zip)

## Decisão aprovada

Retirar NIC e alimentação das posições frontais. Reservar atrás um compartimento para uma NIC e dois para fontes. O gabinete 2×2 oferece quatro posições frontais e o 2×3 oferece seis. Nenhum desses espaços é gasto com NIC ou fonte. A frente recebe bandejas de CPU, RAM, GPU e Drives. Instalar hardware pela face correspondente. Manter a porta de vidro, a profundidade e a moldura unificada. A imagem é um estudo das posições, sem acabamento definitivo do vidro.

Exemplo 2×3 • uma bandeja de CPU, uma de memória, uma de GPU e três Drives de oito baias permitem 24 SSDs. Um gabinete dedicado a armazenamento poderia ter 48 baias. O Mini Rack continua uma opção inicial.

## Conexões recomendadas

A porta LINK integrada liga até quatro gabinetes à mesma Central LINK. O rack de expansão não precisa de NIC para compartilhar recursos pelo LINK. A NIC é necessária para fornecer portas DATA. Só gabinetes com CPU e NIC contribuem com canais. Cada um fornece no máximo 2.048 canais e o cluster até 8.192. O armazenamento e a capacidade de trabalho podem ser compartilhados. Fontes, temperatura e proteção térmica são locais.

Estudo físico para evitar disputar a mesma face de bloco entre dois cabos. Duas DATA no alto da traseira e duas no topo. Duas tomadas duplas, uma para receber e outra para prolongar a linha. Cada tomada leva ida fria e retorno quente. O último rack fecha o próprio ramal. No gabinete alto, LINK e FE na fileira inferior traseira. No compacto, o desenho ensaia essas portas por baixo, o que exige espaço no piso. Validar esse posicionamento antes de fixá-lo. [Circuito C aprovado](visual/gabinete-c/circuito.png).

## Integração futura

A Dev.28 ainda utiliza cinco slots fixos. Não aplicar as capacidades novas a mundos existentes sem migração. Preservar CPU, RAM, GPU, NIC e fonte existentes, mapear a fonte original para a primeira posição traseira e deixar a segunda vazia. Não duplicar peças quando o gabinete desformar. Definir se a segunda fonte soma potência ou oferece redundância. Validar servidor dedicado à memória, retirada de fonte ou NIC sob carga, desconexão de LINK durante pedidos, acesso com cabos conectados e conservação dos SSDs. Atualizar modelos, painel, livro e testes junto com a integração.


<a id="ref-docs-termica"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# Dev.24 • Refrigeração modular

[ATM10 • Núcleo PG25](ENGENHARIA.md#ref-docs-pg25-nucleo) — alvo mantido em 1.21.1. TER-12 em implementação. Contabilidade de dois estágios e perda de 40% passaram em testes Java. Integração no Minecraft pendente.

## Confirmação após a V8

O duto azul leva PG25 frio aos racks. A via laranja traz o retorno aquecido. Na torre, o radiador transforma quente em morno. O misturador repõe PG25 no tanque morno e o compressor resfria o total. A perda de 40% ocorre durante a circulação e sustenta a necessidade de fabricação. Na carga de referência são 15.750 mB/s enviados, 9.450 mB/s recuperados e 6.300 mB/s repostos. [Decisão TER-12 e balanço](RASTREABILIDADE.md#ref-docs-rastreabilidade).

[V8 • Misturador e torre](ENGENHARIA.md#ref-rev8-leia-me) • O novo misturador fabrica PG25 morno. A torre resfria em série, quente → morno → frio. Substitui a função anterior nos planos. Dev.28 não alterada.

## Montagem proposta • vista traseira

![Conjunto](visual/gabinete-c/cena/conjunto.png)

A torre intermediária recebe água desmineralizada, concentrado e FE pela base ilustrada. A saída verde abastece a central pela traseira. A central entre duas colunas de três radiadores usa duas bombas. Esta montagem ilustra um cluster de quatro racks. Cabos de energia e dados dos racks omitidos. Cada duto duplo é uma peça. Da central, ligue o primeiro gabinete e prolongue a linha pelas tomadas seguintes. A última tomada veda sozinha.

![Encaixes](visual/gabinete-c/cena/detalhe.png)

Simulação 3D de projeto feita com tools/cena_termica.py, sem teste dessa montagem em jogo.

## Opção C aprovada • circulação fechada em duto duplo

![Circuito com quatro gabinetes](visual/gabinete-c/circuito.png)

Conecte a central ao primeiro gabinete e prolongue a linha dupla até os demais. Cada trecho ocupa uma posição e leva dois fluxos isolados. Os gabinetes são ligados em sequência física com ramais térmicos em paralelo. Cada rack recebe PG25 frio pela via azul e devolve o líquido aquecido pela laranja. A última tomada de extensão fica livre e vedada. Não há cabo adicional do último rack à central.

A torre repõe PG25 na central. A perda de 40% é aplicada uma vez sobre a vazão atendida, sem multiplicação por rack atravessado. Exigir retorno válido à mesma central para cada ramal. Ao quebrar a ligação entre os racks 2 e 3, os racks 1 e 2 devem continuar se ainda tiverem ida e volta. Os demais perdem o fluxo. Testar quebra, religamento, perda de uma via e desconexão da central. Projeto futuro, ainda sem validação em jogo.

## Dutos entre servidores • histórico das alternativas

Comparativo · Modelos OBJ

Dev.28 usa ThermalGrid para compartilhar refrigeração entre gabinetes alinhados. A central verifica conectividade e capacidade. O anel verificado por ServerRack.loop pertence ao chiller local. Não há verificação de retorno independente entre servidores na central.

A proposta A usa duas vias em uma peça e ramais em paralelo. A proposta B usa portas de ida e retorno distintas e racks em série. É possível combinar as duas ideias com uma linha dupla contínua nos encaixes traseiros, cada rack recebendo fluido frio e devolvendo à via quente. Exigir ida e volta até a mesma central, sem atalho por proximidade. A torre fornece apenas reposição. Aplicar a perda total de 40% sobre a vazão atendida uma vez, nunca em cascata. Avaliar corte de ramal, quebra de trecho comum, remoção de gabinete, ausência de retorno, limite de vazão e temperatura do último rack antes de integrar. A escolha final foi a opção C.

[Interface PG25 V7](ENGENHARIA.md#ref-rev7-leia-me) • Liga/desliga e modos automático, 25%, 50%, 75% e 100% solicitados. Meta de 10.000 mB proposta no protótipo. Integração pendente.

Estudo V5 da torre PG25 • Meta de 7×, quatro clusters completos com reposição de 90% da produção e perda de 40% do fluxo. Interface e modelos em avaliação. A regra futura substitui a circulação sem perdas apenas após integração.



## Do balde ao servidor

```text
Água comum → Desmineralizador + FE → Água desmineralizada
                                       ├── 750 mB ───────────────────┐
                                       └── 250 mB → Misturador + FE  │
                                                        ↓            │
                                             250 mB concentrado      │
                                                        └──→ Torre ←─┘
                                                               ↓
                                                        1.000 mB PG25
                                                               ↓
Central + bomba + radiadores ← tubulação de fluidos ou balde ──┘
       └─ tubo refrigerante Nexus → rack principal → demais módulos da fileira
```

A água tratada também pode ir diretamente à central. Use tubos de transferência de fluidos compatíveis com NeoForge entre máquinas ou transporte manual por balde. O tubo refrigerante do Nexus representa a circulação fechada da central até os servidores. Não é uma bomba para transferir o conteúdo dos tanques entre máquinas.

| Máquina | Consumo por operação | Produção |
|---|---|---|
| Desmineralizador | 1.000 mB de água e 2.000 FE | 1.000 mB de água desmineralizada |
| Misturador químico | 250 mB tratados, 4 açúcares, 1 bola de slime, 1 redstone e 1.000 FE | 250 mB de concentrado |
| Controlador da torre | 750 mB tratados, 250 mB de concentrado e 4.000 FE | 1.000 mB de PG25 |

Esses processos são receitas fictícias do Nexus. A proporção 3 para 1 se inspira na descrição do PG25 pela [Schneider Electric](https://blog.se.com/datacenter/2026/08/14/what-coolant-for-data-center-liquid-cooling-pg25-dielectric-fluids-ashrae-recommendations/). Os custos, tempos e vantagens térmicas são parâmetros de jogo provisórios.

1. Forneça FE às três máquinas. Uma operação completa de 1.000 mB de PG25 custa 7.000 FE sem contar o transporte. O desmineralizador e o misturador executam uma operação a cada 20 ticks. No misturador, insira ingredientes por clique ou por automação.
2. Monte de dois a seis anéis horizontais de 3 × 3 com o centro vazio. Na base substitua o bloco central de uma lateral pelo controlador, voltado para fora. Use 15 revestimentos e um controlador para dois andares. Ligue os dois fluidos e a energia no controlador. Cada andar completo acima da base permite mais 1.000 mB por segundo de jogo. A estrutura usa o trecho válido contínuo desde a base.
3. O controlador só começa uma operação com insumos, energia e espaço para a saída inteira. As máquinas têm tanques de 16.000 mB. Os três fluidos têm registros, blocos e baldes próprios. Os lados aceitam entradas válidas e liberam o produto. Drene a saída antes de desmontar. O conteúdo interno do tanque não acompanha o bloco quebrado.
4. Encoste a bomba e os radiadores na central ou entre si em um conjunto contínuo. Um circuito aceita uma central. Uma bomba suporta até quatro radiadores e uma central comporta até 16. Abasteça com 1.000 mB por radiador ativo. O fluido recircula sem consumo contínuo. Drene para trocar o líquido.
5. Conecte um tubo térmico da central à traseira do módulo principal, ao topo livre ou sob a coluna principal. Deixe o topo disponível se usar LINK. Alinhe os gabinetes do mesmo dono, na mesma altura e orientação, com as laterais encostadas. Confira o estado clicando na central.

```text
Base vista de cima     Andares seguintes
 R R R                   R R R
 R . R                   R . R
 R C R                   R R R
   ↓ frente
R = revestimento   C = controlador   . = ar
```

## Dimensionamento

- A carga básica do rack é 4 mais as potências de CPU, RAM, GPU e NIC. Cada bandeja de cálculo soma 8. Cada grupo iniciado de quatro SSDs em uma bandeja do rack soma 1. O servidor exclusivamente de armazenamento permanece passivo.
- Cada outro gabinete de processamento completo da mesma fileira soma 15% à carga individual, até 75%. O percentual incide no calor gerado. Os graus Celsius evoluem com o tempo. Valores arredondados para cima por rack. Dois racks de 516 geram 594 cada. Três geram 671 cada.
- Cada radiador ativo dissipa 720 com água tratada ou 1.200 com PG25. A capacidade se divide proporcionalmente ao calor. Dois tubos não duplicam a potência. A busca considera até 256 nós carregados. Sem acesso a chunks descarregados.
- O dissipador externo local fornece 96. O chiller local com 1.000 mB fornece 230 com água tratada ou 384 com PG25. Com bomba e radiador em anel fechado ele atinge 720 ou 1.200. Vale o maior entre refrigeração local e parcela da central. O chiller antigo com balde de água comum precisa ser esvaziado com Shift e mão vazia antes de receber água tratada.
- Proteção térmica a 90 °C e liberação a 55 °C. A cada dez ticks verifica alimentação e refrigeração. Sem refrigeração válida o processamento para. A central ainda usa o custo de refrigeração no rack. Rever custos na P5.

## Implementação

[ThermalFluids](../src/main/java/dev/nexusstorage/ThermalFluids.java) registra fluidos, [ThermalProcess](../src/main/java/dev/nexusstorage/ThermalProcess.java) controla tanques, misturador e torre, [ThermalGrid](../src/main/java/dev/nexusstorage/ThermalGrid.java) dimensiona a distribuição e [ServerRack](../src/main/java/dev/nexusstorage/ServerRack.java) controla temperatura e energia.


<a id="ref-rev8-leia-me"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# Linha PG25 • V8

[Modelo do misturador](visual/torre-v/rev8/misturador.png) · [Torre interativa](visual/torre-v/rev8/PG25.html) · [Tema escuro](visual/torre-v/rev8/dark.png) · [Tema claro](visual/torre-v/rev8/light.png)

## Escopo decidido

A torre em V resfria e recircula. O PG25 quente passa a morno e depois a frio. PG25 quente e morno não são ingredientes de uma receita de frio. A fabricação é separada e entrega PG25 morno ao estágio intermediário. O rack devolve fluido aquecido pelo duto duplo da opção C. Este desenho substitui a antiga associação da torre com a produção de PG25 nas versões V5 a V7.

## Proposta para a fabricação

O desmineralizador fornece água tratada. O misturador químico existente fabrica concentrado. Uma nova máquina de mistura de refrigerante recebe os dois líquidos. O estudo prevê 3 blocos de largura, 2 de profundidade e 2 de altura, reservatórios laterais, agitador central, painel frontal e conexões físicas na traseira. Azul recebe água, roxo recebe concentrado, amarelo recebe FE e verde envia PG25 morno. Preservar a receita da antiga torre com 750 mB de água tratada, 250 mB de concentrado e 4.000 FE por 1.000 mB. Para o misturador, reaproveitar o conceito visual de mistura da V7. O tamanho, a potência e a progressão dessa nova máquina aguardam validação.

## Proposta para o resfriamento

Radiador de 65 °C para 25 °C, compressor de 25 °C para 5 °C. Os valores são parâmetros fictícios. Entrada de reposição no morno, saída fria e retorno quente no duto duplo. Uma torre máxima deve resfriar até 17.500 mB/s. Quatro clusters completos exigem 15.750 mB/s, com retorno de 9.450 mB/s e reposição de 6.300 mB/s. Misturador máximo proposto de 7.000 mB/s. A perda de 40% ocorre uma vez no circuito. A prévia usa reposição externa idealizada, 1 FE por mB em cada etapa, tanques de 16.000 mB e 720.000 FE. O consumo e a autonomia elétrica de cerca de 30 segundos (TER-21) precisam ser recalculados para a nova função. Não impor estes valores ao mod sem balanceamento.

## Testes e limites

O teste inicial pressupunha vazão máxima em automático sem demanda. O cenário foi corrigido para 100% manual. No Chrome local, PG25.html#test retorna OK-PG25. Com 1.000 mB quentes e demais tanques vazios, o primeiro passo deixou 125 quentes e 875 mornos, sem frio. O segundo deixou 125 mornos e 875 frios. Verificadas parada e conservação de volume no teste de quatro clusters por 180 segundos simulados. O teste usa o balanço entre os três tanques e o déficit de reposição. Inventário ilustrativo. Sem integração NeoForge.

## Continuidade

Gerador do modelo em tools/misturador_pg25.py. A prévia HTML é autocontida. Próximo passo é validar o desenho do misturador, retomar o dimensionamento de energia e decidir como migrar as torres da Dev.28. Não alterar mundos reais. Para implementar, separar os dois processos no servidor, validar retorno, falha de energia, vazão e migração, atualizar manual e repetir GameTests e cliente sem som.


<a id="ref-rev7-leia-me"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# PG25 • Interface V7

[Simulador local](visual/torre-v/rev7/PG25.html) · [Claro](visual/torre-v/rev7/light.png) · [Escuro](visual/torre-v/rev7/dark.png)

O usuário definiu liga/desliga, automático e limites de 25%, 50%, 75% e 100%. Desligar preserva a escolha e impede novas receitas. A rede externa ainda pode drenar o produto ou repor insumos. Cada execução utiliza 750 mB de água tratada, 250 mB de concentrado e 4.000 FE para produzir 1.000 mB de PG25. Sem espaço ou insumos, a máquina aguarda. As setas e bolhas indicam operação.

| Torre | 25% | 50% | 75% | 100% |
|---|---:|---:|---:|---:|
| Compacta | 250 | 500 | 750 | 1.000 |
| Intermediária | 750 | 1.500 | 2.250 | 3.000 |
| Máxima | 1.750 | 3.500 | 5.250 | 7.000 |

Valores em mB/s médios. O simulador acumula progresso a cada 50 ms e consome os ingredientes apenas ao completar um lote. Trocar modo ou desligar zera apenas o progresso fracionário. Na integração será preciso salvar a seleção por controlador e limitar as atualizações de tela.

Proposta de automático contínuo com alvo de 10.000 mB no tanque de 16.000. Ajusta a velocidade pela retirada externa mais metade da diferença para o alvo por segundo, limitada entre zero e a capacidade. No jogo medir a extração efetiva. Na prévia a retirada é simulada e ajustável no frasco, exclusivo de teste. A opção de reposição externa limita a carga de demonstração a 540.000 FE, 12.000 mB de água e 9.200 mB de concentrado. O inventário é ilustrativo. O gráfico mostra os últimos 20 segundos. Passe o mouse para detalhes.

Validação no Chrome local com PG25.html#test e título OK-PG25. Doze combinações manuais em quatro segundos, desligamento e retenção da escolha, automático por 180 segundos simulados a 6.300 mB/s, espera sem demanda, saída cheia e falta de água e FE. Sem execução no Minecraft. Dev.27 permanece inalterada.


<a id="ref-docs-arquitetura-tecnica"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# Nexus · Arquitetura técnica

**Proposta 01 para revisão** · Parecer e referências · [Persistência](ENGENHARIA.md#ref-docs-persistencia-e-integridade) · Plano de entrega

## Decisão estrutural

Manter um único mod distribuído em um JAR, com dois projetos Gradle. O módulo core compila em Java 21 sem referência a classes do Minecraft. A raiz adapta o núcleo ao NeoForge. Isso permite ensaiar milhares de operações sem abrir o jogo e evita transformar cada família do catálogo em um projeto separado.

A versão inicial contém o ponto de entrada Nexus, Network, ClusterLinks, DiskPolicy e Ledger. Os demais serviços abaixo são propostas. O modelo em memória não deve receber inventários reais até existir persistência validada.

```text
Cliente · tela, modelo, prévia
          │ pedido com sessão, revisão, sequência e intenção
          ▼
Servidor NeoForge · valida jogador, distância, acesso e posição
          │
          ├── Topologia → caminho válido → orçamento de canais
          ├── Comandos → reservas → registro de operações → saldos
          │                           │
          │                           ├── diário e ponto de salvamento
          │                           └── fila de entregas externas → adaptadores
          └── Consultas ← índice por origem ← alterações confirmadas
                          │
                          └── páginas de resultados e diagnóstico
```

## Limites e responsabilidades

| Componente | É responsável por | Nunca deve |
|---|---|---|
| Núcleo de recursos | Identidade exata da variante, unidade e aritmética segura | Usar nome traduzido ou somente ID do item como identidade |
| Registro de discos | Identificador, permissões, mundo e montagem exclusiva | Guardar saldos duplicados no item e no drive |
| Contabilidade | Reservas de origem e destino, confirmação, cancelamento e repetição | Confiar em quantidades enviadas pelo cliente |
| Persistência | Diário, gerações, migrações, quarentena e recuperação | Aceitar uma alteração sem saber se a gravação foi confirmada |
| Topologia | Componentes conectados, rota, custo por trecho e causa de bloqueio | Somar rotas paralelas como se fossem fontes independentes |
| Índice | Totais consultáveis, origem e revisão | Ser a autoridade durante uma retirada |
| Planejamento | Dependências, quantidades, alternativas e ciclos | Consultar o mundo em uma tarefa assíncrona |
| Execução | Atribuir trabalhos a linhas, conferir retorno e consumo de energia | Tratar tempo decorrido como prova de produção |
| Adaptador externo | Observar faces e realizar transferências no servidor | Tratar simulação como reserva definitiva |
| Cliente | Teclas, telas, prévias e legendas | Alterar diretamente estoque, permissão ou tarefa |

### Ciclo de vida e concorrência

Uma autoridade de armazenamento por mundo salvo, compartilhada entre dimensões. Os setores e seus controladores podem ficar indisponíveis sem eliminar seus registros. Inicializar e recuperar o registro antes de indexar os aparelhos. Ao fechar o mundo, interromper novos pedidos, concluir as gravações possíveis e invalidar todas as sessões. Evitar um singleton estático que sobreviva à troca de mundo.

Receber os comandos na thread do servidor. Normalizar cada pedido para um identificador e uma revisão de montagem. Reservar os recursos antes de liberar o próximo comando concorrente. Agrupar gravações em uma fila ordenada de tamanho limitado. O gravador recebe dados imutáveis, sem referências a blocos, jogadores ou inventários. Ao confirmar, devolver o resultado ao servidor na ordem dos grupos. Se a fila encher, sinalizar espera e limitar admissão.

Na thread do jogo ficam compactas as decisões finais e as chamadas ao inventário externo. Busca pesada, preparação de um ponto de salvamento e cálculo de uma árvore de receitas podem trabalhar com cópias imutáveis. Revalidar a revisão antes de aplicar o resultado. Uma consulta lenta de outra dimensão não pode bloquear uma fila inteira.

### Como evoluir o protótipo

- **Network** recebe um caminho pronto e retorna a primeira restrição e a menor margem. Acrescentar descoberta de rotas, identificação única de servidores, registro dos caminhos utilizados e remoção de setores. O cálculo agregado recebe os membros únicos do registro ClusterLinks.
- **DiskPolicy** cobre os 10 tamanhos de itens. Criar políticas diferentes para fluidos, químicos e discos especiais. Medir separadamente custo virtual, tamanho serializado, alocações e tráfego de sincronização.
- **Ledger** usa mapas, chaves opacas de exemplo e um bloqueio único. Serve como referência para conferir o saldo. O protótipo copia o destino para avaliar capacidade e mantém as operações concluídas na memória. Antes de escalar, substituir essas cópias por contadores incrementais de unidades e tipos e compactar o histórico com proteção contra repetições. Não manter um bloqueio ao acessar outra máquina.
- **NeoForge** inicia o mod. O adaptador já registra a primeira rede compacta. O registro SavedData e o diário experimental ainda têm ciclos de gravação separados. Separar inicialização do cliente para permitir servidor dedicado sem classes gráficas.

## Contratos de operação

| Pedido | Condições conferidas no servidor | Resposta mínima |
|---|---|---|
| Abrir terminal | Posição, caminho, dono ou equipe e leitura | Sessão, revisão e primeira página |
| Pesquisar | Sessão, limite de resultados e fontes permitidas | Variantes, disponível, reservado e próxima página |
| Retirar ou depositar | Sessão, sequência, revisão, distância, destino e quantidade | ID, quantidade confirmada, pendente e motivo |
| Alterar rede | Ferramenta, dono, posição, geração do bloco e faces ocupadas | Lista de trechos alterados e custo |
| Ejetar SSD | Permissão, montagem, geração e operações pendentes | Estado, dependências e opções válidas |
| Solicitar fabricação | Receita válida, estoque, ciclo, destino e versão do plano | Prévia, recursos faltantes e confirmação explícita |

Para toda mutação, exigir quantidade positiva e limites por sessão. Não transmitir o SSD inteiro na abertura do terminal. Começar por uma página de 54 entradas, valor ajustável após testes. Enviar apenas variações desde a última revisão válida. Se faltar uma revisão, recarregar a página. Invalidar acesso após quebra, mudança de permissão ou perda da conexão.

### Rede e custo computacional

1. Representar as conexões físicas por vizinhança e faces permitidas. Guardar separadamente capacidade da CPU, portas, trechos, switches e custo do dispositivo.
2. Ao colocar ou remover um bloco, marcar a região alterada. Unir alterações do mesmo tick. Identificar as reservas afetadas em vez de percorrer todos os inventários.
3. Preservar rotas ainda válidas. Em ordem de prioridade, chegada e posição, procurar o menor caminho com espaço integral. Desempatar por porta e posição. Não dividir a cota de um aparelho. Esta heurística privilegia estabilidade e pode deixar capacidade fragmentada.
4. Para cada trecho compartilhado somar as reservas uma única vez. O comprimento aumenta a quantidade de trechos ocupados, sem multiplicar o custo na CPU. Desfazer a reserva inteira se uma parte falhar.
5. Suspender o caminho se houver quebra enquanto o recálculo estiver pendente. Não aceitar acesso com uma sessão antiga. Mostrar a origem, o primeiro bloqueio e quanto falta.

O limite de canais não é limite de processamento. Usar filas distintas para manutenção de rotas, transferências, consultas externas e trabalhos. Alternar redes e impor também um orçamento de tempo global. Aumentar o intervalo entre tentativas quando uma entrada está cheia. Acordar imediatamente diante de uma alteração conhecida.

### Distribuição DATA

O modelo de trabalho Network.SwitchModel aceita uma entrada por switch. Verifica o número de saídas conectadas e soma as cargas delas. A entrada física transporta até 512 canais, mesmo quando o cluster anuncia 8.192. O cálculo de rota deve incluir a CPU, a NIC e os trechos anteriores, cada qual com a própria reserva. A distribuição local recebe a capacidade nominal da entrada, sem descontar a ocupação do ramal duas vezes.

### Associação automática por LINK

**ClusterLinks** recebe do adaptador do mundo as duas portas reais e o caminho físico. Um registro atende todas as centrais do mundo. A associação exige exatamente um servidor e uma porta livre da central, com uma linha direta composta apenas por fibras. Aceitar as três fibras, inclusive misturadas, sem exigir velocidade mínima. A cor é visual. O servidor é dono de uma única porta LINK. Não registrar LINK como aresta de circulação DATA nem descontar canais por ela.

O adaptador ainda precisa percorrer a linha, recusar ciclos e desvios, conferir permissões e informar alterações ao núcleo. Não confiar na lista enviada pelo cliente. Usar identificadores persistentes e distinguir cabo quebrado de região descarregada. No segundo caso, guardar o vínculo, omitir a contribuição do servidor ausente e revalidar ao carregar. Quando houver remoção confirmada, desfazer o vínculo anterior antes de considerar um novo. Pausar pedidos remotos e manter os caminhos locais independentes.

A soma apresentada é informativa. O jogador usa um estoque compartilhado autorizado enquanto os caminhos estão ativos. Toda reserva de aparelho continua vinculada ao servidor local e à porta DATA de origem.

### Inventários externos

Usar um adaptador por tipo de recurso, com consulta por face e cache invalidável. Mudanças de conteúdo e mudanças da interface disponível são eventos diferentes. Se o mod não avisar sobre conteúdo, conferir lotes pequenos por rodízio. Usar a [documentação de capabilities do NeoForge](https://docs.neoforged.net/docs/1.21.1/inventories/capabilities/) para a implementação.

Adotar a chave lógica de controlador e inventário quando o parceiro a expuser. Se o mesmo controlador e suas gavetas forem conectados ao mesmo tempo, desativar a publicação redundante comprovada. Quando não houver como identificar sobreposição, expor diagnóstico e permitir ao usuário escolher o ponto único. Não presumir que posições diferentes sempre significam estoques independentes.

### Fabricação e hardware

O controlador compacto suporta armazenamento e bancada manual mesmo sem rack. Ao encomendar uma receita, verificar se há um servidor de cálculo ativo no domínio. Se faltar, recusar o pedido antes de reservar insumos e indicar “Instale um servidor de cálculo em 6U livres”. O servidor de cálculo é um consumidor DATA, sem papel de controlador. Não exigir NIC adicional, central ou LINK. O Mini Rack fornece as 6U necessárias e inclui fonte e ventilação, mas requer alimentação FE.

Separar solicitação, plano e execução. Representar a receita como etapas com entradas, catalisadores, saídas esperadas, resíduos e dependências. Detectar ciclos no caminho ativo e limitar a expansão. Somar ingredientes comuns sem misturar variantes. Testar primeiro receitas de bancada com alternativas explícitas. Em processos externos, uma saída genérica recebida fora da rota não conclui automaticamente um pedido.

A CPU de rede define canais. O servidor de cálculo usa RAM para planos, GPU para despacho e o Fabricator executa as linhas. Um módulo 2U, 4U ou 6U ocupa espaço de gabinete, independentemente do número de canais. O vidro é uma parte visual do gabinete. Enviar ao cliente apenas a aparência dos componentes e seu estado. Não criar uma entidade com atualização contínua para cada pente de RAM.

### Produção distribuída

O controle híbrido parte de 32 execuções por tick por cluster e pode crescer até 64. A 20 TPS isso representa 640 e 1.280 execuções por segundo. Um Fabricator Singularity mantém o teto individual de 8 por tick, ou 160 por segundo. Quatro unidades podem atingir 640. Oito podem atingir 1.280 com folga. A nona divide a mesma capacidade.

O agendador deve observar médias de MSPT e do tempo gasto pelo próprio Nexus. Reduzir o ritmo mais rapidamente se o mod ultrapassar seu orçamento e recuperá-lo gradualmente. Reservar tempo para devoluções e recuperação. Dividir o orçamento global entre redes ativas sem premiar a criação de clusters extras. Em situação crítica, suspender novas admissões mantendo os trabalhos e os canais reservados. Os números são metas ajustáveis pelo administrador. O código de domínio ensaia transições de orçamento. A instrumentação global e o painel de desempenho ainda precisam de integração no jogo.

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

### Evolução e dependências

Começar sem dependências obrigatórias de outros mods técnicos. Inserir adaptadores opcionais atrás de um ponto de registro condicionado à presença do mod correspondente. O teste de inicialização com apenas NeoForge precisa passar mesmo após incluir cada integração. Adiar uma API pública estável até testar dois adaptadores reais. Manter as receitas e valores ajustáveis fora do núcleo, com validação de intervalos e versão.


<a id="ref-docs-persistencia-e-integridade"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# Nexus · Persistência e integridade dos dados

**Especificação técnica 01 · Complemento da edição 06 · Minecraft 1.21.1**

Este documento define as garantias exigidas do armazenamento. As regras estão aprovadas para orientar o desenvolvimento. O mecanismo físico de gravação e seus limites de desempenho ainda precisam de validação. [Arquitetura](ENGENHARIA.md#ref-docs-arquitetura-tecnica) · Ensaios · Guia do jogador

## 1. Limite das garantias

| Situação | Garantia exigida | Se faltar prova |
|---|---|---|
| Dois SSDs, duas redes ou buffers sob o mesmo registro transacional do mundo | Aplicar débito e crédito juntos, uma única vez | Suspender o registro afetado e recuperar a partir da última base íntegra |
| Inventário do jogador, baú, máquina de outro mod ou entidade no chão | Registrar a tentativa antes da entrega e contabilizar apenas a parcela conhecida | Bloquear a parcela incerta, preservar evidências e pedir conferência |
| Armazenamento físico com falha, arquivo ausente ou versão incompatível | Recusar escrita e conservar o original | Abrir em modo de diagnóstico e oferecer restauração coordenada |

Uma máquina pode consumir um item imediatamente após recebê-lo. Um inventário vazio depois de reiniciar não prova que a entrega falhou. O Nexus não deve repor itens por suposição. Sem um protocolo de confirmação compartilhado, não há garantia geral de entrega única entre sistemas salvos separadamente.

### Regras permanentes

- Somente o servidor do jogo autoriza alterações. A tela envia uma intenção, nunca um saldo final.
- Uma unidade pertence a um único local contábil. Reserva é uma restrição sobre saldo existente. Um índice de busca, uma cópia em cache ou uma segunda tela nunca representa estoque adicional.
- Para cada variante, **disponível = saldo confirmado − reservas ativas − bloqueios de integridade**. As duas últimas parcelas são disjuntas. Recusar qualquer alteração que torne o resultado negativo.
- Em uma movimentação interna sem fabricação, a soma dos saldos antes e depois deve ser igual, incluindo buffers e recuperação. Na fabricação, registrar os ingredientes consumidos, resultados, recipientes e resíduos por execução da receita.
- Só usar contagens inteiras não negativas. Detectar estouro na soma, multiplicação e conversão de unidades antes de alterar o saldo. Aplicar limites de bytes e tipos ao conjunto da operação.
- Se o registro não puder ser salvo, interromper novas mutações e informar a falha. Uma operação aguardando gravação não aparece como concluída.

## 2. Quais dados sobrevivem ao reinício

| Registro | Campos mínimos | Regra |
|---|---|---|
| Mundo | Identidade da instalação, versão de formato, sequência confirmada, geração do salvamento | Compartilhado por todas as dimensões |
| SSD | UUID, mundo de origem, capacidade, política de tipos, permissões, revisão e estado | O item físico referencia o registro. Não confiar em capacidade ou quantidade fornecidas pelo cliente |
| Montagem | Disco, identificador do drive, dimensão, posição, baia, geração | Uma única montagem autorizada por disco |
| Variante | Identificador completo, componentes serializados, versão, unidade e quantidade | Guardar a representação original antes de interpretar o conteúdo |
| Operação | ID, autor, sessão, sequência, origem, destino, variantes, quantidades, fase e resultado | Uma repetição devolve o resultado anterior sem alterar saldos |
| Reserva | Pedido, disco, variante, quantidade, etapa e revisão | Encerrar ao consumir, cancelar ou realocar de forma confirmada |
| Buffer | Operação, recurso, quantidade sob custódia e destino | Destruir o bloco não elimina o registro |
| Incidente | Motivo, evidências, valor bloqueado, responsável e decisão | Manter até resolução explícita e auditável |

O UUID é um identificador único. Ele não serve como senha. A geração é um número que muda quando se troca a montagem ou invalida uma ligação. Uma mensagem antiga com a geração anterior não pode movimentar o disco.

**Identidade dos itens.** Comparar o identificador e todos os componentes relevantes. Uma espada com outra gema representa outra variante. Uma assinatura de busca pode acelerar a consulta, mas a igualdade completa decide a união das pilhas. Filtros flexíveis nunca reescrevem a variante.

## 3. Queda do servidor durante uma transferência

### Protocolo interno proposto

1. Receber a solicitação com identidade, sessão e número de sequência. Consultar o histórico antes de começar. Rejeitar o mesmo ID se os parâmetros forem diferentes.
2. Validar permissões, montagem, energia, revisão, quantidade disponível e limites do destino. Reservar origem e espaço de destino. As reservas de tarefas longas precisam sobreviver à retomada.
3. Preparar uma alteração única contendo débito, crédito, liberação das reservas correspondentes e resultado do pedido. Manter os saldos em preparação indisponíveis para operações concorrentes.
4. Gravar a alteração em um diário ordenado com comprimento, número de sequência e verificação de integridade. Confirmar a persistência do grupo antes de publicar o resultado. Não bloquear a thread do jogo esperando o disco.
5. Aplicar o grupo confirmado em ordem, publicar a nova revisão e responder ao solicitante. Se a resposta for perdida, uma consulta pelo mesmo ID devolve o resultado gravado.

Exemplo com 1.000 diamantes de A para B, começando com 1.200 em A e 50 em B.

| Ponto da queda | A depois da recuperação | B depois da recuperação |
|---|---:|---:|
| Antes de existir confirmação durável | 1.200 | 50 |
| Após confirmação, antes de atualizar a tela | 200 | 1.050 |
| Após a resposta, com repetição do mesmo pedido | 200 | 1.050 |

O total deve permanecer em 1.250. Libere uma reserva órfã somente após verificar que não existe pedido vivo ou entrega externa em análise.

### Recuperação do diário

Manter uma cópia consistente dos saldos, montagens, tarefas, pendências e identificadores já processados até uma sequência conhecida. Essa cópia é o ponto de salvamento. Escrever uma nova geração separada, verificar a leitura e publicar a referência a ela antes de remover registros antigos. Preservar a geração anterior com os registros necessários à sua recuperação.

Ao abrir o mundo, carregar a última geração íntegra e reaplicar apenas grupos completos confirmados depois dela. Uma cauda incompleta sem confirmação pode ser isolada. Uma lacuna no meio do diário ou corrupção de dados confirmados exige diagnóstico e bloqueio de escrita. Nunca inicializar um registro vazio para substituir silenciosamente um arquivo danificado.

A compactação precisa conservar pedidos em aberto e uma barreira contra mensagens antigas. Para sessões encerradas, rejeitar mensagens atrasadas. Para sessões válidas, guardar a última sequência finalizada e os resultados ainda consultáveis. Se o resultado antigo expirou, informar que ele não está disponível, sem executar o pedido de novo.

A estratégia proposta usa gravação agrupada para reduzir o custo. A infraestrutura [SavedData do NeoForge](https://docs.neoforged.net/docs/1.21.1/datastorage/saveddata/) pode guardar metadados do mundo. O diário e o ponto de salvamento precisam de uma única autoridade de recuperação. Duas cópias independentes do saldo não podem competir na inicialização.

## 4. Retiradas simultâneas

O servidor ordena as decisões de reserva, inclusive quando duas redes chegam ao mesmo disco por caminhos diferentes. Entre a consulta e a confirmação, verificar novamente a sessão, a montagem e a disponibilidade. Uma tela desatualizada recebe o saldo atual.

Exemplo com 64 diamantes e dois pedidos de 64 no mesmo tick. O primeiro reserva 64. O segundo encontra zero disponível. Se o primeiro cancelar antes de iniciar a entrega, os 64 voltam a ficar disponíveis. Se já houve tentativa externa, verificar a entrega antes de liberar.

Pedidos de fabricação exigem o lote completo ou uma etapa explicitamente divisível. Retiradas manuais podem aceitar uma quantidade parcial se a interface informar claramente quanto foi entregue. O inventário de destino também precisa comportar a quantidade aceita.

## 5. SSD duplicado ou perdido

1. Gerar o UUID no servidor quando um disco novo for inicializado. Discos preenchidos não empilham e não entram em outros SSDs do Nexus.
2. Na inserção, conferir o mundo de origem, a autorização do usuário, a baia e o registro de montagem. Se já houver montagem válida, negar leitura e escrita à segunda cópia.
3. Se duas montagens reaparecerem após uma falha e nenhuma tiver precedência comprovável, bloquear ambas até a conferência. Não escolher pela ordem de carregamento dos chunks.
4. Uma cópia pode ser inicializada vazia mediante confirmação. A ação substitui apenas o identificador da peça selecionada por um novo. Não apaga o registro antigo.
5. Um disco de outro mundo ou sem registro aparece como indisponível. Não recriar conteúdo a partir da descrição do item. Nunca descartar dados apenas porque o disco passou muito tempo fora da rede.

**Limite do UUID.** Duas cópias idênticas desmontadas são indistinguíveis. Se alguém montar a cópia primeiro, o sistema não consegue saber qual era a original. A proteção é o saldo único, a montagem exclusiva e a checagem de permissões. Uma cópia não cria um segundo estoque.

## 6. Ejeção durante autocraft

Ao solicitar ejeção, impedir novas reservas e retirar o disco da seleção automática. Exibir as tarefas dependentes, quantidades ainda reservadas e entregas em andamento.

| Escolha | Resultado |
|---|---|
| Aguardar | Concluir as etapas existentes e fechar a montagem quando não houver dependências |
| Realocar | Reservar estoque equivalente em outra origem antes de liberar a reserva antiga, ou mover o recurso por transferência interna |
| Ejetar e pausar | Suspender tarefas, liberar apenas reservas ainda não enviadas e registrar o saldo restante por etapa |

Se não houver espaço para realocar, manter a reserva inicial e informar quanto falta. Uma parcela em trânsito precisa ser isolada no registro da operação antes de retirar o disco. Ao finalizar, invalidar a geração anterior e retirar o saldo do índice da rede.

Se o drive ou o rack for quebrado, interromper acessos, registrar quais peças deverão sair e invalidar a montagem. Tratar a entrega física como externa. Se não houver certeza de que um item já caiu no mundo, não criar outro automaticamente. Conservar o conteúdo do SSD e encaminhar a ocorrência à central.

## 7. Máquina destruída ou transferência externa

```text
Origem Nexus → buffer persistente → tentativa registrada → destino externo
                       │                      │
                       │                      └─ resultado incerto → conferência
                       └─ sobra comprovada → rede ou recuperação
```

Antes de chamar o destino, registrar de forma durável o recurso, sua quantidade e o identificador da tentativa. Marcar a parcela como indisponível. Validar a identidade da máquina imediatamente antes de enviar. A simulação de inserção não garante que haverá espaço na hora da entrega.

**Exemplo.** Dos 64 ferros no buffer, o destino confirma 40 e devolve 24. Após registrar a resposta, apenas 24 permanecem sob custódia do Nexus. Se a máquina for destruída, devolver os 24. A responsabilidade pelos outros 40 passou à máquina. Se houver queda entre a chamada e o registro do resultado, bloquear a parcela cuja entrega não se consegue comprovar. Não reenviar automaticamente.

Na importação, aplicar a mesma cautela à retirada da origem externa. Se a retirada puder ter ocorrido, não repetir nem criar saldo no Nexus sem confirmação. Se o parceiro oferecer consulta por ID, usar essa confirmação para resolver a pendência. Uma mudança isolada na quantidade do inventário não prova a autoria da operação.

Um baú ligado por acesso externo continua sendo dono dos itens. Não somar sua lista publicada como se fosse uma cópia nos discos. Não permitir que o mesmo inventário seja oferecido duas vezes por faces ou Gateways diferentes sem identificação segura.

## 8. Chunk descarregado

Separar indisponibilidade temporária de remoção confirmada. Ao descarregar, suspender novos acessos, invalidar referências em memória e manter a identidade persistente da montagem. Um chunk ausente não libera um SSD para outra montagem.

Salvar a etapa confirmada, as reservas e as quantidades restantes. Exibir dimensão, coordenadas e motivo a jogadores autorizados. Continuar operando nos demais ramais válidos. O Nexus não manterá todos os chunks carregados por padrão.

Quando a região retornar, conferir identidade do bloco, geração, configuração lateral, permissões e estado da tarefa. Uma máquina nova na mesma posição precisa de nova validação. Redirecionar apenas quantidades ainda não enviadas. Uma entrega incerta segue para conferência.

## 9. Atualização do formato

- Guardar a versão dos dados separadamente da versão comercial do mod. Se o formato for mais novo que o leitor, bloquear escrita.
- Pausar operações e produzir um backup coerente do mundo, incluindo dados dos jogadores, dimensões, diário, discos e registros de mod. Identificar as versões instaladas.
- Migrar uma cópia por etapas, por exemplo V1 → V2 → V3. Preservar variantes, posições, permissões, reservas e operações incompletas. Registrar mudanças intencionais de identificador.
- Reabrir a cópia e comparar, por variante, quantidades, componentes, reservas e destinos. Validar referências e confirmar que a nova versão consegue retomar pedidos sem repetição.
- Publicar apenas a geração aprovada. Em caso de falha, conservar o original. Restaurar um conjunto coerente, pois misturar um SSD antigo com inventários mais novos pode duplicar itens.

Se uma revisão reduzir a capacidade do disco abaixo da ocupação existente, permitir retirada segura e bloquear novos depósitos até regularização. Não truncar o estoque.

## 10. Mod ausente e quarentena

Cada variante precisa ter um registro independente que possa ser lido como dados brutos antes de tentar criar o item do Minecraft. Preservar identificador, componentes originais, quantidade, custo em bytes, tipo e versões necessárias. Um componente ausente também pode afetar itens de um mod que continua instalado.

Se uma variante não puder ser interpretada, retirá-la das receitas e da automação e continuar cobrando bytes e tipos. Manter as demais variantes utilizáveis quando a estrutura do disco estiver íntegra. Exibir a dependência ausente e a quantidade afetada. Não substituir por ar ou descarte.

Ao reinstalar o mod, testar a leitura em cópia, validar a identidade e liberar a variante uma única vez. Se o identificador tiver mudado, exigir migração compatível. A recuperação depende de os dados originais ainda existirem e de o mundo poder carregar. A exclusão definitiva exige permissão administrativa, backup e confirmação com o nome e a quantidade.

## 11. Central de integridade

### Como a recuperação deve funcionar

- **Automática.** O buffer local mantém as sobras quando o destino enche. A fabricação aguarda energia, região carregada ou conexão. Cancelar devolve apenas o que continua sob custódia da rede.
- **Assistida.** Quando há alternativas seguras, mostrar a quantidade entregue, a retida e as opções de tentar novamente, mudar o destino ou devolver o saldo conhecido.
- **Administrativa.** Uma entrega incerta, cópia de disco ou corrupção exige conferência. Um item desconhecido ocupa espaço em quarentena até leitura compatível.

O cofre de recuperação é uma aba do terminal para situações excepcionais. Só recebe valores comprovados sem destino seguro, por exemplo um buffer órfão após quebra de servidor. Sem depósitos manuais, automação, descarte por tempo ou canais adicionais. A preservação dos registros independe de energia. A capacidade é limitada e configurável. Ao lotar, suspender novas entradas que dependam do cofre e reter o material na última origem segura. O cofre e o console administrativo ainda são funcionalidades planejadas.

A central é uma aba do console de servidores. Na versão inicial, as mensagens essenciais também precisam aparecer no drive e no terminal, antes de o console completo existir.

| Categoria | O que o jogador pode fazer |
|---|---|
| Recuperação | Redirecionar saldo comprovado para armazenamento com espaço |
| Quarentena | Consultar a dependência ausente e tentar leitura após reinstalação |
| Entrega incerta | Consultar a operação, conferir as duas pontas e solicitar conciliação |
| Conflito de montagem | Localizar a montagem autorizada ou inicializar uma cópia vazia |
| Falha física | Suspender escrita e consultar o último ponto de salvamento válido |

A área de recuperação não aceita depósitos voluntários, não participa do autocraft e não oferece capacidade gratuita. Ao alcançar o limite operacional, bloquear novas entradas que dependam dela. Manter o recurso no último local seguro. Nunca descartar para abrir espaço.

O histórico administrativo registra autor, hora, operação, valores anteriores, decisão e motivo. Ações sobre saldos exigem permissão específica e confirmação. Se não houver evidência suficiente para decidir, manter o bloqueio. Uma intervenção manual excepcional deve ser identificada como tal, sem apresentá-la como recuperação comprovada.

## 12. Critério de liberação

Os testes de integridade devem passar com reinicialização real do processo, falhas de gravação e conferência independente dos saldos. A execução de ensaios da versão 0.1 não comprova as integrações externas das versões seguintes.


<a id="ref-docs-nexus-06-projeto"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# Nexus · Especificação do projeto

**Edição 06 · Revisão A–F concluída · Projeto em desenvolvimento**

Para jogar com a versão atual, consulte a [retomada](../RETOMADA.md#ref--retomada) e o [guia de autocraft](MANUAL.md#ref-docs-guia-autocraft). Este documento descreve também funcionalidades futuras.

Os exemplos descrevem o comportamento planejado. Capacidades, desempenho e integrações ainda dependem de testes no jogo.

O Nexus é um mod independente de armazenamento e automação para Minecraft 1.21.1, NeoForge e Java 21. O jogador pode consultar discos e baús num único terminal e encomendar o que falta. A expansão da fábrica exige escolhas entre conectividade, armazenamento, processamento e refrigeração.

Consulte também o [glossário do jogador](MANUAL.md#ref-docs-nexus-06-guia) para termos como baia, canal, porta e slot.

**Revisão técnica da primeira versão** · Parecer e referências · [Arquitetura](ENGENHARIA.md#ref-docs-arquitetura-tecnica) · [Integridade dos SSDs](ENGENHARIA.md#ref-docs-persistencia-e-integridade) · Versões e ensaios

As fichas descrevem o objetivo de design. Para verificar o que existe em código, consulte o plano de versões. O modelo de trabalho usa uma entrada DATA por switch. O teto de 8.192 canais pertence ao conjunto dos servidores. [Veja a distribuição em 16 linhas](MANUAL.md#ref-docs-nexus-06-guia).

## Sumário


**Princípios e limites**

- [Da primeira rede ao data center](#d3)
- [Como um pedido atravessa a rede](#d4)
- [Uma reserva por equipamento](#d5)
- [Quatro controladores por cluster](#d6)
- [Velocidade com carga controlada](#d7)
- [Dimensionamento de uma oficina](#d8)
- [Quanto cabe em um SSD?](#d9)
- [Como construir a primeira rede](#d10)
- [Da bancada à matriz singular](#d11)
- [Quanto custa o último nível?](#d12)
- [Decisões e escopo](#d13)

**Instalação e fabricação**

- [Da bancada à primeira encomenda](#d14)
- [Montagem e manutenção do rack](#d15)
- [O papel de cada peça](#d16)
- [Percursos, prioridades e retorno](#d17)
- [Cabos, túneis e setores](#d18)
- [Compartilhamento entre redes](#d19)
- [Energia, UPS e temperatura](#d20)
- [Prensa de circuitos](#d21)
- [Forno de liga](#d22)
- [Gravador óptico](#d23)
- [Câmara criogênica](#d24)
- [Como a máquina fecha um lote](#d25)
- [Receitas auxiliares e refrigeração](#d26)
- [Como fabricar o hardware](#d27)
- [Dois exemplos de produção](#d28)
- [Quatro máquinas, quatro funções](#d29)

**Operação e testes**

- [Instalar módulos na face](#d30)
- [Terminal e inventário](#d31)
- [Terminais de face e de bloco](#terminais)
- [Padrões em lote](#d32)
- [Provedor de Padrões Inteligente](#provedor)
- [Itens únicos e filtros](#d33)
- [Acesso externo e integração](#d34)
- [Permissões e acesso remoto](#d35)
- [Desempenho e recuperação](#d36)
- [Roteiro de validação](#d37)

**Metas de integração**

- [Cinco referências, uma rede](#d38)
- [Rede e fabricação](#d39)
- [Interação com o mundo](#d40)
- [Processamento compartilhado](#d41)
- [Controle de estoque e armadura](#d42)
- [Automação e padrões em escala](#d43)
- [Matriz de fabricação](#d44)
- [Mídias de grande capacidade](#d45)
- [Mekanism e acesso a QIO](#d46)

**Catálogo de peças**

- [Pintura dos cabos](#d47)
- [Gabinetes e servidores](#d48)
- [Peças instaláveis](#d49)
- [Discos e armazenamento](#d50)
- [Cabos e distribuição](#d51)
- [Interfaces e automação](#d52)
- [Fabricação e padrões](#d53)
- [Terminais do jogador](#d54)
- [Refrigeração e energia](#d55)
- [Controle e manutenção](#d56)
- [Cartões de expansão](#d57)
- [Processadores NX](#d58)
- [Placas de rede e switch central](#d59)
- [Cabos por capacidade](#d60)
- [Pentes de memória](#d61)
- [Paralelismo e switches](#d62)
- [SSDs de 1K a 64M](#d63)
- [Alta capacidade e energia](#d64)
- [Instalação dos cabos](#d65)
- [Clusters e acesso remoto](#d66)
- [Provedores de padrões](#d67)
- [Fabricators](#d68)
- [Importadores](#d69)
- [Exportadores](#d70)
- [Drives](#d71)
- [Acesso a baús e gavetas](#d72)
- [Interfaces de máquinas](#d73)
- [Servidores de cálculo](#d74)
- [Servidores de armazenamento](#d75)
- [Servidores químicos](#d76)
- [Peças de bancada](#d77)
- [Processadores e memória](#d78)
- [Produção avançada](#d79)
- [Módulos de face](#d80)
- [Versões de bloco](#d81)

<a id="d3"></a>

## Da primeira rede ao data center

O aço grafite, as grelhas quadradas e os puxadores prateados identificam a linha Nexus. O terminal tem visor verde-oliva, o Fabricator deixa a ferramenta à vista e o chiller mostra o nível de fluido.

### Primeira instalação

Conecte energia ao controlador compacto e use quatro dos dezesseis canais para o drive, o terminal, o acesso ao baú e o importador da farm. O barramento publica o conteúdo do baú diretamente, sem transferir as pilhas para o SSD.

### Primeira expansão

Com o padrão já gravado, instale um servidor de cálculo Basic em um Mini Rack de 6U (2 canais pelo servidor), um Fabricator Basic e um provedor Basic (1 cada). A rede usa 8 dos 16 canais. Uma interface Basic para a fornalha eleva o consumo a 9 e deixa 7 livres.

### Instalação industrial

Separe armazenamento e computação em racks. Passe os feixes pela parede e mantenha ida e retorno de refrigerante acima das máquinas. Use o console para localizar setores sem energia, canais ou vazão.

<a id="d4"></a>

## Como um pedido atravessa a rede

> **Exemplo de pedido** — O jogador quer uma picareta de ferro. A rede já conhece gravetos e dispõe de ferro bruto em um barril externo.

### 1 Escolher a cadeia

O editor abre abas para picareta, lingote e graveto. O jogador reutiliza o padrão de graveto, escolhe fundição para o ferro e deixa o ferro bruto como insumo do estoque. Ingredientes repetidos compartilham uma escolha. Um ciclo entre blocos e lingotes impede a gravação até a correção.

### 2 Gravar dois padrões

O primeiro padrão segue ao Fabricator e o segundo à interface da fornalha. A prévia confere vagas, permissões e padrões em branco. No modo automático a ordem é slot do terminal, rede e inventário. Também se pode fixar uma única origem.

### 3 Reservar e fabricar

A CPU calcula quantas operações faltam e reserva ingredientes. A RAM mantém o plano. A GPU envia tarefas independentes às máquinas livres. A fornalha precisa receber combustível e devolver três lingotes. O Fabricator combina os lingotes e dois gravetos. O resultado entra no estoque.

### 4 Diagnosticar interrupções

Se a fornalha parar, a tarefa informa o produto pendente e o destino. Ao retomar, a rede deve conferir as entregas anteriores para evitar repetir uma retirada. Um pedido cancelado devolve as reservas livres e acompanha os insumos que já entraram nas máquinas.

### 5 Dimensionar um setor

Uma CPU de 128 canais e duas NICs de 64 oferecem 128 canais agregados. Se uma porta de 32 alimentar um switch por CAT 6 de 16 canais, o trecho entrega 16. Com 16 canais ocupados, qualquer novo pedido de canal aguarda outra rota ou um cabo maior.

> Na proposta térmica, acima de 70 °C a carga começa a cair. Acima de 95 °C o servidor pausa com o plano salvo. O reinício exige temperatura estável e energia disponível.

<a id="d5"></a>

## Uma reserva por equipamento

A conexão exige a cota inteira do modelo em todos os segmentos da rota. A reserva continua durante a ociosidade, mesmo com gavetas vazias. Alterar filtros, receitas ou placas internas preserva a cota do equipamento.

| Tier | Canais | Padrões¹ | Filtros² | Baias³ | Filas⁴ |
|---|---|---|---|---|---|
| Basic | 1 | 9 | 9 | 8 | 1 |
| Advanced | 2 | 18 | 18 | 16 | 2 |
| Elite | 4 | 36 | 36 | 32 | 4 |
| Ultimate | 8 | 72 | 72 | 64 | 8 |
| Quantum | 16 | 144 | 144 | 128 | 16 |
| Singularity | 32 | 288 | 288 | 256 | 32 |

¹ Provedor de padrões. ² Importador, exportador, acesso externo ou interface. ³ Drive. ⁴ Fabricator. Cada coluna descreve um equipamento separado.

> Um provedor Quantum reserva 16 canais. Ele pode conter de zero a 144 padrões. Um Singularity comporta 288 padrões e usa os mesmos 32 canais que 32 provedores Basic. A vantagem é concentrar receitas e acelerar o envio em um único bloco.

### O que acontece quando falta espaço?

Um cabo com 12 canais livres deixa o Quantum aguardando. O diagnóstico mostra a primeira restrição e os quatro canais que faltam. Equipamentos ativos conservam sua reserva. Ao liberar capacidade, a rede reavalia a fila por prioridade e ordem de chegada.

### Quem paga a reserva?

O chassi de cada servidor de cálculo, discos ou química usa 2, 4, 8, 16, 32 ou 64 canais conforme o tier. A cota inclui todas as peças internas. As antenas seguem a série de 1 a 32. O Gateway e a ponte dimensional seguem a série especial de 4, 8, 16 e 32 por ponta.

Terminais, monitores e emissores usam um canal cada. Cabos, switches, controladores, estruturas passivas e refrigeração autônoma usam zero. Um painel conectado para monitorar o circuito térmico usa um canal.

<a id="d6"></a>

## Quatro controladores por cluster

As quatro portas LINK da central permitem reunir até quatro servidores de rede. Para cada um, conte o menor valor entre a CPU e a soma das portas das NICs. Some as quatro contribuições uma única vez. O limite por cluster é 8.192 canais.

```text
Central do cluster
  ├─ LINK 1 → fibra → Servidor 1 (2.048) → cabo e switch → Oficina
  ├─ LINK 2 → fibra → Servidor 2 (2.048) → cabo e switch → Farms
  ├─ LINK 3 → fibra → Servidor 3 (2.048) → cabo e switch → Estoque
  └─ LINK 4 → fibra → Servidor 4 (2.048) → cabo e switch → Fornalhas
```

| CPU | 1 servidor | 2 servidores | 4 servidores |
|---|---|---|---|
| Basic | 16 | 32 | 64 |
| Improved | 32 | 64 | 128 |
| Advanced | 64 | 128 | 256 |
| Elite | 128 | 256 | 512 |
| Ultimate | 256 | 512 | 1.024 |
| Extreme | 512 | 1.024 | 2.048 |
| Quantum | 1.024 | 2.048 | 4.096 |
| Singularity | 2.048 | 4.096 | 8.192 |

### Além de 8.192 canais

Crie outro cluster e ligue as duas redes por Gateway. Cada ponta reserva canais no próprio domínio. O jogador pode compartilhar estoques, fluidos, químicos e pedidos autorizados. A fabricação remota roda na rede que tem a máquina.

> O quinto controlador precisa de um novo cluster. Um Gateway não aumenta a cota do primeiro. Para evitar ciclos, cada recurso conserva a identidade da rede de origem e cada solicitação remota tem um identificador único. Recursos recebidos ficam fora da republicação automática.

<a id="d7"></a>

## Velocidade com carga controlada

Metas para testes com uma receita simples de bancada. Cada linha inicia um trabalho e aguarda o tempo previsto. O servidor escalona as conclusões ao longo dos ticks. A quantidade de itens depende do rendimento da receita.

| Fabricator | Canais | Linhas | Ticks por receita | Crafts/s a 20 TPS |
|---|---|---|---|---|
| Basic | 1 | 1 | 20 | 1 |
| Advanced | 2 | 2 | 16 | 2,5 |
| Elite | 4 | 4 | 12 | 6,67 |
| Ultimate | 8 | 8 | 8 | 20 |
| Quantum | 16 | 16 | 6 | 53,33 |
| Singularity | 32 | 32 | 4 | 160 |

### Orçamento inicial de teste

Um envio completo corresponde aos insumos aceitos para uma execução da receita. Tentativas parciais usam orçamento de processamento e ficam pendentes. Contabilizar uma conclusão apenas quando o resultado estiver registrado. Medir separadamente os itens entregues ao estoque. Saída cheia suspende novas entradas da linha afetada. A velocidade de referência do ExtendedAE ainda depende de medição.

O controle híbrido parte de 32 execuções por tick por cluster e pode crescer até 64. A 20 TPS isso representa 640 e 1.280 execuções por segundo. Um Fabricator Singularity mantém o teto individual de 8 por tick, ou 160 por segundo. Quatro unidades podem atingir 640. Oito podem atingir 1.280 com folga. A nona divide a mesma capacidade.

O agendador deve observar médias de MSPT e do tempo gasto pelo próprio Nexus. Reduzir o ritmo mais rapidamente se o mod ultrapassar seu orçamento e recuperá-lo gradualmente. Reservar tempo para devoluções e recuperação. Dividir o orçamento global entre redes ativas sem premiar a criação de clusters extras. Em situação crítica, suspender novas admissões mantendo os trabalhos e os canais reservados. Os números são metas ajustáveis pelo administrador. O código de domínio ensaia transições de orçamento. A instrumentação global e o painel de desempenho ainda precisam de integração no jogo.

O agendador deve medir o tempo de CPU de todos os clusters no mesmo servidor. Ao atingir a cota de tempo do tick, ele adia as operações restantes, alternando a ordem das máquinas. Uma saída cheia pausa a linha afetada. Cartões de velocidade respeitam as mesmas cotas.

### Referência do ExtendedAE

Na ramificação 1.21.1 do ExtendedAE, o Extended Molecular Assembler tem oito linhas. Com cinco aceleradores em cada bloco e energia suficiente, cada linha pode completar um craft por tick. Quatro blocos somam 32 por tick, ou 640 por segundo a 20 TPS. A velocidade observada depende do abastecimento, da CPU e do retorno.

A equivalência é de vazão máxima. A primeira receita no Nexus leva quatro ticks. Código do ExtendedAE · [TileExMolecularAssembler](https://github.com/GlodBlock/ExtendedAE/blob/1.21.1-neoforge/src/main/java/com/glodblock/github/extendedae/common/tileentities/TileExMolecularAssembler.java) / [CraftingThread](https://github.com/GlodBlock/ExtendedAE/blob/1.21.1-neoforge/src/main/java/com/glodblock/github/extendedae/common/me/CraftingThread.java)

> Antes de fechar o balanceamento, comparar 1, 4 e 16 máquinas com a mesma receita. Medir crafts concluídos, tempo por tick e fila acumulada. Repetir com itens personalizados, inventários externos, retorno cheio e dois clusters simultâneos.

<a id="d8"></a>

## Dimensionamento de uma oficina

Um controlador Elite com duas NICs de 64 fornece 128 canais. Uma porta de 32 alimenta a oficina por um CAT 7. O restante da capacidade pode atender outros ramais.

| Máquina | Unidades | Cota unitária | Reserva |
|---|---|---|---|
| Provedor Ultimate | 1 | 8 | 8 |
| Fabricator Elite | 2 | 4 | 8 |
| Interface Advanced | 3 | 2 | 6 |
| Servidor de cálculo Advanced | 1 | 4 | 4 |
| Drive Advanced | 1 | 2 | 2 |
| Terminal universal | 1 | 1 | 1 |
| Total | 9 | — | 29 de 32 |

> Três canais livres na oficina. A rede tem 99 livres no total. Um exportador Elite exige quatro no mesmo caminho. O jogador pode usar outra porta ou ampliar a porta e o cabo desse ramal.

### O que o jogador vê

Uma plaqueta de latão identifica a família. As barras gravadas na frente indicam o tier da máquina, de uma a seis. A cor dos cabos fica livre para identificar setores. Portas de vidro permitem conferir as bandejas com o rack fechado.

### Quando vale trocar uma máquina?

Dois Fabricators Elite e um Ultimate usam oito canais e oferecem oito linhas. Os dois Elite produzem juntos até 13,33 crafts/s. O Ultimate chega a 20 e libera um bloco. Os dois Elite permitem manter parte da produção durante uma manutenção.

### Progresso e teste

O consumo fixo e a capacidade por tier orientam o projeto. As taxas, custos especiais, energia e limites térmicos seguem em avaliação. As fichas representam estudos de peças e blocos para modelagem em jogo.

<a id="d9"></a>

## Quanto cabe em um SSD?

Cada variante ocupa um tipo. A identidade inclui os componentes persistentes do item, entre eles durabilidade, encantamentos, afixos e gemas. A comparação flexível de um filtro serve para escolher destinos e preserva os dados originais.

> Bytes virtuais usados Tipos ocupados × custo por tipo + quantidade total de itens dividida por oito, com a divisão arredondada para cima.

### Exemplo com um SSD de 1K

Há 1.024 bytes e 63 tipos. Um único tipo de pedra custa 8 bytes de cadastro. Sobram 1.016 bytes para 8.128 pedras. Com 63 espadas distintas, o cadastro custa 504 bytes, e as 63 unidades ocupam mais 8. Há 512 bytes livres para novas cópias dos tipos existentes.

### Proteção nas farms

Configure o filtro para enviar recursos repetidos ao SSD de volume. Direcione equipamentos com afixos a um baú ou ao SSD de equipamentos. O filtro de raridade depende do Apotheosis instalado. Quando o destino não aceita a peça completa, a origem conserva o item.

### Retirada e mudança de rede

O drive encerra ou isola transferências pendentes antes de liberar o disco. Um identificador vincula o SSD ao conteúdo persistente daquele mundo. A rede anterior deixa de anunciar o saldo. Uma segunda montagem do mesmo identificador fica sem leitura e escrita. Se não for possível identificar a montagem válida, ambas aguardam conferência.

### Desempenho e integração

O projeto prevê contadores de 64 bits, índice incremental, páginas de resultados e orçamento por tick para inventários externos. Os limites de dados reais por variante e por pacote dependem de testes com farms, itens personalizados e vários jogadores.

Integrações previstas incluem JEI e EMI para receitas, Jade para inspeção, FTB Teams para permissões, ComputerCraft para leitura da rede, Mekanism para químicos e testes com Functional Storage, Sophisticated Storage, Create e Industrial Foregoing.

Referência de cálculo dos três primeiros níveis · [Guia de bytes e tipos do AE2](https://guide.appliedenergistics.org/1.21/ae2-mechanics/bytes-and-types/).

<a id="d10"></a>

## Como construir a primeira rede

Receitas propostas para sobrevivência. Cada linha rende uma unidade, exceto onde a quantidade aparece no nome. A bancada aceita peças comuns, e a prensa manual cuida dos circuitos. As fichas de materiais no fim do catálogo detalham os intermediários.

| Produto | Ingredientes na bancada |
|---|---|
| Controlador compacto | 1 chassi + 2 processadores lógicos + 4 contatos + 1 redstone |
| 4 cabos de cobre | 2 cobres + 1 redstone + 1 contato |
| Drive Basic | 1 chassi + 1 processador lógico + 2 contatos + 2 ferros |
| SSD 1K | 1 carcaça de SSD + 1 núcleo de 1K |
| Terminal de itens | 1 vidro + 1 placa virgem + 1 processador lógico + 2 contatos |
| Terminal de bancada | 1 terminal de itens + 1 bancada + 1 processador de cálculo |
| Terminal de padrões | 1 terminal de bancada + 1 matriz de precisão + 1 contato |
| Editor em lote | 1 terminal de padrões + 2 células de memória + 1 processador lógico |
| CPU NX Basic | 1 soquete NX + 1 processador de cálculo + 1 processador lógico |
| RAM 1 GB | 1 placa virgem + 1 célula de memória + 2 contatos |
| GPU Basic | 1 placa virgem + 2 processadores de cálculo + 1 ferro |
| Mini Rack de 6U | 2 chassis + 1 vidro. Inclui fonte e ventilação básicas |
| Servidor de cálculo Basic | 1 chassi + 1 CPU NX Basic + 1 RAM de 1 GB + 1 GPU Basic |

### O primeiro pedido

O controlador compacto continua gerenciando a rede de 16 canais. Para fabricar automaticamente, instale o servidor de cálculo Basic no Mini Rack. A bandeja vem com a CPU, a RAM e a GPU da receita e ocupa as 6U. O gabinete inclui fonte e ventilação básicas sem ocupar outra bandeja. Forneça energia FE. Ligue a entrada de dados do módulo à rede comum. O módulo de cálculo consome 2 canais e não oferece canais novos.

Mantenha o drive, o provedor e o Fabricator fora do Mini Rack. Para a montagem de referência, reserve 1 canal para cada um deles, 1 para o terminal de bancada e 1 para o terminal de padrões. Somando os 2 do servidor, são 7 de 16. Monte duas telas separadas, pois a receita do terminal de padrões consome um terminal de bancada. O editor em lote é opcional e pode substituir o terminal de padrões pelo mesmo custo.

Use o terminal de padrões para gravar a receita de tábuas e coloque o padrão no provedor adjacente ao Fabricator. Solicite quatro tábuas pelo terminal de bancada. Verifique a entrega automática ao estoque. Não é preciso importar ou exportar manualmente entre o provedor e o Fabricator.

> Para começar sem outros mods de energia, a proposta inclui um gerador a carvão de partida. A bancada combina 1 forno, 2 cobres, 1 ferro e 1 redstone. A primeira rede é a carga de referência para o seu dimensionamento.

<a id="d11"></a>

## Da bancada à matriz singular

Escolha um equipamento da família e fabrique a versão Basic. Para cada avanço, use uma unidade do tier anterior, vazia e desconectada, e os materiais da tabela. A operação consome a carcaça anterior. Retire discos, cartões e padrões primeiro.

| Tier de destino | Peças adicionais por unidade | Estação |
|---|---|---|
| Advanced | 2 processadores lógicos + 2 contatos | Bancada |
| Elite | 2 processadores de cálculo + 2 ligas condutoras | Prensa |
| Ultimate | 2 circuitos fotônicos + 2 processadores de engenharia | Gravador |
| Quantum | 2 núcleos quânticos + 2 cerâmicas frias | Câmara |
| Singularity | 1 matriz singular + 2 núcleos quânticos + 2 circuitos fotônicos | Câmara |

### Equipamentos Basic

Cada receita abaixo consome também um chassi grafite. As interfaces de fluidos e química usam o mesmo esquema da interface de máquina, trocando o pistão por um balde ou por uma placa de cerâmica fria.

| Família | Peças para combinar com o chassi |
|---|---|
| Provedor de padrões | 1 processador lógico + 1 base de padrão + 2 contatos |
| Fabricator | 1 bancada + 2 pistões + 1 processador de engenharia |
| Importador ou exportador | 1 funil + 1 contato + 1 pistão normal (entrada) ou grudento (saída) |
| Acesso externo | 1 baú + 2 contatos + 1 processador lógico |
| Interface de máquina | 1 pistão + 2 contatos + 1 processador de cálculo |

> Um Fabricator Quantum pode ser ampliado na câmara sem exigir um Singularity em operação. O custo final favorece a fabricação automática de intermediários. As quantidades são uma proposta para o pacote de receitas do Nexus.

<a id="d12"></a>

## Quanto custa o último nível?

Para converter um Fabricator Quantum em Singularity, reserve a máquina vazia e os insumos abaixo. A primeira linha mostra o pedido da câmara. Cada linha seguinte abre uma camada de receitas.

| Etapa | Necessidade acumulada para a conversão |
|---|---|
| Pedido final | 1 matriz singular + 2 núcleos quânticos + 2 circuitos fotônicos |
| Abrir a matriz | 6 núcleos + 2 fotônicos + 2 cristais + 1 netherita + 1 estrela |
| Abrir os seis núcleos | 14 fotônicos + 12 cerâmicas + 6 pérolas + 6 processadores de engenharia, além dos 2 cristais, da barra de netherita e da estrela |

Ao abrir também os 14 fotônicos, separe 16 cristais estabilizados ao todo, 28 filamentos e 14 processadores lógicos. As 12 cerâmicas exigem seis ciclos da câmara. O custo da máquina Quantum já construída fica fora dessa conta.

### Progressão dos discos

O núcleo de 1K usa um processador lógico, dois quartzos e quatro redstones. Cada nível seguinte usa **três núcleos iguais do anterior** e uma peça adicional. A carcaça só entra na montagem do disco final.

| Núcleo | Peça adicional | Equivalente em núcleos 1K |
|---|---|---:|
| 4K | Processador de cálculo | 3 |
| 16K | Processador de cálculo | 9 |
| 64K | Processador de engenharia | 27 |
| 256K | Liga condutora | 81 |
| 1M | Circuito fotônico | 243 |
| 4M | Cristal estabilizado | 729 |
| 16M | Cerâmica fria | 2.187 |
| 64M | Núcleo quântico | 6.561 |
| 256M | Matriz singular | 19.683 |

O 256M encerra a progressão convencional. Um único tipo permite 2.147.352.576 unidades. Com todos os 255 tipos cadastrados, cabem até 2.114.060.288 unidades no total. O 256M precisa de uma matriz singular além dos três núcleos de 64M. A versão de testes usa receitas de bancada provisórias até a implementação das estações de componentes.

Faça as combinações pequenas na bancada, as ópticas no gravador e as quânticas na câmara. Encaixe um núcleo pronto numa carcaça. A transferência ocorre no próprio drive. Recupere o núcleo e a carcaça somente com o disco vazio.

### Receitas alternativas do ATM10

A proposta independente usa recursos do Minecraft e do Nexus. Um pacote opcional pode aceitar materiais de outros mods por tags e adicionar rotas em máquinas externas. As alternativas devem preservar os estágios de precisão, óptica e refrigeração.

> Critério de teste de progressão · registrar tempo, custo e energia desde o primeiro SSD até o primeiro Singularity. Ajustar a repetição de ingredientes se ela se tornar o principal obstáculo.

<a id="d13"></a>

## Decisões e escopo

Nexus é um projeto de mod independente para Minecraft 1.21.1 com NeoForge e Java 21. O jogador constrói a infraestrutura que sustenta a própria fábrica. O objetivo inicial é usar uma rede pequena no começo de um mundo e ampliá-la até um data center com setores independentes.

### Decisões do projeto

Gabinetes com vidro, módulos visíveis, instalação pela interface, cabos pintáveis, custo fixo por tier, discos portáteis, acesso a inventários externos e um Fabricator separado do servidor. O editor de padrões em lote pertence ao sistema principal.

### Regras de balanceamento adotadas nesta edição

Os provedores guardam nove padrões por canal. O cluster reúne até quatro servidores, cada um com teto de 2.048 canais. Uma Singularity tem como alvo a vazão máxima de um Extended Molecular Assembler com cinco aceleradores. Os SSDs convencionais aceitam 63 tipos até 64K, 127 de 256K a 4M e 255 a partir de 16M.

### Propostas para prototipagem

As receitas, os nomes, o custo dos servidores e equipamentos especiais, a refrigeração, os níveis de energia, os perfis de acesso e os limites de carga representam escolhas de projeto. O documento descreve o comportamento esperado antes da implementação.

### Como avaliar o resultado

A base de teste deve chegar ao primeiro autocraft sem exigir outro mod técnico. Uma segunda base deve crescer por setores, recuperar pedidos após uma falha de energia e preservar os dados de um SSD retirado. A terceira deve medir o custo de manter vários clusters simultâneos.

> Como ler as fichas · U mede o espaço no rack. FE/t mede a energia por tick. TPS mede os ticks executados por segundo. Um craft é uma execução da receita, mesmo quando o resultado contém vários itens. Os números de vazão assumem abastecimento e saída disponíveis.

<a id="d14"></a>

## Da bancada à primeira encomenda

Comece com um forno, bancada e recursos básicos. A ordem abaixo elimina dependências circulares entre o controlador, os componentes e as próprias máquinas de produção.

### 1. Preparar os insumos

Reserve quartzo do Nether para as pastilhas e para a matriz. Faça placas virgens em lotes de duas. Use a matriz na montagem da primeira prensa. A ferramenta fica integrada e pode executar novas impressões. O jogador aciona uma operação por vez no modo manual.

### 2. Construir a rede

Monte um chassi, imprima circuitos lógicos e prepare processadores. Ligue o gerador ao controlador. Conecte o drive e o terminal. Instale o núcleo de 1K na carcaça e coloque o SSD no drive. Um cabo de cobre suporta os primeiros quatro canais.

### 3. Conferir o armazenamento

Deposite 64 pedras pelo terminal. Confira quantidade, tipos e bytes no drive. Retire metade, ejete o SSD e confirme que as 32 restantes somem do terminal. Insira novamente e confira a quantidade recuperada.

### 4. Automatizar

Use CAT 6 para um tronco de 16 canais ou distribua as cargas entre portas. Instale o mini rack, o servidor de cálculo e o Fabricator. Conecte o provedor à máquina, grave um padrão de tábuas e peça quatro unidades. Verifique a devolução ao drive antes de iniciar pedidos maiores.

> Primeiro diagnóstico · Se o terminal estiver vazio, verifique alimentação, reserva de canais, presença do SSD e permissão de leitura. Se houver estoque, mas nenhum botão de fabricação, confira o provedor, o padrão e o servidor de cálculo.

<a id="d15"></a>

## Montagem e manutenção do rack

O gabinete oferece a estrutura física. Cada bandeja informa altura, classe elétrica, tipo de refrigeração e slots compatíveis. A disponibilidade de canais aparece separada do espaço físico.

### Montagem

Escolha a base, marque a orientação e confira a altura livre. As opções de 6U, 12U, 24U e 42U ocupam de um a quatro blocos de altura. O desenho largo de armazenamento ocupa duas colunas. O painel mostra o volume que precisa ficar reservado e destaca obstruções.

### Acesso frontal

Interagir com o vidro alterna a porta. Interagir com a bandeja abre a interface de peças. O desenho atualiza CPU em gaveta, fileiras de SSDs e GPUs conforme a montagem. A opção de interação pelo painel lateral mantém o acesso quando a frente estiver apertada.

### Distribuição de espaço

Uma bandeja ocupa posições consecutivas. Um conjunto de 12U pode receber rede de 2U, discos de 4U e cálculo de 6U. Para instalar uma UPS de 2U, mova uma bandeja ou use um rack maior. O painel pré-visualiza o consumo antes da aplicação.

### Troca e desmontagem

Selecione manutenção, espere o fechamento das operações e retire o módulo. Se o rack perder um bloco, suspenda as bandejas dependentes e preserve uma única referência ao inventário. Recolocar a estrutura solicita nova validação.

> Exemplo · Uma bandeja de 4U não cabe em quatro intervalos de 1U separados. A interface deve mostrar a maior faixa livre e oferecer a reorganização das peças inativas antes de confirmar.

<a id="d16"></a>

## O papel de cada peça

O nível do chassi determina a reserva de canais. O conjunto instalado determina quanta carga o servidor consegue sustentar dentro dessa reserva.

### CPU e memória

Na rede, a CPU gerencia os caminhos. No cálculo, monta a árvore de receitas e ordena dependências. A RAM mantém o plano, as reservas e o cache. Se o plano exceder o orçamento de memória, o jogador pode reduzir a quantidade solicitada ou dividir o pedido.

### GPU e coprocessador

A GPU controla o envio simultâneo de etapas independentes. Uma linha livre recebe um lote quando ingredientes e destino estão disponíveis. O coprocessador acelera a análise de árvores extensas. A máquina de destino permanece responsável pela duração física do lote.

### Placa de rede e placa-mãe

A placa-mãe fornece posições PCIe e limita as peças compatíveis. Uma NIC pode expor várias portas. O console mostra cada limite, inclusive a soma acima da capacidade da CPU. Reservar canais em uma porta reduz a margem compartilhada da CPU.

### Fonte e cache

A fonte precisa suportar os picos das peças simultâneas. O cache temporário pertence ao trabalho que reservou os insumos. Remover o cache exige concluir ou devolver esses saldos. O servidor interrompe novas reservas durante a troca.

> Exemplo · Uma CPU de 128 e três portas de 64 oferecem 128 canais totais. Com duas portas usando 50 cada, restam 28 para a terceira, mesmo que o cabo tenha capacidade para 64.

<a id="d17"></a>

## Percursos, prioridades e retorno

Um canal representa uma conexão reservada ao longo de um caminho. O custo do equipamento conta uma vez no total do controlador e ocupa a mesma quantidade em cada trecho compartilhado.

### Escolha da rota

Partindo do equipamento, identifique os caminhos até uma porta com capacidade. Preserve as rotas válidas existentes. Entre opções livres, prefira o caminho curto e desempate por porta e posição. Na proposta inicial, uma máquina exige uma rota única com toda a cota.

### Divisão por switches

Uma entrada DATA por equipamento. Contar as saídas separadamente. A capacidade utilizável é o menor valor entre o limite do modelo, a entrada e os trechos anteriores. Em uma cadeia, os aparelhos a jusante também ocupam a rota compartilhada. O switch não consome canais para si.

O switch limita a soma das saídas à capacidade do enlace e do próprio equipamento. Uma prioridade por porta protege setores críticos. Se os ramais reservarem 24, 16 e 12 canais de uma entrada de 64, sobram 12 para as próximas conexões.

### Queda de cabo

Marque apenas o setor alterado para novo cálculo. Se existir uma rota válida, migre a reserva uma única vez. Se faltar largura, suspenda a máquina e indique a primeira restrição. Um ciclo físico de cabos não duplica a oferta de canais.

### Fila de reconexão

Máquinas em operação conservam suas reservas. A ordem de espera segue prioridade, tempo de entrada e posição. Uma reatribuição manual mostra os dispositivos que perderiam acesso e exige confirmação. A reserva acompanha o equipamento enquanto estiver conectado, mesmo ocioso.

> Exemplo · Um Singularity de 32 canais aguarda diante de duas rotas de 16. Um trajeto CAT 7 completo resolve o problema se todas as portas intermediárias tiverem 32 livres.

<a id="d18"></a>

## Cabos, túneis e setores

O cabo transporta dados e a alimentação de periféricos compatíveis. A identificação visual continua legível para quem usa cores personalizadas. Reservas pertencem ao domínio da rede.

### Instalação física

Coloque linhas em paredes, piso ou teto. As curvas mantêm a ordem dos condutores. A caixa de transição conecta bandeja e descida. O conector informa tier por marcas metálicas. A chave de serviço permite desativar uma face antes de aproximar redes independentes.

### Pintura

Escolha um corante ou uma cor pelo seletor. Aplique a um trecho ou ao segmento até a próxima derivação. A cor funciona como legenda. O jogador pode identificar azul como estoque, vermelho como processamento e amarelo como distribuição de itens.

### Túnel local

Vincule duas pontas com uma chave de pareamento. O túnel usa o orçamento da rota de transporte. A operação de vínculo mostra a entrada, a saída e as reservas necessárias. Uma rota que retorna à própria entrada deve ser recusada.

### Portas LINK e DATA

A conexão é automática e opcional. Um servidor opera sozinho. Para criar um cluster, ligue de dois a quatro servidores à central, um por porta LINK. Um único servidor ligado durante a montagem não recebe bônus. A porta LINK vem integrada ao servidor. O painel de quatro entradas faz parte da central. Não há placa de interligação, cabo dedicado, receita extra ou tela de roteamento.

Use qualquer fibra existente. LINK coordena o grupo sem reservar canais DATA nem ampliar o limite de cada servidor. A CPU, as NICs e os trechos DATA continuam limitando os equipamentos locais. Um servidor pode participar de um único grupo. Recuse ramificações, switches, cobre, pares de centrais e ligação direta entre servidores.

Diferencie a porta LINK com símbolo de corrente e borda dourada fosca. Use barras e borda prateada para DATA. Ao apontar um cabo, destacar somente as portas válidas. Se a conexão falhar, mostrar uma ação simples, como “Use fibra até uma porta LINK livre da central”.

> Inspeção · Aponte o analisador para uma conexão para ver domínio, porta de origem, canais usados, cota restante e equipamento que aguarda. A mesma informação aparece por texto e por barras.

<a id="d19"></a>

## Compartilhamento entre redes

O Gateway liga domínios independentes. Cada um mantém controladores, energia, filas e canais próprios. Uma ponte dimensional transporta o mesmo domínio entre dimensões e requer as duas pontas disponíveis.

### Configuração

Pareie as pontas. Dê um nome à ligação e escolha a direção de leitura, extração, depósito e encomenda de crafts. Comece com os recursos escolhidos pelo proprietário. Defina uma quantidade mínima local antes de anunciar excedentes.

### Estoque remoto

O terminal apresenta quantidades por origem. Ao retirar, consulta novamente o domínio proprietário e reserva apenas o que ele confirmar. Uma alteração entre a consulta e o clique pode reduzir o valor efetivamente retirado. A tela atualiza o saldo.

### Pedido remoto

A origem cria um identificador e a rede de destino confirma materiais e máquina. O resultado pode permanecer disponível no destino ou retornar pelo Gateway conforme a política do pedido. Uma repetição do mesmo identificador consulta a operação em andamento.

### Falha de comunicação

Preserve a operação pendente e reconcilie o último ponto confirmado antes de reenviar. Um destino desconectado aparece como indisponível. Nenhum recurso já importado volta a ser anunciado como recurso local de outro cluster.

> Caso de teste · Ligue A, B e C em triângulo. Deposite 100 peças em A. A consulta em B deve continuar mostrando 100 da origem A mesmo quando C também tem acesso. Retirar 30 deixa 70.

<a id="d20"></a>

## Energia, UPS e temperatura

O objetivo térmico é tornar a refrigeração parte da expansão industrial. Um servidor pequeno pode operar com ar. O painel recomenda líquido quando o calor sustentado excede a dissipação passiva.

### Circuito de referência

Reservatório → bomba → blocos térmicos → radiador ou chiller → reservatório. A linha fria alimenta os racks. A linha de retorno carrega o calor. Uma válvula permite isolar um setor. A interface informa conexão ausente, sentido incorreto e vazão insuficiente.

### Carga e dissipação

A produção de calor acompanha a potência das peças ativas. Em cada intervalo, calcule energia térmica gerada menos energia dissipada e divida pela capacidade térmica do conjunto. O limite de troca considera vazão e temperatura do fluido. O calor recuperado deve ser descontado do retorno.

### Resposta térmica proposta

Até 70 °C, operação normal. Acima de 70 °C, reduza a frequência. Acima de 85 °C, suspenda novas entradas. Acima de 95 °C, pause o servidor. Para evitar oscilações, aguarde dez segundos abaixo de 65 °C com alimentação estável antes de retomar.

### Queda de energia

A UPS mantém o controle e prioriza a conclusão dos movimentos já iniciados. Se faltar energia para a próxima operação, pause antes da retirada. Na volta, confira o conteúdo do buffer, os discos presentes e os pedidos confirmados.

> Dimensionamento · Uma UPS com 120.000 FE úteis sustentaria 600 FE/t por 200 ticks, ou dez segundos a 20 TPS, desprezando perdas. É um exemplo de cálculo para o painel.

<a id="d21"></a>

## Prensa de circuitos

Imprime os circuitos e une cada desenho à pastilha de silício. A primeira unidade integra a matriz de precisão usada na montagem. O jogador escolhe o programa no painel.

### Posições da interface

Placa ou circuito no slot A, material condutor ou pastilha em B e redstone em C. O slot D recebe componentes adicionais conforme a receita. Uma saída de produto e uma de resíduos.

### Ciclo de referência

Uma placa virgem com ouro produz um circuito lógico. Troque o programa para montagem, combine esse circuito, uma pastilha e uma redstone e retire um processador lógico. Quartzo e diamante selecionam cálculo e engenharia na impressão.

### Tempo e energia propostos

40 ticks a 16 FE/t por ciclo automático. A operação manual inicial ocupa 80 ticks e exige uma confirmação por ciclo. O modo manual permite imprimir os primeiros circuitos antes do controlador.

### Automação

Imprimir e montar são dois padrões. Reserve uma saída para o intermediário e evite reinjetar todos os circuitos na mesma entrada. A matriz é parte da prensa e permanece após cada operação.

> Faces iniciais · Entrada no topo, produto na frente, retorno embaixo e energia atrás. As laterais recebem conexões auxiliares. O painel permite remapear as faces antes de conectar os tubos.

<a id="d22"></a>

## Forno de liga

Converte metais e minerais em duas bases da progressão técnica. O painel mostra qual componente ainda falta e quantas unidades sairão por ciclo.

### Posições da interface

Três entradas com quantidades independentes. A primeira determina o programa. Uma saída principal recebe o lote inteiro. A segunda guarda recipientes ou resíduos de receitas alternativas.

### Ciclo de referência

Duas unidades de cobre, um ouro e uma redstone produzem duas ligas. A outra receita usa uma ametista, dois quartzos e um pó de pedra luminosa para produzir um cristal estabilizado.

### Tempo e energia propostos

100 ticks a 48 FE/t. Um ciclo completo consome 4.800 FE. Um pedido de três ligas exige dois ciclos e deixa uma liga no estoque.

### Automação

A interface pode travar o programa até devolver todos os produtos. Se a saída comportar uma liga e o lote produzir duas, a máquina aguarda.

> Faces iniciais · Entrada no topo, produto na frente, retorno embaixo e energia atrás. As laterais recebem conexões auxiliares. O painel permite remapear as faces antes de conectar os tubos.

<a id="d23"></a>

## Gravador óptico

Produz circuitos fotônicos e executa a montagem de níveis ópticos. O cabeçote fica visível pela abertura central e o painel mostra o alinhamento da receita.

### Posições da interface

Uma entrada de substrato, uma de filamento, uma de processador e uma de componentes auxiliares. Há uma saída principal e um retorno reservado a recipientes.

### Ciclo de referência

Um cristal estabilizado, dois filamentos e um processador lógico geram um circuito fotônico. Para fabricar duas unidades, o lote consome quatro filamentos, produzidos por uma operação da prensa.

### Tempo e energia propostos

80 ticks a 96 FE/t. Um lote de dois circuitos ocupa 160 ticks em uma linha e consome 15.360 FE. A velocidade de envio do provedor não altera esse tempo.

### Automação

A cabeça processa um programa por vez. A configuração por face precisa separar a entrada dos filamentos da saída do circuito. Um filtro pode reservar parte da produção para a câmara.

> Faces iniciais · Entrada no topo, produto na frente, retorno embaixo e energia atrás. As laterais recebem conexões auxiliares. O painel permite remapear as faces antes de conectar os tubos.

<a id="d24"></a>

## Câmara criogênica

Produz cerâmica fria, núcleos quânticos e matrizes singulares. Um circuito de resfriamento simples alimenta a primeira unidade. O chiller aumenta a produção sustentada.

### Posições da interface

Quatro entradas de materiais e uma posição para o equipamento que será aprimorado. Conexões de ida e retorno para refrigerante. Uma saída de produto e uma saída auxiliar.

### Ciclo de referência

A matriz pede quatro núcleos quânticos, uma barra de netherita, uma estrela do Nether e dois cristais estabilizados. O jogador pode montar o lote manualmente ou preencher as entradas pelo padrão.

### Tempo e energia propostos

Cerâmica em 120 ticks, núcleo em 200 e matriz em 400. Referência de 256 FE/t com fluxo estável. Para a matriz, 102.400 FE em 20 segundos a 20 TPS, além da bomba e do resfriamento.

### Automação

Se a vazão cair, pause o progresso e mantenha as entradas reservadas. A retomada usa o mesmo lote. O equipamento anterior entra vazio no slot de aprimoramento.

> Faces iniciais · Entrada no topo, produto na frente, retorno embaixo e energia atrás. As laterais recebem conexões auxiliares. O painel permite remapear as faces antes de conectar os tubos.

<a id="d25"></a>

## Como a máquina fecha um lote

Cada estação tem um inventário interno e um estado visível ao jogador. A interface do Nexus pode automatizá-la da mesma forma que uma máquina de outro mod.

### Preparação

O servidor lê o identificador da receita, aceita apenas os ingredientes correspondentes e calcula o rendimento da operação completa. O botão Iniciar mostra os materiais ausentes. Um programa fixo evita que uma entrada parcial acione uma receita diferente.

### Reserva

Antes do início, confira energia inicial, espaço nos produtos, bandeja vazia no retorno e disponibilidade de refrigeração quando exigida. Trave os insumos comprometidos no lote. O jogador continua livre para retirar o excedente.

### Execução

A barra mostra o progresso salvo, o tempo estimado à velocidade atual e o motivo de qualquer pausa. Durante uma queda de energia, a máquina conserva o progresso pago. O servidor autoriza todas as movimentações. O cliente mostra apenas o estado recebido.

### Conclusão

O produto e os recipientes restantes entram em saídas separadas. Grave o saldo final antes de anunciar ao provedor. Um pedido repetido com o mesmo identificador recebe a situação do lote. Ao quebrar o bloco, transfira apenas os saldos ainda presentes.

> Teste · Pare uma produção de duas ligas na metade. Recarregue o mundo, restabeleça a energia e confirme a saída de duas unidades com o consumo de um único lote de ingredientes.

<a id="d26"></a>

## Receitas auxiliares e refrigeração

A primeira câmara precisa de circulação antes de produzir materiais frios. As receitas abaixo usam somente componentes disponíveis até o gravador óptico. Cada combinação é proposta para uma bancada e rende uma peça, salvo indicação.

### Linhas básicas

Três ferros e um vidro rendem quatro tubos. Quatro vidros, um balde e dois ferros formam o reservatório. Monte a bomba com um chassi, um pistão, dois cobres e um processador lógico. A válvula usa um tubo, uma alavanca e um ferro.

### Dissipação

Três cobres e duas barras de ferro formam um dissipador. Uma ventoinha usa um ferro, duas pepitas de ferro, um cobre e uma redstone. Dois dissipadores, duas ventoinhas e dois tubos completam o radiador. O bloco térmico usa dois tubos e duas ligas.

### Primeira partida

Conecte o reservatório, a bomba, a entrada da câmara, o retorno e o radiador. Abasteça o circuito com água. A câmara incorpora o próprio bloco térmico. O modo inicial permite um ciclo por vez com intervalo de resfriamento. Aplique energia à bomba antes da partida.

### Expansão

Proposta de chiller com um chassi, um radiador, duas placas de cerâmica fria e dois circuitos fotônicos. A torre agrega até quatro retornos. O módulo criogênico usa um chiller, dois núcleos quânticos e dois blocos térmicos.

> Ordem validável · A água e o radiador permitem fabricar a primeira cerâmica fria. A cerâmica libera o chiller. Esse caminho deve ser testado em um mundo novo sem máquinas de outros mods.

<a id="d27"></a>

## Como fabricar o hardware

As CPUs de rede têm oito degraus e os chassis de automação têm seis. A receita da CPU altera a oferta de canais do controlador. A receita do chassi altera a reserva da máquina instalada.

### Placa-mãe e portas

Combine uma placa virgem, um soquete NX, dois circuitos lógicos e quatro contatos para uma placa-mãe de entrada. Uma placa virgem com dois contatos e um circuito lógico produz uma NIC Copper. Duas Copper formam uma Dual Copper com um processador lógico.

### Escada de CPU

Aprimore uma CPU anterior por vez. Improved pede dois circuitos lógicos. Advanced usa dois processadores lógicos. Elite pede dois processadores de cálculo e duas ligas. Ultimate usa dois circuitos fotônicos. Extreme exige quatro circuitos fotônicos e duas cerâmicas. Quantum pede dois núcleos quânticos. Singularity usa uma matriz singular.

### RAM, GPU e fonte

Para duplicar a memória, combine dois pentes iguais e uma célula de memória. A GPU progride de Basic até Quantum com os mesmos kits das quatro primeiras melhorias de máquinas. A fonte usa um chassi, dois cobres, uma redstone e dois contatos. A UPS acrescenta duas ligas e um bloco de redstone à fonte.

### Servidor de rede

Um chassi, uma placa-mãe, uma CPU, uma NIC e uma RAM formam a bandeja. A fonte e a ventilação iniciais acompanham o gabinete de partida. O modelo avançado aceita outras NICs quando a placa-mãe e a potência disponível permitem. A capacidade será o menor valor entre CPU e portas.

> Restrições · Um equipamento montado incorpora as peças gastas na receita. Removê-las no painel desativa a função correspondente. Desmontar o chassi devolve apenas os componentes ainda instalados.

<a id="d28"></a>

## Dois exemplos de produção

O custo de uma unidade deve respeitar o rendimento de cada etapa. A rede guarda sobras completas e considera as reservas de outros jogadores antes de pedir mais material.

### Um disco de 4K

Fabrique três núcleos de 1K e combine-os com um processador de cálculo. Os três núcleos consomem três processadores lógicos, seis quartzos e doze redstones. O resultado é um núcleo de 4K. Adicione uma carcaça para finalizar o SSD.

### Lista de compras

Contando os circuitos e a carcaça, partindo de estoque vazio e com a prensa pronta, são necessárias quatro placas virgens, quatro pastilhas e quatro processadores no total. Produza dois lotes de placas, um lote de contatos e guarde os três contatos excedentes.

### Custo básico aberto

O lote completo exige cinco cobres, três vidros, vinte redstones, onze quartzos, quatro ouros e dois ferros. O cálculo considera o quartzo para o circuito de cálculo, os quatro quartzos fundidos e os seis quartzos dos núcleos. Combustível e energia são contabilizados à parte.

### Ordem automatizada

O planejador agrupa as quatro placas, prepara as pastilhas e só então envia circuitos à prensa. Os três núcleos de 1K podem ser feitos em paralelo. A etapa de 4K aguarda a última unidade. O SSD recebe o núcleo somente após reservar a carcaça.

> Conferência · A lista precisa descontar um contato existente ou produzir um lote de quatro quando faltar um. O teste termina com um SSD de 4K vazio e três contatos disponíveis.

<a id="d29"></a>

## Quatro máquinas, quatro funções

Reconheça a prensa pelo formato de C, o forno pela tampa e pela bica, o gravador pelo trilho sobre a mesa e a câmara alta pelas tubulações externas.

> A entrada de energia tem três contatos de cobre em um alojamento rebaixado. A trava prateada indica o lado de acesso. As saídas de produto usam bandejas e os líquidos usam bocais com flange.

<a id="d30"></a>

## Instalar módulos na face

O módulo de face encaixa no espaço do cabo junto ao inventário. O modelo integral ocupa um bloco inteiro e se conecta ao mesmo serviço. A base toca o inventário e a ponta menor aponta para o cabo.

### Escolha do formato

Use a face atrás de uma parede ou em corredores de máquinas. O bloco integral permite alinhar um painel frontal com a parede. Cada formato usa os mesmos canais e a mesma velocidade no mesmo tier. Um único dispositivo atende ao inventário selecionado.

### Conversão

Com a ferramenta de serviço, selecione Converter. O servidor verifica espaço, orientação, permissões e transferências pendentes. Uma face vizinha já ocupada bloqueia a conversão. O item resultante conserva filtros, prioridade e tier. Cartões ficam associados ao módulo.

### Leitura das peças

A boca larga do importador capta na origem. A do exportador se abre para entregar. O acesso externo tem dois encaixes ligados por uma ponte. O conector de energia é uma tomada com três lâminas. O encaixe de dados e o de energia devem permanecer distinguíveis sem mostrar o nome.

### Colocação

A prévia indica o inventário atingido e a direção. Girar altera a face antes de instalar. Em uma montagem com vários módulos no mesmo espaço, o cursor destaca somente a peça selecionada. Remover uma peça preserva as vizinhas.

> Teste de uso · Conecte um acesso de face a um barril, publique 64 pedras e converta para bloco. O estoque publicado deve continuar em 64 e a reserva em um canal Basic.

<a id="d31"></a>

## Terminal e inventário

O terminal reúne discos locais, inventários externos e recursos autorizados dos Gateways. O jogador pode expandir uma linha para consultar cada origem e separar quantidade armazenada, reservada, disponível e fabricável.

### Busca e ordenação

Filtre por nome, mod, tag, tipo de recurso e disponibilidade. A ordenação prioriza nome ou quantidade. Ao mudar de aba, mantenha o texto da pesquisa, a posição da lista e a receita selecionada. A interface portátil exige pareamento, carga e cobertura.

### Movimento de itens

Antes da retirada, o servidor confere novamente o saldo livre e o espaço na mochila. Enviar uma pilha pode produzir uma sobra. O terminal devolve o excedente ao cursor e atualiza o saldo. No modo de bancada, o jogador escolhe se quer reabastecimento automático da grade.

### Exemplo de reserva

A rede mostra 200 lingotes físicos, 64 comprometidos e 136 disponíveis. Um pedido manual de 150 informa o déficit de 14. O jogador pode retirar 136, solicitar o restante à fábrica ou cancelar. A reserva anterior não pode ser usada duas vezes.

### Saída sem espaço

Os produtos aguardam no buffer do trabalho. O terminal mostra a quantidade retida e os destinos rejeitados. Ao ampliar o estoque, a rede reenvia apenas a parte pendente. Fechar o terminal não cancela um trabalho confirmado.

> Abas do terminal universal · Itens, bancada, fluidos, químicos, padrões, pedidos e administração. A permissão de cada jogador define quais ações ficam disponíveis.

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

<a id="d32"></a>

## Padrões em lote

A busca começa no produto final. A árvore lateral agrupa dependências. Cada aba guarda uma decisão por variante e rota de produção. Componentes diferentes de um mesmo item podem exigir decisões distintas.

### Três escolhas

Usar do estoque encerra o ramo. Reutilizar associa o padrão disponível na rede. Criar permite escolher bancada, fornalha, alto-forno, defumador ou uma integração registrada. O editor inclui e remove as dependências afetadas sem apagar escolhas de outros ramos.

### Destino em grupo

Marque vários padrões e selecione o provedor. Uma exceção pode usar outra máquina ou outra face. A prévia mostra vagas, ingredientes, quantidades e os destinos com risco de incompatibilidade. O jogador pode rever a cadeia antes de consumir os padrões.

### Gravação

O modo automático busca no slot vazio, na rede e no inventário, nessa ordem. Os modos exclusivos usam só a origem selecionada. Reserve vagas e padrões vazios antes de codificar. Cada instalação confirmada gera um registro de conclusão. Um lote interrompido mostra a lista que falta.

### Receitas complexas

Separe produto garantido e subproduto aleatório. O planejador conta apenas a saída garantida para prometer um pedido. Uma receita reversível que retorne ao item inicial recebe um aviso com o caminho do ciclo e a opção de encerrar o ramo por estoque.

> Exemplo · Com gravetos já disponíveis como padrão e diamantes do estoque, uma espada custa um padrão novo. Ao escolher outra receita de graveto, o editor recalcula as tábuas e o tipo de madeira.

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

### Contrato de execução e recuperação

1. **Preparar.** Validar permissão, tier, orientação, versão da configuração lateral, receita e destino. Reservar insumos e espaço de retorno. Recusar ciclos de dependência antes de gastar moldes.
2. **Simular.** Consultar os acessos laterais do NeoForge e, quando disponível, o adaptador do mod. Descontar o espaço já previsto para outras linhas no mesmo inventário. Uma simulação não bloqueia o inventário de terceiros.
3. **Enviar.** Identificar pedido, máquina, etapa e quantidade aceita por linha. Conservar as sobras no buffer. Se o destino aceitar parcialmente, aguardar e enviar somente o saldo.
4. **Aguardar.** Usar evento, mudança verificável de inventário ou confirmação configurada. Um tempo limite gera alerta. Não presumir conclusão por tempo decorrido.
5. **Recolher.** Filtrar produto e subprodutos por identidade completa. Evitar que o importador e o provedor contabilizem a mesma saída. Se faltar espaço, manter o recurso sob custódia e pausar.
6. **Recuperar.** Persistir a etapa e o saldo. Após recarregar o mundo, reconciliar o estado da máquina. Se houver dúvida sobre o que foi transferido, solicitar conferência sem repetir o lote. Cancelar libera somente reservas ainda não enviadas.

O servidor decide permissões e transferências. O cliente desenha o modelo e a sobreposição apenas durante configuração. Reutilizar o mapa das faces até mudança de bloco, rotação ou invalidação do acesso. Limitar tentativas por tick e espaçar novas consultas a máquinas bloqueadas.

### Ensaios de aceitação da edição 06

| Ensaio | Resultado esperado |
|---|---|
| Três telas no mesmo cabo e uma face já usada | Somar as três reservas e rejeitar a sobreposição |
| Converter terminal com configurações salvas | Preservar busca, abas, vínculo e cota, sem duplicar o conteúdo |
| Copiar um padrão para máquina girada | Recalcular lados relativos ou pedir revisão dos absolutos |
| Tentar usar slot manual em Advanced | Indicar Elite antes de gastar um padrão |
| Potion Brewer com frascos e água ou frascos cheios | Validar a rota real do pacote e impedir retirada prematura da poção intermediária |
| Stamper com receita de AE2 e segunda versão sem a receita | Mapear entradas da primeira e informar incompatibilidade da segunda |
| Duas faces expõem o mesmo inventário | Impedir reserva dupla e extração duplicada |
| Servidor reinicia após envio parcial | Retomar só o saldo confirmado ou pausar para conciliação |
| Destino lotado ou descarregado | Preservar recursos, liberar a fila de outras máquinas e informar a causa |
| Quatro receitas, uma existente, dois moldes disponíveis | Informar que falta um molde para o lote integral e preservar as abas |

Ver também os [exercícios de automação no guia](MANUAL.md#ref-docs-nexus-06-guia). Referências de implementação incluem as [interfaces de automação do NeoForge](https://docs.neoforged.net/docs/1.21.1/inventories/capabilities/), o [AdvancedAE](https://www.curseforge.com/minecraft/mc-mods/advancedae) e o [Mekanism: More Machine](https://www.curseforge.com/minecraft/mc-mods/mekanism-more-machine).

<a id="d33"></a>

## Itens únicos e filtros

Um tipo reúne unidades com a mesma identidade e os mesmos componentes persistentes. A quantidade fica fora dessa identidade. Armaduras, ferramentas e acessórios com alterações individuais podem consumir tipos rapidamente.

### Filtros de seleção

As regras podem examinar item, mod, tag, empilhamento, dano, encantamentos e atributos registrados. Com Apotheosis ativo, o seletor carrega as raridades disponíveis na instalação. Um valor desconhecido segue para revisão no destino de excedentes.

### Ordem de prioridade

Primeiro aplique os bloqueios explícitos. Depois procure discos particionados e os destinos permitidos, da maior prioridade para a menor. Prefira uma entrada existente quando houver empate. O jogador pode escolher um baú de contingência. Se não houver espaço, a farm mantém o item.

### Capacidade real

Bytes virtuais regulam o jogo. A representação serializada de uma espada pode ser muito maior. O servidor precisa medir o tamanho por variante, limitar páginas de sincronização e rejeitar referências circulares a SSDs. Os tetos técnicos serão medidos por modpack.

### Ferramentas de manutenção

A tela de ocupação lista discos, quantidade de variantes e itens mais volumosos. A transferência exige destino válido, espaço e permissão. Uma prévia separa quantos itens cabem e quais permanecerão na origem.

> Teste · Insira 63 espadas distintas no SSD de 1K. A 64ª variante deve seguir para o próximo destino. Uma cópia idêntica de uma das 63 continua elegível enquanto houver bytes disponíveis.

<a id="d34"></a>

## Acesso externo e integração

O acesso externo anuncia o conteúdo real de um inventário. Um importador retira fisicamente os itens. Usar as duas funções no mesmo baú requer filtros coerentes para evitar movimentações repetidas.

### Baús e gavetas

A seleção Leitura permite consulta e extração autorizada. A seleção Depósito limita a inserção às regras do destino. O perfil de consulta exibe apenas o saldo. As integrações com Functional Storage e Sophisticated Storage devem verificar bloqueios, limites e múltiplas faces do mesmo inventário.

### Fluidos e químicos

A tela escolhe substância, volume, unidade e tanque. A prévia confirma compatibilidade antes de enviar. Produtos químicos dependem do adaptador de Mekanism. Se a integração estiver desativada, mantenha os registros afetados em modo de recuperação e identifique a dependência.

### Processamento externo

O jogador configura faces de entrada para itens, líquidos e gases, seleciona a face de retorno e informa o produto esperado. Máquinas de Create e Industrial Foregoing exigem ensaios por receita. Uma fábrica de várias etapas pode receber o pedido por uma única interface.

### Atualização de dados

Prefira avisos de alteração do inventário quando disponíveis. Para os demais, distribua consultas entre ticks. Antes de movimentar itens, confirme o saldo atual. Ao perder acesso ao bloco, retire o anúncio e mantenha um aviso na aba de origens.

> Teste · Um baú acessado por duas faces deve aparecer uma vez. Se um jogador externo retirar dez itens durante a consulta, a próxima operação recalcula o saldo sem criar cópias.

<a id="d35"></a>

## Permissões e acesso remoto

A estação de segurança administra a rede por jogador ou equipe. O comportamento abaixo é a proposta inicial para um servidor compartilhado. O servidor de jogo confirma cada ação, inclusive pedidos vindos de terminais portáteis.

### Perfis

Visitante consulta recursos publicados. Operador pode retirar, depositar e solicitar receitas. Técnico também configura conexões, prioridades e padrões. Administrador controla membros, ligações e manutenção. O proprietário pode ajustar exceções por setor.

### Pareamento

O jogador registra o tablet na estação, escolhe uma antena e confirma o domínio. O terminal consulta as permissões atuais sempre que reabre. Uma chave revogada encerra o acesso. A perda de cobertura preserva o trabalho já aceito pelo servidor.

### Acesso entre equipes

O Gateway cruza as permissões dos dois lados. Um técnico local não adquire automaticamente poderes no destino. A sincronização com FTB Teams atualiza vínculos ao mudar de equipe. Uma mudança de grupo invalida o cache de ações autorizadas.

### Ferramentas de terceiros

O painel de inspeção pode oferecer a Jade nome, atividade e motivo de parada. A integração com ComputerCraft deve expor leituras e operações autorizadas separadamente. Ações externas passam pela mesma validação dos terminais.

> Teste · Revogue a retirada com o terminal aberto. A próxima tentativa deve falhar antes de mover material, e a tela deve atualizar os comandos habilitados.

<a id="d36"></a>

## Desempenho e recuperação

### Como a recuperação deve funcionar

- **Automática.** O buffer local mantém as sobras quando o destino enche. A fabricação aguarda energia, região carregada ou conexão. Cancelar devolve apenas o que continua sob custódia da rede.
- **Assistida.** Quando há alternativas seguras, mostrar a quantidade entregue, a retida e as opções de tentar novamente, mudar o destino ou devolver o saldo conhecido.
- **Administrativa.** Uma entrega incerta, cópia de disco ou corrupção exige conferência. Um item desconhecido ocupa espaço em quarentena até leitura compatível.

O cofre de recuperação é uma aba do terminal para situações excepcionais. Só recebe valores comprovados sem destino seguro, por exemplo um buffer órfão após quebra de servidor. Sem depósitos manuais, automação, descarte por tempo ou canais adicionais. A preservação dos registros independe de energia. A capacidade é limitada e configurável. Ao lotar, suspender novas entradas que dependam do cofre e reter o material na última origem segura. O cofre e o console administrativo ainda são funcionalidades planejadas.

As metas desta edição descrevem resultados esperados. Os limites técnicos precisam de medições no servidor dedicado e no cliente integrado, com o mesmo conjunto de receitas e a mesma distância de simulação.

### Escalonamento

Distribuir o trabalho por cluster, máquina e linha. Medir o tempo acumulado do mod no tick. Quando a cota global acabar, guardar o próximo índice e continuar na rodada seguinte. Evitar que uma única base monopolize o processamento. Planejamento pesado usa cópias imutáveis e revalidação na aplicação.

### Persistência

Registrar identidade do disco, versão dos dados e operações em curso. Ao reiniciar, conferir o último estado confirmado nos dois lados antes de liberar a reserva. Inventários externos podem mudar por conta própria. Se faltar evidência de entrega, apresentar o lote ao jogador para reconciliação.

### Cliente

Enviar apenas páginas visíveis e alterações desde a consulta anterior. Cachear a geometria do gabinete por configuração. A distância reduz animações do ventilador e o detalhe das peças. A troca da porta atualiza a parte móvel sem recalcular a rede.

### Medição

Comparar uma base vazia e a mesma base sob carga. Registrar TPS, milissegundos por tick nos percentis 50, 95 e 99, tempo do Nexus, memória, tráfego por jogador e conclusões reais. Repetir a 1, 4 e 16 Fabricators com saídas normais e bloqueadas.

> Critério · Um pico isolado de vazão não aprova o balanceamento. Verificar estabilidade contínua, progresso das máquinas menores e igualdade entre entradas consumidas, saídas produzidas e estoque remanescente.

<a id="d37"></a>

## Roteiro de validação

Cada ensaio começa com um saldo conhecido e termina com a conferência dos inventários. Estas verificações estão planejadas para o mod.

| Cenário | Resultado a conferir |
|---|---|
| Rede de partida | Conectar os equipamentos básicos com sete canais e produzir quatro tábuas. |
| Custo fixo | Medir 16 canais em um provedor Quantum vazio, com um padrão e com 144. |
| Troca de formato | Converter face em bloco. Manter filtros, slots e consumo. |
| Limite físico | Impedir a entrada do quinto servidor no mesmo cluster. |
| Espadas | Conservar afixos, gemas, nomes, encantamentos e dano após retirar o SSD. |
| Saída bloqueada | Reter resultados já produzidos e concluir só a quantidade pendente. |
| Energia e calor | Cortar energia e vazão no meio do trabalho. Retomar uma única vez. |
| Gateway | Desconectar durante um envio. Conferir a operação antes de repetir. |
| Singularity | Comparar 160, 640 e 1.280 crafts/s teóricos com a média sustentada de uma, quatro e oito máquinas. |
| Receitas do pack | Verificar JEI ou EMI, tags, substituições e ausência de ciclo no primeiro controlador. |
| Reconhecimento visual | Misturar ícones sem nomes a 16 e 32 pixels. Testar cabos na mesma cor e em escala de cinza. |

> Próxima decisão após os ensaios · ajustar a vazão pelos resultados de tempo de tick, validar o custo de produzir o primeiro SSD e revisar os ícones que os jogadores confundirem.

<a id="d38"></a>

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

<a id="d39"></a>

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

<a id="d40"></a>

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

<a id="d41"></a>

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

<a id="d42"></a>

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

<a id="d43"></a>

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

<a id="d44"></a>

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

<a id="d45"></a>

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

<a id="d46"></a>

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

<a id="d47"></a>

## Pintura dos cabos

Escolha uma das 16 cores ou defina uma cor livre. A pintura organiza os setores e preserva a capacidade. Para isolar fisicamente duas redes, use a chave de serviço nas faces desejadas.

**Paleta inicial** · Branco, Laranja, Magenta, Azul-claro, Amarelo, Lima, Rosa, Cinza, Cinza-claro, Ciano, Roxo, Azul, Marrom, Verde, Vermelho, Preto.

A pintura pode abranger um trecho ou ir até a próxima derivação.

<a id="d48"></a>

## Gabinetes e servidores

O rack recebe bandejas em unidades de altura (U). O jogador instala peças pela interface e vê o resultado na frente do gabinete. Um rack de 12U comporta rede de 2U, armazenamento de 4U e computação de 6U.

**Mini rack · 6U**\
Um bloco de altura. Acomoda uma bandeja de cálculo de 6U ou a dupla de rede de 2U e discos de 4U.

**Rack padrão · 12U**\
Dois blocos. Reúne o conjunto básico de três servidores.

**Rack empresarial · 24U**\
Três blocos. Reserva espaço para GPUs e refrigeração interna.

**Rack industrial · 42U**\
Quatro blocos. Concentra bandejas de vários setores e exige refrigeração dimensionada.

**Controlador compacto**\
16 canais locais com CPU e portas integradas. O autocraft exige um servidor de cálculo separado. Para entrar em um cluster, migre para um servidor de rede.

**Servidor de rede · 2U**\
A CPU gerencia os canais que as placas NIC oferecem nas portas.

**Servidor de discos · 4U**\
Indexa os SSDs e usa RAM como cache. Os discos retêm seu conteúdo.

**Servidor de cálculo · 6U**\
A CPU fica na bandeja ventilada acima das GPUs. A RAM guarda os planos dos pedidos.

**Controlador de cluster**\
Reúne até quatro servidores de rede pelas portas LINK. Cada servidor participa de um único cluster.

<a id="d49"></a>

## Peças instaláveis

Os componentes ficam visíveis através da frente do rack. A interface indica por que uma peça é incompatível e mostra o efeito previsto de cada troca antes da confirmação.

**Placa-mãe**\
Determina a geração do soquete, os slots de memória e as posições PCIe.

**Processador NX**\
Gerencia canais no controlador ou calcula dependências no servidor de fabricação.

**Pente de RAM**\
Amplia o espaço de planejamento e de cache. Os limites de tipos pertencem aos discos.

**Placa de vídeo**\
Aumenta o número de operações que o servidor consegue despachar em paralelo.

**Placa de rede NIC**\
Adiciona portas físicas com limites individuais de canais.

**Fonte de alimentação**\
Limita a potência simultânea das peças. A interface avisa quando a carga supera a fonte.

**Bateria UPS · 2U**\
Mantém o rack durante quedas curtas de energia e permite pausar pedidos.

**SSD de cache**\
Reserva espaço temporário para ingredientes vinculados aos pedidos em andamento.

**Coprocessador quântico**\
Acelera o planejamento de lotes extensos no estágio final. Eleva o calor gerado.

<a id="d50"></a>

## Discos e armazenamento

O SSD é removível. Ao mudar de rede no mesmo mundo, o jogador leva o conteúdo, os filtros e o saldo do disco. A identificação persistente precisa impedir que duas cópias movimentem o mesmo saldo.

**Drive compacto**\
Versão Basic com oito baias e reserva fixa de um canal. A atividade dos discos varia com a carga.

**SSD padrão**\
Guarda itens diferentes até atingir a capacidade em bytes ou o limite de tipos.

**SSD de volume**\
Aceita uma única variante. Capacidade proposta de 64 vezes a linha padrão.

**SSD de fluidos**\
Armazena líquidos. O terminal apresenta o saldo em mB e baldes.

**SSD químico**\
Guarda produtos químicos por identidade, mediante integração com Mekanism.

**SSD de compressão**\
Agrupa conversões reversíveis aprovadas, como nove lingotes por bloco.

**SSD universal**\
Compartilha capacidade entre itens, fluidos e químicos com cotas configuráveis.

**SSD de equipamentos**\
Prioriza variedade e guarda os atributos completos. Mantém um teto de dados reais.

**SSD criativo**\
Fonte de teste para itens configurados. Restrito ao modo criativo.

<a id="d51"></a>

## Cabos e distribuição

O trecho mais estreito limita o caminho. Um switch divide os canais recebidos. Uma placa de quatro portas não multiplica a capacidade da CPU. A expansão exige outro controlador com hardware próprio.

**Switch · 1U**\
Distribui canais entre portas e reserva capacidade por setor. Modelos de 4 a 48 saídas.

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
Vincula entrada e saída distantes. Reserva capacidade na infraestrutura de transporte.

**Antena sem fio**\
Oferece acesso remoto aos terminais pareados, dentro do alcance energizado.

<a id="d52"></a>

## Interfaces e automação

As faces indicam o sentido da transferência. A rede reserva todos os canais do tier na conexão e confirma espaço antes de retirar os itens.

**Importador**\
Move itens do inventário vizinho para a rede, respeitando os filtros.

**Exportador**\
Mantém insumos na máquina de destino até a quantidade configurada.

**Acesso externo**\
Publica os itens de baús, barris e gavetas no terminal. O conteúdo fica no inventário original.

**Interface de máquina**\
Configura por face o envio de ingredientes, a retirada de resultados e o bloqueio por lote.

**Interface de fluidos**\
Lê tanques e movimenta líquidos pelas faces habilitadas.

**Interface química**\
Conecta reservatórios e máquinas compatíveis com a integração química.

**Emissor de nível**\
Emite redstone ao cruzar o limite de estoque definido pelo jogador.

**Monitor de estoque**\
Exibe um recurso escolhido e sua quantidade diretamente na parede.

**Ponte dimensional**\
Interliga duas dimensões. Cada ponta paga sua reserva local de canais.

<a id="d53"></a>

## Fabricação e padrões

O servidor planeja. O Fabricator executa receitas de bancada. As máquinas externas processam os demais materiais. A rede conclui cada etapa após receber o resultado esperado.

**Fabricator**\
Executa a grade 3 × 3. Uma fila distribui trabalhos entre unidades disponíveis.

**Fabricator avançado**\
Executa várias grades em paralelo quando a GPU sustenta o envio de tarefas.

**Provedor de padrões**\
Disponibiliza receitas para as máquinas conectadas e recebe os produtos.

**Provedor expandido**\
Amplia a biblioteca de receitas e permite agrupar destinos por processo.

**Padrão em branco**\
Consumido uma vez por nova receita. Pode vir do slot, da rede ou do inventário.

**Padrão de bancada**\
Registra posições na grade, variantes aceitas e quantidade produzida.

**Padrão de processo**\
Declara insumos, saídas e faces da máquina. Inclui fundição e processamento externo.

**Transferência entre baias do drive**\
Migra estoques entre discos. Interrompe quando falta espaço ou variedade.

**Buffer de retorno**\
Separa produtos em trânsito e retém resultados quando o destino enche.

<a id="d54"></a>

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

<a id="d55"></a>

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
Mantém a circulação enquanto recebe energia. Informa a vazão do circuito.

**Reservatório**\
Mostra o nível de líquido e permite abastecimento do circuito.

**Radiador**\
Dissipa o calor do retorno com uma fileira de ventoinhas.

**Chiller industrial**\
Resfria o fluido com gasto de energia. Atende vários racks de alta densidade.

**Torre de resfriamento**\
Estrutura multibloco para rejeitar o calor acumulado em grandes instalações.

<a id="d56"></a>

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
Seleciona itens por mod, tags, dano e componentes. A integração lê raridades do Apotheosis.

**Depósito de excedentes**\
Recebe itens rejeitados. Se estiver cheio, o importador deixa o item na origem.

**Bancada de configuração**\
Particiona discos, escolhe prioridades e limita o que cada unidade aceita.

**Módulo criogênico**\
Último estágio térmico para servidores quânticos, com alto custo energético.

**Recuperador de calor**\
Aproveita parte do calor de retorno para gerar energia, com perdas obrigatórias.

<a id="d57"></a>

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

<a id="d58"></a>

## Processadores NX

A CPU limita os canais locais. Uma placa de rede com menos portas disponíveis pode reduzir a oferta real. A bandeja do processador usa grade dupla e três aletas centrais.

**NX Basic**\
16 canais por servidor. Até 64 canais com quatro iguais e conectividade suficiente.

**NX Improved**\
32 canais por servidor. Até 128 canais com quatro iguais e conectividade suficiente.

**NX Advanced**\
64 canais por servidor. Até 256 canais com quatro iguais e conectividade suficiente.

**NX Elite**\
128 canais por servidor. Até 512 canais com quatro iguais e conectividade suficiente.

**NX Ultimate**\
256 canais por servidor. Até 1.024 canais com quatro iguais e conectividade suficiente.

**NX Extreme**\
512 canais por servidor. Até 2.048 canais com quatro iguais e conectividade suficiente.

**NX Quantum**\
1.024 canais por servidor. Até 4.096 canais com quatro iguais e conectividade suficiente.

**NX Singularity**\
2.048 canais por servidor. Até 8.192 canais com quatro iguais e conectividade suficiente.

**Gerador de partida**\
Queima carvão para abastecer a primeira rede. A potência exata depende de testes de carga.

<a id="d59"></a>

## Placas de rede e switch central

Cada conector usa a capacidade da sua porta. Duas portas de 8 canais permitem dois ramais de 8. Uma ligação única continua limitada a 8.

**Copper**\
1 × 8 canais · 8 ao todo

**Dual Copper**\
2 × 8 canais · 16 ao todo

**Gigabit**\
2 × 16 canais · 32 ao todo

**Advanced**\
2 × 32 canais · 64 ao todo

**Fiber**\
2 × 64 canais · 128 ao todo

**Enterprise**\
4 × 64 canais · 256 ao todo

**Optical**\
4 × 128 canais · 512 ao todo

**Quantum**\
4 × 512 canais · 2.048 ao todo

**Switch Quantum**\
1 entrada DATA e 48 saídas · até 512 canais compartilhados.

<a id="d60"></a>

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

<a id="d61"></a>

## Pentes de memória

A RAM armazena o plano de execução e o cache. Os valores em GB representam atributos de jogo. As GPUs distribuem operações independentes entre máquinas livres.

**RAM 1 GB**\
1 GB de memória virtual para planos e cache. Instalação na placa-mãe.

**RAM 2 GB**\
2 GB de memória virtual para planos e cache. Instalação na placa-mãe.

**RAM 4 GB**\
4 GB de memória virtual para planos e cache. Instalação na placa-mãe.

**RAM 8 GB**\
8 GB de memória virtual para planos e cache. Instalação na placa-mãe.

**RAM 16 GB**\
16 GB de memória virtual para planos e cache. Instalação na placa-mãe.

**RAM 32 GB**\
32 GB de memória virtual para planos e cache. Instalação na placa-mãe.

**RAM 64 GB**\
64 GB de memória virtual para planos e cache. Instalação na placa-mãe.

**RAM 128 GB**\
128 GB de memória virtual para planos e cache. Instalação na placa-mãe.

**RAM 256 GB**\
256 GB de memória virtual para planos e cache. Instalação na placa-mãe.

<a id="d62"></a>

## Paralelismo e switches

O limite efetivo de trabalho depende das máquinas disponíveis. Switches organizam portas e dividem o enlace recebido. O chassi quântico ocupa uma bandeja maior.

**GPU Basic**\
1 operação · 40 FE/t

**GPU Advanced**\
4 operações · 160 FE/t

**GPU Elite**\
16 operações · 640 FE/t

**GPU Ultimate**\
64 operações · 2.560 FE/t

**GPU Quantum**\
256 operações · 10.240 FE/t

**Switch Basic**\
1 entrada DATA e 4 saídas · até 32 canais compartilhados.

**Switch Advanced**\
1 entrada DATA e 8 saídas · até 128 canais compartilhados.

**Switch Enterprise**\
1 entrada DATA e 16 saídas · até 512 canais compartilhados.

**Switch Optical**\
1 entrada DATA e 24 saídas · até 512 canais compartilhados.

<a id="d63"></a>

## SSDs de 1K a 64M

K e M representam potências de 1.024 bytes virtuais. A capacidade em bytes determina quanto cabe. O limite de tipos determina quantas variantes diferentes podem compartilhar o disco.

| SSD convencional | Tipos por disco |
|---|---:|
| 1K, 4K, 16K e 64K | 63 |
| 256K, 1M e 4M | 127 |
| 16M, 64M e 256M | 255 |

**Exemplo de armazém externo.** Com 127 tipos em um SSD de 4M, mais ferro já cadastrado ainda cabe se restarem bytes. Uma espada inédita precisa de outro destino. Conecte um baú ou armário por acesso externo e dê prioridade a ele para equipamentos. Use gavetas para materiais repetidos. O terminal mostra o estoque sem ocupar tipos no SSD. Se nenhum destino aceitar a espada, mantenha o item na origem.

**SSD 1K**\
63 tipos · 8 B por tipo. Até 8.128 itens de um tipo.

**SSD 4K**\
63 tipos · 32 B por tipo. Até 32.512 itens de um tipo.

**SSD 16K**\
63 tipos · 128 B por tipo. Até 130.048 itens de um tipo.

**SSD 64K**\
63 tipos · 256 B por tipo. Até 522.240 itens de um tipo.

**SSD 256K**\
127 tipos · 512 B por tipo. Até 2.093.056 itens de um tipo.

**SSD 1M**\
127 tipos · 1.024 B por tipo. Até 8.380.416 itens de um tipo.

**SSD 4M**\
127 tipos · 2.048 B por tipo. Até 33.538.048 itens de um tipo.

**SSD 16M**\
255 tipos · 4.096 B por tipo. Até 134.184.960 itens de um tipo.

**SSD 64M**\
255 tipos · 8.192 B por tipo. Até 536.805.376 itens de um tipo.

<a id="d64"></a>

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
255 tipos · 16.384 B por tipo. Até 2.147.352.576 itens de um tipo.

**Entrada de energia FE**\
Recebe energia externa e abastece o barramento do rack.

**Painel térmico**\
Exibe temperaturas de ida e retorno e emite alerta de falha da bomba.

<a id="d65"></a>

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

<a id="d66"></a>

## Clusters e acesso remoto

Cada domínio controla seus canais. Os Gateways expõem apenas recursos autorizados. Os limites de vazão e o custo das duas pontas são propostas para testes.

**Gateway Basic**\
Duas redes. 4 canais por ponta e até 64 itens por tick no enlace.

**Gateway Advanced**\
Até 4 redes. 8 canais por ponta e até 128 itens por tick.

**Gateway Elite**\
Até 8 redes. 16 canais por ponta e até 256 itens por tick.

**Gateway Quantum**\
Até 16 redes. 32 canais por ponta e até 512 itens por tick.

**Console do data center**\
Um canal. Exibe clusters, temperatura, filas e utilização por setor.

**Servidor químico**\
Controla receitas com produtos químicos. Usa a reserva fixa da linha de servidores.

**Antena de setor**\
Recebe terminais pareados. O alcance varia com energia e cartão instalado.

**Ponte entre dimensões**\
Um par troca dados entre setores carregados. O painel exibe a reserva em cada ponta.

**Painel LINK da central**\
Quatro entradas integradas, uma por servidor. O painel reconhece automaticamente os servidores ligados.

<a id="d67"></a>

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
1 canal fixo · 9 padrões · até 4 execuções/s distribuídas.

**Provedor Advanced**\
2 canais fixos · 18 padrões · até 10 execuções/s distribuídas.

**Provedor Elite**\
4 canais fixos · 36 padrões · até 26,67 execuções/s distribuídas.

**Provedor Ultimate**\
8 canais fixos · 72 padrões · até 80 execuções/s distribuídas.

**Provedor Quantum**\
16 canais fixos · 144 padrões · até 213,33 execuções/s distribuídas.

**Provedor Singularity**\
32 canais fixos · 288 padrões · até 640 execuções/s distribuídas.

<a id="d68"></a>

## Fabricators

A bancada automática mantém uma fila por posição. Os tempos se aplicam à receita de referência sob carga normal. Os valores em crafts/s assumem 20 TPS e alimentação contínua.

**Fabricator Basic**\
1 canal fixo · 1 em paralelo · 20 ticks por receita. Até 1 crafts/s.

**Fabricator Advanced**\
2 canais fixos · 2 em paralelo · 16 ticks por receita. Até 2,5 crafts/s.

**Fabricator Elite**\
4 canais fixos · 4 em paralelo · 12 ticks por receita. Até 6,67 crafts/s.

**Fabricator Ultimate**\
8 canais fixos · 8 em paralelo · 8 ticks por receita. Até 20 crafts/s.

**Fabricator Quantum**\
16 canais fixos · 16 em paralelo · 6 ticks por receita. Até 53,33 crafts/s.

**Fabricator Singularity**\
32 canais fixos · 32 em paralelo · 4 ticks por receita. Até 160 crafts/s.

<a id="d69"></a>

## Importadores

Retiram recursos de inventários externos. Uma seta para dentro identifica a direção. Operações em lote respeitam o tamanho de pilha e a capacidade disponível. Também disponível em bloco.

**Importador Basic**\
1 canal fixo · 9 filtros · até 8 itens/t.

**Importador Advanced**\
2 canais fixos · 18 filtros · até 16 itens/t.

**Importador Elite**\
4 canais fixos · 36 filtros · até 32 itens/t.

**Importador Ultimate**\
8 canais fixos · 72 filtros · até 64 itens/t.

**Importador Quantum**\
16 canais fixos · 144 filtros · até 128 itens/t.

**Importador Singularity**\
32 canais fixos · 288 filtros · até 256 itens/t.

<a id="d70"></a>

## Exportadores

Enviam recursos da rede a destinos externos. A seta aponta para fora. O envio para quando o estoque-alvo ou o limite de operações é atingido. Também disponível em bloco.

**Exportador Basic**\
1 canal fixo · 9 filtros · até 8 itens/t.

**Exportador Advanced**\
2 canais fixos · 18 filtros · até 16 itens/t.

**Exportador Elite**\
4 canais fixos · 36 filtros · até 32 itens/t.

**Exportador Ultimate**\
8 canais fixos · 72 filtros · até 64 itens/t.

**Exportador Quantum**\
16 canais fixos · 144 filtros · até 128 itens/t.

**Exportador Singularity**\
32 canais fixos · 288 filtros · até 256 itens/t.

<a id="d71"></a>

## Drives

Uma baia recebe um SSD. As fileiras na frente indicam bancos de discos. O painel de controle mostra cada baia individualmente. A cota de canais vale até com o drive vazio.

**Drive Basic**\
1 canal fixo · 8 baias · até 8 itens/t em transferências locais.

**Drive Advanced**\
2 canais fixos · 16 baias · até 16 itens/t em transferências locais.

**Drive Elite**\
4 canais fixos · 32 baias · até 32 itens/t em transferências locais.

**Drive Ultimate**\
8 canais fixos · 64 baias · até 64 itens/t em transferências locais.

**Drive Quantum**\
16 canais fixos · 128 baias · até 128 itens/t em transferências locais.

**Drive Singularity**\
32 canais fixos · 256 baias · até 256 itens/t em transferências locais.

<a id="d72"></a>

## Acesso a baús e gavetas

Publica inventários externos. As opções de leitura, escrita e prioridade pertencem à conexão. A indexação acompanha mudanças e respeita a cota de trabalho do servidor. Também disponível em bloco.

**Acesso Basic**\
1 canal fixo · 9 filtros · até 8 itens/t.

**Acesso Advanced**\
2 canais fixos · 18 filtros · até 16 itens/t.

**Acesso Elite**\
4 canais fixos · 36 filtros · até 32 itens/t.

**Acesso Ultimate**\
8 canais fixos · 72 filtros · até 64 itens/t.

**Acesso Quantum**\
16 canais fixos · 144 filtros · até 128 itens/t.

**Acesso Singularity**\
32 canais fixos · 288 filtros · até 256 itens/t.

<a id="d73"></a>

## Interfaces de máquinas

O jogador escolhe as faces de entrada e saída. A interface bloqueia entradas incompatíveis e monitora o retorno. O processamento segue o ritmo da máquina externa. Também disponível em bloco.

**Interface Basic**\
1 canal fixo · 9 filtros · até 8 itens/t.

**Interface Advanced**\
2 canais fixos · 18 filtros · até 16 itens/t.

**Interface Elite**\
4 canais fixos · 36 filtros · até 32 itens/t.

**Interface Ultimate**\
8 canais fixos · 72 filtros · até 64 itens/t.

**Interface Quantum**\
16 canais fixos · 144 filtros · até 128 itens/t.

**Interface Singularity**\
32 canais fixos · 288 filtros · até 256 itens/t.

<a id="d74"></a>

## Servidores de cálculo

Proposta de seis chassis. A reserva inclui os módulos instalados. Uma troca de CPU, GPU ou RAM mantém o custo de conexão do chassi. As posições internas aparecem no painel do rack.

**Cálculo Basic**\
2 canais fixos · 1 fila de planejamento.

**Cálculo Advanced**\
4 canais fixos · 2 filas de planejamento.

**Cálculo Elite**\
8 canais fixos · 4 filas de planejamento.

**Cálculo Ultimate**\
16 canais fixos · 8 filas de planejamento.

**Cálculo Quantum**\
32 canais fixos · 16 filas de planejamento.

**Cálculo Singularity**\
64 canais fixos · 32 filas de planejamento.

<a id="d75"></a>

## Servidores de armazenamento

Proposta de seis chassis. A reserva inclui os módulos instalados. Uma troca de CPU, GPU ou RAM mantém o custo de conexão do chassi. As posições internas aparecem no painel do rack.

**Discos Basic**\
2 canais fixos · 16 baias de SSD.

**Discos Advanced**\
4 canais fixos · 32 baias de SSD.

**Discos Elite**\
8 canais fixos · 64 baias de SSD.

**Discos Ultimate**\
16 canais fixos · 128 baias de SSD.

**Discos Quantum**\
32 canais fixos · 256 baias de SSD.

**Discos Singularity**\
64 canais fixos · 512 baias de SSD.

<a id="d76"></a>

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

<a id="d77"></a>

## Peças de bancada

A primeira linha usa materiais comuns. Os moldes voltam ao inventário após cada operação. A prensa e o forno aceitam alimentação manual. O jogador pode montar cada etapa antes de ligar o primeiro controlador.

**Chassi grafite**\
4 ferros + 2 pedras lisas + 1 carvão → 1 chassi na bancada.

**Placa virgem**\
2 cobres + 1 vidro + 1 redstone → 2 placas de circuito na bancada.

**Pastilha de silício**\
1 quartzo do Nether → 1 pastilha no forno.

**Matriz de precisão**\
4 ferros + 1 ouro + 1 quartzo → 1 matriz reutilizável na bancada.

**Prensa de circuitos**\
1 chassi + 2 pistões + 1 matriz + 2 redstones → 1 prensa na bancada.

**Circuito lógico**\
Na prensa, 1 placa virgem + 1 ouro → 1 circuito lógico.

**Circuito de cálculo**\
Na prensa, 1 placa virgem + 1 quartzo → 1 circuito de cálculo.

**Circuito de engenharia**\
Na prensa, 1 placa virgem + 1 diamante → 1 circuito de engenharia.

**Contato de rede**\
Na prensa, 1 cobre + 1 ouro → 4 contatos.

<a id="d78"></a>

## Processadores e memória

A prensa une um circuito, uma pastilha de silício e uma redstone por processador. O circuito define o papel da peça. Essas peças de fabricação entram nas receitas dos equipamentos e das CPUs instaláveis.

**Processador lógico**\
Usa circuito lógico. Alimenta o reconhecimento de padrões e a indexação dos SSDs.

**Processador de cálculo**\
Usa circuito de cálculo. Serve ao planejamento de receitas e à memória.

**Processador de engenharia**\
Usa circuito de engenharia. Controla o Fabricator e as etapas de precisão.

**Célula de memória**\
2 pastilhas + 1 processador de cálculo + 2 cobres → 1 célula na bancada.

**Núcleo de 1K**\
1 processador lógico + 2 quartzos + 4 redstones → 1 núcleo na bancada.

**Carcaça de SSD**\
2 ferros + 1 vidro + 1 contato → 1 carcaça na bancada.

**Filamento óptico**\
2 vidros + 1 quartzo → 4 filamentos na prensa.

**Soquete NX**\
4 contatos + 1 placa virgem + 1 ferro → 1 soquete na prensa.

**Base de padrão**\
1 vidro + 1 cobre + 1 redstone → 2 bases. Cada base com 1 pastilha gera 1 padrão vazio.

<a id="d79"></a>

## Produção avançada

Estas máquinas têm entrada manual e aceitam automação pelas interfaces. Os insumos especiais pertencem ao Nexus. A receita de uma estação só usa produtos de estações anteriores.

**Forno de liga**\
1 forno de fundição + 1 chassi + 2 processadores de engenharia → 1 forno na bancada.

**Liga condutora**\
2 cobres + 1 ouro + 1 redstone → 2 lingotes no forno de liga.

**Cristal estabilizado**\
1 ametista + 2 quartzos + 1 pó de pedra luminosa → 1 cristal no forno de liga.

**Gravador óptico**\
1 chassi + 2 ligas + 2 filamentos + 1 processador de cálculo → 1 gravador na bancada.

**Circuito fotônico**\
1 cristal estabilizado + 2 filamentos + 1 processador lógico → 1 circuito no gravador.

**Câmara criogênica**\
1 chassi + 2 circuitos fotônicos + 2 ligas + 2 gelos compactados → 1 câmara na bancada.

**Cerâmica fria**\
2 fragmentos de prismarinho + 1 gelo compactado + 1 liga → 2 placas na câmara.

**Núcleo quântico**\
2 circuitos fotônicos + 2 cerâmicas + 1 pérola do End + 1 processador de engenharia → 1 núcleo na câmara.

**Matriz singular**\
4 núcleos quânticos + 1 barra de netherita + 1 estrela do Nether + 2 cristais estabilizados → 1 matriz na câmara.

<a id="d80"></a>

## Módulos de face

Instale a peça na ponta do cabo, voltada para o inventário. Cada face recebe uma função. A ponta ocupa apenas parte do espaço do cabo.

**Importador · face**\
A seta entra na rede. Retira itens do baú tocado pela base.

**Exportador · face**\
A seta sai da rede. Abastece o inventário da máquina.

**Acesso externo · face**\
O elo duplo publica o estoque do bloco vizinho.

**Interface · face**\
Separa a entrada e o retorno de lotes na face conectada.

**Porta de fluido · face**\
Conecta a rede ao bocal de um tanque.

**Porta química · face**\
Publica o conteúdo de um reservatório químico.

**Provedor · face**\
Expõe padrões ao Fabricator encostado nesta face.

**Emissor de nível · face**\
Emite redstone quando o estoque cruza o limite.

**Monitor · face**\
Exibe na parede a quantidade do recurso escolhido.

<a id="d81"></a>

## Versões de bloco

O corpo integral possui conexões nas faces disponíveis. Converter entre formatos preserva o tier, a reserva fixa e a configuração compatível.

**Importador · bloco**\
A seta entra na rede. Retira itens do baú tocado pela base.

**Exportador · bloco**\
A seta sai da rede. Abastece o inventário da máquina.

**Acesso externo · bloco**\
O elo duplo publica o estoque do bloco vizinho.

**Interface · bloco**\
Separa a entrada e o retorno de lotes na face conectada.

**Porta de fluido · bloco**\
Conecta a rede ao bocal de um tanque.

**Porta química · bloco**\
Publica o conteúdo de um reservatório químico.

**Provedor · bloco**\
Expõe padrões ao Fabricator encostado nesta face.

**Emissor de nível · bloco**\
Emite redstone quando o estoque cruza o limite.

**Monitor · bloco**\
Exibe na parede a quantidade do recurso escolhido.
