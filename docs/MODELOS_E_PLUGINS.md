# Modelos e plugins do Nexus

Esta política orienta a escolha de modelo e ferramenta para tarefas deste repositório. Use o perfil de menor custo que consiga executar a tarefa com qualidade. Os nomes abaixo são os modelos disponíveis quando esta regra foi escrita; se a lista mudar, mantenha a capacidade e o nível de raciocínio, sem elevar o esforço automaticamente.

## Modelos recomendados

| Tarefa | Modelo | Nível de raciocínio | Quando usar |
|---|---|---|---|
| Código cotidiano e correções localizadas | `gpt-6.2-sol` | `medium` | Implementar comportamento conhecido seguindo os padrões já existentes; diagnosticar erros com causa delimitada |
| Documentação, leitura e ajustes simples | `gpt-6.2-sol` | `low` | Atualizar Markdown, resumir evidências, conferir links e fazer mudanças diretas sem decisão arquitetural |
| Bug complexo, arquitetura, integração ou regressão entre sistemas | `gpt-6.3-astra` | `medium` | Usar quando a tarefa cruza módulos, persistência, rede, compatibilidade NeoForge ou requer comparar várias hipóteses |
| Leitura de capturas, modelos e referências visuais | `gpt-6.1-terra` | `medium` | Interpretar o que aparece numa imagem ou comparar visualmente uma saída com a referência |

`high` e níveis acima não são permitidos como escolha padrão por consumirem mais tokens. Se `medium` não resolver uma tarefa, primeiro reduza o escopo, reúna evidências ou divida o trabalho. Só aumente para `high` após autorização explícita do usuário. Não troque para um modelo mais caro só por rotina.

Ponytail é uma diretriz de implementação, não um modelo nem um nível de raciocínio: use `full` em todo trabalho de código por padrão. Consulte o modo `lite` ou `ultra` apenas quando o usuário pedir.

## Plugins e ferramentas

| Ferramenta | Usar quando | Fluxo esperado |
|---|---|---|
| Ponytail | Qualquer tarefa de código: escrever, corrigir, refatorar, revisar ou planejar implementação | Ler o fluxo afetado, procurar padrões existentes e aplicar a menor solução correta; padrão `full` |
| Graphify | Navegação, impacto, chamadas, dependências ou testes relacionados no grafo do código | Confirmar repositório e SHA antes de confiar nos resultados; usar como apoio à leitura local, não como prova de estado diferente da branch |
| Blockbench (`mcp__bbmodel`) | Criar, editar, inspecionar, validar ou comparar arquivos `.bbmodel` | Ler revisão do arquivo, editar em lote, validar modelo/animações e revisar vistas quando necessário |
| Pixel Art (`mcp__pixel_art`) | Criar ou ajustar textura pixel art no canvas da ferramenta | Exportar PNG para o local do projeto e verificar dimensões e paleta |
| ImageGen | Criar ou editar imagens de referência, conceitos ou materiais visuais | Usar quando a tarefa pede imagem; revisar aderência ao estilo e às restrições do mod |
| Sound | Criar efeitos sonoros, ambiência, fala ou música original para o mod | Usar para áudio novo; salvar os arquivos gerados no projeto e respeitar os limites de duração/formato |
| GitHub | Consultar repositórios, commits, issues e pull requests, ou trabalhar em PR quando solicitado | Preferir para operações suportadas pelo conector; não publicar, mesclar ou enviar mensagens sem autorização explícita |

Use a ferramenta especializada quando ela atende diretamente à tarefa. Não force plugins sem relação com o trabalho. Se uma ferramenta não estiver disponível, use o fluxo local apropriado e informe a limitação apenas quando afetar o resultado.

## Revisão crítica e resolução de ambiguidades

Não valide uma ideia só porque veio do usuário ou de uma etapa anterior. Compare-a com os requisitos, o comportamento existente, a compatibilidade com Minecraft/NeoForge, os dados salvos, o desempenho e as evidências disponíveis. Aponte riscos concretos e apresente uma alternativa prática quando a proposta puder criar regressão, duplicação ou complexidade desnecessária.

Quando duas interpretações produzirem comportamentos diferentes, explicite a diferença e pergunte qual deve prevalecer. Aguarde resposta antes da implementação dependente. Se a evidência e os requisitos já determinarem a solução, explique brevemente a conclusão e prossiga. Mantenha registradas as decisões confirmadas pelo usuário separadas das recomendações e hipóteses técnicas.
