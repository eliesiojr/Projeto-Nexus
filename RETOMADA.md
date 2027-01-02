# Nexus • Retomada em 31/12/2026 • Dev.29 alfa


## Retomada prioritária — feedback Dev.30-test.1 e checkpoint de segurança (02/01/2027)

**Leia primeiro:** [feedback completo, causas preliminares, critérios e referências do livro](docs/evidencias/interfaces/feedback-dev30-test1.md). Usuário relatou que módulos de rack iguais não formam/juntam gabinetes 2×2/2×3 e que gabinetes adjacentes não se unem visualmente (confirmou ambos); porta de vidro não fecha após abrir; bandejas aparecem atrás do rack isolado; interface própria dos racks ausente; livro deve oferecer recursos das três imagens SQ Nuclear (referências Library no documento). Corrigir antes de P5/P6 e test.2. Não copiar visual/interface exata do SQ Nuclear; criar design funcional equivalente, identidade Nexus. Preservar hardware livre, CPUs repetidas, fontes/NIC na traseira, mapa de conexões, estética GAB-10 e aprovação visual final. Nenhuma dessas reclamações foi corrigida neste checkpoint.

**P4-03 WIP:** 50/50 GameTests, regras core, compilação e JAR aprovados; cliente falhou em "add member via client", apesar de Gradle BUILD SUCCESSFUL. Não publicar/mesclar; corrigir o smoke em TerminalSmoke/TerminalScreen/TerminalMenu, obter SECURITY_CLIENT_PASS e revisar capturas. [Evidência](docs/evidencias/p4/seguranca.md). Última base plenamente validada continua P4-02, ZIP anterior preservado. Novo checkpoint separado Nexus-checkpoint-P4-03-WIP-feedback-2027-01-02.zip. Branch remota feature/p4-automacao, PR 13 draft, base de código remota a45fcaa12281b366cbf11e9cd11c9e343738d493; documentação posterior nesta branch (somente docs), fonte WIP no checkpoint local; Git local protegido. Não sobrescrever Dev.30-test.1. Após os ajustes validados e aprovação visual, preparar test.2; depois retomar P4/P5/P6 e ATM10.




## P4-02 — checkpoint técnico validado (02/01/2027)

48/48 GameTests, core e JAR 0.1.0-dev.30-p4-02-wip. Proteção de Port removido; SSDs fluido distintos; guardas de sub-redes (donos, componentes, energia e sinal). [Evidência](docs/evidencias/p4/subnet-reservoir.md). Próxima lacuna de P4: perfis de segurança e configuração de membros (visitante/operador/técnico/administrador conforme ENG, atualmente convite integral por terminal). Definir apresentação de gestão (consulta ao usuário: aba Segurança no terminal existente, máquina física separada ou etiquetas). Pausar a decisão de interface, não criar design final sem aprovação; FTB Teams/escopo por setor e P2P remoto não implementados. P5 auditada com patch proposto separado e não aplicado: [auditoria e próxima ação](docs/evidencias/progressao/auditoria-p5.md); P6 deve testar handlers externos que divergem simulação/execução. Checkpoint seguro Nexus-checkpoint-P4-02-validado-2027-01-02.zip, sem caches/mundos/release binaries. Próximos comandos: gradlew.bat --offline :core:verifyRules jar runGameTestServer -PmodVersion=0.1.0-dev.30-p4-02-wip; python tools/verify_models.py 0.1.0-dev.30-p4-02-wip; python tools/verify_handoff.py.
GitHub: PR 11 (interface/manual, inclusive cor OBJ) integrado em develop ac79d2f699597fa64ee5552cfbc3b755d7cabc84; PR 12 (balanceamento) integrado em develop 00f5717939641e39854aade857cad56870135fa4. Main intacta. Git local protegido; branch remota feature/p4-automacao a partir de develop, commit e326ad3f4fb652d9b98700142b38b798ef95e531 e PR 13 draft (https://github.com/eliesiojr/Projeto-Nexus/pull/13). JAR test.1 não alterado.

## Etapa 6 — P4 em curso (02/01/2027)

Corrigido roteamento de SSD: partições compatíveis por componentes primeiro, prioridades de bandeja e preferência por entrada existente só no empate; simulação e forks preservam ordem. Emissor de nível desliga quando desconectado por ticker próprio, sem manter redstone fantasma. 46/46 GameTests e regras core aprovados (dois novos testes). Correção de material OBJ no livro validada por GUIDE_3D_PASS e inspeção das três vistas (cores restauradas). A versão teste anterior conserva a limitação; revisão local a corrige. [Evidência](docs/evidencias/p4/ssd-emissor.md). A prévia Dev.30-test.1 permanece congelada. P4 ainda parcial; prosseguir conforme auditoria de segurança, sub-redes e reservatórios.

## Etapa 5 — balanceamento inicial validado (02/01/2027)

Prévia congelada no checkpoint Nexus-checkpoint-DEV30-test1-validado-2027-01-02.zip (1728 entradas, CRC OK). JAR autônomo na pasta releases/previas e entregue pela Library; SHA-256 em docs/TESTE_DEV30.md. GitHub: commit b62a5e396d1236c59c50f20ef3cd419743f42d24, branch feature/hardware-gabinetes, [PR 11 draft para develop](https://github.com/eliesiojr/Projeto-Nexus/pull/11). Main permanece intacta. Git local protegido, não há commit local. A árvore local segue adiante a partir da prévia; não sobrescrever o JAR.
Dois GameTests de limites de RAM/GPU passaram, 44/44 total e regras core. Limites confirmados; parâmetros experimentais preservados até avaliar custo real no ATM10/P5. Próxima fase: P4 equivalência delimitada, auditar e implementar a próxima lacuna com regressão. [Levantamento](docs/evidencias/balanceamento/autocraft.md). Parâmetros preservados após ensaio; revisar economia P5. P4/P5/P6 e validação ATM10 integral seguem pendentes.

## Interface/manual — prévia Dev.30-test.1 (02/01/2027)

Implementação concluída; 42/42 GameTests, regras core, modelos, handoff e CRC do JAR aprovados. Cliente de manual GUIDE_3D_PASS; o render de OBJ das três torres no livro aparece branco e requer correção isolada de material GUI (não alterar as torres aprovadas no mundo). O arquivo experimental existe em releases/previas/nexus-0.1.0-dev.30-test.1.jar; não substituir a Dev.29 e ainda não homologado no ATM10. Consulte [instruções de teste](docs/TESTE_DEV30.md) e [evidência](docs/evidencias/interfaces/ui30.txt). Git local protegido; Fonte da prévia preparada para branch/PR remota, sem integração em produção. Próxima etapa após congelamento: medir planejamento RAM no limite 256/257 etapas e GPU VI com CPU VI ou VI+I; sem escolher novos valores arbitrariamente.

## GAB-10 — Retorno ao padrão visual frontal original (02/01/2027)

Usuário recusou as vistas GAB-09 por divergência da referência de três gabinetes juntos, com bandejas estreitas, trilhos metálicos, alta densidade de SSDs e portas de vidro. Confirmou NIC e fontes na traseira. Preservar integralmente o mapa de DATA/LINK/FE/PG25 e a liberdade de configuração GAB-08B/09, sem voltar a posições fixas. A frente de um módulo CPU/RAM/GPU volta à bandeja fina original, com três linhas de ventilação/serviço integradas à mesma peça; não são três slots adicionais nem SSDs falsos. A face de SSDs, estados de disco, traseira e portas de vidro permanecem intactos. Cena comparativa real em sala semelhante à referência e duas vistas (frente fechada/aberta). Revisão tecnicamente validada: 42/42 GameTests, core, JAR, modelos, handoff e GAB10_CLIENT_PASS na segunda execução com câmera corrigida; duas vistas reais conferidas. Aprovado pelo usuário em 02/01/2027, incluindo repetição de CPUs; [evidência GAB-10](docs/evidencias/gabinetes/gab10.txt). Base GAB-09 funcional 42/42, backup anterior preservado; continuar para interfaces/manual somente após aprovação visual GAB-10.

## Checkpoint de retomada segura — 02/01/2027

- Branch `feature/hardware-gabinetes`, HEAD `8ff7eb2`; alterações locais, `.git` protegido, sem commit/push. GAB-09 tecnicamente validada: 42/42 GameTests, núcleo, JAR, modelos, handoff, cliente real (duas execuções GAB09_CLIENT_PASS). GAB-08B continua como base anterior validada. Nenhuma publicação/integração ainda; aprovação visual final GAB-10 registrada.
- Correções: classificação de bandeja com CPU/RAM/GPU desformada, isolamento visual de conector e preservação de GPU na tentativa traseira não autorizada; fixture cluster com prateleira dedicada e desconexão FE. Resultado final: 42/42. Evidência: [gab09.txt](docs/evidencias/gabinetes/gab09.txt).
- Status atual: GAB-10 aprovada pelo usuário em 02/01/2027; capturas temporárias removidas. Etapa 4 (interfaces e manual) em curso. Preparar prévia jogável 0.1.0-dev.30-test.1, depois continuar sem pausa para as demais pendências, exceto decisões bloqueantes, risco ou aprovação visual necessária.
- Checkpoint atual de código/documentação: `Nexus-checkpoint-GAB10-validado-2027-01-02.zip`; base anterior `Nexus-checkpoint-GAB09-validado-2027-01-02.zip` na pasta imediatamente superior a Nexus. Sem .git, caches, mundos ou releases binários; capturas temporárias ficam no projeto. O checkpoint anterior `Nexus-checkpoint-GAB09-WIP-2027-01-02.zip` permanece histórico separado.
- Regra permanente de limite de contexto/tokens e transferência entre IAs em `AGENTS.md` e `docs/MODELOS_E_PLUGINS.md`.

## Entrega intermediária de teste — 02/01/2027

Decisão do usuário: após concluir GAB-09 (incluindo aprovação visual) e a etapa 4, interfaces e manual, disponibilizar uma versão de teste para ele jogar, antes das etapas de balanceamento/P4 a P6/ATM10 final. Tratar como prévia explicitamente experimental, com versão distinta, JAR testado, changelog, instruções de instalação e riscos/limitações reais. Não promover à main nem substituir a release estável; seguir branch/PR e fornecer o artefato de teste autorizado. Fazer a validação da prévia antes de entregar e preservar a versão anterior. Após entregar a prévia, prosseguir automaticamente com balanceamento, P4, P5, P6, ATM10 e validação final, sem aguardar o teste do usuário salvo decisão bloqueante, falha ou aprovação visual; incorporar o feedback recebido. A publicação final permanece condicionada à conclusão das demais etapas.

## GAB-09 - Endereçamento físico e revisão dos gabinetes

Em desenvolvimento sobre GAB-08B (42 testes, modelos e cliente já aprovados). Conforme o mapa do conceito C, DATA nas duas faces traseiras e duas superiores da primeira fileira; PG25 nas duas faces traseiras da segunda fileira; LINK à esquerda e FE à direita (vista da frente), por baixo no 2×2 ou atrás na terceira fileira do 2×3. NIC na traseira superior e duas fontes nas laterais traseiras da última fileira. O inventário continua hospedado no controlador. As tomadas de energia e LINK são isoladas quando seus cabos ficam adjacentes. Dissipador/chiller e rede térmica antiga utilizam alternativamente as tomadas térmicas existentes, evitando conectores novos. Modelos com tomadas salientes, cavidades e encaixes coloridos validados em dois clientes; vistas reais aguardam aprovação do usuário. [Evidência GAB-09](docs/evidencias/gabinetes/gab09.txt). Subagentes gpt-6.3-astra medium na lógica integrada e gpt-6.2-sol medium em modelos/testes; Ponytail full. Ainda não é aprovação nem publicação. Regressões aprovadas (42/42) e capturas reais concluídas; usuário rejeitou a frente e confirmou NIC/fontes atrás. Revisão GAB-10 concluída e aprovada.

## GAB-08B - Controlador com posição frontal livre

Implementação local iniciada em 01/01/2027 sobre a base GAB-08A validada. As quatro/seis posições frontais, inclusive o controlador, aceitam uma bandeja única de até oito SSDs ou um módulo CPU/RAM/GPU. NIC e duas fontes continuam separadas na traseira. Migração de CPU/RAM/GPU de baias fixas: os componentes que não cabem na frente aguardam recuperação persistida, acessível offline ao proprietário, sem contribuir para os recursos; SSDs conservam posição e identidade. As novas filas são por controlador; pedidos antigos em compute_shelf podem terminar ou cancelar, e não bloqueiam reposição de hardware faltante. Custos de bandejas unificados. Modelos frontais e livro interno atualizados. Três subagentes: lógica gpt-6.3-astra medium, modelos e testes gpt-6.2-sol medium, Ponytail full. [Evidência GAB-08B](docs/evidencias/gabinetes/gab08b.txt). 42 GameTests, regras core, JAR, modelos e handoff aprovados; cliente real CABINET_PASS, inspeção interna das vistas abertas e fechadas aprovada. Próxima frente: GAB-09 portas físicas, incluindo isolamento de LINK/FE e resfriamento local pelo encaixe térmico existente, seguida de inspeção visual real para aprovação. Não publicar nem avançar para a prioridade 4 antes de concluir.

## GAB-08A - Bandejas não controladoras intercambiáveis

Etapa retomada em 01/01/2027 sobre GAB-07 (8ff7eb2), na branch feature/hardware-gabinetes. Java, gerador e recursos dos três IDs de bandeja agora compartilham o tipo frontal: zero (SSD/vazia), CPU, RAM ou GPU. Até oito SSDs ou um componente, sem coexistência; módulos de qualquer bandeja são somados aos recursos do servidor. NIC/fontes traseiras e a posição frontal fixa do controlador permanecem inalteradas nesta etapa. O manual interno foi atualizado. A antiga fila de compute_shelf permanece provisoriamente e não opera com SSDs, para manter as regressões existentes até GAB-08B. Subagentes: gpt-6.2-sol medium em frentes separadas de assets e GameTests; integrador aplica Ponytail full. [Evidência GAB-08A](docs/evidencias/gabinetes/gab08a.txt). 41 GameTests e regras core aprovados, verificador de modelos e handoff aprovados; cliente real CABINET_PASS e inspeção interna de duas capturas aprovados. Próximo: GAB-08B, uniformizar o controlador, preservar hardware legado e encerrar a fila genérica; depois mapear DATA/LINK/FE e apresentar design final. Sem publicação nem aprovação visual nesta subetapa.

## GAB-08 - Modularização frontal: tentativa interrompida e ponto de retomada

Em 01/01/2027 a divisão paralela de lógica, modelos e testes foi interrompida antes da integração. A árvore parcial alterava sete arquivos Java e falhou em compilação (seis erros). O diff foi preservado em [patch de retomada](docs/evidencias/gabinetes/gab08-interrompido.patch) e revertido integralmente da árvore de produção; a base de código permanece exatamente GAB-07, commit 8ff7eb2, branch feature/hardware-gabinetes. Não aplicar o patch isoladamente nem considerá-lo uma revisão jogável. Nenhum modelo ou manual de jogo final foi entregue nesta tentativa. Revalidação da base GAB-07: 40 GameTests, regras core, modelos e handoff aprovados; cliente visual não reexecutado. Não publicar nem avançar para a prioridade 4.

**Próxima implementação:** completar a modularidade frontal com quatro/seis posições equivalentes, inclusive a do controlador; permitir uma bandeja CPU, RAM, GPU ou até oito SSDs por posição, sem coexistência. NIC e duas fontes traseiras permanecem separadas. Ver o [contrato e regressões](docs/ENGENHARIA.md#gab-08---contrato-de-implementação-e-testes). A recuperação de componentes legados deve ser segura e não conceder recursos adicionais. Finalizar o mapeamento físico DATA/LINK/FE e o modelo 3D antes da aprovação visual. [Evidência da retomada](docs/evidencias/gabinetes/gab08.txt).

## GAB-07 - Compartimentos traseiros e desenvolvimento paralelo

Em 01/01/2027 o usuário solicitou o uso de subagentes conforme a política de modelos. Nesta etapa, a lógica traseira e a geometria são desenvolvidas em paralelo por gpt-6.2-sol em medium, enquanto gpt-6.3-astra em medium analisa as portas distribuídas e o impacto da modularização frontal. Sem high. O integrador validou o conjunto: 40 GameTests, regras core, 32 estados traseiros, 512 frontais, cliente PG25 real e inspeção das capturas por gpt-6.1-terra em medium. Prévia temporária substituída, sem aprovação final. O novo inventário traseiro tem três posições (NIC única, fontes 1 e 2), com acesso físico pela traseira e migração de dados antigos; as posições CPU/RAM/GPU do controlador ainda precisam ser substituídas por uma única posição intercambiável. A prévia não é o desenho final. [Evidência GAB-07](docs/evidencias/gabinetes/gab07.txt).

## GAB-06 - Liberdade de configuração dos gabinetes

Em 01/01/2027 o usuário confirmou a liberdade de combinar e repetir CPU, RAM, GPU e armazenamento, sem distribuição fixa na frente. Alvo: quatro ou seis posições físicas intercambiáveis, uma bandeja por posição; NIC única e duas fontes na traseira. Nesta etapa intermediária, cada compute_shelf aceita um componente CPU/RAM/GPU de qualquer nível, com modelo por tipo, persistência e recursos somados no controlador. Limites de NIC, energia e calor continuam valendo. Ainda é necessário liberar a posição frontal do controlador, transferir NIC/fontes para a traseira, integrar a bandeja de SSD a todas as posições, reposicionar DATA/LINK/FE e eliminar a fila genérica de compute_shelf no desenho final. Não é uma segunda arquitetura permanente. Validação: 39 GameTests na segunda rodada, regras core, 256 estados de bandeja e handoff. A aprovação visual final e o balanceamento do autocraft permanecem pendentes. [Evidência GAB-06](docs/evidencias/gabinetes/gab06.txt).

## GAB-05 - Tomadas térmicas físicas e substituição direta dos racks

Em 01/01/2027 o usuário confirmou que não há mundos importantes na fase de testes: substituir diretamente a arquitetura antiga pelo novo padrão, sem modo legado duplicado nem conversão manual. Preservar componentes/SSDs e evitar perdas, mas cabos antigos podem precisar ser reposicionados. A primeira etapa do endereçamento distribuído é PG25: duas tomadas traseiras na segunda fileira de ambos os tamanhos, sem exigir que sejam dois tipos particulares de bandeja. Gabinete incompleto perde as tomadas; resfriamento V8 exige um caminho de duto real (a proximidade só altera carga térmica, não concede conectividade). 38 GameTests em duas rodadas, cliente real e verificação de recursos passaram. [Evidência GAB-05](docs/evidencias/gabinetes/gab05.txt). Prévia parcial de dois gabinetes em docs/aprovacao-visual/gabinetes; não é aprovação do design integral. Próximo: mapear DATA/LINK/FE, concluir acesso às fontes e bandejas frontais e validar visual. Decisão consultada: repetição de bandejas CPU/RAM/GPU e agregação de recursos.

## GAB-04 - Hardware e gabinete modular: decisões e início

O [PR #10](https://github.com/eliesiojr/Projeto-Nexus/pull/10) integrou TER-21 a TER-24 em develop 5924595; árvore remota 4ead158d igual ao commit local aprovado d0b178d. O histórico local permanece em feature/pg25-torre-v. Main continua c2dccc4. Branch atual feature/hardware-gabinetes criada da develop atualizada.

Em 01/01/2027 o usuário confirmou a soma de potência das duas fontes, com desligamento se a remanescente não atender a carga; no gabinete compacto 2×2 LINK e FE ficam na base. Prioridade 3 iniciada. Primeiro subpasso: preservar a fonte antiga no bay4 e a segunda no bay5 (inventário NBT já suporta oito baias), mostrar consumo/capacidade e ambas as fontes no painel atual. Validado: 38 GameTests e regras core, verificação de modelos e handoff. [Evidência](docs/evidencias/gabinetes/gab04.txt). Próximos subpassos: endereçar portas reais no gabinete completo, modularizar as posições frontais, migrar componentes existentes sem perda ou duplicação e reproduzir a referência traseira em geometria real. Preservar duas folhas de vidro sincronizadas. O modelo atual e posições de porta ainda são legados; a aprovação visual será solicitada após implementação.

## TER-24 - Tomadas em relevo e duto térmico pareado

Em 01/01/2027 o usuário apresentou a referência traseira e pediu entradas ligeiramente salientes e dutos próximos. As três tomadas da torre e a térmica traseira de cada rack ganharam flange, corpo, moldura colorida e cavidade. O duto duplo usa azul frio acima de laranja quente nas linhas horizontais, abraçadeiras comuns e junções escuras. Mantidas as três tomadas físicas, dimensões, formação, lógica e hitboxes. 37 GameTests, verificação de 64 máscaras e cliente com dois gabinetes ativos aprovados. [Evidência](docs/evidencias/pg25/ter24.txt). Design final aprovado pelo usuário em 01/01/2027 (incluindo torre, painel e conexões); integrar à develop por PR e iniciar prioridade 3. O acabamento completo dos racks será tratado na prioridade 3; não foram adicionadas tomadas falsas.

## TER-23 - Correção visual: malha 3D original das torres em V

Em 01/01/2027 o usuário rejeitou a primeira geometria formada por cubos em degraus e exigiu a aparência das vistas de referência. A correção reutiliza o modelo de `tools/torre_v6.py` em malha OBJ real, através de `tools/tower_mesh.py` e do carregador nativo NeoForge. Inclinações, aletas dos radiadores, armação, suportes diagonais, letreiro NEXUS, painel frontal e 4/6/8 ventoinhas são derivados da geometria conceitual, não redesenhados com blocos. Três tomadas físicas traseiras mantidas conforme TER-22, em vez das quatro tomadas das imagens antigas. Os recursos e capturas anteriores foram substituídos. 37 GameTests, 289 modelos (273 OBJ), cliente e painel passaram; foram inspecionadas as dez novas capturas. [Evidência TER-23](docs/evidencias/pg25/ter23.txt). Aprovado na revisão TER-24.

Nenhuma mudança de IDs, dimensões, formação, circuito, autonomia, vazões ou save. O modelo é dividido em seções com polígonos contínuos, com sobreposição de até uma célula vizinha nas regiões sem bloco exigido pela estrutura (a grande tem quatro células lógicas sem faces próprias). A colisão permanece por bloco inteiro: a aparência não representa uma hitbox exata. Esta prévia é para aprovação da estética; desempenho em ATM10, colisões mais fiéis e ensaios prolongados continuam pendentes. Aprovação final registrada em TER-24; integrar apenas à develop.

## TER-22 - Torre PG25 em V: implementação da primeira revisão

Em 01/01/2027 o usuário aprovou os três tamanhos fixos (3 × 2 × 2, 4 × 5 × 4, 5 × 9 × 8) e as três tomadas físicas: reposição morna, duto duplo frio/quente e FE. A branch feature/pg25-torre-v usa a develop 1e9b4c4; main não foi alterada. Substitui as pendências de decisão TER-20/21, sem migrar a torre antiga.

A implementação usa oito IDs novos, formação por coordenadas, válvulas traseiras unidirecionais e duto nativo com duas vias lógicas. Saldos quente/morno/frio e reposição persistidos no controlador. Limite nominal experimental por porte: 2.500/7.500/17.500 mB/s e FE 120.000/360.000/840.000. Meta de 30 s somente para energia a regime nominal, com reposição de PG25 disponível; sem meta temporal para os tanques. A diferença de calor para vazão (3:2) é experimental.

Segunda rodada: 37 GameTests, 289 modelos V8 e cliente passaram. Revisão inclui travessas diagonais, painel com circulação real, tomadas alinhadas à proposta e ensaio de 30 ciclos de FE nominal por porte. A cena do manual compilou, sem inspeção visual nesta rodada. Consultar [evidência TER-22](docs/evidencias/pg25/ter22.txt) e [manual](docs/MANUAL.md#ter-22---torres-pg25-em-v-prévia). Aprovação visual obtida em TER-24; não promover à main. Capturas temporárias removidas após decisão.

## TER-21 — Autonomia elétrica da torre: 30 segundos

O usuário esclareceu que a meta antiga de três minutos sempre se referia à energia e reduziu-a para cerca de 30 segundos. Não criar tanque de refrigerante gigantesco nem impor reserva de PG25 por tempo. Na referência experimental de 1 FE/mB por estágio, a carga de quatro clusters (15.750 mB/s comprimidos + 9.450 mB/s radiados) consome 25.200 FE/s, ou 756.000 FE em 30 s. A torre no máximo nominal (17.500 + 10.500 mB/s) consome 28.000 FE/s, ou 840.000 FE em 30 s. Se ambos os estágios atingirem simultaneamente 17.500 mB/s num transiente, o consumo sobe a 35.000 FE/s; validar autonomia real e capacidade por escala. Valores experimentais, não implementados. Aguardar somente a decisão de tamanhos e tomadas físicas da torre, mantendo a topologia aprovada de duto duplo.

## TER-20 — Frente da torre em V iniciada

O misturador aprovado foi integrado à develop no [PR #9](https://github.com/eliesiojr/Projeto-Nexus/pull/9), merge 1e9b4c4. A árvore publicada é idêntica à versão local 643318b (fda2379). O histórico das revisões e imagens antigas permanece exclusivamente na branch local `backup-pg25-local-2027-01-01`; não publicar. Main preservada. Frente atual `feature/pg25-torre-v`.

Proposta de formação e conectores em `docs/aprovacao-visual/torre-v/` (arquivos locais temporários, não versionados). Reutiliza as três escalas de referência 3 × 2 × 2, 4 × 5 × 4 e 5 × 9 × 8. Decisão pendente: três variantes fixas ou dimensões livres; quatro vias funcionais por três tomadas (reposição morna, ida/retorno duplos, FE) ou quatro portas físicas com adaptador. Reserva corrigida pelo usuário: exclusivamente energia, aproximadamente 30 segundos sob carga; não há meta de autonomia de PG25. Capacidade elétrica por porte será dimensionada após validar FE por estágio. Aguardar confirmação antes de fixar a formação/capacidades no jogo. Nenhuma implementação da torre nesta revisão.

## VIS-01 — Fluxo de aprovação visual

Em 01/01/2027 o usuário aprovou a traseira reforçada e o painel do misturador PG25. Pré-visualizações antigas removidas da árvore ativa; evidências textuais TER-18/19 preservadas. Novas revisões ficam em [pasta temporária](docs/aprovacao-visual/README.md) e são limpas após aprovação. A pasta não publica capturas no GitHub. Próxima frente: torre em V e circuito térmico após integração à develop.

## TER-19 — Reforço estrutural traseiro do misturador

O jogador solicitou apoio para as conexões traseiras que aparentavam flutuar. Modelo corrigido com duas travessas presas aos pilares, suportes até a base e placas individuais com fixadores. Portas e interface mantidas. 36 GameTests, cliente e verificação dos modelos aprovados. [evidência](docs/evidencias/pg25/ter19.txt). Design e painel aprovados pelo usuário em 01/01/2027; integrar a branch e iniciar a torre em V.

## TER-18 — Misturador PG25 funcional na prévia, aprovado visualmente

Branch `feature/pg25-misturador`, base cb25940. Controlador independente com 7 carcaças e quatro portas traseiras, 3 × 2 × 2. Receita 750 mB água tratada + 250 mB concentrado + 4.000 FE → 1.000 mB PG25. 7.000 mB/s em Auto/100% é referência experimental; 16.000 mB por tanque, FE interno existente. 36 GameTests e cliente passaram. [Evidência](docs/evidencias/pg25/ter18.txt). Desenho e painel aprovados em 01/01/2027; integração em andamento. A torre V8 ainda não opera, nenhum tanque legado foi convertido, ATM10 não testado.

**Ordem solicitada pelo usuário em 01/01/2027:** 1. Misturador PG25 (implementação, ensaio e aprovação visual concluídos); 2. Torre em V e circuito térmico; 3. Hardware e gabinetes; 4. Interfaces e manual; 5. Balanceamento do autocraft; 6. P4; 7. P5; 8. P6; 9. Compatibilidade e testes ATM10; 10. Validação e publicação da próxima versão. Prosseguir automaticamente após cada etapa validada, pausar para decisões e aprovação de layouts/designs finais. Não promover trabalho parcial à main.

## GIT-01 — Publicação das etapas validadas em 01/01/2027

Os PRs [#5](https://github.com/eliesiojr/Projeto-Nexus/pull/5), [#6](https://github.com/eliesiojr/Projeto-Nexus/pull/6) e [#7](https://github.com/eliesiojr/Projeto-Nexus/pull/7) foram integrados à `develop` em 3cf4d2c. O conector GitHub publicou árvores idênticas aos commits locais validados; os SHAs remotos são 9709da9 (política), 3f5ce2f (ambiente) e 3f6611c (reposição PG25). O Git local foi sincronizado com o remoto e os commits originais estão preservados na branch exclusivamente local `backup-publicacao-local-2027-01-01`. Não publicar essa branch. A `main` continua em c2dccc4, Dev.29 alfa.

**Próximo passo:** desenvolver o multibloco 3 × 2 × 2 do misturador de PG25 em `feature/pg25-misturador`, baseada na `develop` atualizada. Preservar o misturador de concentrado e os tanques legados. Seguir o contrato TER-17 abaixo; validar estrutura, portas, receita, FE, interface, persistência e interrupções antes de integrar à develop.

## TER-17 — Reposição PG25 e validação do misturador V8

Frente ativa `feature/pg25`, atualizada com `develop` em 4d11b5a, a política de modelos em 31185dd e o ambiente portátil em 0b87eeb. O usuário confirmou o misturador PG25 novo com 3 × 2 × 2 blocos, independente do misturador de concentrado e da torre legada. O controlador passou a receber explicitamente um tanque de reposição e debitar somente `freshAccepted` (PG25, sem conversão automática). O ensaio `pg25ControllerPersistence` agora abrange reposição parcial, pausa, fluido incorreto e preservação de fluido e FE legados. Validação: núcleo e 35 GameTests aprovados, incluindo `PG25_MAKEUP_PASS` ([evidência](docs/evidencias/pg25/ter17.txt)). Não há novo JAR jogável; a V8 ainda não está ligada ao tick do mundo.

Próximo passo: implementar o multibloco do misturador com ID distinto, controlador e portas traseiras conforme o projeto V8; manter a receita de 750 mB de água tratada + 250 mB de concentrado + 4.000 FE por lote. Vazões, energia e capacidade máximas continuam experimentais. Em seguida integrar a torre e duto duplo, sem alterar implicitamente os tanques existentes.

## ENV-01 — Continuidade em outro computador

A frente `fix/ambiente-portavel` registra a toolchain automática Java 21, Wrapper multiplataforma, dependências Python de arte e fontes com fallback. O build base não depende de `viewer-libs`. Leia [Ambiente portátil e dependências](docs/ENGENHARIA.md#ambiente-portável-e-dependências) para preparar clone novo, usar um cache gravável em Codex e montar fixtures opcionais. Validação: build e 35 GameTests passaram também em cópia limpa dos arquivos versionados, sem `viewer-libs`, JARs de release ou mundo prévio; 288 partes de modelos aprovadas. [Evidência](docs/evidencias/ambiente/validacao.txt). Próxima ação: retomar a frente PG25. Linux/macOS e integrações opcionais não foram executados.

## GAB-18 • Última revisão e passagem para outro chat

Leia AGENTS.md e este registro antes de editar. A main permanece na Dev.29. A develop incorporou os PRs 1 a 3 até 9b03467, incluindo a prévia Dev.30. Use develop atualizada como base. O Graphify foi verificado na main, portanto compare o SHA com o código local.

**Decisão confirmada pelo jogador** — Manter o gabinete modular 2×2 ou 2×3 com uma frente compartilhada e duas folhas de vidro fumê que abrem simultaneamente para lados opostos. A interpretação anterior de uma única folha foi corrigida pelo jogador. Não substituir a porta. O comportamento atual é o desejado. Referências para regressão em Cabinet.toggle, Cabinet.aimedDoor e tools/infra.py (cab_leaf_left e cab_leaf_right).

**Próxima implementação** — A frente térmica continua pendente em feature/pg25. Atualizar a branch com develop antes de implementar misturador e torre em V, preservando tanques antigos. As prioridades P4–P6 e as demais pendências abaixo continuam abertas.

## LIV-30 • Livro visual e prévia V8

A produção continua na Dev.29. [JAR local para testes](releases/previas/nexus-0.1.0-dev.30-preview.jar) compilado com `-PmodVersion=0.1.0-dev.30-preview`. Não carregar os dois juntos. A prévia tem busca, montagem em quatro passos, giro, HUD escura e exemplos por nível. O projeto V8 aparece no manual. Os multiblocos novos ainda não operam. A torre antiga e a central antiga permanecem para mundos existentes. O misturador de concentrado é uma etapa separada do futuro misturador de PG25.

[Ensaios](docs/evidencias/livro/testes.txt) • NEXUS_TERMINAL_TEST=1 mais NEXUS_BOOK_TEST=1 ou NEXUS_PANEL_TEST=1 em execuções separadas. Faltam testes com ATM10 completo, escala pequena e reconexão. Ampliar cenas para os capítulos ainda textuais, revisar as demais interfaces e implementar a migração em feature/pg25. Não marcar V8 como funcional sem testes no mundo.

## UI-17 • Padrão térmico V8 em desenvolvimento

O desmineralizador, o misturador e a torre compartilham tanques graduados, FE âmbar, modos, botão de energia e gráfico dos últimos 48 segundos de tela aberta. O gráfico registra mB/s por amostra. O número abaixo de cada ingrediente agora é o estoque. Passe o mouse para consultar o custo. O botão Fluxo da torre continua em leitura. 35 GameTests e três cenas NEXUS_PANEL_TEST aprovados. Capturas em docs/evidencias/hud. Outras famílias de máquinas ainda exigem revisão.

## TER-16 • Painéis após Dev.29, em desenvolvimento

Com a mão vazia, clique no controlador da torre, no desmineralizador ou no misturador. O painel genérico interceptava essa ação. Corrigimos a rota em Device.use e passamos a testar por ela. A barra indica a fração do próximo lote e a pausa conserva essa fração ao salvar. Na primeira revisão, os ícones mostravam estoque e custo juntos. UI-17 substitui essa indicação. Os 35 GameTests passaram, incluindo thermalModes. NEXUS_PANEL_TEST passou nos três painéis ativos, verificou os limites de acesso, a torre formada e a sincronização. Falta reconexão real com dois clientes. A revisão do livro está registrada em LIV-30. A main continua na Dev.29.

Comece por aqui e por [AGENTS](AGENTS.md). O objetivo é uma rede independente de armazenamento e autocraft para ATM10, Minecraft 1.21.1, NeoForge 21.1.269 e Java 21. O jogador monta servidores com hardware visível. Referências funcionais são AE2, AdvancedAE, ExtendedAE, MEGA Cells e Applied Mekanistics. Arte industrial própria. Continuam excluídas a troca automática de ferramentas e a armazenagem espacial.

| Onde consultar | Conteúdo |
|---|---|
| [Rastreabilidade](docs/RASTREABILIDADE.md) | Decisões por ID, mudanças de rumo, versões, auditoria e testes anteriores |
| [Manual](docs/MANUAL.md) | Operação, autocraft, tabelas e guia conceitual 06 com glossário |
| [Engenharia](docs/ENGENHARIA.md) | Contratos, persistência, regras térmicas e especificação 06 |
| [Correções originais](docs/correcoes-original.md) | Pedido preservado sem edição. Consulte o estado na auditoria |
| [Versão local](releases/nexus-0.1.0-dev.29-alpha.jar) | Use só um JAR em mundo de teste. Anterior local Dev.28. Sem instalação no CurseForge |

## O que mudou desde a Dev.28

ThermalProcess abre ThermalMenu com mão vazia. ThermalScreen exibe produção da torre, do misturador de concentrado e do desmineralizador. Energia lateral, temas, modos, pausa e diagnósticos. O servidor verifica acesso e distância. NBT conserva modo e pausa. Auto tenta a vazão máxima possível, sem controle de demanda. Na Dev.29 publicada, a fração reinicia ao recarregar. TER-16 corrige isso em desenvolvimento. GuideScreen ganhou Como operar em Exemplo. As sete comparações de hardware continuam disponíveis.

Na torre atual, água tratada + concentrado geram PG25. A aba Circuito apenas lê Pg25Controller e avisa que está desconectado. Não há circulação V8 pelo mundo. O rack ainda usa encaixes fixos. O modelo térmico novo e os compartimentos traseiros continuam em desenvolvimento.

## Evidência e limites

- [Servidor e regras](docs/evidencias/29/final29.txt) e [cliente](docs/evidencias/29/final-client.txt). 34 testes obrigatórios passaram. A torre de três andares em pausa preservou saída e FE. A 25% produziu um lote a cada dois ciclos. Cliente em mundo descartável abriu painel incompleto, leu 90.000 FE, aplicou 25%, pausou e abriu o livro. [Produção](docs/evidencias/29/thermal-production.png), [circuito](docs/evidencias/29/thermal-loop.png), [livro](docs/evidencias/29/thermal-guide.png).
- Corrigidos acentos inválidos gerados em Windows e divisórias invisíveis. Os testes não cobrem nesta rodada o ATM10 completo, todas as escalas de GUI, o cliente das outras duas máquinas, a retomada da fração nem a estabilidade de longa duração.
- Repita com Java 21 usando `./gradlew.bat --offline :core:verifyRules jar runGameTestServer`. Para o cliente configure NEXUS_TERMINAL_TEST e NEXUS_PANEL_TEST como 1, rode `./gradlew.bat --offline runClient` e exija PANEL_PASS e OPERATION_PASS sem TERMINAL_FAILED. O cliente local usa áudio nulo.

## Próximas ações em ordem

1. Completar validação de interfaces. Testar desmineralizador, misturador e torre formada com fluidos, todos os modos, baldes, saída cheia, energia baixa, reconexão, distância e permissões. Revisar terminais e provedores com a auditoria. Depois completar páginas por peça com ação, resultado e falha. A página térmica é uma entrega parcial do livro.
2. Integrar o circuito V8 sem converter tanques legados implicitamente. Definir migração, portas, capacidade e energia. Debitar exatamente freshAccepted, persistir saldos e testar interrupções. Validar 40% uma única vez e 90% de uso no cenário máximo. Só depois retirar a mensagem de circuito desconectado.
3. Retomar P4–P6. Verificar GPU VI com CPU VI, migração de Drive da Dev.26, discos particionados com componentes, interrupção externa e geração no End. Revisar RAM com unidades distintas antes de mudar valores. P1–P3 têm escopo alfa, sem garantia de paridade integral.

## Continuidade

## Fluxo Git vigente

[Projeto-Nexus](https://github.com/eliesiojr/Projeto-Nexus) é público. A main continua na base jogável Dev.29 alfa, c2dccc4. A designação de produção não elimina os limites da alfa.

| Branch | Uso |
|---|---|
| main | Versões completas e jogáveis |
| develop | Integração e regressão antes da entrega |
| feature/interfaces | Próxima frente ativa, validação das telas |
| feature/livro | Manual após as interfaces. Atualizar com develop antes de começar |
| feature/pg25 | Integração térmica após validar a migração |
| arquivo-local | Histórico anterior à publicação, somente local. Nunca enviar com push --all |

Comece por git status -sb e git fetch origin. Antes de retomar uma frente sem alterações, atualize-a com git merge --ff-only origin/develop. Se houver divergência, revise os commits antes de integrar. Use fix/<tema> para correções. Direcione os pull requests das frentes à develop. Não misture mudanças independentes nem promova versões parciais à main.

Para promover develop à main, feche o escopo da versão, atualize gradle.properties, compile o JAR, rode verifyRules, GameTests, cliente e integrações afetadas, verifique migração quando aplicável e registre resultados, falhas e limitações. Atualize manual, evidências e manifesto. Faça a revisão final pelo pull request, marque a versão entregue e sincronize develop com a main. Este fluxo é uma regra do projeto, sem bloqueio técnico no GitHub.

O commit local cfc2d67 preserva os textos anteriores à consolidação. Consulte git status e git log antes de editar. Graphify conectado e validado. No espaço compartilhado sistemafinanceirolab, especifique sempre o repositório eliesiojr/Projeto-Nexus. A consulta ThermalScreen retornou o commit c2dccc4 da main. Compare o commitSha com git rev-parse HEAD e examine git diff <SHA> e git status antes de aplicar conclusões à branch ativa. Os JARs e as dependências ficam locais. Em clone sem releases, use `python tools/verify_handoff.py --source-only`. Na pasta de distribuição execute sem esse argumento para conferir e gerar SHA256SUMS.txt. Não instalar mods nem publicar sem autorização.


[RETOMADA](#ref--retomada) · [PRIORIDADES](#ref-docs-prioridades)


<a id="ref--retomada"></a>

## Referência técnica

## Arquivos-chave

- Gabinete, manual e torre: Cabinet, Panel, GuideScreen, Chassis, ThermalProcess, Pg25Controller.
- Autocraft e terminais: Manufacturing, Planner, ServerRack, TerminalMenu, TerminalScreen.
- P4 a P6: Automation, Device, Progression, Storage.
- Testes: NexusTests, ParityTests (src/compat), TerminalSmoke.

## Como validar

Na raiz Nexus com JDK 21 execute no PowerShell

~~~powershell
.\gradlew.bat --offline build runGameTestServer
python tools/verify_models.py
.\gradlew.bat --offline -Pcompat -Pextra -PcompatWorld=extended25 runGameTestServer
~~~

O modo offline pressupõe cache local. Quando necessário, remova --offline para resolver dependências. Para a cena de refrigeração defina as variáveis NEXUS_TERMINAL_TEST, NEXUS_CABINET_TEST e NEXUS_THERMAL_TEST como 1 em um processo isolado e rode gradlew.bat --offline runClient. O cliente de desenvolvimento usa saída de áudio nula. A captura vai para run/screenshots. A compilação exclui testes e cenas do mod. Regenerar os modelos de infraestrutura com python tools/infra.py, nunca apenas editar o JSON gerado.


<a id="ref-docs-prioridades"></a>

# Nexus • Lista mestra de prioridades



Pendências soltas: avaliar a GPU VI com CPU VI (a GPU V já atinge seis vias) e ampliar o manual por peça com interação, exemplo, resultado e diagnóstico.

Implementação alfa de P1 a P3 registrada na Dev.25. Consulte as evidências por cenário e as diferenças em relação ao AE2. A marcação vale para o comportamento delimitado nesses documentos. Não equivale a certificação de todos os mods, aprovação visual do jogador ou conclusão de P4 a P6.

## Refrigeração legada • testes anteriores à V8

- [x] Validar a cadeia completa de fluidos, da água comum ao PG25, com desmineralizador, misturador, torre modular, tubos e central externa.
- [x] Validar distribuição por uma entrada, carga de fileira e ampliação de bombas e radiadores. Ver [regras térmicas](docs/ENGENHARIA.md#ref-docs-termica).

## P1 • Autocraft avançado

- [x] P1.01 Processamento paralelo utilizando GPUs.
- [x] P1.02 Memória RAM determinando a capacidade de processamento dos pedidos.
- [x] P1.03 Utilização efetiva dos servidores modulares no autocraft.
- [x] P1.04 Múltiplos pedidos simultâneos.
- [x] P1.05 Distribuição inteligente entre fabricadores.
- [x] P1.06 Reserva de ingredientes para pedidos concorrentes.
- [x] P1.07 Cancelamento e recuperação segura de pedidos.
- [x] P1.08 Processamento de receitas com múltiplos fluidos e químicos.
- [x] P1.09 Receitas que produzem fluidos e químicos.
- [x] P1.10 Suporte a ingredientes com componentes personalizados.
- [x] P1.11 Melhoria do desempenho em receitas recursivas.

Aceite com pedidos concorrentes, recursos insuficientes, reinício, saídas parciais, inventário cheio e comparação entre níveis de hardware. Conferir quantidade e identidade exatas antes e depois. Medir tempo de planejamento e limitar o trabalho por tick.

## P2 • Provedores de padrões avançados

- [x] P2.01 Configurar a face de entrada de cada ingrediente.
- [x] P2.02 Configurar a face de saída.
- [x] P2.03 Selecionar slots específicos da máquina.
- [x] P2.04 Identificar visualmente as faces das máquinas.
- [x] P2.05 Bloquear envio enquanto a máquina estiver ocupada.
- [x] P2.06 Distribuir receitas entre máquinas equivalentes.
- [x] P2.07 Provedores com maior capacidade de padrões.
- [x] P2.08 Diferentes níveis de velocidade.
- [x] P2.09 Configurar retorno dos produtos e subprodutos.

Exemplo obrigatório de teste em uma única máquina, inclusive após girá-la.

| Recurso | Destino |
|---|---|
| Ferro | Entrada superior |
| Redstone | Entrada esquerda |
| Água | Reservatório traseiro |
| Chemical | Entrada direita |
| Produto final | Saída inferior |

Conferir também máquinas que expõem apenas parte dos slots, recusam o conteúdo ou recebem parte dele. Não inventar acesso que o mod de destino não oferece.

## P3 • Terminais

- [x] P3.01 Revisão completa comparando cada funcionalidade com o AE2.
- [x] P3.02 Melhorar a personalização do tamanho da grade.
- [x] P3.03 Finalizar a transferência de receitas pelo JEI e EMI.
- [x] P3.04 Melhorar a edição remota dos padrões.
- [x] P3.05 Terminal sem fio.
- [x] P3.06 Amplificadores de alcance.
- [x] P3.07 Acesso interdimensional.
- [x] P3.08 Monitoramento detalhado dos pedidos.
- [x] P3.09 Revisão dos temas claro e escuro.
- [x] P3.10 Melhorar a visualização de máquinas e provedores.

Aceite com capturas reais dos temas, tamanho de tela pequeno e grande, atalhos, filtros, edição remota, transferência nos dois visualizadores isolados e ausência deles, alcance e permissão em outra dimensão.

## P4 • Equivalência com AE2 e addons

| Funcionalidade | Dev.27 |
|---|---|
| Formation Plane | Alfa com dono presente e bloco simples |
| Annihilation Plane | Alfa com queda única e sem inventário |
| Interfaces de abastecimento | Alfa com amostra e meta |
| Emissores de nível | Alfa com sinal 15 |
| Controle por redstone | Parcial em barramentos, interface e planos |
| Particionamento de SSDs | Alfa com uma variante por disco |
| Prioridade de armazenamento | Alfa de −9 a 9 por Drive |
| Segurança e permissões | Permissão integral por terminal, faltam perfis |
| Sub-redes | Ponte de estoque local com mesmo dono |
| Conexões P2P ou equivalente simplificado | Alternativa local sem túnel remoto |
| Fabricação sob demanda | Uma execução com a fila livre |
| Manutenção automática de estoque | Interface repõe até a meta |
| Armazenamento de fluidos e químicos avançado | Tanques testados, seleção por compartimento pendente |

Exclusões confirmadas em todas as etapas: armazenamento espacial e troca automática de ferramentas.

## P5 • Progressão

A prensa, a placa gravada, o chip e a matriz cultivável estão na alfa. materials27 cobre consumo e crescimento induzido. Faltam medir frequência de geração natural, automação por Miner, custos de progressão, refrigeração e gasto em uma partida completa. As receitas de servidor, Quantum, Singularity e cartões III e IV são experimentais.

- [ ] Máquina própria de fabricação de componentes eletrônicos.
- [ ] Processamento dos circuitos.
- [ ] Materiais intermediários exclusivos.
- [ ] Receitas definitivas dos servidores.
- [ ] Receitas dos componentes Quantum e Singularity.
- [ ] Balanceamento dos SSDs até 256M.
- [ ] Balanceamento do consumo energético.
- [ ] Balanceamento da refrigeração.
- [ ] Revisão da dificuldade dos cartões de energia.

## P6 • Segurança e estabilidade

Cobertura controlada para disco duplicado, retirada do SSD, dois menus concorrentes, dados ausentes, formato inválido e geração anterior. Faltam processo encerrado durante escrita, descarga real de chunk, clientes reais, migração entre versões, recuperação integral e operação contínua. Os 43.200 ciclos acelerados medem conservação local.

- [ ] Quedas durante transferências.
- [ ] Remoção de SSD durante fabricação.
- [ ] Duplicação de discos.
- [ ] Descarregamento de chunks.
- [ ] Múltiplos jogadores simultâneos.
- [ ] Remoção de mods com itens armazenados.
- [ ] Atualizações entre versões.
- [ ] Recuperação de dados corrompidos.
- [ ] Redes funcionando continuamente por várias horas.

Cada ensaio deve registrar ambiente, preparação, ação, resultado esperado e observado, hipótese para divergências, correção e repetição. Distinguir servidor dedicado, cliente integrado e modpack completo.

## POL-01 — Modelos, plugins e revisão crítica

Regra permanente adicionada em `AGENTS.md`. Para código cotidiano, usar `gpt-6.2-sol` em `medium`; para documentação simples, o mesmo modelo em `low`; para arquitetura, regressões e bugs que atravessam sistemas, `gpt-6.3-astra` em `medium`; para leitura visual, `gpt-6.1-terra` em `medium`. `high` não é padrão e exige autorização explícita. Ponytail `full` vale para todo trabalho de código. A lista de ferramentas por tipo de tarefa e o processo para questionar propostas frágeis ou ambiguidades estão em [Modelos e plugins](docs/MODELOS_E_PLUGINS.md).

**Estado:** regra documentada. Esta alteração não mudou código nem executou testes do mod. Próximo passo: aplicar a política nas tarefas seguintes e ajustar os perfis se a lista de modelos disponíveis mudar.
