# Regra permanente do Nexus

## Ambiente portátil

Não introduza caminhos absolutos de máquina em código, scripts ou configurações. Use o Gradle Wrapper versionado e a toolchain Java 21 do Gradle; em um clone novo permita a resolução online inicial antes de usar `--offline`. Mantenha dependências de scripts declaradas em `requirements-dev.txt` e arquivos de integração opcionais separados do código. Consulte [Ambiente portátil e dependências](docs/ENGENHARIA.md#ambiente-portável-e-dependências). Em clone sem releases, use `python tools/verify_handoff.py --source-only`; em distribuição local, use a verificação completa. Não dependa de caches, credenciais, mundos ou diretórios privados de outro computador.

## Git e entregas

A main é produção jogável. Não faça commits diretos nela. Crie feature/<tema> ou fix/<tema> a partir da develop atualizada. Teste cada alteração e integre por pull request na develop. Somente ao concluir uma versão jogável, validar o conjunto e atualizar documentação e evidências, abra o pull request de develop para main. Preserve arquivo-local fora do GitHub. Consulte RETOMADA.md para os critérios e branches em uso.

Após alterar uma decisão, acrescente ou atualize sua entrada no [registro de rastreabilidade](docs/RASTREABILIDADE.md), com marco, motivo, evidência, estado e próxima ação.

Após cada etapa, registre em RETOMADA.md a decisão, a entrega, a validação, os limites e o próximo passo. Atualize os documentos pertinentes antes de seguir. A retomada deve funcionar em outro chat ou outra IA sem histórico.

A pasta Nexus é a fonte de continuidade deste projeto. Toda alteração de código, arte, decisão ou teste precisa atualizar a documentação pertinente aqui, no mesmo ciclo. Não dependa do histórico da conversa ou de caminhos de outra máquina.

1. Leia RETOMADA.md, docs/RASTREABILIDADE.md, docs/ENGENHARIA.md, docs/MANUAL.md e gradle.properties antes de alterar o projeto. Verifique git status e git log. Preserve alterações do usuário. Não misture repositórios no Graphify. Confirme a identidade e o SHA antes de confiar no grafo.
2. Trabalhe em ordem. Estabilize e teste cada prioridade antes da próxima. O usuário autorizou iniciar P4 a P6 e manter a revisão das correções e regressões de P1 a P3. Testes de regressão continuam necessários a cada alteração.
3. Registre decisões com motivo, regra, impacto e teste. Separe decisões do usuário, parâmetros experimentais e propostas. Não trate o catálogo conceitual ou imagens antigas como prova de implementação.
4. Mantenha prioridades, índice, resultados e próximas ações em RETOMADA.md. Registre histórico e mudanças em docs/RASTREABILIDADE.md, regras em docs/ENGENHARIA.md e uso em docs/MANUAL.md. Reutilize esses arquivos. Preserve docs/correcoes-original.md. Antes de concluir execute python tools/verify_handoff.py. Use commits locais por etapa validada. Não publique sem autorização.
5. Use docs/evidencias/<versão> para relatórios e logs filtrados, docs/visual para imagens e catálogos, releases para os JARs verificados atual e anterior. Nunca publique um build com testes falhos como concluído. Preserve histórico e trabalho local. Não distribua dependências de terceiros, mundos ou caches.
6. Use Java 21 e o Gradle Wrapper. Teste em mundos descartáveis e mantenha o cliente de desenvolvimento sem som. Documente resultados inesperados, correções, limitações e testes não executados. Mantenha a documentação em português, em Markdown. PDF ilustrado final somente quando solicitado.
7. Antes de encerrar, confira os links locais e o manifesto de versões. Não altere projetos irmãos nem dependa da antiga pasta outputs.

## Modelos, plugins e revisão crítica

Siga [Modelos e plugins](docs/MODELOS_E_PLUGINS.md) em todas as tarefas do Nexus. Use os modelos e níveis de raciocínio indicados ali; `high` não é padrão e só pode ser usado se o usuário autorizar. Use Ponytail em tarefas de código, no modo `full` por padrão.

Não concorde automaticamente com propostas. Confira-as contra o código, os requisitos, as evidências e os riscos. Se uma ideia for tecnicamente frágil, incompatível ou mais complexa do que precisa, diga por quê e recomende uma alternativa. Se a ambiguidade puder mudar comportamento, escopo, compatibilidade ou dados salvos, faça uma pergunta objetiva e aguarde a resolução antes da parte dependente. Registre claramente o que foi decidido pelo usuário e o que é recomendação técnica. Não transforme discordância em bloqueio quando uma correção segura e respaldada pelos requisitos já estiver clara.

## Aprovação visual

Use `docs/aprovacao-visual/` para capturas e prévias que aguardam aprovação, separadas por etapa. Após a decisão, registre a aprovação e os testes na documentação permanente e apague as prévias/revisões obsoletas. Mantenha apenas o README da pasta sob Git; não publique imagens temporárias. Não remova código, recursos do mod ou relatórios de validação ao limpar a pasta.

## Limite de contexto e retomada segura

Antes de se aproximar do limite de contexto/tokens ou de uma interrupção previsível, encerre a etapa em um ponto seguro. Não inicie uma nova alteração que não possa concluir ou registrar. Priorize concluir o teste em curso e, se possível, deixar a etapa validada. Quando isso não for possível, preserve o trabalho em andamento separado da última base validada, nunca publique nem integre à develop/main como concluído, e não reverta alterações do usuário.

Atualize RETOMADA.md antes de encerrar com branch e SHA, última base validada, arquivos/módulos modificados, decisões confirmadas, testes executados com resultados reais, falhas/limitações, comandos reproduzíveis, próxima ação exata e aprovações pendentes. Atualize também o registro de rastreabilidade e os documentos afetados. Registre a situação do Git: quando permitido, faça commit local na feature somente da etapa validada; se o Git estiver bloqueado, preserve os arquivos no disco e informe que não houve commit/push. Se necessário, gere checkpoint local de código e documentação sem dependências, caches, mundos, credenciais ou artefatos temporários; verifique a integridade. A próxima IA deve conseguir retomar pelo diretório Nexus sem depender do histórico do chat. Não invente um saldo de tokens quando ele não estiver disponível: use sinais de limite de contexto, interrupção e tamanho restante do trabalho.
