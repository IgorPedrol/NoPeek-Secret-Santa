<div align="center">

<img src="docs/play-store/nopeek-feature-graphic-1024x500.png" alt="NoPeek - Secret Santa Banner" width="760" />

# 🎄 NoPeek - Secret Santa

**Ecossistema completo de Amigo Secreto focado em Privacidade by Design, links ultra-curtos criptografados em domínio próprio (`nopeeksanta.app/a7K9mP`) e entrega multicanal com custo zero de API**  
App Android Nativo · API REST Stateless · Edge Web & Encurtador KV na Cloudflare

<p>
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android" />
</p>
<p>
  <img src="https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB" alt="React" />
  <img src="https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white" alt="TypeScript" />
  <img src="https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white" alt="Vite" />
  <img src="https://img.shields.io/badge/Cloudflare_Workers-F38020?style=for-the-badge&logo=cloudflare&logoColor=white" alt="Cloudflare Workers" />
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker" />
  <img src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle" />
</p>
<p>
  <img src="https://img.shields.io/badge/Criptografia-AES--256--GCM_+_Base62-DA2C38?style=flat-square" alt="AES-256-GCM + Base62" />
  <img src="https://img.shields.io/badge/Links_Curtos-Cloudflare_KV_(TTL_30d)-059669?style=flat-square" alt="Cloudflare KV TTL 30d" />
  <img src="https://img.shields.io/badge/Domínio-nopeeksanta.app-065F46?style=flat-square" alt="nopeeksanta.app" />
  <img src="https://img.shields.io/badge/Idiomas-PT_%7C_ES_%7C_EN_%7C_FR-043F2E?style=flat-square" alt="PT | ES | EN | FR" />
</p>

</div>

---

## 🌟 Por que o NoPeek é Diferente?

A maioria dos aplicativos e sites de Amigo Secreto exige cadastro com e-mail/senha, cria salas com PIN ou armazena nomes e telefones de toda a família em bancos de dados permanentes. O **NoPeek - Secret Santa** foi projetado com **Privacidade by Design**, arquitetura distribuída na borda (*Edge*) e experiência polida para publicação na **Google Play Store**:

- **Zero Banco de Dados de Usuários:** não há cadastro, contas, tabelas de participantes nem logs com dados pessoais. Todo o sorteio ocorre em memória RAM na API e é descartado imediatamente após gerar os tokens criptografados.
- **Links Ultra-Curtos Criptografados (`https://nopeeksanta.app/a7K9mP` — ~30 chars):** cada resultado é cifrado em **AES-256-GCM + AAD + Base62 v3** e encurtado em lote via **Cloudflare KV** sob um código aleatório de 6 caracteres com **autodestruição automática em 30 dias (`expirationTtl`)**. O KV armazena **apenas o token opaco criptografado** (zero nomes ou pares legíveis) e, se o encurtador estiver indisponível, o back-end aciona automaticamente um **fallback transparente** para o link stateless completo (`/r/<token>`).
- **Sorteio Matemático com Exclusões Mútuas (`A ⇄ B`):** combina o **Algoritmo de Sattolo (*O(n)*)** (ciclo único fechado onde ninguém tira a si mesmo) com **Backtracking Aleatorizado + heurística MRV** (*Minimum Remaining Values*) quando há restrições bidirecionais entre participantes, detectando instantaneamente combinações sem solução (`HTTP 422`).
- **Fila Relâmpago Multicanal (Custo R$ 0 de API):**
  - **Com telefone:** 1 toque abre direto a conversa da pessoa no WhatsApp / WhatsApp Business com o convite pronto, mantendo botões discretos de **`Outros apps`** (*Share Sheet* nativo) e **`Copiar`** logo abaixo;
  - **Sem telefone:** abre direto o ***Share Sheet* nativo do Android** (Instagram Direct, Telegram, WhatsApp, SMS, E-mail) + **`Copiar convite`**;
  - **Avanço automático (`ON_RESUME`):** ao retornar ao app depois de enviar, o progresso marca o participante e avança sozinho para o próximo;
  - **Auto-inclusão em 1 toque (`+ Me incluir`):** lê o cartão *"Meu perfil"* (`ContactsContract.Profile.CONTENT_URI`) sem pedir permissões extras e lembra o nome/telefone do organizador **estritamente no aparelho** (`allowBackup="false"`).
- **Pronto para Escala Global:** normalização internacional de telefones de qualquer país com **Google `libphonenumber`** (incluindo suporte automático a celulares brasileiros legados de 8 dígitos salvos pelo WhatsApp e sugestão inteligente de DDD local) + adaptação automática de idioma (**Português, Espanhol, Inglês e Francês**) e moeda local.

---

## 🧭 Arquitetura do Ecossistema

```mermaid
flowchart LR
    A["App Android<br/>(Kotlin + Compose)"] -->|"POST /api/v1/sorteios/preparar"| B["API Stateless<br/>(Spring Boot 4 · Render Docker)"]
    B -->|"POST /api/shorten (lote AES-256-GCM)"| C["Cloudflare Worker<br/>(nopeeksanta.app)"]
    C <-->|"Código 6 chars · TTL 30d"| D[("Cloudflare KV<br/>(somente ciphertext)")]
    A -->|"Fila Relâmpago<br/>(WhatsApp · Instagram · Telegram)"| E["Convidado abre<br/>nopeeksanta.app/a7K9mP"]
    E -->|"GET /api/resolve/a7K9mP"| C
    E -->|"POST /api/v1/revelar"| B
    F["Cloudflare Cron Worker<br/>(*/12 min)"] -->|"GET /api/v1/health"| B
```

---

## 🎞️ Animações e Interatividade em Ação

<div align="center">
<table>
  <tr>
    <th align="center">Splash Animada com Neve</th>
    <th align="center">Transição Light ⇄ Dark Theme</th>
    <th align="center">Revelação Natalina na Web</th>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/anim-splash.gif" alt="Animação da tela de Splash do NoPeek com neve e meia natalina" width="245" />
    </td>
    <td align="center">
      <img src="docs/screenshots/anim-theme-toggle.gif" alt="Animação de troca entre tema claro e escuro com ícone Sol e Lua" width="245" />
    </td>
    <td align="center">
      <img src="docs/screenshots/anim-web-reveal.gif" alt="Animação da página web revelando o amigo secreto de Fulano (Sicrano)" width="245" />
    </td>
  </tr>
  <tr>
    <td align="center"><sub>Entrada com <i>spring bounce</i>, balanço da Meia D e neve em <code>Canvas</code></sub></td>
    <td align="center"><sub>Rotação <i>spring</i> Lua Preta ⇄ Sol Branco + tema Floresta Esmeralda</sub></td>
    <td align="center"><sub>Abertura da meia de Natal revelando <b>Fulano → Sicrano</b> e ocultação</sub></td>
  </tr>
</table>
</div>

<details>
<summary>🎬 <b>Ver vídeo completo em 60 FPS da página de revelação</b></summary>
<br />

https://github.com/user-attachments/assets/30be9200-1b77-47b3-83b8-b2a0f6a2e231

</details>

---

## 📱 Telas do Aplicativo Android

Interface construída em **Jetpack Compose + Material 3** com tipografia **Plus Jakarta Sans** embutida offline, cabeçalho **Tailwind Emerald** (`#065F46` → `#043F2E`) com trilha limpa de etapas, folha inferior elevada, modo foco automático ao abrir o teclado (`adjustResize`) e suporte completo a **Light Clean & Dark 1**:

<div align="center">
<table>
  <tr>
    <th align="center">1. Boas-vindas (1º Acesso)</th>
    <th align="center">2. Etapa 1 — Contatos (Light)</th>
    <th align="center">3. Etapa 1 — Selecionados (Dark)</th>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/app-01-welcome.png" alt="Tela de boas-vindas Como Funciona o NoPeek" width="245" />
    </td>
    <td align="center">
      <img src="docs/screenshots/app-02-setup-light.png" alt="Tela de montagem do grupo no tema claro com Fulano, Sicrano e Beltrano" width="245" />
    </td>
    <td align="center">
      <img src="docs/screenshots/app-03-selected-dark.png" alt="Aba de participantes selecionados no tema escuro Floresta Esmeralda" width="245" />
    </td>
  </tr>
  <tr>
    <td align="center"><sub>Onboarding em tela cheia no 1º uso e acessível pelo botão <code>?</code></sub></td>
    <td align="center"><sub>Abas Contatos/Selecionados, inclusão em 1 toque (<code>ContactsContract.Profile</code>) e busca em foco</sub></td>
    <td align="center"><sub>Revisão, edição de nome de exibição e suporte a participantes sem telefone</sub></td>
  </tr>
</table>

<table>
  <tr>
    <th align="center">4. Etapa 2 — Exclusões Mútuas (A ⇄ B)</th>
    <th align="center">5. Etapa 3 — Fila Relâmpago Multicanal</th>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/app-04-exclusions.png" alt="Tela de exclusões mútuas com restrição entre Fulano e Beltrano" width="245" />
    </td>
    <td align="center">
      <img src="docs/screenshots/app-05-delivery-queue.png" alt="Tela da Fila Relâmpago de envio via WhatsApp, Outros apps e Copiar" width="245" />
    </td>
  </tr>
  <tr>
    <td align="center"><sub>Restrição bidirecional automática (<code>Fulano ⇄ Beltrano</code>)</sub></td>
    <td align="center"><sub>Envio direto no WhatsApp, <b>Outros apps</b> (Instagram/Telegram/SMS), <b>Copiar</b> e avanço via <code>ON_RESUME</code></sub></td>
  </tr>
</table>
</div>

---

## 🎄 Página Web (`nopeeksanta.app`) & Política de Privacidade

Experiência mobile-first em **React 19 + TypeScript + Vite** servida globalmente na borda do **Cloudflare Workers (Static Assets + KV)** em **`https://nopeeksanta.app`**, totalmente alinhada à paleta **Tailwind Emerald** e tipografia **Plus Jakarta Sans** do app Android:

- **Resolução na borda (~10 ms):** ao abrir `https://nopeeksanta.app/a7K9mP`, o Worker resolve o código curto no KV mantendo a URL curta limpa na barra do navegador e carrega imediatamente um dos **6 estilos de meia natalina** com o **Presente Espiando (*"NoPeek!"*)**.
- **Tema Claro / Escuro sem rastreamento:** alternância **Light Clean / Dark 1** com o mesmo botão animado **Sol/Lua** do app Android, mantida **100% em memória** (zero `localStorage` e zero cookies).
- **Conformidade Google Play Store:** rota pública [`https://nopeeksanta.app/privacy`](https://nopeeksanta.app/privacy) em **4 idiomas (`EN / PT / ES / FR`)** com total transparência *Data Safety*.

<div align="center">
<table>
  <tr>
    <th align="center">Hora da Revelação (Fechada)</th>
    <th align="center">Amigo Secreto Revelado</th>
    <th align="center">Política de Privacidade (<code>/privacy</code>)</th>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/web-01-reveal-closed.png" alt="Página web com meia de Natal fechada aguardando toque" width="245" />
    </td>
    <td align="center">
      <img src="docs/screenshots/web-02-reveal-opened.png" alt="Página web exibindo que Fulano tirou Sicrano" width="245" />
    </td>
    <td align="center">
      <img src="docs/screenshots/web-03-privacy-policy.png" alt="Página pública de Política de Privacidade multilíngue" width="245" />
    </td>
  </tr>
  <tr>
    <td align="center"><sub>Paleta Emerald, meia com Presente Espiando, botão Sol/Lua e aviso anti-spoiler</sub></td>
    <td align="center"><sub>Cache apenas em memória da aba para esconder/mostrar sem nova requisição</sub></td>
    <td align="center"><sub>Cabeçalho Emerald + Light/Dark e transparência <i>Data Safety</i> em <b>EN / PT / ES / FR</b></sub></td>
  </tr>
</table>
</div>

---

## 🔐 Segurança, Criptografia e Performance

- **Criptografia Autenticada (AES-256-GCM + AAD + Base62 v3):**
  - Empacotamento binário compacto autenticado via **AAD (Additional Authenticated Data)** carregando a versão do protocolo e o estilo da meia;
  - Validação criptográfica contra adulteração (`400 Bad Request`) e expiração embutida (`410 Gone`);
  - Autenticação entre back-end e Worker de encurtamento via cabeçalho `X-Shortener-Key` com comparação *timing-safe*.
- **Privacidade & Hardening:**
  - Cabeçalhos de segurança na borda (`Referrer-Policy: no-referrer`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Cache-Control: no-store` em `/r/*` e `/api/*`);
  - *Rate Limiting* em memória por IP na API (`429 Too Many Requests` + `Retry-After`), limite de *payload* de `64 KB` (`413 Content Too Large`) e erros padronizados em **RFC 7807 (`ProblemDetail`)** sem vazamento de dados pessoais;
  - No Android: `android:allowBackup="false"`, HTTPS estrito (`cleartextTrafficPermitted="false"`), telefones mascarados (`****0001`), R8/ProGuard habilitado e limpeza imediata da lista da RAM após gerar a fila.
- **Zero Cold Start:**
  - **Cloudflare Cron Worker** (`cloudflare/keep-alive-worker`) disparando `GET /api/v1/health` a cada 12 minutos;
  - Container Docker JRE 21 Alpine não-root otimizado (`-XX:+UseSerialGC`, `-XX:+TieredCompilation`, `-XX:TieredStopAtLevel=1`, `lazy-initialization`) + *warm-up* silencioso ao abrir o app Android.

---

## 🏗️ Estrutura do Monorepo

```text
NoPeek-Secret-Santa/
├── android/                        # App nativo Android (Kotlin + Jetpack Compose + Material 3, MVVM + Clean Architecture)
├── backend/                        # API REST stateless (Kotlin 2.4 + Spring Boot 4 / JVM 21 + Dockerfile Alpine não-root)
├── frontend/
│   ├── src/                        # Página natalina de revelação + /privacy (React 19 + TypeScript + Vite)
│   ├── worker/index.ts             # Cloudflare Worker: /api/shorten (lote) + /api/resolve/:code via KV (TTL 30d)
│   ├── public/_headers             # Cabeçalhos de segurança na borda (Referrer-Policy, no-store, DENY)
│   └── wrangler.jsonc              # Configuração Workers Static Assets, Custom Domains (nopeeksanta.app) e KV
├── cloudflare/
│   └── keep-alive-worker/          # Worker Cron Trigger (*/12 * * * *) mantendo a API no Render sempre aquecida
├── docs/
│   ├── play-store/                 # Assets oficiais da Google Play Store (ícone 512x512 e Feature Graphic 1024x500)
│   └── screenshots/                # Capturas de tela e GIFs animados do ecossistema
├── render.yaml                     # Blueprint IaC do serviço Docker no Render
└── .env.example                    # Modelo de variáveis de ambiente para desenvolvimento local
```

---

## 🧰 Stack Tecnológica

| Camada | Tecnologias |
| --- | --- |
| **📱 Android** | Kotlin, Jetpack Compose, Material 3, Plus Jakarta Sans, Coroutines/StateFlow, Retrofit, OkHttp, `libphonenumber`, `ContactsContract.Profile`, R8/ProGuard |
| **⚙️ Back-end** | Kotlin 2.4 (JVM 21), Spring Boot 4, Gradle Kotlin DSL, AES-256-GCM + AAD, `libphonenumber`, JUnit 5, Docker (Alpine), Render |
| **🎄 Web & Edge** | React 19, TypeScript, Vite, Cloudflare Workers (Static Assets, KV Short Links, Cron Trigger & Observability), SVGs vetoriais natalinos, i18n (PT/ES/EN/FR), WCAG 2.2 |

---

## 🧪 Testes Automatizados

- **Back-end:** `cd backend && ./gradlew test` — sorteio com 10.000 iterações, exclusões mútuas e detecção de casos impossíveis (`422`), criptografia AES-256-GCM Base62 v3 + AAD, expiração, encurtamento em lote com fallback stateless, mensagens nos 4 idiomas, normalização internacional E.164 + celulares BR legados de 8 dígitos e *rate limiting* por IP.
- **Front-end:** `cd frontend && npm run build` — validação TypeScript estrita (`tsc -b`) e bundle de produção para Cloudflare Workers Static Assets.
- **Android:** `DrawViewModelTest` (`testDebugUnitTest` ou direto no Android Studio) — validação de participantes, exclusões mútuas, telefones internacionais, Fila Relâmpago (`ON_RESUME`) e inclusão rápida em 1 toque via `ContactsContract.Profile` + persistência local.
