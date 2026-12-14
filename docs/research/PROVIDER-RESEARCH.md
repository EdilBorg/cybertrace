# CyberTrace — Investigação de Fornecedores Externos

## Resumo Executivo

Este documento regista a investigação realizada sobre os fornecedores candidatos para integração no CyberTrace. A análise baseia-se exclusivamente na documentação oficial pública consultada em dezembro de 2026.

---

## 1. VulnRadar

### 1.1 Identificação
- **Website**: https://vulnradar.dev/
- **Documentação API**: https://vulnradar.dev/docs/api
- **Repositório**: https://github.com/VulnRadar/vulnradar.dev
- **Licença**: GPL-3.0 (open source, self-hostable)

### 1.2 Autenticação
- **Método**: Bearer Token (API Key)
- **Header**: `Authorization: Bearer <token>`
- **Scopes**: `scan:write`, `scan:read`, `scan:delete` por chave
- **Armazenamento**: Chaves encriptadas em repouso

### 1.3 Endpoints Principais

| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/api/v3/scan` | POST | Iniciar scan |
| `/api/v3/scan` | GET | Listar scans |
| `/api/v3/scan/{id}` | GET | Status/resultado do scan |
| `/api/v3/scan/{id}` | DELETE | Cancelar/remover scan |
| `/api/v3/scan/crawl` | POST | Crawl/discovery |
| `/api/v3/scan/crawl/discover` | POST | Discovery |
| `/api/v3/scan/verify` | POST | Verificação |
| `/api/v3/scan/authenticated` | POST | Scan autenticado |
| `/api/v3/scan/bulk` | POST | Scan em lote |

### 1.4 Formato de Pedido (POST /api/v3/scan)

```json
{
  "url": "https://example.com",
  "scanners": ["headers", "tls", "content"]
}
```

### 1.5 Formato de Resposta

```json
{
  "url": "https://example.com",
  "scannedAt": "2026-06-23T19:02:11Z",
  "duration": 2841,
  "checksRun": 907,
  "summary": {
    "high": 1, "medium": 3, "low": 2, "info": 4, "total": 10
  },
  "findings": [
    {
      "id": "hsts-missing",
      "title": "Missing HTTP Strict Transport Security",
      "severity": "high",
      "category": "headers",
      "evidence": "Header 'Strict-Transport-Security' not present.",
      "fixSteps": [
        "Add Strict-Transport-Security to all HTTPS responses.",
        "Set max-age to at least 31536000."
      ]
    }
  ]
}
```

### 1.6 Categorias de Verificação (905+ checks, 18 categorias)

| Categoria | Checks | Descrição |
|-----------|--------|-----------|
| Headers | 149 | CSP, HSTS, X-Frame-Options, referrer policy, permissions policy |
| SSL | 15 | Certificate chain, signature algorithm, issuer, expiry |
| TLS | 22 | Protocol version, cipher suite, ALPN, OCSP stapling |
| Content | 156 | XSS sinks, reflected params, open redirects, mixed content |
| Cookies | 38 | Secure, HttpOnly, SameSite, scope, __Host-/__Secure- prefixes |
| Config | 25 | Server banner, framework fingerprint, exposed debug endpoints |
| Info Disclosure | 58 | Source maps, .env files, .git exposure, stack traces |
| DNS | 28 | SPF, DMARC, DKIM, DNSSEC, CAA, dangling CNAMEs |
| Email | 37 | MX records, SMTP TLS, SPF alignment, spoofing surface |
| API | 64 | CORS policy, rate-limit headers, GraphQL introspection, OpenAPI |
| Code | 120 | Inline JS patterns, vulnerable library versions, leaked tokens |
| Secrets | 62 | AWS keys, Stripe, GitHub, OpenAI, generic high-entropy strings |
| AI Code | 37 | Placeholder auth, disabled TLS verification, weak crypto |
| Client-side | 26 | DOM XSS sinks, postMessage origin checks, unsafe-inline CSP |
| Supply Chain | 49 | Exposed lock files, dependency manifests, build artifacts |
| Host Validation | 13 | Open redirects, SSRF via Host header, subdomain takeover |
| Reputation | 3 | Google Web Risk lookup |
| Active Probing | 5 | Opt-in: XSS, SQLi, template injection, command injection, open redirects |

### 1.7 Limites e Planos

| Plano | Scans/Dia | Bulk (URLs/request) | Webhooks | Self-host |
|-------|-----------|---------------------|----------|-----------|
| Free | 25 | 5 | ✓ | ✓ |
| Paid | Aumentado | 100 | ✓ | ✓ |

- **Tempo de scan**: <3s típico
- **Rate limits**: Não documentados publicamente em detalhe
- **Histórico**: Sem limite no plano gratuito

### 1.8 Termos e Restrições
- **Uso autorizado**: "For authorized security testing only" (rodapé do site)
- **Dados enviados**: O scanner roda nos servidores deles; não guarda credenciais de scans autenticados (mantidas em memória apenas para o scan)
- **Telemetria**: Sem telemetria de produto nem trackers de terceiros
- **Integração**: API pública documentada; playground disponível
- **Comercial**: SaaS com planos pagos; engine open source (GPL-3.0)

### 1.9 Pontos de Atenção para CyberTrace
- ✅ API REST/JSON bem documentada
- ✅ Bearer token auth padrão
- ✅ Resultados determinísticos (mesmo finding ID = mesma regra)
- ✅ Evidência bruta incluída
- ✅ Fix steps acionáveis
- ✅ Exportação SARIF nativa
- ⚠️ Scans correm na cloud — alvo deve ser acessível publicamente
- ⚠️ Active probing opt-in apenas
- ⚠️ GPL-3.0 implica obrigações se código for distribuído
- ❓ Rate limits exactos não publicados
- ❓ Quotas por plano não totalmente documentadas
- ❓ Termos de integração em produto desktop de terceiros não explícitos

### 1.10 Fontes
- https://vulnradar.dev/ (página principal)
- https://vulnradar.dev/docs/api (documentação API)
- https://github.com/VulnRadar/vulnradar.dev (repositório)

---

## 2. Shodan

### 2.1 Identificação
- **Website**: https://developer.shodan.io/
- **API Base**: https://api.shodan.io
- **Documentação**: https://developer.shodan.io/api

### 2.2 Autenticação
- **Método**: API Key como query parameter (`?key=YOUR_API_KEY`)
- **Alternativa**: Header `Authorization: Bearer <key>` (menos comum)

### 2.3 Endpoints Relevantes

| Endpoint | Descrição |
|----------|-----------|
| `/shodan/host/{ip}` | Informação detalhada sobre um IP |
| `/shodan/host/search` | Busca de hosts |
| `/shodan/host/count` | Contagem de resultados |
| `/shodan/ports` | Portas monitoradas |
| `/shodan/protocols` | Protocolos monitorados |
| `/shodan/info` | Informação da conta/quotas |
| `/dns/domain/{domain}` | Informação DNS |
| `/dns/resolve` | Resolução de hostnames |

### 2.4 Dados Disponíveis (Host Information)
- Portas abertas
- Serviços/banners
- Versões SSL/TLS
- Localização geográfica (país, cidade, coordenadas)
- Organização/ISP
- Vulnerabilidades conhecidas (CVEs)
- Tecnologias web detectadas
- Certificados SSL
- Hostnames associados

### 2.5 Planos e Limites

| Plano | Preço | Query Credits | Scan Credits | Monitoramento |
|-------|-------|---------------|--------------|---------------|
| Free | $0 | 100/mês | 0 | Não |
| Membership | $69/vida | Ilimitado | 100/mês | Limitado |
| API Subscription | $59/mês | Ilimitado | Ilimitado | Sim |
| Enterprise | Custom | Custom | Custom | Sim |

- **Query credits**: Consumidos em buscas e lookup de host
- **Scan credits**: Consumidos ao pedir scan de portas específico
- **Rate limit**: Não publicado explicitamente; bom uso recomendado

### 2.6 Função no CyberTrace
**Inteligência de infraestrutura** — não scanner de vulnerabilidades web.

Shodan fornece:
- Superfície de ataque exposta (portas, serviços)
- Informação de certificados SSL/TLS
- Geolocalização e organização
- CVEs conhecidos associados a serviços/versões
- Tecnologias detectadas

**Não deve ser apresentado como**:
- Scanner de vulnerabilidades de aplicação web
- Confirmação automática de vulnerabilidades
- Substituto de análise de headers/security config

### 2.7 Restrições de Integração
- Termos de serviço: https://www.shodan.io/terms
- Uso comercial requer plano pago
- Não redistribuir dados brutos sem autorização
- Atribuição necessária

### 2.8 Fontes
- https://developer.shodan.io/
- https://developer.shodan.io/api
- https://www.shodan.io/pricing

---

## 3. Guardr

### 3.1 Identificação
- **Website**: https://guardr.io/
- **Documentação API**: https://guardr.io/docs/api/
- **Preços**: https://guardr.io/pricing/

### 3.2 Autenticação
- **Método**: Header `X-API-Key: your_key_here`
- **Chaves**: Obtidas em Dashboard → API Access
- **Enrollment tokens**: Para distribuição de chaves por site (WordPress plugin)

### 3.3 Endpoints Principais

| Endpoint | Método | Auth | Descrição |
|----------|--------|------|-----------|
| `/v1/scan/:domain` | GET | Opcional | Resultado cached (sem key: grade+score apenas) |
| `/v1/scan` | POST | Obrigatória | Trigger fresh scan |
| `/v1/account` | GET | Obrigatória | Info da conta, plano, quotas, chaves |
| `/v1/sites` | GET | Obrigatória | Sites monitorados |
| `/v1/sites` | POST | Obrigatória | Adicionar site monitorado |
| `/v1/sites/:domain` | DELETE | Obrigatória | Remover site |
| `/v1/enroll` | POST | Token | Resgatar enrollment token |

### 3.4 Formato de Pedido (POST /v1/scan)
```json
{
  "domain": "example.com",
  "path": "/checkout"
}
```

### 3.5 Formato de Resposta (com API Key)
```json
{
  "domain": "example.com",
  "scanned_at": "2026-04-18T10:00:00.000Z",
  "grade": "C",
  "score": 61,
  "categories": {
    "tls": 90,
    "headers": 40,
    "cookies": 100,
    "dns": 80,
    "exposure": 100
  },
  "issues": [
    {
      "title": "Missing: content-security-policy",
      "severity": "high",
      "category": "Security Headers",
      "description": "...",
      "remediation": {
        "summary": "...",
        "effort": "requires-planning",
        "snippets": [...]
      }
    }
  ],
  "issues_truncated": false,
  "total_issues": 4,
  "secrets_found": []
}
```

### 3.6 Categorias de Verificação
1. **TLS** — Certificados, HSTS, configuração SSL
2. **Headers** — Security headers (CSP, HSTS, X-Frame-Options, etc.)
3. **Cookies** — Flags Secure, HttpOnly, SameSite
4. **DNS** — DNSSEC, CAA records
5. **Exposure** — Arquivos expostos (.env, .git), secrets em JS bundles

### 3.7 Planos e Limites

| Plano | Sites | Scan Quota | Janela | API Keys | Status Pages |
|-------|-------|------------|--------|----------|--------------|
| Free | 1 | 1/domain | 6 horas | 2 | 3 por site + private |
| All Sites | 1 grátis + $3/mês por site extra | 1/domain | 6 horas | 2 | 3 por site + private |

- **Rate limit**: 60 req/min (burst) com API key
- **Público (sem key)**: 5 req/dia por IP
- **Scan quota**: 1 scan por domínio por janela de 6h
- **Cache**: Resultados cached por 1 hora

### 3.8 Termos e Restrições Críticas

#### ⚠️ CONDICIONAL — Requer Validação Antes de Integração Comercial

1. **Termos de Serviço**: https://guardr.io/terms/ — não analisados em detalhe
2. **Política de Privacidade**: https://guardr.io/privacy/
3. **Uso da API em produto de terceiros**: Não explicitamente documentado
4. **Apresentação de resultados**: Não confirmado se permitido exibir resultados Guardr dentro de aplicação desktop de terceiros
5. **Autorização escrita**: Pode ser necessária para uso comercial/integração
6. **Dados de scans**: Propriedade dos dados não clarificada

### 3.9 Pontos de Atenção para CyberTrace
- ✅ API REST/JSON simples
- ✅ Header auth padrão
- ✅ Resultados com remediação e snippets
- ✅ Plano gratuito funcional (1 site)
- ✅ Grade/score compreensíveis
- ⚠️ **Fornecedor condicionado** — termos de integração não validados
- ⚠️ Quotas restritivas (1 scan/domínio/6h)
- ⚠️ Apenas domínios (não URLs arbitrárias com path/query complexos)
- ⚠️ Cache de 1h — resultados não são real-time
- ❓ Termos de uso comercial/integração não confirmados
- ❓ Propriedade dos dados de scan
- ❓ Permissão para re-exibir resultados em UI própria

### 3.10 Fontes
- https://guardr.io/docs/api/ (documentação API completa)
- https://guardr.io/pricing/ (preços)
- https://guardr.io/terms/ (termos - não analisados)

---

## 4. Fornecedores Alternativos Investigados

### 4.1 SecurityHeaders.com
- **Status**: API gratuita encerrada em abril 2026
- **Migração**: Guardr documenta migração direta
- **Conclusão**: Não viável

### 4.2 Mozilla Observatory
- **API**: https://observatory.mozilla.org/api
- **Funcão**: Security headers, TLS, CSP
- **Limitações**: Rate limits estritos, sem plano comercial claro
- **Conclusão**: Complementar apenas, não principal

### 4.3 SSL Labs (Qualys)
- **API**: https://github.com/ssllabs/ssllabs-scan
- **Funcão**: Análise profunda SSL/TLS
- **Limitações**: Lento, rate limits, não para integração em tempo real
- **Conclusão**: Referência para TLS, não para scans regulares

### 4.4 ImmuniWeb
- **Website**: https://www.immuniweb.com/
- **API**: Disponível comercialmente
- **Conclusão**: Requer avaliação comercial separada

### 4.5 Intruder.io
- **Website**: https://intruder.io/
- **API**: Disponível
- **Conclusão**: Requer avaliação comercial separada

---

## 5. Matriz Comparativa

| Critério | VulnRadar | Shodan | Guardr |
|----------|-----------|--------|--------|
| **Tipo** | Web vuln scanner | Internet intelligence | Security headers + config |
| **API** | REST/JSON | REST/JSON | REST/JSON |
| **Auth** | Bearer token | API key (query/header) | X-API-Key header |
| **Plano gratuito** | 25 scans/dia | 100 queries/mês | 1 site, 1 scan/6h |
| **Resultados** | Findings detalhados + evidence | Host intel + CVEs | Grade, score, issues |
| **Evidência** | Raw response evidence | Banner/service data | Remediation snippets |
| **Exportação** | SARIF, JSON, compliance | JSON, CSV | JSON |
| **Active scan** | Opt-in (5 checks) | Não | Não |
| **Self-host** | Sim (GPL-3.0) | Não | Não |
| **Integração desktop** | Documentada (playground) | Documentada | Não explicitamente |
| **Termos claros** | "Authorized testing only" | Comercial = pago | ⚠️ Não validados |
| **Latência típica** | <3s | <1s (lookup) | 5-15s (fresh scan) |
| **Cobertura** | 905+ checks, 18 cat. | Portas, serviços, CVEs | 5 categorias |

---

## 6. Recomendações para CyberTrace

### 6.1 Fornecedores Aprovados para MVP

1. **VulnRadar** — **Principal** (web vulnerability scanning)
   - API madura, documentada, playground
   - Resultados ricos com evidência e fix steps
   - Self-host opção futura
   - ⚠️ Validar rate limits e termos de integração desktop

2. **Shodan** — **Complementar** (infrastructure intelligence)
   - Dados de superfície de ataque, certificados, CVEs
   - Não substitui web vuln scanning
   - Plano Membership ($69 lifetime) viável para uso individual

### 6.2 Fornecedor Condicionado

3. **Guardr** — **Condicionado**
   - Só integrar após:
     - Confirmar termos permitem integração em produto desktop de terceiros
     - Confirmar permissão para re-exibir resultados na UI do CyberTrace
     - Validar propriedade dos dados de scan
     - Obter autorização escrita se necessária

### 6.3 Não Incluídos no MVP

- Mozilla Observatory (rate limits, sem SLA)
- SSL Labs (latência, não para uso regular)
- Fornecedores comerciais (Intruder, ImmuniWeb) — avaliação separada

---

## 7. Questões em Aberto (Blocking)

| ID | Pergunta | Fornecedor | Impacto |
|----|----------|------------|---------|
| Q1 | Quais são os rate limits exactos da API v3? | VulnRadar | Desenho de quota handling |
| Q2 | Termos permitem integração em app desktop comercial/gratuita? | VulnRadar | Viabilidade legal |
| Q3 | Termos permitem re-exibir resultados na UI própria? | Guardr | **Bloqueador** para Guardr |
| Q4 | Propriedade dos dados de scan? | Guardr | Compliance/privacidade |
| Q5 | Autorização escrita necessária para integração? | Guardr | Processo legal |
| Q6 | Rate limits da API Shodan para uso contínuo? | Shodan | Desenho de throttle |

---

## 8. Próximos Passos

1. Contactar VulnRadar para clarificar Q1, Q2
2. Contactar Guardr para clarificar Q3, Q4, Q5 — **antes de qualquer código**
3. Testar APIs na prática (spike) para validar formatos e latências
4. Documentar decisões em `APPROVED-DECISIONS.md`