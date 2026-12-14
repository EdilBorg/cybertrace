# CyberTrace — Decisões Aprovadas

> **Regra**: Nenhuma decisão aqui registada pode ser alterada sem aprovação explícita do proprietário e registo de nova decisão com data e justificativa.

---

## DEC-001: Identidade do Projeto
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Nome, repositório, visibilidade
**Decisão**:
- Nome: **CyberTrace**
- Repositório: `https://github.com/EdilBorg/cybertrace`
- Visibilidade: **Pública**
- Branch principal: `main`
**Justificativa**: Definição base do projeto
**Impacto**: Todo o projeto
**Revisão**: Não prevista

---

## DEC-002: Stack Tecnológica Prevista
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Tecnologias base
**Decisão**:
- **Java 21** (LTS)
- **Swing** para UI desktop
- **Gradle** (Kotlin DSL) para build
- **Java HttpClient** (JDK 11+) para HTTP
- **Jackson** para JSON
- **SQLite** (via JDBC driver) para persistência local
- **Flyway** para migrações
- **JUnit 5** para testes
- **SLF4J + Logback** para logging
- **OpenHTMLtoPDF** para geração de PDF
**Justificativa**: Stack madura, zero dependências nativas obrigatórias, compatível com Java 21 LTS
**Impacto**: `build.gradle.kts`, arquitetura, dependências
**Revisão**: FASE D (Arquitetura) — validar tecnicamente

---

## DEC-003: Restrições Obrigatórias (Hard Constraints)
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: O que o produto NÃO fará
**Decisão**: As seguintes restrições são **inquebráveis**:
1. ❌ Não usar Docker
2. ❌ Não instalar scanners localmente (ZAP, Nuclei, etc.)
3. ❌ Não usar OWASP ZAP local
4. ❌ Não usar Nuclei local
5. ❌ Não depender de scanners locais
6. ❌ Não criar servidor próprio no MVP
7. ❌ Não depender de BD remota para funcionamento normal
8. ❌ Não acoplar a classes internas do OWASP ZAP
9. ❌ Não inventar APIs, endpoints, quotas ou preços
10. ❌ Não guardar API keys em texto simples
11. ❌ Não executar análises sem autorização explícita
12. ❌ Não permitir que falha num provider destrua resultados dos outros
13. ❌ Não tratar intel de infraestrutura como vuln confirmada
14. ❌ Não avançar para implementação nesta fase (FASE A)
**Justificativa**: Princípios de segurança, arquitetura cliente-orquestrador, simplicidade operacional
**Impacto**: Toda a arquitetura e implementação
**Revisão**: Apenas com aprovação explícita documentada

---

## DEC-004: Modelo de Autorização
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Como garantir uso autorizado
**Decisão**:
- Cada asset **requer** registo de autorização válida
- Autorização define: alvo, responsável, tipo, data, scope, evidência opcional
- **Active scan desativado por default** — requer confirmação separada
- Disponibilidade pública ≠ autorização
- Autorizações expiram (configurável, default 1 ano)
**Justificativa**: Compliance legal, ética, proteção do utilizador
**Impacto**: Modelos de dados, fluxo de scan, UI
**Revisão**: Se requisitos legais mudarem

---

## DEC-005: Fornecedores — VulnRadar (Principal)
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Provider principal de web vulnerability scanning
**Decisão**: **VulnRadar aprovado como provider principal** para MVP
**Condições**:
- Validar termos de integração (Q2 em OPEN-QUESTIONS)
- Confirmar rate limits (Q13)
- Testar API na prática (spike)
**Justificativa**: 
- 905+ checks determinísticos, 18 categorias
- API REST/JSON documentada com playground
- Evidência bruta + fix steps acionáveis
- Exportação SARIF nativa
- Open source (GPL-3.0), self-host opção futura
- <3s por scan
**Impacto**: Conector VulnRadar, modelo de findings, UI de scan
**Revisão**: Se termos não permitirem integração → remover

---

## DEC-006: Fornecedores — Shodan (Complementar)
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Provider de intelligence de infraestrutura
**Decisão**: **Shodan aprovado como provider complementar** (intelligence only)
**Condições**:
- Apenas BYOK (utilizador traz sua chave)
- Apresentado **apenas** como: portas, serviços, certificados, CVEs conhecidos, geolocalização
- **Nunca** como scanner de vulns web ou confirmação de vulns
**Justificativa**: 
- Dados únicos de superfície de ataque
- Complementa web scanning com infra intelligence
- Plano Membership ($69 lifetime) viável
**Impacto**: Conector Shodan, UI de "Sites/Ativos" com aba Infrastructure
**Revisão**: Se API mudar significativamente

---

## DEC-007: Fornecedores — Guardr (Condicionado)
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Incluir Guardr no MVP
**Decisão**: **Guardr CONDICIONADO** — só integrar após validar:
1. Termos permitem integração em app desktop third-party
2. Termos permitem re-exibir resultados na UI própria
3. Propriedade dos dados de scan clarificada
4. Autorização escrita se necessária
**Justificativa**: 
- API simples, resultados com remediação
- Mas termos de integração third-party não documentados
- Risk legal/compliance se integrar sem validar
**Impacto**: Conector Guardr (não implementar até validação)
**Revisão**: Após resposta do Guardr (support@guardr.io)

---

## DEC-008: Segurança — Armazenamento de API Keys
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Como guardar secrets localmente
**Decisão**: **Java KeyStore (PKCS12)** como baseline para MVP
- Ficheiro `.keystore` no diretório de config da app
- Password derivada de master password do utilizador (PBKDF2)
- Chaves nunca em texto simples em BD, logs, config files
- OS Keyring (libsecret/keychain/credman) como enhancement futuro
**Justificativa**: 
- Standard Java, portable, sem dependências nativas
- Password-based encryption bem entendido
- Funciona offline
**Impacto**: `CredentialManager`, `Settings`, segurança
**Revisão**: FASE D — validar implementação

---

## DEC-009: Persistência — SQLite
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Base de dados local
**Decisão**: **SQLite** via JDBC (driver `org.xerial:sqlite-jdbc`)
- Single file, zero config
- JSON1 extension para metadata flexível
- Flyway para migrações versionadas
- Backup simples (copiar ficheiro)
**Justificativa**: Simplicidade, fiabilidade, ferramentas maduras
**Impacto**: `DatabaseConfig`, Flyway migrations, repositórios
**Revisão**: Se requisitos de concorrência mudarem

---

## DEC-010: Internacionalização — ResourceBundle Nativo
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Estratégia i18n
**Decisão**: **`java.util.ResourceBundle`** com `.properties` files
- Idiomas MVP: `pt_PT`, `pt_BR`, `en` (default)
- Chaves em inglês, valores traduzidos
- ICU4J apenas se necessidade complexa (pluralização, formatação)
**Justificativa**: Zero dependências, nativo JDK, tooling standard
**Impacto**: `messages/*.properties`, `I18n` helper, UI
**Revisão**: Se adicionar idiomas com pluralização complexa

---

## DEC-011: Distribuição — JAR Único (Uber-JAR) para MVP
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Formato de distribuição
**Decisão**: **Uber-JAR executável** (`java -jar cybertrace.jar`) para MVP
- Gradle ShadowJar ou `application` plugin
- `jpackage` para installers nativos (fase 2)
- GitHub Releases para distribuição
**Justificativa**: Simplicidade máxima, funciona em qualquer JDK 21+
**Impacto**: `build.gradle.kts`, CI/CD, documentação de instalação
**Revisão**: Fase 2 — installers nativos

---

## DEC-012: Active Scan — Não no MVP
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Incluir active scanning no MVP
**Decisão**: **MVP = Passive Only**
- VulnRadar active probing (5 checks) excluído do MVP
- Active scan = Fase 2 com autorização dupla confirmada
- MVP foca: headers, TLS, content, DNS, cookies, secrets, config, info disclosure, supply chain, client-side, reputation
**Justificativa**: 
- Reduz risco legal/ético
- Simplifica fluxo de autorização
- Passive já cobre 900+ checks de alto valor
**Impacto**: Conector VulnRadar (scanners param), UI de scan, modelo de autorização
**Revisão**: Fase 2 — reavaliar com feedback utilizadores

---

## DEC-013: Multi-user — Single User MVP
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Suporte multi-utilizador
**Decisão**: **Single user** para MVP
- Um utilizador, uma config, uma BD, um keystore
- Profiles/multi-user = enhancement futuro
**Justificativa**: Desktop app típico = single user; simplicidade
**Impacto**: Config, BD, keystore, UI settings
**Revisão**: Se houver pedido real de multi-user

---

## DEC-014: Relatórios — Formatos MVP
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Formatos de exportação no MVP
**Decisão**: **PDF, HTML, JSON, SARIF** no MVP
- PDF via OpenHTMLtoPDF (HTML → PDF)
- HTML — template Thymeleaf ou similar
- JSON — serialização direta do modelo
- SARIF — mapeamento para schema 2.1.0
- Markdown = opcional (fase 2)
**Justificativa**: Cobertura de casos de uso principais (auditoria, dev, GitHub Security)
**Impacto**: `ReportGenerator`, templates, conector SARIF
**Revisão**: Fase 2 — adicionar Markdown se pedido

---

## DEC-015: Licença — Sem Licença por Enquanto (Q1)
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Licença open source
**Decisão**: **SEM LICENÇA POR ENQUANTO** — Repositório permanece sem arquivo LICENSE até decisão explícita. Não bloqueia desenvolvimento interno.
**Opções**: MIT, Apache-2.0, GPL-3.0, LGPL-3.0
**Consideração chave**: VulnRadar é GPL-3.0 — se CyberTrace distribuir código VulnRadar modificado ou linked, GPL-3.0 pode ser obrigatório
**Ação**: Decidir antes de release público
**Revisão**: Antes de primeira release pública

---

## DEC-016: VulnRadar — Integração Pendente de Validação (Q2)
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Termos permitem integração third-party desktop?
**Decisão**: **PENDENTE DE VALIDAÇÃO** — Investigar documentação/termos oficiais. Não implementar código de integração até confirmação documental. Classificar como "condicional" no código.
**Investigação necessária**:
1. Termos permitem integração em aplicação desktop de terceiros?
2. Termos permitem BYOK (utilizador traz sua chave)?
3. Termos permitem reapresentação dos resultados na UI própria?
4. Termos permitem armazenamento local dos resultados?
**Ação**: Investigar docs oficiais (vulnradar.dev/docs/api, vulnradar.dev/terms, vulnradar.dev/legal/acceptable-use). Se não houver confirmação documental → manter como condicional.
**Revisão**: Antes de implementar conector VulnRadar

---

## DEC-017: Guardr — Integração Condicionada (Q3)
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Quatro condições de integração
**Decisão**: **CONDICIONADO** — Não integrar comercialmente enquanto permissões não confirmadas. Investigar separadamente:
1. Integração third-party desktop
2. Reapresentação resultados na UI própria
3. Armazenamento local resultados
4. BYOK (API key do utilizador)
**Ação**: Contactar support@guardr.io e analisar termos (guardr.io/terms, guardr.io/privacy). Implementar apenas estrutura preparada, sem código funcional até validação.
**Revisão**: Antes de implementar conector Guardr

---

## DEC-018: Distribuição — Uber-JAR para MVP (Q4)
**Data**: 2026-12-14
**Decisor**: Proprietário (EdilBorg)
**Questão**: Modelo de distribuição
**Decisão**: **UBER-JAR** como formato inicial do MVP (conforme DEC-011). Arquitetura preparada para `jpackage` installers nativos futuros.
**Justificativa**: Simplicidade máxima, funciona em qualquer JDK 21+, sem dependências nativas obrigatórias
**Impacto**: `build.gradle.kts` com ShadowJar/application plugin
**Revisão**: Fase 2 — installers nativos via jpackage