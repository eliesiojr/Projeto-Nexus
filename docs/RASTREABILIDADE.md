# Nexus • Decisões e histórico até Dev.29


## DEV30-FB01 — Feedback do teste do usuário (02/01/2027)

**Estado:** pendente de implementação; usuário confirmou falhas de formação 2×2/2×3 e encaixe lado a lado, porta aberta que não fecha, bandejas traseiras no módulo isolado, falta de GUI dedicada e necessidade de livro funcionalmente equivalente às referências SQ Nuclear. **Evidência:** [feedback com referências, diagnóstico e aceite](evidencias/interfaces/feedback-dev30-test1.md). **Ordem:** corrigir e validar antes de test.2/P5/P6; preservar test.1, identidade Nexus e hardware/portas aprovados.


## P4-02 — Compartimentos e sub-redes (02/01/2027)

**Correção:** invalidar portas de SSD especializado quando Drive removido. **Validação:** 48/48 GameTests, duas baias água/lava independentes; guardas de sub-redes para dono, sinal, variante e offline; reconexão sem duplicação. **Evidência:** [subnet-reservoir](evidencias/p4/subnet-reservoir.md). **Pendente:** perfis de segurança, seleção de gestão, integração externa/FTB Teams. Não prometer túnel P2P remoto ou tanque genérico por índice. **Próxima etapa:** decidir gestão de perfis; depois P5 com [auditoria](evidencias/progressao/auditoria-p5.md).

## P4-01 — Prioridades e emissor (02/01/2027)

**Falhas:** prioridade de Drive era preterida por entrada existente inferior; emissor ficava alto ao perder controlador. **Correções:** partição por componentes, prioridade transitória preservada em forks, empate por variante existente, ticker de fail-safe. **Teste:** 46/46 GameTests, incluindo persistência, simulação sem débito e emissor desligado após remoção. **Evidência:** [ssd-emissor](evidencias/p4/ssd-emissor.md). **Estado:** P4 parcial; revisão não publicada, continuar lacunas. Correção isolada de cor OBJ no livro comprovada por GUIDE_3D_PASS e três capturas, em ui30.txt.

## BAL-01 — Medição autocraft (02/01/2027)

**Motivo:** evitar balanceamento arbitrário antes dos limites reais. **Resultado:** 44/44 GameTests e core, RAM I 256/257, RAM II 257; GPU VI com CPU VI+I, até sete vias em dois provedores, energia e estoque conservados. **Decisão técnica:** manter os valores enquanto se avalia a economia P5/ATM10; não prometer paridade irrestrita. **Evidência:** [autocraft](evidencias/balanceamento/autocraft.md). **Próxima etapa:** P4.

## UI-30 — Interfaces e manual da prévia (02/01/2027)

**Regra:** preservar layout aprovado dos gabinetes; atualizar informação funcional e manual para física real. **Implementação:** diagnóstico de hardware e SSD, rota FE independente de DATA, tanques PG25 e navegação do livro. **Teste:** 42/42 GameTests, core, modelos, handoff, JAR íntegro e GUIDE_3D_PASS. **Limitação:** exemplo da torre no livro renderiza material branco, sem alteração do modelo real; corrigir em próxima revisão. **Evidência:** [ui30.txt](evidencias/interfaces/ui30.txt). **Entrega:** prévia 0.1.0-dev.30-test.1, não substituir Dev.29; instruções em [TESTE_DEV30.md](TESTE_DEV30.md). **Próxima etapa:** balanceamento, medir limites antes de alterar parâmetros.

## FLUXO-RETOMADA — 02/01/2027

**Decisão do usuário:** aproximando-se do limite de tokens, parar em ponto seguro e atualizar os documentos de continuidade para outra IA. **Regra:** checkpoint da etapa, última base validada separada do WIP, branch/SHA, testes reais e próxima ação; sem integração/publicação prematura. **Evidência:** `AGENTS.md`, `docs/MODELOS_E_PLUGINS.md` e `RETOMADA.md`. GAB-09 permanece WIP com três falhas na primeira rodada de GameTests; não houve commit/push. **Próxima ação:** seguir o checkpoint de GAB-09 e validar a nova rodada.

## ENTREGA-TESTE-01 — 02/01/2027

**Decisão do usuário:** disponibilizar versão jogável de teste após finalizar interfaces e manual (etapa 4), antes do balanceamento e demais prioridades. **Regra:** prévia separada da produção, testada e com limitações documentadas; não promover main. **Estado:** planejada; não publicada. **Próxima ação:** aprovar GAB-09, finalizar interfaces/manual e preparar a prévia; depois prosseguir com as demais pendências, incorporando feedback do teste.

## GAB-10 — Revisão do painel frontal

**Decisão do usuário:** desenho GAB-09 frontal rejeitado; restaurar referência original de bandejas horizontais. NIC e duas fontes permanecem na traseira. **Implementação:** recuperar escala e densidade visual dos componentes sem alterar quantidade ou acesso ao inventário; linhas de serviço integram o único módulo, não acrescentam entradas. **Estado:** 42/42 GameTests, core, JAR, modelos, handoff e GAB10_CLIENT_PASS confirmados; capturas frente/aberto verificadas. Usuário aprovou em 02/01/2027. **Evidência:** [GAB-10](evidencias/gabinetes/gab10.txt). **Próxima ação:** concluir interfaces/manual e fornecer a prévia de teste.

## GAB-09 - Endereçamento físico e encaixes

**Decisões anteriores:** quatro DATA, duas térmicas duplas, LINK/FE abaixo no compacto e na última fileira traseira no alto. **Implementação em progresso:** projeção dos vizinhos físicos para o controlador, FE revalidada ao desformar, isolamento entre cabos LINK/FE adjacentes, acesso NIC superior e duas fontes inferiores na traseira, conectores em relevo. Dissipadores e chillers locais compartilham alternativamente as tomadas térmicas sem criar portas falsas. **Evidência:** [GAB-09](evidencias/gabinetes/gab09.txt). **Estado:** 42/42 GameTests, core, JAR e verificações estáticas aprovados em 02/01/2027. Corrigida recuperação traseira indevida de bandeja computacional desformada; fixtures de ruptura de cluster alinhadas às conexões físicas. Dois clientes GAB09_CLIENT_PASS e cinco vistas reais inspecionadas, aprovação visual pendente. **Próxima ação:** solicitar aprovação; depois interfaces e manual.

## GAB-08B - Controlador frontal modular

**Decisão:** cumprir a configuração livre de GAB-06 e preservar o inventário já existente. **Implementação:** uma única modalidade por posição frontal, controlador independente da função da sua bandeja, recuperação local de peças antigas, fila nova por controlador, custo uniforme das bandejas. As filas antigas podem terminar/cancelar, não recebem novos pedidos. **Evidência:** [GAB-08B](evidencias/gabinetes/gab08b.txt). **Estado:** 42 GameTests, regras core, JAR, modelos e handoff aprovados; cliente real CABINET_PASS, inspeção interna das vistas abertas e fechadas aprovada; portas distribuídas e design final pendentes. **Próxima ação:** GAB-09 e validação visual completa.

## GAB-08A - Bandejas não controladoras intercambiáveis

**Decisão:** concretizar a liberdade de configuração confirmada em GAB-06 em uma subetapa coerente. **Implementação:** drive, storage_shelf e compute_shelf podem assumir o mesmo modo SSD ou um módulo CPU/RAM/GPU; bloqueio de coexistência, persistência do inventário, recursos do servidor somados e estado visual unificado. **Limites:** controlador frontal anterior, custos/filas legadas e portas DATA/LINK/FE ainda serão corrigidos. **Evidência:** [GAB-08A](evidencias/gabinetes/gab08a.txt). **Estado:** 41 GameTests e regras core aprovados, verificador de modelos e handoff aprovados; cliente real CABINET_PASS e inspeção interna de duas capturas aprovados; sem design final ou publicação. **Próxima ação:** GAB-08B — controlador e migração, seguido do mapeamento de portas e revisão visual.

## GAB-08 - Modularização frontal (não concluída)

**Decisão anterior do usuário:** liberdade de composição e repetição de módulos em quatro/seis posições (GAB-06), fontes aditivas e LINK/FE na base do compacto (GAB-04). **Tentativa:** três frentes paralelas para lógica, modelos e testes; execução interrompida antes da integração, incluindo limite de uso reportado por um subagente. **Evidência:** [GAB-08](evidencias/gabinetes/gab08.txt), [diff parcial](evidencias/gabinetes/gab08-interrompido.patch). **Estado:** alterações incompletas preservadas como patch, não aplicadas à árvore produtiva; código restaurado para 8ff7eb2. **Próxima ação:** concluir e testar a menor unidade coerente de modularidade, validar todos os casos de migração e portas físicas; pedir aprovação visual apenas com modelos reais do cliente. Sem PR ou publicação.

## GAB-07 - Traseira funcional e trabalho paralelo

**Decisão:** implementar os três compartimentos traseiros já aprovados e seguir a solicitação de usar subagentes para tarefas independentes, conforme [modelos e plugins](MODELOS_E_PLUGINS.md). **Implementação:** separar NIC/fontes do inventário frontal e das baias de SSD; migrar as peças existentes, manter fontes independentes e aplicar acesso físico traseiro com indicadores 3D por posição. **Limites:** a distribuição DATA/LINK/FE e as posições frontais inteiramente intercambiáveis são etapas subsequentes; o design final ainda exige aprovação. **Validação:** 40 GameTests, verificação dos recursos e cliente real PG25 com as duas fontes e com uma fonte. **Evidência:** [GAB-07](evidencias/gabinetes/gab07.txt).

## GAB-06 - Configuração livre e recursos aditivos

**Decisão do usuário (01/01/2027):** permitir a repetição de bandejas CPU, RAM e GPU e combinar tipos de hardware conforme a necessidade. Manter quatro ou seis posições físicas, armazenamento intercambiável e NIC/fontes atrás conforme o projeto aprovado. **Motivo:** especializar gabinetes para rede, processamento ou armazenamento sem combinação fixa. **Regra técnica experimental:** capacidade CPU somada limitada a 2.048 e às quatro DATA da NIC; etapas = 256 por nível de RAM somado; vias = mínimo entre níveis CPU somados e níveis GPU somados + 1, mínimo 1; consumo de todos os componentes e potência limite das fontes. **Estado:** subetapa de implementação com compute_shelf configurável, ainda com controlador frontal anterior e fila genérica histórica. **Evidência:** [GAB-06](evidencias/gabinetes/gab06.txt). **Próxima ação:** uniformizar as quatro/seis posições, migrar hardware preservando os itens, implementar portas e modelos finais, validar e solicitar aprovação visual. Sem publicação nem conclusão da prioridade 3.

## GAB-05 - Conexão física e atualização única dos gabinetes

**Decisão do usuário:** atualizar diretamente os gabinetes, sem modo paralelo para saves de teste. **Implementação parcial:** as duas tomadas PG25 são funcionais na segunda fileira; só gabinete completo, mesma propriedade e face traseira. V8 não usa adjacência como atalho, e o duto pode ligar as duas tomadas sem duplicar demanda. **Evidência:** [GAB-05](evidencias/gabinetes/gab05.txt), 38 GameTests e cliente real. **Limite:** as rotas DATA/LINK/FE e acessórios de refrigeração não PG25 ainda precisam de reposicionamento no novo modelo; não é uma arquitetura de migração alternativa. **Próxima ação:** completar mapeamento e bandejas, testar e solicitar aprovação visual final.

## GAB-04 - Duas fontes aditivas e conectores do compacto

**Decisão do usuário (01/01/2027):** somar as duas fontes; ao retirar uma, continuar somente se a outra sustenta a carga. No compacto 2×2, LINK e FE na base, exigindo passagem no piso. **Motivo:** expansão sem perder adjacência lateral e sem disputar as quatro faces traseiras. **Impacto:** compartimento de fonte secundário e endereçamento físico distribuído; revisão da montagem, rede, persistência e modelos. **Estado:** prioridade 3 em desenvolvimento na branch feature/hardware-gabinetes, baseada no PR #10. A aprovação visual das torres está concluída; a do rack está pendente. **Evidência:** [GAB-04](evidencias/gabinetes/gab04.txt), 38 GameTests. **Próxima ação:** confirmar migração de racks antigos e implementar endereçamento físico, bandejas e modelos.

## TER-24 - Conexões traseiras em 3D

**Decisão do usuário:** entradas salientes e duas linhas muito próximas, como na referência de 01/01/2027. **Implementação:** flange com fixadores, cavidades coloridas, duto pareado contínuo com abraçadeiras e junções escuras; azul em cima, laranja embaixo. **Impacto:** somente modelos e teste de cliente; três tomadas físicas da torre e uma tomada térmica nativa por rack mantidas. **Evidência:** [TER-24](evidencias/pg25/ter24.txt). **Estado:** aprovado pelo usuário em 01/01/2027; integrar à develop e iniciar hardware/gabinetes. **Limites:** acabamento dos gabinetes pertence à prioridade 3; não testado ATM10.

## TER-23 - Fidelidade das torres à referência 3D

**Decisão do usuário:** rejeitar o modelo em cubos, reproduzir as três vistas conceituais com geometria contínua e tridimensional. **Implementação:** reutilizar diretamente a malha poligonal do conceito, exportar 273 seções OBJ e material comum, manter três tomadas físicas, corrigir leitura do logo frontal e faces coplanares dos conectores. **Impacto:** forma, montagem, saves e parâmetros térmicos inalterados. **Limite:** a renderização pode cobrir uma célula vizinha sem alterar a colisão lógica existente; não prometer hitbox exata. **Evidência:** 37 GameTests, cliente, 273 seções OBJ e 10 capturas inspecionadas. [TER-23](evidencias/pg25/ter23.txt). **Estado:** aprovação confirmada em TER-24. **Próxima ação:** integrar à develop.

## TER-22 - Três torres em V e duto duplo

**Decisão do usuário:** tamanhos fixos 3 × 2 × 2, 4 × 5 × 4 e 5 × 9 × 8; três tomadas físicas para quatro vias funcionais; 30 s de autonomia apenas elétrica (TER-21). **Motivo:** facilitar montagem, geometria reproduzível e evitar mistura de fases. **Implementação:** oito IDs próprios, posições fixas, mesma orientação/dono, espaços vazios obrigatórios, sem alteração de IDs antigos. Cada duto representa ida fria e retorno quente, não expõe tanque genérico; a reposição só aceita PG25. A capacidade e os custos são experimentais. **Evidência:** 37 GameTests, cliente e 289 modelos validados na segunda rodada; autonomia nominal, correções visuais e regressão. [Evidência](evidencias/pg25/ter22.txt). **Estado:** aprovação visual final registrada em TER-24. **Próximo passo:** integrar à develop por PR e iniciar prioridade 3.

## TER-21 — Correção da autonomia energética

**Decisão do usuário:** a autonomia refere-se exclusivamente à energia e deve cair de cerca de três minutos para aproximadamente 30 segundos. **Impacto:** retirar a proposta de uma reserva gigante de PG25; dimensionar FE por porte e consumo real, sem mexer nos tanques legados. **Referência experimental:** 756.000 FE em 30 s na carga de quatro clusters a 90%; 840.000 FE no regime nominal máximo, assumindo 1 FE/mB por estágio. **Evidência:** cálculo de vazão e custo de duas etapas, ainda sem ensaio de mundo. Testes históricos de 180 s verificam estabilidade e conservação; não representam autonomia elétrica. **Estado:** requisito confirmado; implementação pendente das decisões de montagem e conexões.

## TER-20 — Decisões de formação e reserva da torre

**Estado:** misturador integrado pelo PR #9; torre em V em projeto de implementação. **Motivo:** a geometria anterior ilustra três escalas, mas não define se todas as combinações intermediárias formam estruturas válidas. As quatro portas antes projetadas para fabricação não representam a topologia V8 de duto duplo. **Proposta:** três tamanhos de referência com três tomadas físicas e quatro vias. **Correção TER-21:** não há requisito de autonomia de PG25; a meta de autonomia refere-se somente ao FE e passou a 30 segundos. **Próxima ação:** confirmar formação e tomadas com o usuário e implementar com IDs novos, preservando mundos legados. Prévias de aprovação ficam na pasta temporária e não são publicadas.

## VIS-01 — Aprovação visual e limpeza de prévias

**Decisão do usuário:** aprovar o misturador PG25 após o reforço e centralizar futuras prévias em docs/aprovacao-visual. Apagar capturas temporárias e substituídas depois da decisão, conservar logs e modelos. **Estado:** aprovado, prévias removidas da árvore ativa. **Próxima ação:** integrar a etapa e produzir a revisão da torre em V.

## TER-19 — Fixação das portas traseiras

**Solicitação do usuário:** eliminar o aspecto flutuante das conexões. **Implementação:** dois perfis horizontais ligados à armação, pés de apoio para as portas inferiores, apoio superior para FE e flanges com fixadores. Sem alteração da receita, colisão ou interface. **Validação:** [36 GameTests, cliente e modelos](evidencias/pg25/ter19.txt). **Estado:** aprovado pelo usuário em 01/01/2027; publicação da etapa em andamento.

## TER-18 — Implementação do misturador PG25

**Decisão do usuário:** manter 3 × 2 × 2 e confirmar os desenhos/GUI finais antes de avançar. **Implementação:** controlador independente, sete carcaças, portas unidirecionais e persistência do controlador. Reaproveitado o processamento existente; capacidade e vazão experimentais, sem alteração de máquinas legadas. **Evidência:** [36 GameTests, cliente, modelos](evidencias/pg25/ter18.txt). **Estado:** prévia funcional local, aprovado visualmente; main e develop inalteradas. **Próxima ação:** integrar por PR à develop e iniciar torre em V/circuito térmico.

## GIT-01 — Integração das três etapas em 01/01/2027

**Decisão:** o usuário autorizou a publicação das etapas validadas antes de avançar na implementação do misturador. **Entrega:** PRs [#5](https://github.com/eliesiojr/Projeto-Nexus/pull/5), [#6](https://github.com/eliesiojr/Projeto-Nexus/pull/6) e [#7](https://github.com/eliesiojr/Projeto-Nexus/pull/7), todos integrados à develop (3cf4d2c). O envio Git local falhou no armazenamento de credenciais Windows; o conector GitHub criou commits com árvores idênticas aos originais 31185dd, 0b87eeb e 95061b6. O SHA da árvore final local e remota foi conferido: a3c52d91a18ddf68ec7d4e8b9a011b7a71ea812a. **Estado:** publicado e sincronizado; main inalterada em c2dccc4. **Próxima ação:** `feature/pg25-misturador`, somente após atualizar sua base com develop.

## TER-17 — Reposição exata e dimensão do misturador

**Decisão do usuário:** confirmar o multibloco 3 × 2 × 2 do misturador de PG25 V8. **Decisão técnica:** passar o tanque de reposição ao controlador, debitando exatamente o volume aceito, para impedir criação de PG25 sem retirada da origem e preservar os tanques existentes. **Evidência:** `Pg25Controller.advance` e `NexusTests.pg25ControllerPersistence`; [35 GameTests e PG25_MAKEUP_PASS aprovados](evidencias/pg25/ter17.txt). **Estado:** integração parcial, ainda sem chamada pelo mundo. **Próxima ação:** implementar o multibloco distinto e suas portas, depois integrar a topologia V8; preservar a máquina antiga e validar migração.

## ENV-01 — Ambiente de desenvolvimento portátil

**Decisão do usuário:** permitir retomada do Nexus em outro PC ou ambiente Codex. **Motivo:** o ambiente anterior exigia localização manual do JDK 21 e havia dependência de fonte Windows. **Entrega:** resolvedor de toolchain Foojay, Wrapper executável no Unix, dependências Python registradas, fontes com fallback, regras para caches locais e fixtures opcionais. A preparação do ambiente é independente da integração PG25. **Evidência:** [validação Windows/Codex](evidencias/ambiente/validacao.txt), incluindo build completo e 35 GameTests em cópia limpa sem arquivos privados. **Estado:** validado no Windows; Linux/macOS e integrações opcionais não executados. **Próxima ação:** retomar a frente térmica.

## GAB-18 • Última revisão e passagem para outro chat

Leia AGENTS.md e este registro antes de editar. A main permanece na Dev.29. A develop incorporou os PRs 1 a 3 até 9b03467, incluindo a prévia Dev.30. Use develop atualizada como base. O Graphify foi verificado na main, portanto compare o SHA com o código local.

**Decisão confirmada pelo jogador** — Manter o gabinete modular 2×2 ou 2×3 com uma frente compartilhada e duas folhas de vidro fumê que abrem simultaneamente para lados opostos. A interpretação anterior de uma única folha foi corrigida pelo jogador. Não substituir a porta. O comportamento atual é o desejado. Referências para regressão em Cabinet.toggle, Cabinet.aimedDoor e tools/infra.py (cab_leaf_left e cab_leaf_right).

**Próxima implementação** — A frente térmica continua pendente em feature/pg25. Atualizar a branch com develop antes de implementar misturador e torre em V, preservando tanques antigos. As prioridades P4–P6 e as demais pendências abaixo continuam abertas.

## LIV-30 • Livro visual e prévia V8

Após UI-17 o usuário esclareceu que a torre produtora foi substituída no projeto. TER-10 a TER-13 continuam valendo. Preservamos IDs de mundo. Os nomes distinguem a produção antiga do desenho futuro. O livro ganhou uma prévia independente. As decisões de vazão, perda e topologia não mudaram. Referência examinada no JAR local SQ-Nuclear 0.99.9.5, pelas estruturas de navegação, miniaturas, busca e montagem. Não foi feita comparação simultânea em dois clientes. [Evidência](evidencias/livro/testes.txt).

## UI-17 • Padrão térmico V8 em desenvolvimento

O desmineralizador, o misturador e a torre compartilham tanques graduados, FE âmbar, modos, botão de energia e gráfico dos últimos 48 segundos de tela aberta. O gráfico registra mB/s por amostra. O número abaixo de cada ingrediente agora é o estoque. Passe o mouse para consultar o custo. O botão Fluxo da torre continua em leitura. 35 GameTests e três cenas NEXUS_PANEL_TEST aprovados. Capturas em docs/evidencias/hud. Outras famílias de máquinas ainda exigem revisão.

## TER-16 • Painéis após Dev.29, em desenvolvimento

Com a mão vazia, clique no controlador da torre, no desmineralizador ou no misturador. O painel genérico interceptava essa ação. Corrigimos a rota em Device.use e passamos a testar por ela. A barra indica a fração do próximo lote e a pausa conserva essa fração ao salvar. Na primeira revisão, os ícones mostravam estoque e custo juntos. UI-17 substitui essa indicação. Os 35 GameTests passaram, incluindo thermalModes. NEXUS_PANEL_TEST passou nos três painéis ativos, verificou os limites de acesso, a torre formada e a sincronização. Falta reconexão real com dois clientes. A revisão do livro está registrada em LIV-30. A main continua na Dev.29.

A [retomada](../RETOMADA.md) informa a versão executável. Os registros até Dev.28 conservam a época em que foram escritos. Decisões posteriores prevalecem sobre propostas. Datas sem evidência individual continuam relativas.

## Mudanças de 31/12/2026 após ESC-11

| ID | Motivo e decisão | Evidência e estado |
|---|---|---|
| TER-14 | Preservar mundos atuais durante a transição. Separar produção existente da leitura quente → morno → frio. Sem mistura térmica fictícia. | ThermalProcess, ThermalMenu, ThermalScreen. Dev.29. Dutos e migração pendentes |
| TER-15 | Usuário pediu pausa, Auto e quatro limites. Implementação soma quartos de lote a cada segundo para evitar arredondar taxas pequenas a zero. Auto tem o mesmo teto de 100%. | NexusTests, [servidor](evidencias/29/final29.txt). Autonomia elétrica atual de cerca de 30 segundos, conforme TER-21 |
| LIV-29 | Interfaces antes do livro. Acrescentar instruções de operação aos exemplos das três máquinas. | GuideScreen e TerminalSmoke, [cliente](evidencias/29/final-client.txt). Testada navegação da torre. Demais peças precisam de revisão |
| ESC-12 | Usuário pediu menos arquivos e continuidade sem chat. Incorporar prioridades na retomada, decisões e versões aqui, guias no manual e especificações em engenharia. Preservar pedido original e histórico 06. | Git local iniciado em cfc2d67. Revogadas orientações antigas de manter um arquivo por etapa |
| ESC-13 | Usuário solicitou Git e Graphify. Manter código sob controle de versão local e separar indexação externa. | Estado da conexão na retomada. Conferir SHA antes de usar o grafo |

## ESC-14 • Separação de produção após publicar a Dev.29

O usuário reservou main para versões jogáveis completas, evitando expor alterações parciais como produção. A base pública é c2dccc4. A implementação usa develop para integração e feature/interfaces, feature/livro e feature/pg25 para frentes isoladas. Verificar com git ls-remote --heads origin. Próxima ação em feature/interfaces. As regras e critérios estão na [retomada](../RETOMADA.md). A integração foi confirmada em ESC-15.

## ESC-15 • Graphify após separar as branches

O usuário conectou o Nexus. O conector confirmou o índice pronto e localizou ThermalScreen em src/main/java/dev/nexusstorage/ThermalScreen.java, linha 8, no commit c2dccc4 da main. O espaço também contém outro projeto. Filtrar por eliesiojr/Projeto-Nexus e verificar as diferenças locais antes de usar o grafo. A indexação de branches de trabalho não foi confirmada.

## Referência anterior à Dev.29

[RASTREABILIDADE](#ref-docs-rastreabilidade) · [DECISOES](#ref-docs-decisoes) · [CHANGELOG](#ref--changelog) · [AUDITORIA-CORRECOES](#ref-docs-auditoria-correcoes) · [RESULTADOS](#ref-28-resultados)


<a id="ref-docs-rastreabilidade"></a>

## Como ler as datas e os estados

As mensagens disponíveis não têm data individual verificável. Cada entrada usa a ordem das decisões e uma versão, documento ou artefato como marco. Os horários de gravação abaixo, em UTC−03:00, datam arquivos e podem refletir cópias ou regenerações. A pasta consultada não contém histórico Git local.

**Decidido** indica pedido ou aprovação do usuário. **Em jogo** indica comportamento encontrado na versão citada. **Parcial** indica implementação com limites ou cobertura incompleta. **Proposto** indica escolha do assistente ou parâmetro em estudo. **Substituído** indica uma etapa histórica. A combinação «decidido, pendente» indica compromisso de projeto que ainda precisa de implementação.

## Linha do tempo verificável

| Marco | Evidência | Desenvolvimento |
|---|---|---|
| Concepção, antes das alfas | Documentos de arquitetura e persistência gravados em 28/12/2026 | Padrões do AE2 em lote evoluíram para um mod independente para ATM10 |
| Dev.1–4 | Histórico e documentos de 28/12 | Núcleo de regras, SSDs, controlador, Mini Rack, dispositivos e primeiros modelos e manual |
| Dev.5–11 | Documentos de terminal e compatibilidade, parte registrada em 29/12 | JEI/EMI, revisão dos terminais, filtros, processamento, símbolos, energia |
| Dev.12–23 | Relatórios entre 29 e 30/12. JAR Dev.23 de 30/12 às 13:19 | Desempenho, infraestrutura, GPU, rotas, filas, reservas e gabinete visual unificado |
| Dev.24 | JAR de 30/12 às 18:02 | Cadeia de fabricação de PG25 e refrigeração modular externa |
| Dev.25 | JAR de 30/12 às 18:24 | P1 a P3 em alfa, com testes de máquinas e interfaces |
| Dev.26 | JAR de 30/12 às 23:11 | Correções do documento original, unificação dos Drives e FE entre faces |
| Dev.27 | JAR de 31/12 às 11:28 | Provedor fino, torre, manual, início de P4 a P6 |
| Torre em V, V1–V7 | Imagens de 31/12 entre 11:41 e 12:11 | Geometria escalável, reforços, dutos, marca, interfaces e controles em prévias |
| Dev.28 | JAR de 31/12 às 12:14 | Sete comparações no livro de autocraft |
| Rede térmica C | Prévia B às 12:25, C às 12:26, cena às 12:28 de 31/12 | B foi decisão preliminar. C prevaleceu após o usuário ler a terceira opção |
| PG25 V8 | Interface às 12:32, modelo do misturador às 12:34 de 31/12 | Fabricação separada. Torre passa a resfriar quente → morno → frio |
| Confirmação atual | Mensagem posterior à V8 sobre o retorno e a perda | Reter perda de 40% durante circulação para demandar reposição contínua |

[Histórico de versões](RASTREABILIDADE.md#ref--changelog) · [Arquivos verificados](../releases/SHA256SUMS.txt) · [Retomada](../RETOMADA.md#ref--retomada)

## Escopo e identidade

| ID | Decisão e marco | Mudança e circunstância | Situação |
|---|---|---|---|
| ESC-01 | Na concepção, criar padrões do AE2 em lote com seleção individual em abas | A ideia cresceu para um mod independente com armazenamento, canais, servidores e refrigeração. A gravação em cadeia foi removida mais tarde | Decidido. Autocraft inicial |
| ESC-02 | Minecraft Java 1.21.1, NeoForge e Java 21, voltado ao ATM10 | AE2, AdvancedAE, ExtendedAE, MEGA Cells e Applied Mekanistics definem a referência funcional | Equivalência integral é meta. [Arquitetura](ENGENHARIA.md#ref-docs-arquitetura-tecnica) |
| ESC-03 | Excluir armazenamento espacial e troca automática de ferramentas | Formation Plane e Annihilation Plane permaneceram. As alfas da Dev.27 cobrem blocos simples | Decidido e parcial. [Prioridades](../RETOMADA.md#ref-docs-prioridades) |
| ESC-04 | Referência estética de SQ-Nuclear e hardware real | Estudos brilhantes ou caricatos foram rejeitados. Manter aço escuro, poucos LEDs, profundidade, máquinas reconhecíveis pela forma e modelos próprios | Decidido. Modelos |
| ESC-05 | CPU selecionada no primeiro estudo. GPU redesenhada a partir da placa enterprise | Duas placas longas, ventiladores pequenos em cima e frente aberta para expor o conjunto. Bandejas, fontes, fãs, chiller e conexões grandes receberam críticas | Direção estética decidida. Acabamento por peça em revisão. Design |
| ESC-06 | Manual no jogo, aba criativa, capítulos de progressão, receitas, animações, diagramas e glossário | Markdown com imagens vinculadas durante o desenvolvimento. PDF ilustrado quando solicitado. Centralizar versões e decisões na pasta Nexus | Vigente. Manual · [Regra permanente](../AGENTS.md) |
| ESC-07 | Priorizar P1 autocraft, P2 provedores, P3 terminais, P4 equivalência, P5 progressão e P6 estabilidade | A autorização posterior abriu P4 a P6. Dev.27 iniciou as três. O pedido de instalar mods no perfil CurseForge Teste foi cancelado | Trabalho em ambientes isolados. [Lista mestra](../RETOMADA.md#ref-docs-prioridades) |

## Rede, energia e armazenamento

| ID | Decisão e marco | Mudança e circunstância | Situação |
|---|---|---|---|
| RED-01 | Canais limitados por CPU, NIC e cabo. Consumo por aparelho fixo | Placa de eficiência descartada. Equipamentos melhores ganham capacidade e velocidade. Evitar fontes de canais em série | Decidido. [Arquitetura](ENGENHARIA.md#ref-docs-arquitetura-tecnica) |
| RED-02 | Backbone exclusivo avaliado e simplificado | Portas LINK integradas e fibra existente. Um tipo de switch DATA, até 512 canais por entrada, sem cascata. Quatro racks de 2.048 por LINK dão 8.192 teóricos sujeitos às rotas | Em jogo com limites. Infraestrutura |
| RED-03 | Cabos finos, pintáveis, suportes no chão e na parede | Modelos anteriores pareciam grossos. Diferenciar tiers por geometria e alinhar dispositivos compactos às faces | Parcial. Modelos · [Auditoria](RASTREABILIDADE.md#ref-docs-auditoria-correcoes) |
| RED-04 | Retirar contagem de canais do terminal geral | Analisador e cabos inteligentes exibem consumo no local | Em jogo desde Dev.11. Terminais |
| ENE-01 | Energia pelos cabos com cartão e quatro tiers na escala Mekanism | Na Dev.11 cartões no trajeto. Na Dev.26 rota entre bateria e máquina com cartão nas duas faces. O método legado de alimentação do controlador permanece documentado | Em jogo. Taxas da rota entre faces de 3.200, 51.200, 409.600 e 3.276.800 FE/t. Dev.26 |
| ENE-02 | Cartão de energia nas pontas que conectam às máquinas | Inclui importador de entrada, exportador, armazenamento externo e provedores. O fornecimento depende de extração e inserção na face. Geradores que apenas empurram precisam de bateria intermediária | Parcial por máquina. Dev.26 |
| SSD-01 | SSD removível conserva conteúdo. Componentes personalizados identificam variantes | Limitar tipos para controlar custo. Contabilidade de oito unidades por byte de carga, além do custo por tipo | Em jogo. [Política](../core/src/main/java/dev/nexusstorage/core/DiskPolicy.java) |
| SSD-02 | 1G foi avaliado. Usuário encerrou progressão em 256M | Regra jogável de 63 tipos até 64K, 127 de 256K a 4M e 255 de 16M a 256M. A classificação de 64K foi escolha de implementação | Em jogo. [Decisões](RASTREABILIDADE.md#ref-docs-decisoes) |
| SSD-03 | Três núcleos do nível anterior por núcleo novo | Mantido para que 256M seja fim de jogo e motive fazendas e automação | Decidido, medir curva em partida. Dev.27 |
| SSD-04 | Transferência simples entre SSDs | Painel do Drive com prévia e confirmação. Excedente preservado na origem. Disco vazio pode ser desmontado | Em jogo. Alfa |
| SSD-05 | Drive, Storage Server e Storage Shelf confundiam o jogador | Dev.26 unificou em Drive avulso ou modular de oito baias. Identificadores antigos preservados. Dev.27 corrigiu receita de conversão sobrescrita | Em jogo. Migração real pendente. Correções |
| SSD-06 | Acesso a baús externos e filtros para cada meio | Versão híbrida apareceu em Dev.8. Em Dev.9 saíram SSDs separados para fluido e químico, com retirada legada para migração. Balde comum ou tanque compatível para coleta | Em jogo e parcial por integração. Dev.9 |
| SSD-07 | Partição e prioridade de armazenamento | Dev.27 trouxe partição de uma variante com componentes e prioridade por Drive | Alfa. Dev.27 |

## Terminais, padrões e autocraft

| ID | Decisão e marco | Mudança e circunstância | Situação |
|---|---|---|---|
| UI-01 | Primeiras telas tinham catálogo, histórico, atualização e revisão | Usuário pediu fluxo direto. Saíram o catálogo, o botão Atualizar, a aba Histórico e a revisão obrigatória do pedido. Ícones usam aparência nativa | Dev.5–11. Comparativo |
| UI-02 | Terminais integrados, com Craft e Padrões separados | Grade de bancada, gestos, X para limpar, temas claro e escuro, opções laterais iconográficas, tamanho de grade adaptável e versão de face | Alfa jogável. Dev.7 · Dev.25 |
| UI-03 | Abrir o padrão do ingrediente e editar no provedor sem ir à máquina | O exemplo do núcleo 64K e seu 16K motivou navegação. A cadeia automática saiu por receitas alternativas como madeira por essência | Decidido e parcial. Autocraft inicial |
| UI-04 | Transferência pelo botão do JEI/EMI dentro da tela aberta | Substituiu importação separada. Padrões em branco disponíveis no slot, rede ou inventário. Padrão codificado com identificação por Shift, ícone nativo e sem brilho encantado | Perfis de cliente testados na Dev.25. Evidências |
| UI-05 | Lista de máquinas, agrupamento de padrões e expansão do provedor | Shift congela atualização da organização enquanto se interage. Tamanho da grade ajustável conforme espaço | Alfa. Terminais |
| UI-06 | Filtros com amostras, rolagem, nove posições básicas e cartões | Quatro vagas compartilhadas. Capacidade até 81 posições. Aceleração de barramento até 96 itens por operação no limite atual | Em jogo. Cartões |
| UI-07 | Interface do gerador e terminais portáteis | Dev.11 implementou gerador. P3 acrescentou alcance, amplificação, acesso interdimensional e monitoramento | Parcial. Dev.11 · [P3](../RETOMADA.md#ref-docs-prioridades) |
| PAT-01 | Bancada e processamento industrial em modos próprios | Provedor avançado recebe face por ingrediente, seleção de slot, faces visíveis, retorno de produtos e subprodutos, bloqueio, rodízio, capacidade e aceleração | Alfa. Depende de acesso exposto pela máquina. Dev.25 |
| PAT-02 | Químico e fluido podem ser enviados pelo pedido quando declarados | Máquina dedicada pode receber insumo de fora e usar padrão com itens apenas. Entrega parcial registra posição e quantidade entregue. Validação com infusora real nos dois modos | Em jogo em alfa. Testes Dev.27 |
| PAT-03 | Provedor bloco e fino precisam encostar na máquina | Só a versão de face ganhou tomada traseira única. Bloco mantém vários alvos. Dev.27 introduziu conexão com trilhas e contatos e ajuste a recuos | Em jogo com limites de geometria. Captura |
| PAT-04 | Comparação de velocidade com ExtendedAE | Usuário pediu equivalência com o Extended e estabilidade. Teto teórico atual do Nexus é até 12 operações de bancada/s por rack VI com equipamento suficiente. Equivalência de vazão segue em aberto | Meta sujeita a medições. Desempenho · [Guia](MANUAL.md#ref-docs-guia-autocraft) |
| FAB-01 | Mini Rack 6U com servidor Basic como início | Mais tarde surgiram racks mistos, GPUs para vias, RAM para etapas e bandeja como fila separada. Dev.28 documenta 256 a 1.536 etapas, 1 a 6 vias e até 64 execuções finais por pedido | Em jogo. [Guia](MANUAL.md#ref-docs-guia-autocraft) |
| FAB-02 | Pedido de 100 mil itens revelou diferença entre etapas e memória temporária | Na Dev.28, um pedido cabe pelo limite de execuções, dependências, etapas, recursos e espaço de saída. A nova proposta reserva capacidade de trabalho por volume do pedido. Fórmula de reserva e execução em lotes ainda precisam de decisão | Proposto. [Guia vigente](MANUAL.md#ref-docs-guia-autocraft) |
| FAB-03 | Usuário decidiu manter GB e mostrar a capacidade em itens | Proposta de 1 GB para 1.024 itens e indicadores em tooltip, rack e monitoramento. Fluidos e químicos precisam de medidas próprias, por decisão do usuário | Decidido quanto às medidas. Valores em avaliação |
| FAB-04 | Proposta de RAM única com três limites independentes por GB | Proposta inicial de 1.024.000 mB por GB para ambos foi seguida por sugestão de 128.000 mB para fluidos e 64.000 mB para químicos. Recursos fornecidos externamente e omitidos do padrão não ocupariam aquela reserva | Proposto. Sem implementação ou aprovação numérica explícita |
| FAB-05 | Usuário quer ampliar RAM sem outro executor obrigatório | Bandejas de memória e GPU, gabinete dedicado à expansão via LINK, sem NIC se só compartilha recursos. Dados de pedidos persistidos fora da RAM para remoção e retomada seguras | Arquitetura proposta, fronteiras de compartilhamento a validar. [Gabinetes](ENGENHARIA.md#ref-docs-gabinete-modular) |
| FAB-06 | Dev.28 acrescentou “Comparar níveis” ao livro a pedido do usuário | Sete páginas. Exemplo de 64 gravetos ocupa 16 etapas com tábuas e 24 com troncos. GPU V já atinge o teto da VI com CPU VI | Em jogo e navegação testada. Balanceamento da GPU VI pendente. [Resultados](RASTREABILIDADE.md#ref-28-resultados) |

## Gabinetes e progressão física

| ID | Decisão e marco | Mudança e circunstância | Situação |
|---|---|---|---|
| GAB-01 | Cogitados servidores separados de armazenamento e processamento | Usuário escolheu gabinete híbrido configurável. Bandejas e SSDs visíveis, vazios recuados, porta de vidro e moldura única sem divisões marcadas | Dev.21–23. Gabinetes |
| GAB-02 | Gabinete válido 2×2 ou 2×3, Mini Rack separado | Rack completo fornece canais e substitui controlador compacto. Dev.26 unificou o Drive. Dev.27 ajustou fechamento pelo vidro e painel de calor | Em jogo. Dev.27 |
| GAB-03 | Retirar NIC e fontes das posições frontais, aprovação explícita após discutir slots fixos | Uma NIC e dois compartimentos de fonte atrás. Quatro ou seis posições frontais para CPU, RAM, GPU e Drive. Link e FE pela base no protótipo compacto são proposta de layout | Decidido e pendente de integração. Soma das fontes e LINK/FE na base do compacto confirmados em GAB-04. [Gabinete](ENGENHARIA.md#ref-docs-gabinete-modular) |
| PRO-01 | Últimos tiers exigem componentes especiais e máquina própria | Prensa Dev.27 com placa gravada e chip ressonante. Custos experimentais e proporção 3:1 mantida nos núcleos | Alfa. Dev.27 |
| PRO-02 | Minério raro cultivável, Miner coleta fragmentos e só ferramenta Nexus move a matriz | Matriz do End, cristais e extrator na Dev.27. Proteção contra pistão e caixa de papelão | Crescimento induzido testado. Miner e geração natural pendentes. Resultados |

## Refrigeração • decisões e revisões

| ID | Decisão e marco | Mudança e circunstância | Situação |
|---|---|---|---|
| TER-01 | Refrigeração externa, modular e compartilhada pelos racks vizinhos | Solicitação inicial de uma entrada por multibloco, aumento de calor por proximidade. Implementação soma 15% por outro rack da fileira até 75%. Água comum passa por desmineralização | Em jogo desde Dev.24. [Linha térmica](ENGENHARIA.md#ref-docs-termica) |
| TER-02 | Refrigerante líquido em mB, inspirado em PG25 | Ideia de cargas substituída por máquina de desmineralizar, misturador de concentrado e torre modular que mistura. Receita jogável de 750 mB + 250 mB e 4.000 FE por 1.000 mB | Em jogo na Dev.28. Separação futura em TER-10. [Linha térmica](ENGENHARIA.md#ref-docs-termica) |
| TER-03 | Torre jogável 3×3 oca de 2 a 6 alturas | Dev.27 adicionou base, lamelas e ventilação. Usuário pediu perfil em V, base vazada e máquina única. Passou por 3×2, 3×3 ou 3×4 sem fechar a interpretação antes de escolher máximo 5×9×8 | Máximo decidido para o projeto futuro. Modelo inicial |
| TER-04 | V1 a V4, 31/12, de 11:41 a 11:50 | V1 com três escalas. V2 reforçou pés trapezoidais e três painéis de três blocos por lateral. V3 ligou portas ao corpo com dutos inferiores. V4 afastou dutos dos pés e adicionou marca Nexus | Prévia externa. V2 · V3 · V4 |
| TER-05 | V5 e V6, 31/12, de 11:53 a 11:59 | Quatro conexões de fabricação, em 2×2 na menor. Terminal a cerca de dois blocos nas maiores. Três variantes. V6 estendeu juntas e parafusos às chapas lisas | Modelo de produção anterior. Reaproveitar estética e trajetos, revisar portas da nova função. Traseiras |
| TER-06 | Interface moderna com energia vertical, indicação de processo e temas | Controles exclusivos de teste ficaram no simulador. Usuário pediu liga/desliga e Automático, 25%, 50%, 75%, 100%. V7 ensaiou os controles | Decidido. [V7 e testes](ENGENHARIA.md#ref-rev7-leia-me) |
| TER-07 | Autonomia de produção de cerca de 3 minutos no máximo | 32.000 FE durariam só 8 s na menor da proposta de mistura. A V5 testou 720.000 FE, equivalentes a 180 s na menor a plena carga, 60 s na intermediária e cerca de 26 s na maior | Meta histórica de autonomia elétrica, substituída por cerca de 30 segundos em TER-21. Recalcular energia após transferência de função. V5 |
| TER-08 | Usuário aceitou maior produzir 7× a menor e pediu quatro clusters no último tier consumindo 90% | Corrigida confusão entre quatro racks e quatro clusters. Quatro clusters completos são 16 racks. Proposta nominal de 7.000 mB/s fabricados e 6.300 mB/s repostos em carga máxima. Com perda de 40%, a vazão de referência deve ser 15.750 mB/s | Metas aprovadas, implementação pendente. Dimensionamento |
| TER-09 | Duto simples em série, opção B, escolhido preliminarmente | Usuário leu depois a C e a aprovou. Um duto duplo prolongado entre gabinetes, ida e retorno independentes, ramais térmicos paralelos e sem retorno externo exclusivo do último rack | C vigente. [Circuito](visual/gabinete-c/circuito.png) |
| TER-10 | Inicialmente a torre fabricava e outra central resfriava | Usuário pediu inversão compatível com o aspecto industrial da torre. Desde V8, misturador separado fabrica morno, torre em V recircula e resfria. A antiga cena torre + central serve como histórico da topologia e dos encaixes | Decidido, fora do jogo. [V8](ENGENHARIA.md#ref-rev8-leia-me) |
| TER-11 | Direção explícita quente → morno → frio | Corrigida interpretação de que a junção de quente e morno geraria frio. O radiador retira calor na primeira etapa e o compressor na segunda. Reposição entra no estágio morno | Decidido. Temperaturas de 65, 25 e 5 °C são proposta de jogo. [Simulador](visual/torre-v/rev8/PG25.html) |
| TER-12 | Usuário reiterou a necessidade de perda para manter fabricação de PG25 | Fluido que sai dos racks retorna aquecido na via laranja. Morno é o estágio interno após a primeira retirada de calor. Mantida perda de 40% sobre o volume que efetivamente circulou, uma vez no circuito. Volumes em espera não sofrem essa perda | Decisão atual. Calibração, curva de carga e recuperação após falta pendentes |
| TER-13 | Misturador novo com dois reservatórios e agitador | Modelo 3×2×2, água e concentrado em portas distintas, FE e saída morna. Conservar a receita da versão anterior como ponto de partida | Proposto. [Prévia](visual/torre-v/rev8/misturador.png) |

### Saldo da perda na configuração de referência

| Local | Vazão média em 20 TPS | Destino |
|---|---:|---|
| Saída fria da torre | 15.750 mB/s | Duto de ida e 16 racks sob carga de referência |
| Perda no circuito | 6.300 mB/s | Volume a repor |
| Retorno aquecido | 9.450 mB/s | Via de retorno e primeira etapa da torre |
| Saída da primeira etapa | 9.450 mB/s | Tanque morno |
| Misturador | 6.300 mB/s | Reposição no tanque morno |
| Entrada da segunda etapa | 15.750 mB/s | Compressor e tanque frio |

A soma no tanque morno junta volumes que já estão no mesmo estágio. O compressor retira calor para produzir o fluxo frio. Para ocupar 90% das duas máquinas no cenário de referência, as capacidades nominais propostas são 7.000 mB/s de fabricação e 17.500 mB/s de resfriamento. Os 700 mB/s de folga na fabricação representam 10% da capacidade nominal. A perda deve acompanhar a vazão efetiva para evitar gasto com racks parados e perdas repetidas a cada gabinete. A implementação deve conservar volume durante quebra e reconexão do retorno, respeitar falta de espaço e evitar saldo negativo. O simulador V8 ensaiou a sequência e o balanço por 180 s. O consumo energético e o layout final dos módulos ainda exigem testes no jogo.


## Testes, incidentes e limites conhecidos

| ID | Origem | Decisão ou correção | Evidência e lacuna |
|---|---|---|---|
| QA-01 | Pedido de comparar Nexus e AE2 com as mesmas entradas, receitas complexas e velocidade | Testes em redes separadas, mesmo servidor, conservação de resultados, tempo por operação e carga. Processamento inclui tanques Mekanism e rotas por face | Relatórios de compatibilidade e desempenho. Os números medidos não representam automaticamente o ATM10. Compatibilidade · Desempenho |
| QA-02 | Pedido ampliado de integração | Investigar Mekanism, Powah, Flux Networks, Industrial Foregoing, Create, Thermal Series, Productive Bees, Mystical Agriculture, Functional Storage, Sophisticated Storage, Extended Industrialization, GregTech e SQ-Nuclear conforme disponibilidade. Havia também JEI, EMI e máquinas com entradas e saídas múltiplas | Disponibilidade, cenário parcial e aprovação devem ser registrados por mod. Relatório Dev.27 |
| QA-03 | Dev.24–26 | Registrar 22 casos obrigatórios na Dev.24. Na Dev.25, 26 básicos, 55 ampliados e clientes JEI com Mekanism e EMI em sessões separadas. Dev.26 acrescentou unificação, rota FE e correções do documento original | Dev.24 · Dev.25 · Dev.26 |
| QA-04 | Dev.27 | 33 testes básicos e 63 ampliados. GregTech teve dispensa interna pela caixa de bronze ausente. Receita externa de Productive Bees e conflito de mixins tiveram avisos. Cliente validou planos, recipientes, torre, encaixes e manual em cenários controlados | Resultados Dev.27 |
| QA-05 | Correções transversais da Dev.27 | Gerador sobrescrevia receitas de conversão e modelo da torre, campo de painel tinha índice reaproveitado e captura cortava o topo. Ajustes registrados e repetição de testes | [Auditoria](RASTREABILIDADE.md#ref-docs-auditoria-correcoes) · Resultados |
| QA-06 | Ensaio de torre em V anterior à Dev.28 publicada | O teste de tampa ainda esperava o estado antigo. Ensaio de base fixa revertido após pedido de avaliar primeiro o modelo. A Dev.28 publicada usa a versão de jogo da Dev.27 com páginas comparativas no manual | 33 testes básicos e sete páginas navegadas. [Resultados Dev.28](RASTREABILIDADE.md#ref-28-resultados) |
| QA-07 | Proteção de recursos | Validar identidade do SSD, retiradas concorrentes, ejetar durante trabalho, retorno de pedido, chunks, perda de mods, migração e corrupção. Arquivo anterior ajuda recuperação, com restauração integral de mundo para evitar desalinhamento | Casos controlados e 43.200 ciclos acelerados. Queda real durante transferência, múltiplos clientes, migração e operação por horas em aberto. [Persistência](ENGENHARIA.md#ref-docs-persistencia-e-integridade) · [P6](../RETOMADA.md#ref-docs-prioridades) |
| QA-08 | V7 e V8 | Simulador V7 ensaiou limites manuais e automático. V8 separou estados e validou conversão em dois passos, parada e conservação por 180 segundos simulados | Protótipo HTML. [V7](ENGENHARIA.md#ref-rev7-leia-me) · [V8](ENGENHARIA.md#ref-rev8-leia-me) |
| QA-09 | Revisão integral solicitada no arquivo original | Painéis próprios para todas as máquinas, exemplos por item, atalhos G em telas de terceiros, encaixes de cabos e rack em todas orientações ficam sob auditoria contínua | [Pedido original](correcoes-original.md) · [Auditoria item a item](RASTREABILIDADE.md#ref-docs-auditoria-correcoes) |

## Quadro de retomada e critérios de aceite

| Dependência | O que já está decidido | O que falta fechar |
|---|---|---|
| Linha de PG25 | Separar fabricação e resfriamento. Usar quente → morno → frio com reposição no morno | Validar modelo do misturador, posições dos bocais e o uso das variantes. Mapear IDs, tanques e inventários antigos para migração |
| Recirculação | Duto duplo, retorno aquecido e ramais em paralelo, perda de 40% uma vez | Ensaiar retorno interrompido, carga parcial, circuito vazio, desligamento, chunk ausente, reposição limitada e persistência. Definir seções e capacidade térmica |
| Potência da torre | Liga/desliga, modo automático e quatro percentuais. Autonomia exclusivamente elétrica desejada de cerca de 30 segundos (TER-21) | Medir FE por estágio, vazão simultânea e reserva que respeite a autonomia. Validar retomada e histerese do automático |
| Gabinete | NIC e duas fontes no fundo, bandejas frontais modulares, manter vidro e profundidade | Definir comportamento da segunda fonte, regra de montagem, layout compacto e migração de componentes físicos |
| Memória de fabricação | Manter GB e exibir capacidade com medidas próprias para itens, fluidos e químicos | Aprovar taxas, decidir pico de ocupação versus reserva total, limite de tipos, lotes, armazenamento intermediário e evento de remoção de RAM |
| Processamento | Servidor coordena, Fabricator executa. Aceleração deve ser estável | Resolver sobreposição GPU V/VI, 64 execuções finais e comparativo com ExtendedAE sob a mesma carga |
| Provedores e interface | Comandos diretos, quatro abas, padrões em separado, JEI/EMI e retorno configurável | Cobrir mais máquinas reais, todos os layouts de face, resultado por slot, produtos e subprodutos e usuário simultâneo |
| Progressão e estabilidade | P4 a P6 em execução | Estabilizar planos, sub-redes, emissor, estoque, permissões, prensa, minério e cartas. Repetir teste completo e documentar cenário reprovado ou dispensado |
| Manual | Explicar função, montagem, receita, interação e diagnóstico de cada peça | Atualizar o conteúdo no jogo quando a mecânica mudar. Preservar versão e exemplo de uso no índice |

## Como registrar a próxima mudança

1. Cite o ID existente ou acrescente um novo com tema claro.
2. Registre a data verificável, quem decidiu, a regra anterior, a nova e a circunstância. Para marcos estimados, escreva a versão ou a ordem da conversa.
3. Indique o escopo implementado e a versão testada. Associe um caminho de código, um registro de teste ou uma captura. Para uma proposta, registre o que precisa de aceite.
4. Se uma regra for substituída, vincule a sucessora e preserve o histórico. Atualize o resumo vigente em RETOMADA.md e os documentos temáticos.
5. Marque a próxima ação concreta e verifique os links. Guarde o original do usuário e preserve artefatos de versões anteriores.

### Modelo para novas entradas

| ID | Data ou marco | Solicitante e decisão | Regra anterior e motivo da alteração | Estado e versão | Evidência | Próxima ação |
|---|---|---|---|---|---|---|
| Tema-NN | Data local verificada ou versão | Pedido, aprovação ou proposta | Alteração e causa | Decidido, em jogo, parcial, proposto, substituído ou pendente | Caminho local | Cenário de aceite |

A referência original de correções está preservada. Para continuar, consulte primeiro [retomada](../RETOMADA.md#ref--retomada), [decisões vigentes](RASTREABILIDADE.md#ref-docs-decisoes) e [prioridades](../RETOMADA.md#ref-docs-prioridades).

## Ordem da retomada

**ESC-08** • O usuário determinou interfaces primeiro e livro depois. A confirmação veio após a rodada do controlador térmico, com 34 GameTests aprovados. Priorizar a interface da torre e registrar comportamento observado antes de atualizá-lo no livro. [Evidência](ENGENHARIA.md#ref-docs-pg25-nucleo).

**ESC-09** • O usuário pediu a organização da pasta e a retirada de duplicatas e itens inúteis (31/12/2026). Os arquivos retirados foram para uma pasta temporária e, com autorização do usuário, excluídos de vez, junto com a cópia dos textos anteriores. A pasta releases mantém Dev.27 e Dev.28. Estado: concluído.

**ESC-10** • O usuário pediu para deixar só o principal (31/12/2026), para reduzir arquivos de busca. Documentos, imagens, evidências e geradores antigos saíram da pasta; cópia em ../Nexus-backup-2026-12-31.zip. Referências antigas viraram texto simples. Estado: concluído.

**ESC-11** • A pedido do usuário, a especificação e o guia da edição 06 voltaram para docs (31/12/2026). Links para arquivos removidos viraram texto. Estado: concluído.


<a id="ref-docs-decisoes"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# Contexto, objetivo e decisões



**Ordem de retomada aprovada** • Interfaces primeiro, livro depois. Começar pela tela da torre baseada na V8. Mostrar quente, morno e frio, energia lateral, liga/desliga e seletor de vazão. Usar o [controlador persistente](ENGENHARIA.md#ref-docs-pg25-nucleo) para planejar os dados da tela. Os 34 GameTests passaram. Fluxo novo no mundo ainda depende de portas e dutos.

[Histórico rastreável](RASTREABILIDADE.md#ref-docs-rastreabilidade) • Decisões, mudanças e evidências por assunto. TER-12 confirma a perda de 40% do volume circulado e a reposição no estágio morno. O retorno pelo duto continua aquecido.

[V8 • Misturador e torre](ENGENHARIA.md#ref-rev8-leia-me) • O novo misturador fabrica PG25 morno. A torre resfria em série, quente → morno → frio. Substitui a função anterior nos planos. Dev.28 não alterada.

A torre em V ficou responsável pela sequência quente → morno → frio. Misturador separado fornece PG25 morno ao estágio central. A antiga tela de mistura não representa mais a torre futura. Os parâmetros do simulador são experimentais.

[Circuito C aprovado](visual/gabinete-c/circuito.png) • Duto duplo, sequência física e ramais paralelos. Retorno integrado em cada trecho. Substitui a escolha preliminar B. [Gabinetes](ENGENHARIA.md#ref-docs-gabinete-modular). Integração futura.

[Gabinete modular](ENGENHARIA.md#ref-docs-gabinete-modular) • Uma NIC e duas fontes na traseira, quatro ou seis posições livres para bandejas frontais. Decisão aprovada. Migração e integração pendentes.

Dev.28 • O usuário pediu exemplos de dimensionamento no livro e no [guia](MANUAL.md#ref-docs-guia-autocraft). Comparar níveis mostra os limites de cada peça e o uso de cartões no provedor. [Evidências](RASTREABILIDADE.md#ref-28-resultados). Mantido o balanceamento atual.

[Interface PG25 V7](ENGENHARIA.md#ref-rev7-leia-me) • Liga/desliga e modos automático, 25%, 50%, 75% e 100% solicitados. Meta de 10.000 mB proposta no protótipo. Integração pendente.

Usuário solicitou acabamento de chapa metálica também nos painéis lisos. V6 estende as juntas e parafusos à traseira e à base. Aguardar aprovação. O [guia de autocraft](MANUAL.md#ref-docs-guia-autocraft) descreve o código vigente, inclusive a sobreposição das GPUs V e VI no teto de vias.

Estudo V5 da torre PG25 • Meta de 7×, quatro clusters completos com reposição de 90% da produção e perda de 40% do fluxo. Interface e modelos em avaliação. A regra futura substitui a circulação sem perdas apenas após integração.

## Torre V4 • revisão visual para aprovação

O usuário pediu dutos ligados diretamente ao corpo, afastados dos pés, e a marca Nexus. A versão máxima usa um coletor sob as aletas, quatro flanges, tubos suspensos e uma placa frontal com NEXUS em relevo. A tipografia e o X verde são uma proposta. Frente · Encaixes.

## Torre V3 • conexão inferior

O jogador pediu ligação visível entre as quatro tomadas e o corpo da máquina. No modelo máximo há três tubos de fluido e um eletroduto com curvas, colares de identificação e flanges inferiores. Proposta de montagem automática ao formar a torre. Aguardar aprovação e adaptar a outras dimensões antes de integrar. Vista interna.

## Revisão 2 da torre PG25 • aguardando avaliação

Modelo máximo 5×9×8 com quatro linhas de apoio trapezoidal e três painéis de três blocos por lateral. Mínimo solicitado de quatro conexões. Proposta traseira em quatro faces distintas, água desmineralizada, concentrado, FE e saída de PG25. Em largura 3 testar matriz 2×2. Validar alinhamento e isolamento de tubos vizinhos antes da integração. Comparativo · Portas.

## Torre PG25 em V • revisão visual pendente

Máximo solicitado de 5 de largura, 9 de profundidade e 8 de altura. Mínimo proposto 3×2×2. O modelo usa um conjunto de aletas inclinado por lado, ventiladores em duas linhas e controle baixo. Comparativo de escalas. Antes de integrar, definir formação da base com profundidade 2 e rendimento por tamanho. Validar montagem, expansão, desmontagem, acesso aos bocais e migração. O manual deverá explicar cada item, interação, montagem, exemplo e diagnóstico com navegação entre receitas.

## Dev.27 · escopo vigente

O usuário restringiu a tomada traseira única ao provedor fino para que o cabo fique alinhado com o encaixe de dados. O bloco mantém atendimento em vários lados. Conferir captura e testes de face. P4 a P6 autorizadas e iniciadas. Permanecem excluídos armazenamento espacial e troca de ferramentas.

Escolhas experimentais para limitar o risco de duplicação e a complexidade inicial incluem planos para blocos simples, ponte local de estoques sem compartilhar canais, permissão por terminal e uma variante por partição. A geração anterior do arquivo de discos permite investigar danos, mas uma restauração isolada pode duplicar recursos. Custos da prensa, raridade, usos da ferramenta e progressão de materiais aguardam balanceamento. Parâmetros e ensaios.

## Revisão Dev.26 · prevalece sobre regras anteriores

Drive modular único de oito baias, sozinho ou em 2×2 e 2×3. Rack completo substitui controlador compacto. Servidor modular incompleto desliga. Miner pode colher fragmentos, só ferramenta Nexus deve mover a matriz cultivável na P5. Nove filtros básicos. Cartões de fluido e químico para automação e acesso externo. FE entre faces com cartão de entrada e de saída, sem SSD de energia ou cartão em cada cabo. Inclui provedor em bloco e fino e armazenamento externo configurável. Motivos, exemplos e limites.

O Nexus é um mod independente para Minecraft Java 1.21.1, NeoForge 21.1.269 e Java 21. O objetivo é oferecer armazenamento digital, redes e produção automatizada em bases grandes como as do ATM10. AE2, AdvancedAE, ExtendedAE, MEGA Cells e Applied Mekanistics são referências funcionais. O núcleo deve operar sem esses mods. A equivalência total é uma meta. O [roteiro](../RETOMADA.md#ref-docs-prioridades) mede o progresso.

## Regras do jogador

- Um gabinete de até dois blocos de largura por três de altura aceita armazenamento, processamento ou uma combinação. Não forçar o jogador a separar os dois. O módulo superior esquerdo define a estrutura. O servidor dedicado de armazenamento precisa de um controlador de rede.
- Aparência industrial original inspirada em hardware de datacenter e na riqueza de detalhes do SQ-Nuclear. Aço escuro, poucos LEDs, sem brilho exagerado. As máquinas devem ser reconhecíveis pela silhueta. Laterais unificadas, bandejas recuadas e porta de vidro. Mostrar baia vazia quando não houver SSD. GPU com dois aceleradores longos e pequenos ventiladores superiores. Conexões traseiras discretas.
- Cabos finos, pintáveis, com trajetos de piso, teto e parede. Adaptadores compactos para importação, exportação e armazenamento externo. Energia no cabo somente com cartão de energia, quatro níveis e custo crescente. Mostrar canais no analisador e cabos inteligentes, manter o terminal limpo.
- Manter portas LINK, evitar complexidade desnecessária de redes. Uma categoria de switch DATA com 512 canais no máximo. Não permitir expansão infinita em cascata. CPU, NIC e cabo limitam o orçamento. Até quatro servidores de 2.048 canais representam 8.192 teóricos, sujeitos a portas e rotas. Por aparelho o custo de canal é fixo. Sem placa de eficiência. Níveis melhores elevam capacidade e velocidade dentro de limites testados.
- SSDs removíveis preservam conteúdo. Transferência entre dois SSDs pelo painel do Drive. Proteger contra identidade duplicada. Itens com componentes distintos, inclusive equipamentos personalizados, ocupam variantes distintas. Discos de fluidos e químicos separados. Recipiente compatível para retirar recursos.
- Teto em 256M, sem 1G. Na implementação atual, níveis de 1K a 64K têm 63 tipos, 256K a 4M têm 127 e 16M a 256M têm 255. O nível 64K segue a regra inferior por escolha de implementação. Oito unidades por byte de carga mais custo por tipo. Cada núcleo exige três do anterior. Ver [DiskPolicy](../core/src/main/java/dev/nexusstorage/core/DiskPolicy.java).
- Terminais de bloco e de face. Quatro abas de uso principal, temas claro e escuro, atalhos laterais e ícones nativos. Sem aba Histórico, catálogo, atualização manual ou confirmação extra obrigatória do pedido. Grade de bancada com interações do Minecraft. Reduzir descrições e botões redundantes.
- Padrões ficam em aba separada. Escolha manual de receita, navegação até o ingrediente, edição remota do padrão original no provedor e criação explícita de outro. Sem gravação automática em cadeia. Transferir com o botão de receita do JEI ou EMI enquanto o terminal está aberto. Padrões em branco persistentes, sem brilho de encantamento, identificação com Shift. Provedores agrupados por máquina.
- Filtros em grade com amostras e rolagem, melhorias de capacidade e aceleração. Processamento deve aceitar máquina dedicada abastecida externamente ou insumo químico declarado pelo jogador. Preservar saídas e subprodutos. Velocidade de referência dos fabricadores estendidos sujeita a medições de estabilidade.
- Refrigeração externa ao rack. Central modular, tubulação única para gabinetes juntos, água comum proibida na refrigeração, desmineralizador independente obrigatório, concentrado no misturador e PG25 líquido em torre multibloco. Substitui as ideias anteriores de cargas e receita de bancada. Ver [linha térmica](ENGENHARIA.md#ref-docs-termica).
- Armazenamento espacial e troca automática de ferramentas excluídos. Manual do mod deve ensinar progressão, máquinas, receitas, diagramas e glossário. Preferir Markdown durante o desenvolvimento. Guardar ilustrações e catálogos com versão.

## Critérios de integração

Usar AE2 como referência comparativa nos mesmos cenários. Ensaiar Mekanism, JEI, EMI, Powah, Flux Networks, Industrial Foregoing, Create, Thermal Series, Productive Bees, Mystical Agriculture, Functional Storage, Sophisticated Storage, Extended Industrialization, GregTech e SQ-Nuclear quando houver versões compatíveis. Registrar dispensas e versões. Não inferir compatibilidade por presença de arquivos. Testar múltiplas entradas e saídas, redes extensas, TPS e tempo por operação. Priorizar integridade dos itens e estabilidade sobre velocidade.

## Controle de mudança

As regras anteriores descrevem a intenção e algumas escolhas já implementadas. Para saber o que está em execução, use [retomada](../RETOMADA.md#ref--retomada) e [evidências](evidencias). Novas decisões explícitas do usuário substituem propostas anteriores. Preservar documentos antigos como histórico com a respectiva versão.


<a id="ref--changelog"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# Histórico do Nexus



## Organização da pasta (31/12/2026)

Removidas duplicatas, caches e versões antigas; documentos de versões anteriores movidos para docs/historico. Sem mudança de código ou JAR.

## Projeto em andamento (sem novo JAR)

Núcleo PG25 e controlador persistente ([detalhes](ENGENHARIA.md#ref-docs-pg25-nucleo)). Protótipos da torre V1 a V8 ([V8 vigente](ENGENHARIA.md#ref-rev8-leia-me)). [Circuito de dutos C](visual/gabinete-c/circuito.png) e [gabinete modular](ENGENHARIA.md#ref-docs-gabinete-modular) aprovados para implementação.

## Dev.28 alfa • Livro

Sete comparações com exemplos de CPU, RAM, GPU, NIC, fonte, cartões e filas. [Guia](MANUAL.md#ref-docs-guia-autocraft) · [Testes](RASTREABILIDADE.md#ref-28-resultados).

[PG25 V7](ENGENHARIA.md#ref-rev7-leia-me) • Simulador com energia lateral, liga/desliga, automático e quatro limites. Sem integração no jogo.

[Guia do autocraft Dev.27](MANUAL.md#ref-docs-guia-autocraft) e estudo V6 da torre. Chapas com juntas, dobras e fixações nas três variantes. Gerador tools/torre_v6.py. Sem integração no jogo. Revisar o teto de vias da GPU VI antes de alterar o balanceamento.

Prévia V5 • Três variantes, interface simulada, recirculação e progressão. Dev.27 permanece inalterada. Aguardar validação visual antes de integrar.

Torre V4 • Modelo independente 5×9×8 com dutos suspensos e marca frontal. Aguardar avaliação. Gerador tools/torre_v4.py. Dev.27 vigente.

Prévia V3 da torre 5×9×8 • Dutos inferiores no modelo externo, gerador tools/torre_dutos.py. Dev.27 permanece vigente.

Revisão visual 2 da torre • Base reforçada e quatro conexões. Somente proposta externa, gerada por tools/torre_reforcada.py. Aguardar avaliação antes de integrar.

## Estudo visual independente

Torre em V em três escalas, sem alteração na versão distribuída. Prévia.

## Dev.27 alfa

Provedor de face com entrada traseira única e contatos, ajuste de profundidade, fechamento pelo vidro, volumes térmicos, acabamento da torre e exemplos no manual. Correção das receitas de conversão legadas e dos modelos sobrescritos. Primeira implementação de planos, estoque automático, ponte entre sub-redes, emissor, partição, permissões, prensa, cristal do End e cópia anterior dos discos. Guia e validação.

## Dev.26 alfa

Unificação dos Drives, controle por gabinete completo, painel do rack e auxiliares, manual com exemplos, atalho G, conexões de face, provedor fino, cartões dedicados e FE entre máquinas. Guia e restrições de atualização.

## 0.1.0-dev.25-alpha

- Autocraft e provedores. Padrões com componentes personalizados, entradas e saídas mistas por volume, retomada parcial, cache de receitas por planejamento e conclusão segura da etapa já enviada ao cancelar.
- Rotas relativas por recurso, slots de itens, bloqueio, rodízio de máquinas, cartões no provedor e paginação de padrões.
- Terminais. Acesso portátil e interdimensional, amplificadores, controle de altura, congelamento da atualização periódica com Shift, indicação de progresso e de faces.
- Relatório. As versões anteriores são preservadas para referência. Faça backup antes de atualizar e não abra um mundo convertido com versão mais antiga.

## 0.1.0-dev.24-alpha

- Migração para a pasta Nexus do projeto. [Índice](../RETOMADA.md) e lista de prioridades permanentes.
- Água desmineralizada, concentrado e PG25 registrados como fluidos NeoForge. Tanques persistentes, preparo automático com energia e torre modular de dois a seis andares.
- Central externa modular, distribuição térmica compartilhada e aquecimento por densidade. [Montagem](ENGENHARIA.md#ref-docs-termica).
- Corrigida leitura térmica obsoleta após troca de hardware. Atualizado o teste do manual para distinguir receitas de máquina e bancada. 22 testes de servidor e cena do cliente aprovados.

## Dev.12 a Dev.23

- Dev.23 unificou molduras e vidro e sincronizou ocupação das baias. Refrigeração externa atrás, acima ou abaixo.
- Dev.21 e 22 introduziram gabinetes mistos, filas e reservas concorrentes.
- Dev.14 a 19 revisaram componentes, GPU e entregas parciais de processamento.
- Dev.12 e 13 cobriram desempenho, roteamento, energia e infraestrutura. Consulte os relatórios no índice.

## 0.1.0-dev.11-alpha

- Comparativo de interfaces, padrões, diagnóstico e energia.
- Quatro abas. Editor com modos laterais, símbolos próprios, padrões em branco persistentes, miniatura nativa e visualização por Shift.
- Interface do gerador, analisador de canais e módulo inteligente. Quatro cartões de transmissão FE. Para usar um gerador distante, instale cartões em todo o caminho até o controlador.

## 0.1.0-dev.10-alpha

- Cartões, grade de filtros e infusão. Grade com 9 a 81 filtros e quatro espaços compartilhados por capacidade e aceleração.
- Transferência de até 96 itens por operação. Busca circular limitada a nove filtros preenchidos por tentativa.
- Processamento com dose fixa opcional de químico, incluindo o infusor metalúrgico do Mekanism.

## 0.1.0-dev.9-alpha

- SSDs de fluidos e químicos, símbolos e filtros. Cada disco ocupa uma baia física. O reservatório híbrido antigo permite retirada para migração.
- Ícones próprios na barra lateral e texturas dos recursos na lista. O importador e o exportador recebem amostras de itens, fluidos e químicos.

## 0.1.0-dev.8-alpha

- Lista de máquinas, padrões e reservatório híbrido. As configurações receberam ícones de itens do Minecraft.
- Processamento manual de itens, corte de pedra, transformação de ferraria e fornos especializados. Integração química opcional com Mekanism.

## 0.1.0-dev.7-alpha

- Terminal e comparação com AE2. Atalhos laterais contextuais, preferências do cliente, filtro de origem e altura variável.
- Bancada com slots reais, arraste, reposição por SSD e limpeza pelo X. Atualização automática e edição manual de padrões com opção de cópia física.
- Correções de energia na passagem entre ciclos, devolução de amostras usadas no editor e distribuição com o botão direito.

## 0.1.0-dev.6-alpha

- Terminal conectado à rede para os blocos e as versões de face. Temas claro e escuro, 45 posições por página de estoque, filtros, ordenação, bancada, padrões, fila e histórico.
- Transferência direta da receita pelo JEI e pelo EMI em Craft e Padrões.
- O Mini Rack aceita pausa e retomada. O servidor revalida a rede a cada operação.

## 0.1.0-dev.5-alpha

- Integração opcional com o JEI e o EMI. O painel de padrões aceita transferências de receitas de bancada e fornalha. O servidor valida cada gravação.
- Simulador com bancada manual separada, navegação por ingredientes, gerenciamento dos provedores e pedidos sem revisão obrigatória. Removida a gravação em cadeia.

## 0.1.0-dev.4-alpha

- Manual dentro do jogo, aba Nexus, cabos finos com suportes, periféricos de face e componentes 3D.

## 0.1.0-dev.3-alpha

- Geometria dos cabos, pintura e máquinas em 3D.

## 0.1.0-dev.2-alpha

- Drive Basic com oito baias, transferência local com prévia e desmontagem de SSD vazio. Limite final de 256M.
- Controlador compacto, cabos, energia, terminais, periféricos, Mini Rack e produção de bancada e fornalha.
- Testes de servidor, proteção do arquivo de discos e ensaios de recuperação em Java.
- Resultados e limitações

## 0.1.0-dev.1 · Histórico

- SSDs de itens com 63 tipos até 64K, 127 de 256K a 4M e 255 de 16M a 1T. Capacidade e custo em bytes preservados.
- Modelo de switch com uma entrada DATA e até 512 canais compartilhados. Primeiro autocraft planejado com Mini Rack de 6U.

- Portas LINK integradas ao servidor e à central, com associação automática por qualquer fibra existente. Removida a exigência de um cabo exclusivo de Backbone.
- Validação de conexões diretas e de participação em um único cluster no núcleo. A detecção física das portas no mundo ainda está pendente.

- Projeto NeoForge independente com módulo Java 21 de regras e Gradle Wrapper.
- Avaliação de capacidade por trecho, CPU, placa de rede e até quatro membros por cluster.
- Política virtual para 16 tamanhos de SSD de itens.
- Protótipo em memória com reservas de origem e destino, cancelamento e proteção contra repetição de pedidos concluídos.
- Verificações executáveis de domínio e do conteúdo do JAR.
- Documentação de design, guia, revisão técnica, integridade, arquitetura e roteiro de testes.

### Limites conhecidos

Sem registro de blocos, conexão com inventários do jogo, persistência, recuperação de quedas ou testes em partida. O histórico de operações do protótipo cresce em memória. Há avisos de obsolescência do Gradle a acompanhar antes de migrar para outra versão principal.


<a id="ref-docs-auditoria-correcoes"></a>

> Registro anterior à Dev.29. Em caso de divergência, prevalece a síntese no início deste documento.

# Auditoria das correções solicitadas

[Original preservado](correcoes-original.md) · Resultados da Dev.27 · Guia

A verificação distingue implementação, teste controlado e aprovação visual. Cada linha vem do arquivo original ou das decisões posteriores sobre as mesmas peças.

| Pedido | Estado | Evidência ou ação restante |
|---|---|---|
| Torre realista multibloco | Alfa | Base, lamelas e teto ventilado mudam ao formar a torre. Quatro andares no cliente. Falta aprovação estética. |
| Interface em toda máquina | Parcial | Panel inclui diagnósticos por equipamento, volumes e canais. Falta revisar a experiência individual e o acabamento de cada tela. |
| Manual detalhado por item com exemplos e animações | Parcial | Exemplos por máquina, ícones navegáveis e animações selecionadas. Componentes ainda compartilham exemplos. Sem auditoria integral do livro SQ-Nuclear. |
| Balde comum ou tanque | Testado | BUCKET_PASS para três fluidos com balde vazio e transferência fracionada via NeoForge. Falta matriz completa de recipientes de terceiros. |
| Aparência única dos gabinetes | Parcial | Moldura e porta compartilhadas. Conferir encontros dos módulos mistos nas quatro orientações e aprovar a aparência em jogo. |
| Minério raro e matriz cultivável | Alfa | Prensa, matriz do End, cristais, extrator e bloqueio da caixa implementados. Testado crescimento induzido. Faltam Miner, caixa real e geração natural. |
| Cabo e face juntos, alinhamento das portas | Parcial | Segmento na face e tomada única no provedor fino. Falta validar todas as portas LINK e DATA e modelos de terceiros. Uma face por posição. |
| Armazenamento externo e cartões | Parcial | Cartões de FE, fluidos e químicos. Testes de tanques do Mekanism e limite de FE. Falta validar cada combinação de máquina externa. |
| Cartões de filtro | Implementado | Nove posições iniciais e mais 18 por expansão até 81. Testes de varredura da última posição. |
| Segurar G | Parcial | Contagem de dez ticks testada por chamada direta. Validar teclado físico e telas externas. |
| Estado térmico e retirada de peças | Parcial | Painel atualizado com volume local e central. Validar todas as retiradas por clique e pela região da peça. |
| Abertura frontal com Shift e fechamento pela porta | Alfa | Seleção do vidro aberto e da dobradiça com verificação no servidor. Revisar manualmente ângulos extremos e obstruções. |
| Rack somente 2×2 ou 2×3 | Implementado | unifiedCabinet e cabinetCluster verificam bloqueio, interrupção e recuperação. Mini Rack permanece independente. |
| Um módulo de armazenamento | Implementado | Drive de oito baias avulso ou em gabinete. Os dois identificadores anteriores ficam para compatibilidade. Validar migração de mundos reais. |
| Controlador adaptável | Parcial | Ajustes de contato por geometria vizinha. Conferir modelos especiais e recuos irregulares. |
| Controlador separado obrigatório | Resolvido | O rack completo fornece os canais. O controlador compacto atende redes iniciais ou só de armazenamento. |
| Provedor em bloco e de face | Alfa | Bloco com vários lados e face com uma entrada traseira. Captura. Validar máquinas com renderização dinâmica. |

Não marcar todos os itens como fechados após um build bem-sucedido. Registrar evidências adicionais junto da versão que resolver cada linha.


<a id="ref-28-resultados"></a>

# Dev.28 • Comparação de autocraft no livro

A versão publicada usa a base de jogo da Dev.27 com revisão do livro. O antigo ensaio de torre que chegou a usar o mesmo número foi descartado. A torre em V permanece fora do JAR. Nenhuma alteração de balanceamento.

No servidor NeoForge local com Java 21, executar gradlew.bat --offline build runGameTestServer. Passaram os 33 testes obrigatórios. No cliente sem som, definir NEXUS_TERMINAL_TEST e NEXUS_FIELD_TEST como 1 e executar gradlew.bat --offline runClient. O teste abre o manual, clica em Comparar níveis e percorre as sete páginas verificando a página ativa. Ver [marcadores](evidencias/28/testes.txt).

CPU · RAM · GPU · NIC · Fonte · Provedor · Filas

Os números do guia seguem ServerRack, Device e Manufacturing. Não houve novo benchmark de velocidade, teste com modpack completo ou alteração no perfil do jogador. Reavaliar tabelas se mudarem as fórmulas de vias, cartões ou etapas.

## ESC-16 — Modelos, plugins e revisão crítica

**Decisão do usuário:** documentar qual modelo e nível usar por tipo de tarefa, utilizar os plugins instalados quando forem pertinentes e não concordar automaticamente com propostas problemáticas ou ambíguas. Modelos recomendados: `gpt-6.2-sol` em `medium` para código cotidiano; `gpt-6.2-sol` em `low` para documentação simples; `gpt-6.3-astra` em `medium` para arquitetura, bugs complexos e regressões; `gpt-6.1-terra` em `medium` para leitura visual. `high` requer autorização explícita devido ao consumo de tokens. Ponytail `full` é padrão para código.

**Motivo e impacto:** reduzir consumo de tokens e encaminhar tarefas às ferramentas adequadas, mantendo análise crítica, rastreabilidade das decisões e perguntas quando uma ambiguidade altera o resultado. **Evidência:** solicitação direta do usuário nesta conversa. **Estado:** regra adicionada a `AGENTS.md`, detalhada em [Modelos e plugins](MODELOS_E_PLUGINS.md) e resumida em [RETOMADA](../RETOMADA.md). **Próxima ação:** seguir a matriz nas tarefas futuras e revisar os nomes se a oferta de modelos mudar.
