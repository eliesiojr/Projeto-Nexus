# Retorno do teste Dev.30-test.1 — 02/01/2027

## Prioridade de retomada (antes de P5/P6 ou de publicar outra prévia)

Relatos do usuário na versão jogável, ainda **não corrigidos**:
1. Colocar racks modulares por si só não forma os gabinetes 2×2/2×3; o usuário confirmou que este é um dos problemas.
2. Gabinetes/racks vizinhos também não se juntam visualmente. O usuário confirmou que espera a união física/visual dos módulos adjacentes, como na referência GAB-10 (estrutura contínua, bandejas finas, portas de vidro). Não confundir união visual com agregação lógica de rede: LINK permanece necessário quando aplicável; não fundir inventários nem donos automaticamente.
3. Porta de vidro abre, mas depois não fecha. Reproduzir clicando na folha de vidro aberta e no mecanismo/maçaneta, sem depender de comando. Deve alternar em ambas as folhas, preservar orientação e estado após recarregar.
4. Rack modular sozinho apresenta bandejas na traseira. O usuário questionou por quê: bandejas de CPU/RAM/GPU/SSD devem aparecer na frente, traseira reservada a conexões, NIC e fontes conforme mapa previamente aprovado. Investigar geometria do modelo e multipart; não exibir bandejas fictícias/deslocadas na traseira de um módulo vazio ou isolado.
5. Interface própria dos racks não está feita conforme esperado. Hoje Panel usa ChestMenu GENERIC_9x6; não confundir os slots do baú genérico com uma GUI final. Propor tela Nexus dedicada para gabinete e hardware: baias livres, múltiplas CPUs e tipos de peça, discos, NIC, fontes traseiras, capacidade/consumo FE e estado térmico/LINK, sem posições fixas para o hardware frontal. Preservar interações, permissões e inventário; confirmar layout visual final.
6. Livro interno deve ter a riqueza funcional das referências do SQ Nuclear (abaixo), não só o manual textual atual.

## Diagnóstico preliminar dos racks (auditoria de código, não reprodução)

Cabinet.java atualmente requer uma cabeça server_rack/storage_rack no alto à esquerda vista da frente, mais 3/5 blocos drive/storage_shelf/compute_shelf (compute não em storage), com mesma orientação e dono. Cabeças adjacentes nunca são combinadas pelo algoritmo atual. Chassis.getStateForPlacement usa direção oposta ao olhar; colocar olhando em outra direção pode impedir a formação. Fixtures anteriores forçam facing/estado e chamam Cabinet.refresh; não comprovam colocação normal pelo jogador. Manual e TESTE_DEV30 não nomeavam os módulos/requisito de orientação. A expectativa de montagem a partir de racks modulares iguais precisa ser atendida com uma solução explícita de formação; confirmar se o comportamento exige redefinir qual módulo é controlador, sem perda/duplicação de peças, conflito de donos ou fusão inadvertida de redes. Não impor a receita atual como resposta definitiva ao relato.

Porta: Cabinet.aimedDoor tenta detectar a folha aberta em célula de ar à frente da dobradiça; Cabinet sincroniza OPEN. A causa do relato ainda não foi confirmada. Testar raycast real, interação com mão vazia, cliente/servidor, ambas as posições e quatro orientações; não apenas invocar toggle diretamente.

Traseira: verificar tools/infra.py, cab_cpu.json/cab_cpu_formed.json, cab_expansion_*, storage_shelf_panel* e blockstates server_rack/storage_shelf/compute_shelf/drive, especialmente a seleção multipart no estado isolado/default FRAME e net_port. A auditoria identifica candidatos, não causa comprovada; corrigir gerador e recursos juntos, verificar geometria frontal/traseira real. As bandejas traseiras não são requisito aprovado. Preservar encaixes 3D e dutos térmicos justapostos, suportes, NIC e fontes traseiras, portas DATA/LINK/FE/PG25 previamente aprovadas.

## Referências do livro (imagens fornecidas pelo usuário)

- [image(7).webp — página Pickaxes](https://chatgpt.com/library?file_id=libfile_65d3900735fc8191ab6fa70d2e4bb5fd&account_id=personal): categoria e hierarquia de equipamentos, ícone, descrição, máquina de fabricação, acesso direto à receita, cadeia relacionada e navegação de páginas.
- [image(8).webp — Uranium and fuel line](https://chatgpt.com/library?file_id=libfile_28550baa3eec81919a3bad5741789436&account_id=personal): árvore/fluxo da cadeia de produção, grupos por etapa, conexões direcionais, progresso de construção, itens produzidos, legenda de estados e reset de visualização.
- [image(9).webp — Reactor Assembler](https://chatgpt.com/library?file_id=libfile_1c2b3cb2a5fc819193007f4d80e85efd&account_id=personal): tamanho, armazenamento FE, portas, origem da fabricação, receitas em atalhos, descrição resumida, dicas, navegação anterior/próximo e busca/zoom.

O pedido do usuário é referência direta ao livro do SQ Nuclear. Implementar equivalência funcional e densidade de informação em identidade visual original Nexus (cores/estrutura próprias; sem copiar marca, arte, texto ou interface exata do outro mod). Guia: categorias (hardware, energia, refrigeração, redes, armazenamento, autocraft etc.), subcategorias e páginas pesquisáveis; fichas com dados reais, prévia de máquina/item, receitas do Nexus, dependências e cadeias clicáveis, progresso real quando houver dados, anterior/próximo, zoom/rolagem e visualização de montagem 3D já existente. Não inventar receitas ou progresso. Manter Guide/GuideScene/GuideScreen e cenas validadas onde possível. Planejar layout próprio, preparar capturas em docs/aprovacao-visual e pedir aprovação antes do design final. Os arquivos de referência estão na Library desta conta; os detalhes acima permitem retomada mesmo sem acesso às imagens. Se a próxima IA não puder acessá-las, solicitar os três originais ao usuário.

## Aceite e testes

- Reproduzir em cliente novo, com itens reais do inventário e BlockItem.place/BlockPlaceContext (não fixtures que predefinem estados), gabinetes 2×2, 2×3, módulos iguais lado a lado e dois gabinetes completos lado a lado; quatro orientações, quebrar/recolocar, dono distinto, persistência e ausência de duplicação.
- Abrir/fechar vidro repetidamente em cliente, com folha aberta selecionável, em gabinetes juntos e isolados; garantir interação sem bloquear bandejas.
- Capturas reais frente/trás/laterais, módulo isolado, gabinete vazio, cheio e conjunto adjacente; conferir referências GAB-10 e mapa aprovado; validar geometria 3D, não mosaico de blocos.
- GUI própria: teste real de instalar/remover/repetir hardware, slots livres, soma de fontes e diagnóstico; verificar inventário e segurança no servidor.
- Livro: verificar conteúdo/receitas reais, busca, árvore de produção, navegação e cenas 3D; capturas para aprovação.
- Não publicar test.2 nem integrar develop/main até corrigir e validar feedback e obter aprovações visuais. Preservar test.1 e a última base estável.
