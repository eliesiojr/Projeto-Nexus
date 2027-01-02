# Nexus Dev.30 — prévia de teste 1


## Feedback recebido — 02/01/2027

Problemas confirmados pelo usuário: formação dos racks modulares 2×2/2×3 e união visual de vizinhos, vidro que não fecha após abrir, bandejas atrás do rack isolado, falta de GUI própria, livro precisa de revisão funcional. [Registro detalhado e critérios para test.2](evidencias/interfaces/feedback-dev30-test1.md). Esta prévia permanece congelada, não homologada; não considerar os pontos corrigidos.


**Destino:** Minecraft 1.21.1, NeoForge 21.1.269 e Java 21. Prévia experimental, não substituir a Dev.29 alfa em mundos de produção. O pacote ATM10 completo ainda não foi homologado.


**Destino:** Minecraft 1.21.1, NeoForge 21.1.269 e Java 21. Prévia experimental, não substituir a Dev.29 alfa em mundos de produção. O pacote ATM10 completo ainda não foi homologado.

## O que testar

- Gabinetes modulares 2×2 e 2×3, bandejas de CPU/RAM/GPU livres (inclusive CPUs repetidas), SSDs, portas de vidro; NIC e duas fontes físicas na traseira. A capacidade das fontes soma; remover uma restringe a potência à fonte restante.
- Misturador PG25 3×2×2, torres 3×2×2, 4×5×4, 5×9×8, entradas elevadas e circuito duplo frio/quente. A reserva aproximada de 30 s é apenas elétrica em regime nominal.
- Painéis de hardware, diagnóstico de energia e LINK, unidades SSD, analisador, terminais e livro interno com montagem das estruturas.
- Autocraft: instalação, processamento de pedidos e comportamento sem energia/refrigeração. Os parâmetros atuais ainda precedem a etapa de balanceamento.
 
## Instalação

1. Faça backup da instância e do mundo original. Utilize uma instância de teste com a mesma versão do Minecraft/NeoForge; crie um mundo novo descartável.
2. Na pasta mods da instância de teste, mantenha somente um JAR do Nexus. Retire a versão anterior da instância de teste (não apague seu backup).
3. Copie o JAR da prévia disponível em releases/previas. Reinicie o jogo.
4. Registre falhas com versão, ações, captura, latest.log e crash-report, se houver. Não use a prévia para migrar mundos importantes.

## Acompanhamento

Consulte [manual](MANUAL.md), [retomada](../RETOMADA.md) e [rastreabilidade](RASTREABILIDADE.md). Regras core, 42/42 GameTests, modelos, handoff e integridade ZIP aprovados. Livro no cliente: GUIDE_3D_PASS (14 páginas, navegação, busca e montagem). Limitação visual conhecida: as três torres aparecem brancas no exemplo 3D do livro; o modelo no mundo usa os materiais aprovados. A prévia continua experimental. SHA-256 da prévia: fcc7690b9158cc1bbe4d1cb1d0f42a89fdfd0e2b21445bd96b912244bbbc66f4.
