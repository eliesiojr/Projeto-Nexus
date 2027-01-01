# Nexus • Dev.29 alfa

A branch **main** contém a versão jogável. **develop** reúne as mudanças em teste. Abra pull requests de funcionalidades e correções para **develop**. Consulte o fluxo em [Retomada](RETOMADA.md).

Mod de armazenamento, automação e servidores modulares para Minecraft 1.21.1, NeoForge 21.1.269 e Java 21. Alvo ATM10.

Comece por [Retomada e prioridades](RETOMADA.md). Consulte [Manual](docs/MANUAL.md), [Engenharia](docs/ENGENHARIA.md), [Histórico](docs/RASTREABILIDADE.md) e [Regras](AGENTS.md).

## Começar em outro computador ou ambiente Codex

Instale Git e um JDK 21 (recomendado). Se o Gradle iniciar com outro JDK compatível, ele encontrará ou baixará o JDK 21 automaticamente. O primeiro build precisa de internet; nenhum cache ou JAR privado é necessário para o mod base.

Windows (PowerShell):

```powershell
.\gradlew.bat :core:verifyRules build runGameTestServer
python tools/verify_handoff.py --source-only
```

Linux/macOS:

```bash
./gradlew :core:verifyRules build runGameTestServer
python3 tools/verify_handoff.py --source-only
```

Consulte [Ambiente portátil e dependências](docs/ENGENHARIA.md#ambiente-portável-e-dependências) para preparar arte, integrações opcionais e ambientes com gravação limitada. Os JARs de desenvolvimento e mundos de teste são locais. Use apenas uma versão do Nexus por instância e teste em mundo descartável.
