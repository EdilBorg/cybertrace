# CyberTrace — Requisitos de Segurança

## 1. Princípios Fundamentais

| Princípio | Descrição |
|-----------|-----------|
| **Zero Trust Local** | A aplicação não confia em inputs do utilizador, respostas de APIs, nem no ambiente de execução |
| **Defesa em Profundidade** | Múltiplas camadas de validação, sanitização e contenção |
| **Princípio do Menor Privilégio** | Cada componente acede apenas ao estritamente necessário |
| **Falha Segura** | Erros não expõem dados sensíveis nem deixam estado inconsistente |
| **Auditoria Completa** | Todas as operações sensíveis são registadas |

---

## 2. Validação de Alvos (Target Validation)

### 2.1 Regras de Aceitação

| Regra | Implementação | Erro |
|-------|---------------|------|
| **URL válida** | RFC 3986 + WHATWG URL Standard | `INVALID_URL` |
| **Esquema HTTPS obrigatório** | Apenas `https://` aceite | `INSECURE_SCHEME` |
| **Domínio resolvível** | DNS A/AAAA record existe | `DNS_UNRESOLVABLE` |
| **Não localhost** | Bloquear `localhost`, `127.0.0.0/8`, `::1` | `LOCALHOST_BLOCKED` |
| **Não IP privado** | Bloquear RFC 1918 (`10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`) | `PRIVATE_IP_BLOCKED` |
| **Não link-local** | Bloquear `169.254.0.0/16`, `fe80::/10` | `LINK_LOCAL_BLOCKED` |
| **Não reservado** | Bloquear `0.0.0.0/8`, `224.0.0.0/4`, `240.0.0.0/4`, `::/128`, `::ffff:0:0/96`, `100::/64` | `RESERVED_IP_BLOCKED` |
| **Não multicast** | Bloquear `224.0.0.0/4`, `ff00::/8` | `MULTICAST_BLOCKED` |

### 2.2 Proteção Contra DNS Rebinding

1. **Resolução no momento da validação** — Resolver DNS imediatamente antes do scan
2. **Revalidação pós-redirecionamento** — Após cada redirect HTTP, re-resolver e revalidar o IP final
3. **Cache TTL curto** — Cache DNS interno com TTL ≤ 60s
4. **Bloqueio de IPs internos em redirects** — Se redirect apontar para IP privado/link-local/reservado → abortar

### 2.3 Scope Definition

| Campo | Tipo | Validação |
|-------|------|-----------|
| `target_url` | String | URL válida HTTPS, passa validações 2.1 |
| `allowed_paths` | List<String> | Paths permitidos (prefix match), default `["/"]` |
| `excluded_paths` | List<String> | Paths excluídos (regex), default `[]` |
| `max_depth` | Integer | 1-10, default 3 |
| `follow_redirects` | Boolean | Default `true`, com revalidação 2.2 |
| `max_redirects` | Integer | 1-20, default 10 |

---

## 3. Autorização (Authorization)

### 3.1 Modelo de Autorização

```json
{
  "authorization_id": "uuid",
  "asset_id": "uuid",
  "target_url": "https://example.com",
  "scope": { ... },
  "authorized_by": "Nome do responsável",
  "authorization_type": "WRITTEN | VERBAL | TICKET_REFERENCE | CONTRACT",
  "reference": "Ticket #1234 / Contrato XYZ / Email de 2026-01-15",
  "evidence_path": "/path/to/signed-doc.pdf (opcional)",
  "confirmed_at": "2026-12-14T10:00:00Z",
  "confirmed_by": "user_id",
  "expires_at": "2027-12-14T10:00:00Z (opcional)",
  "active_scan_allowed": false,
  "active_scan_confirmed_at": null,
  "active_scan_confirmed_by": null
}
```

### 3.2 Regras Obrigatórias

| Regra | Descrição |
|-------|-----------|
| **Autorização explícita** | Nenhum scan sem registo de autorização válido |
| **Scope binding** | Autorização vinculada a asset + scope específico |
| **Responsável identificado** | Nome e contacto do autorizador |
| **Evidência opcional** | Anexo de documento assinado, referência a ticket, etc. |
| **Expiração** | Autorizações expiram (configurável, default 1 ano) |
| **Active scan opt-in** | `active_scan_allowed: false` por default |
| **Confirmação dupla active scan** | Requer `active_scan_confirmed_by` separado |

### 3.3 Validação Pré-Scan

```java
// Pseudocódigo de validação
boolean canScan(Asset asset, ScanRequest request) {
    Authorization auth = authorizationRepo.findActiveByAsset(asset.id);
    if (auth == null) throw new AuthorizationException("NO_AUTHORIZATION");
    if (auth.isExpired()) throw new AuthorizationException("AUTHORIZATION_EXPIRED");
    if (!auth.scope.covers(request.targetUrl)) throw new AuthorizationException("OUT_OF_SCOPE");
    if (request.isActiveScan() && !auth.activeScanAllowed) throw new AuthorizationException("ACTIVE_SCAN_NOT_AUTHORIZED");
    if (request.isActiveScan() && auth.activeScanConfirmedBy == null) throw new AuthorizationException("ACTIVE_SCAN_NOT_CONFIRMED");
    return true;
}
```

---

## 4. Privacidade e Credenciais (Privacy & Credentials)

### 4.1 API Keys — Armazenamento

| Requisito | Implementação |
|-----------|---------------|
| **Nunca em texto simples** | Não guardar em BD, config files, logs |
| **Armazenamento seguro** | Java `KeyStore` (PKCS12) ou OS keyring (libsecret/keychain/credman) |
| **Acesso em runtime** | Desencriptar apenas em memória, zeroizar após uso |
| **Rotação** | Suportar atualização sem reiniciar app |
| **Auditoria de acesso** | Log de *quando* e *qual* chave foi usada (não o valor) |

### 4.2 API Keys — Em Trânsito

| Requisito | Implementação |
|-----------|---------------|
| **Apenas HTTPS** | Recusar HTTP para endpoints de fornecedores |
| **Header auth** | Preferir `Authorization: Bearer` ou header customizado |
| **Não em query string** | Evitar `?api_key=` — expõe em logs de proxy/server |
| **Timeouts** | Connect 10s, Read 60s, Idle 30s |

### 4.3 Sanitização de Logs

```java
// Padrão de sanitização
class LogSanitizer {
    static String sanitize(String input) {
        return input
            .replaceAll("(?i)(api[_-]?key|token|secret|password|authorization)[\"':\\s]+[^\\s\"']+", "$1=***REDACTED***")
            .replaceAll("Bearer\\s+[A-Za-z0-9._-]+", "Bearer ***REDACTED***")
            .replaceAll("X-API-Key:\\s*[^\\s]+", "X-API-Key: ***REDACTED***");
    }
}
```

**Campos a sanitizar sempre**: `Authorization`, `X-API-Key`, `api_key`, `token`, `secret`, `password`, `apikey`, `access_token`, `refresh_token`, `client_secret`

### 4.4 Dados Sensíveis em Pedidos/Respostas

| Dado | Tratamento |
|------|------------|
| Cookies de sessão | Não enviar a fornecedores; não guardar |
| Headers `Authorization` | Não reenviar; sanitizar em logs |
| Corpos POST com PII | Não enviar a fornecedores salvo autorização explícita |
| Respostas com PII | Truncar/anonimizar antes de persistir |
| JWTs | Não logar; não persistir |

### 4.5 Consentimento para Envio Externo

- **Dialog explícito** antes do primeiro envio a cada fornecedor
- **Granularidade**: Por fornecedor, por asset
- **Revogação**: Utilizador pode revogar a qualquer momento
- **Registo**: Guardar consentimento com timestamp e versão dos termos

---

## 5. Quotas e Falhas (Quotas & Failures)

### 5.1 Respeito aos Limites dos Fornecedores

| Fornecedor | Limite Conhecido | Estratégia |
|------------|------------------|------------|
| VulnRadar | 25 scans/dia (free), bulk 5/request | Queue local, persistir quota remaining |
| Shodan | 100 queries/mês (free), 60 req/min | Cache agressivo (24h), batch lookups |
| Guardr | 1 scan/domain/6h, 60 req/min | Respeitar `Retry-After`, cache 1h |

### 5.2 Comportamento Perante Quota Excedida

- **NUNCA repetir automaticamente** — falha visível para o utilizador
- **Exibir informação clara**: quota, reset time, upgrade URL se disponível
- **Preservar estado**: Scan fica `QUOTA_EXCEEDED`, pode ser reenviado manualmente
- **Não consumir quota de outros fornecedores** — isolamento por provider

### 5.3 Isolamento de Falhas

```
┌─────────────────────────────────────┐
│         Scan Orchestrator           │
├─────────┬─────────┬─────────────────┤
│ VulnRadar│ Shodan │    Guardr       │
│ Connector│Connector│   Connector     │
└────┬────┴────┬────┴────────┬────────┘
     │         │             │
     ▼         ▼             ▼
┌─────────────────────────────────────┐
│     Result Aggregator (isolado)     │
│  - Partial results preserved        │
│  - Per-provider error tracked       │
│  - No cascade failures              │
└─────────────────────────────────────┘
```

### 5.4 Estados de Operação

| Estado | Significado | Ação Utilizador |
|--------|-------------|-----------------|
| `PENDING` | Na queue | Aguardar |
| `RUNNING` | Em execução | Aguardar / Cancelar |
| `COMPLETED` | Sucesso | Ver resultados |
| `PARTIAL` | Alguns providers falharam | Ver resultados parciais, retry falhados |
| `QUOTA_EXCEEDED` | Quota esgotada | Aguardar reset / Upgrade plano |
| `FAILED` | Erro irrecuperável | Ver erro, retry manual |
| `CANCELLED` | Cancelado pelo user | Reenviar se desejado |
| `UNAUTHORIZED` | API key inválida | Atualizar credenciais |
| `OUT_OF_SCOPE` | Alvo fora da autorização | Rever autorização/scope |

---

## 6. Limitações da Análise Remota

### 6.1 Requisitos de Conectividade

> **Regra Fundamental**: Fornecedores cloud (VulnRadar, Guardr) precisam de alcançar o alvo via Internet pública.

| Cenário | Suportado MVP? | Notas |
|---------|----------------|-------|
| Website público (HTTPS) | ✅ Sim | Caso principal |
| Website com WAF/bot protection | ⚠️ Parcial | Pode bloquear scanner; detetar e avisar |
| Website só acessível por VPN | ❌ Não | Fora do scope MVP |
| Rede privada (10.x, 192.168.x) | ❌ Não | Bloqueado na validação 2.1 |
| Localhost/desenvolvimento | ❌ Não | Bloqueado na validação 2.1 |
| Firewall bloqueia scanners conhecidos | ⚠️ Parcial | Resultados incompletos; marcar como tal |
| Requer autenticação (login) | ⚠️ VulnRadar only | Active authenticated scan opt-in |

### 6.2 Comunicação ao Utilizador

- **No UI de "Analisar Site"**: Aviso visível se alvo pode não ser acessível
- **Nos resultados**: Flag `reachability: "CONFIRMED" | "UNCERTAIN" | "BLOCKED"`
- **Na documentação**: Secção "Limitações conhecidas" visível

---

## 7. Classificação de Dados (Data Classification)

| Classificação | Exemplos | Proteção |
|---------------|----------|----------|
| **Pública** | Domínios, IPs públicos, headers de resposta públicos | Padrão |
| **Interna** | Configurações de scan, preferências utilizador | Acesso autenticado local |
| **Confidencial** | API keys, tokens, autorizações assinadas | Encriptação em repouso + chave derivada de password utilizador |
| **Restrita** | Credenciais de scans autenticados (user/pass, cookies) | **Nunca persistir**; apenas memória durante scan |

---

## 8. Auditoria e Logging de Segurança

### 8.1 Eventos a Auditar (Security Log)

| Evento | Campos Mínimos |
|--------|----------------|
| `AUTHORIZATION_CREATED` | auth_id, asset_id, authorized_by, target_url, scope_hash |
| `AUTHORIZATION_EXPIRED` | auth_id, reason |
| `SCAN_INITIATED` | scan_id, asset_id, providers, user_id, auth_id |
| `SCAN_COMPLETED` | scan_id, status, findings_count, duration_ms |
| `SCAN_FAILED` | scan_id, provider, error_code, error_message_sanitized |
| `API_KEY_ADDED` | provider, key_id (masked), user_id |
| `API_KEY_REMOVED` | provider, key_id (masked), user_id |
| `CONSENT_GIVEN` | provider, asset_id, user_id, terms_version |
| `CONSENT_REVOKED` | provider, asset_id, user_id |
| `SETTINGS_CHANGED` | setting_key, old_value_hash, new_value_hash, user_id |
| `REPORT_GENERATED` | report_id, format, filter_hash, user_id |
| `DATA_EXPORT` | export_type, record_count, user_id |

### 8.2 Proteção do Log de Segurança

- **Append-only** — não modificável após escrita
- **Integridade** — HMAC encadeado ou assinatura periódica
- **Retenção** — Configurável (default 1 ano)
- **Acesso** — Apenas utilizador admin/local

---

## 9. Checklist de Validação (Security Review Gate)

Antes de qualquer release, confirmar:

- [ ] Validação de alvos implementada e testada (unit + integration)
- [ ] DNS rebinding protection testado com mocks
- [ ] Autorização obrigatória enforceada em todos os paths de scan
- [ ] Active scan bloqueado sem confirmação dupla
- [ ] API keys nunca em logs, BD, ou config files
- [ ] Sanitização de logs testada com payloads maliciosos
- [ ] Quota handling testado com mocks de 429/quota_exceeded
- [ ] Falha de um provider não afeta outros (teste de caos)
- [ ] Limitações de conectividade documentadas e visíveis na UI
- [ ] Security log append-only e íntegro
- [ ] Consentimento granular implementado e testado