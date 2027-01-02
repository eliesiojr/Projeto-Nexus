# Autocraft — levantamento e teste de balanceamento

02/01/2027 — Etapa 5 iniciada após congelar a Dev.30-test.1.

- Uma fila por gabinete, teto de 64 execuções finais, profundidade 16, tentativas 2× etapas.
- CPU soma canais, teto 2.048 e NIC; RAM soma 256 etapas multiplicadas pelo nível (GB são rótulos).
- Largura de despacho por janela de dez ticks = min(soma CPU, soma GPU+1), mínimo 1. Provedor Basic limita despachos (4 + upgrades); processos externos têm cadência própria e apenas um envio em curso.
- Com CPU VI isolada, GPU V e VI têm teto de 6 vias; VI adiciona 128 FE/t e 128 calor. CPU VI+I admite 7 vias com GPU VI. Medir desempenho real antes de alterar valores.
- Corrigida documentação de bandeja: não cria uma fila nova própria; fila é do controlador.
- Novos GameTests: autocraftMemoryBoundary (256/257 etapas RAM I/II sem retirar ingredientes durante planejamento) e autocraftGpuLanes (CPU VI/VI+I × GPU V/VI, sete Fabricators, FE por janela e conservação de itens).
- Resultado: 44/44 GameTests, core, JAR (0.1.0-dev.30-balance-wip) e BUILD SUCCESSFUL. RAM I aceita 256, rejeita 257; RAM II aceita 257; conservação em planejamento. GPU VI + CPUs VI/I alcança sete vias, enquanto CPU VI isolada não oferece ganho de vias sobre GPU V; confirmada energia e conservação. Decisão técnica: preservar constantes medidas nesta fase, não aumentar GPU VI apenas por tier sem medir custo/benefício no ATM10; afinação de economia/progressão após teste jogável P5. Nenhum novo JAR publicado.
