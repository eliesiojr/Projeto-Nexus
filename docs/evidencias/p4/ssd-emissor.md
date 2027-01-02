# P4 — prioridade de SSD e saída de nível

02/01/2027. Continuação após prévia Dev.30-test.1 e medição autocraft (44/44).

- Divergência: a inserção de itens fazia duas passagens globais (entradas existentes e vazias), invertendo prioridade quando uma unidade inferior já continha a variante. A regra no projeto é partições compatíveis primeiro, maior prioridade, e preferência por entrada existente somente no empate.
- Teste proposto: componentes distintos do mesmo item; mudança de rota por prioridade; partição compatível, variante incompatível, simulação e persistência/fork no autocraft.
- Outra divergência: emissor de nível era processado apenas pelo controlador. Se o controlador desaparecesse ou perdesse energia, POWERED podia permanecer ativo; ticker independente verifica condição a cada cinco ticks enquanto ligado, sem trabalho extra de rede para emissor desligado.
- Render de OBJ do manual: o modelo mundial aprovado está preservado; nova renderização GUI usa cores por vértice para os controladores/partes seccionadas V8, não substitui a prévia publicada.
- Estado: 46/46 GameTests, core, jar e BUILD SUCCESSFUL. Testes partitionPriority e emitterDisconnect passaram; cliente do livro GUIDE_3D_PASS; três capturas book-spin-10/11/12 verificadas, materiais escuros/metálicos e ventiladores restaurados, nenhum modelo mundial alterado. Versão de trabalho 0.1.0-dev.30-p4-wip, não publicada.
