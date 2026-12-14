# CyberTrace — Questões em Aberto

## 1. Questões Bloqueadoras — RESOLVIDAS PARA DESENVOLVIMENTO (Ainda Requerem Validação Antes de Release)

### Q1: Licença do Projeto → **DEC-015: SEM LICENÇA POR ENQUANTO**
**Status**: Não bloqueia desenvolvimento. Repositório sem LICENSE até decisão explícita antes de release público.
**Decisão**: Prosseguir sem arquivo LICENSE. Decidir antes de primeira release pública.

### Q2: Integração VulnRadar — Termos Comerciais → **DEC-016: PENDENTE DE VALIDAÇÃO**
**Status**: Não bloqueia design/arquitetura. Integração classificada como condicional.
**Ação necessária antes de implementar conector**: Investigar documentação oficial (vulnradar.dev/docs/api, vulnradar.dev/terms, vulnradar.dev/legal/acceptable-use) para confirmar:
1. Integração third-party desktop permitida?
2. BYOK permitido?
3. Reapresentação resultados na UI própria permitida?
4. Armazenamento local permitido?
**Se não houver confirmação documental**: Manter como condicional, não implementar código funcional.

### Q3: Integração Guardr — Termos de Uso → **DEC-017: CONDICIONADO**
**Status**: Não bloqueia design/arquitetura. Não integrar comercialmente até validação.
**Ação necessária antes de implementar conector**: Contactar support@guardr.io e analisar termos para confirmar as 4 condições.
**Se não houver confirmação**: Não implementar conector funcional.

### Q4: Modelo de Distribuição → **DEC-018: UBER-JAR PARA MVP**
**Status**: Resolvido. Uber-JAR como formato inicial, arquitetura preparada para jpackage installers futuros.

---

## 2. Questões de Arquitetura (Decisões Técnicas) — Para Fase D

## 2. Questões de Arquitetura (Decisões Técnicas)

### Q5: Swing vs JavaFX
**Pergunta**: Confirmar Swing como tecnologia de UI ou avaliar JavaFX?
**Contexto**: Decisão prévia diz "Swing como tecnologia de interface prevista"
**Considerações**:
- Swing: Maduro, nativo no JDK, look-and-feel system, acessibilidade madura
- JavaFX: Moderno, CSS styling, melhor animação, modular (precisa módulo separado JDK 11+)
**Decisão**: Manter Swing salvo razão forte para mudar

### Q6: Persistência — SQLite vs H2 vs Outro
**Pergunta**: Confirmar SQLite ou considerar H2 (embedded, Java nativo)?
**Contexto**: Decisão prévia diz "SQLite para persistência local"
**Considerações**:
- SQLite: Ubíquo, ferramentas maduras, single file, JSON1 extension
- H2: Pure Java, sem native libs, mode PostgreSQL compatível, in-memory option
- Ambos suportam Flyway
**Decisão**: Manter SQLite salvo objecção técnica

### Q7: Armazenamento Seguro de Secrets
**Pergunta**: Implementação do secure storage para API keys?
**Opções**:
- Java KeyStore (PKCS12) — Standard, portable, password-protected
- OS Keyring (libsecret/keychain/credman via JNA) — Integração nativa, UX melhor
- Encrypted prefs (AES-GCM com key derivada de password utilizador) — Simples, portable
**Requisito**: Funcionar offline, sem dependências nativas obrigatórias
**Recomendação**: Java KeyStore (PKCS12) como baseline; OS keyring como enhancement

### Q8: Internacionalização (i18n)
**Pergunta**: Estratégia de i18n para Swing?
**Opções**:
- `ResourceBundle` standard (properties files) — Nativo, simples
- ICU4J — Mais potente, pluralização, formatação complexa
- Abordagem híbrida: ResourceBundle core + ICU4J se necessário
**Idiomas alvo**: PT-PT, PT-BR, EN (mínimo)
**Decisão**: ResourceBundle nativo para MVP; ICU4J se surgir necessidade

---

## 3. Questões de Produto (Scope e UX)

### Q9: Active Scan no MVP
**Pergunta**: Incluir active scanning (VulnRadar active probing) no MVP?
**Contexto**: VulnRadar tem 5 active checks opt-in (XSS, SQLi, SSTI, CMDi, open redirect)
**Risco**: Requer autorização extra, pode ser intrusivo, false positives
**Opção A**: MVP = passive only (headers, TLS, content, DNS, cookies, secrets, etc.)
**Opção B**: MVP = passive + active opt-in com confirmação dupla
**Recomendação**: Opção A para MVP; active scan como fase 2

### Q10: Multi-tenancy / Multi-user
**Pergunta**: A aplicação suporta múltiplos utilizadores no mesmo sistema?
**Contexto**: Desktop app — tipicamente single-user
**Opções**:
- Single user (simples, ficheiro config local)
- Multi-user com profiles (cada user tem BD/keys/separado)
- Multi-user com BD partilhada (complexo, servidor)
**Recomendação**: Single user para MVP; profiles como melhoria futura

### Q11: Relatórios — Formatos MVP
**Pergunta**: Quais formatos de relatório no MVP?
**Opções mínimas**:
- PDF (OpenHTMLtoPDF) — Cliente espera
- HTML — Visualização no browser
- JSON — Integração/automação
- SARIF — GitHub Security tab, tooling standard
- Markdown — Documentação leve
**Recomendação**: PDF, HTML, JSON, SARIF no MVP; Markdown opcional

### Q12: Auto-update
**Pergunta**: Mecanismo de actualização automática?
**Opções**:
- Manual (utilizador baixa novo JAR/installer) — MVP
- Verificação GitHub Releases + download — Simples, sem infra
- JReleaser + assinatura — Profissional, requer certificado code signing
- Framework custom (Sparkle-like) — Over-engineering
**Recomendação**: Manual no MVP; GitHub Releases check como fase 2

---

## 4. Questões de Integração Técnica

### Q13: VulnRadar — Rate Limits Exatos
**Pergunta**: Quais os rate limits exactos da API v3 (req/min, req/hora, concurrent scans)?
**Impacto**: Desenho de queue, throttle, retry logic, UX de espera
**Fonte**: Não publicado na documentação pública

### Q14: VulnRadar — Bulk Scan Limits
**Pergunta**: Limites exactos do `/api/v3/scan/bulk` por plano?
**Documentação diz**: "5 URLs per request on the free tier, 100 on the top plan"
**Pendente**: Confirmação se é por request ou por janela de tempo

### Q15: Shodan — API Key do Utilizador (BYOK)
**Pergunta**: Exigir que utilizador traga a sua própria chave Shodan (BYOK) ou incluir chave partilhada?
**Considerações**:
- BYOK: Utilizador controla quota/custos, app não gasta créditos
- Chave partilhada: Simplicidade, mas app gasta créditos
**Recomendação**: BYOK obrigatório para Shodan

### Q16: Correlation Engine — Deduplicação
**Pergunta**: Algoritmo de correlação/deduplicação de findings entre providers?
**Exemplo**: VulnRadar reporta "Missing HSTS", Guardr reporta "Missing HSTS" — mesmo finding?
**Abordagens**:
- Match por (categoria, título normalizado, URL, severidade)
- Match por CWE ID se disponível
- Match por finding ID se mesmo provider
- UI mostra "Fontes: VulnRadar, Guardr" para findings correlacionados
**Decisão necessária para**: Spec da secção Vulnerabilidades

---

## 5. Questões de Compliance e Legal

### Q17: RGPD / LGPD
**Pergunta**: Requisitos de compliance para dados pessoais?
**Dados potencialmente pessoais**:
- Email/nome do autorizador na autorização
- API keys (dados de autenticação)
- IPs/domínios dos assets (podem ser dados pessoais em certos contextos)
**Medidas**: Minimização, consentimento, direito ao apagamento, portabilidade

### Q18: Export Control / Sanções
**Pergunta**: Restrições de exportação (EUA/UE) para software de segurança?
**Contexto**: Vulnerability scanning pode ser classificado como "dual use"
**Ação**: Verificar classificações ECCN / lista de sanções

---

## 6. Priorização e Próximos Passos

| Prioridade | Questões | Ação |
|------------|----------|------|
| **Crítica (Bloqueia PRD Final)** | Q1, Q2, Q3, Q4 | Resolver antes de fechar PRD |
| **Alta (Arquitetura)** | Q5, Q6, Q7, Q8 | Decidir na FASE D (Arquitetura) |
| **Média (Produto)** | Q9, Q10, Q11, Q12 | Decidir no PRD com assumptions |
| **Técnica (Integração)** | Q13, Q14, Q15, Q16 | Spike/teste prático na FASE B/C |
| **Compliance** | Q17, Q18 | Validar com legal antes de release público |

---

## 7. Template de Decisão (para APPROVED-DECISIONS.md)

Quando uma questão for resolvida, registar:

```markdown
## DEC-<NNN>: <Título>

**Data**: YYYY-MM-DD
**Decisor**: <nome>
**Questão**: <link para questão>
**Decisão**: <descrição concisa>
**Justificativa**: <razões>
**Impacto**: <ficheiros/componentes afetados>
**Revisão**: <data ou condição para rever>
```