<div align="center">

<img src="docs/play-store/nopeek-feature-graphic-1024x500.png" alt="NoPeek - Secret Santa Banner" width="760" />

# 🎄 NoPeek - Secret Santa

**Ecossistema completo e 100% stateless (zero banco de dados) para sorteios de Amigo Secreto com privacidade real, links criptografados e experiência global**  
App Android Nativo · API REST Stateless · Página Web em `nopeeksanta.app` (Cloudflare Workers)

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
  <img src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle" />
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker" />
</p>
<p>
  <img src="https://img.shields.io/badge/Arquitetura-100%25_Stateless-065F46?style=flat-square" alt="100% Stateless" />
  <img src="https://img.shields.io/badge/Criptografia-AES--256--GCM_+_Base62-DA2C38?style=flat-square" alt="AES-256-GCM + Base62" />
  <img src="https://img.shields.io/badge/Domínio-nopeeksanta.app-059669?style=flat-square" alt="nopeeksanta.app" />
  <img src="https://img.shields.io/badge/Idiomas-PT_%7C_ES_%7C_EN_%7C_FR-043F2E?style=flat-square" alt="PT | ES | EN | FR" />
</p>

</div>

---

## 🌟 Por que o NoPeek é Diferente?

A maioria dos aplicativos e sites de Amigo Secreto exige cadastro com e-mail/senha, cria salas com PIN ou armazena nomes e telefones de toda a família em bancos de dados permanentes. O **NoPeek - Secret Santa** resolve isso com engenharia **Privacy by Design**:

- **Zero Banco de Dados (100% Stateless):** toda a operação ocorre exclusivamente em memória RAM. Assim que o sorteio gera os tokens criptografados, todos os nomes, telefones e pares são descartados imediatamente do servidor — no app Android, apenas o atalho opcional `+ Me incluir` guarda o nome/telefone do próprio organizador **estritamente no aparelho** (`allowBackup="false"`).
- **Links Curtos Criptografados em Domínio Próprio (`nopeeksanta.app/r/...`):** o próprio link individual carrega o resultado autenticado em **AES-256-GCM + Base62 v3** com data de expiração embutida — codificado apenas com caracteres alfanuméricos (`0-9A-Za-z`) para nunca quebrar a formatação de links no WhatsApp, Instagram ou Telegram.
- **Sorteio Matemático com Exclusões Mútuas (`A ⇄ B`):** combina o **Algoritmo de Sattolo (*O(n)*)** (ciclo único fechado onde ninguém tira a si mesmo) com **Backtracking Aleatorizado + heurística MRV** quando há restrições entre pares, detectando instantaneamente combinações sem solução (`HTTP 422`).
- **Fila Relâmpago Multicanal (WhatsApp, Instagram, Telegram e Share Sheet — Custo R$ 0 de API):**
  - **Com telefone:** 1 toque abre direto o chat no WhatsApp/WhatsApp Business, com botões discretos de **`Outros apps`** (*Share Sheet* nativo) e **`Copiar`** logo abaixo;
  - **Sem telefone:** abre direto o ***Share Sheet* nativo do Android** (Instagram Direct, Telegram, WhatsApp, SMS, E-mail) + cópia rápida;
  - Ao voltar ao app (`ON_RESUME`), o progresso avança automaticamente para o próximo participante, e o atalho **`+ Me incluir`** lê `ContactsContract.Profile.CONTENT_URI` para auto-inclusão em 1 toque.
- **Pronto para Escala Global:** normalização internacional de telefones de qualquer país com **Google `libphonenumber`** (incluindo suporte automático a celulares brasileiros legados de 8 dígitos do WhatsApp e sugestão de DDD local) + adaptação automática de idioma (**Português, Espanhol, Inglês e Francês**) e moeda local.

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

Design construído em **Jetpack Compose + Material 3** com tipografia **Plus Jakarta Sans** embutida offline, cabeçalho Emerald com trilha limpa de etapas, folha inferior elevada e suporte automático ao tema do sistema (**Light Clean & Dark 1**):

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
    <td align="center"><sub>Filtro em abas, inclusão em 1 toque (<code>ContactsContract.Profile</code>), busca em foco e cards Emerald</sub></td>
    <td align="center"><sub>Revisão, edição de nome de exibição e suporte a participantes sem número</sub></td>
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
    <td align="center"><sub>Envio direto no WhatsApp, <b>Outros apps</b> (Instagram/Telegram/SMS), <b>Copiar</b> e avanço automático via <code>ON_RESUME</code></sub></td>
  </tr>
</table>
</div>

---

## 🎄 Telas da Página Web (`nopeeksanta.app`) & Política de Privacidade

Experiência mobile-first em **React 19 + TypeScript + Vite** hospedada globalmente no **Cloudflare Workers (Static Assets)** em **`https://nopeeksanta.app`**, alinhada à paleta **Tailwind Emerald (`#065F46` → `#043F2E`)** e tipografia **Plus Jakarta Sans** do app Android, com meia natalina de **Presente Espiando (*"NoPeek!"*)** (6 estilos sorteados no token), alternância **Light Clean / Dark 1** via botão animado **Sol/Lua** (100% em memória, zero `localStorage` e zero cookies), acessibilidade WCAG 2.2 e rota pública [`/privacy`](https://nopeeksanta.app/privacy):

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

## 🏗️ Visão Geral do Monorepo

```text
NoPeek-Secret-Santa/
├── android/              # App nativo Android (Kotlin + Jetpack Compose + Material 3, MVVM + Clean Architecture)
├── backend/              # API REST stateless (Kotlin 2.4 + Spring Boot 4 / JVM 21, Arquitetura em Camadas)
├── frontend/             # Página natalina de revelação + /privacy (React 19 + Vite · Cloudflare Workers Static Assets)
├── cloudflare/           # Cloudflare Worker Keep-Alive (Cron Trigger a cada 12 min em /api/v1/health)
├── docs/
│   ├── play-store/       # Assets oficiais da Google Play Store (ícone 512x512 e Feature Graphic 1024x500)
│   └── screenshots/      # Capturas de tela e demonstrações animadas do ecossistema
├── render.yaml           # Blueprint de infraestrutura do back-end Docker no Render
├── docker-compose.yml    # Ambiente opcional da Evolution API v2 para testes locais de disparo automático
└── .env.example          # Modelo de variáveis de ambiente para desenvolvimento local
```

---

## 🔐 Destaques de Arquitetura, Segurança e Performance

- **Privacidade by Design:** `Cache-Control: no-store` na revelação e em `/r/*`, `Referrer-Policy: no-referrer` (impede vazamento do token na URL via cabeçalho *Referer*), zero `localStorage`/cookies na web (inclusive no tema Claro/Escuro), telefones mascarados (`****0001`), `android:allowBackup="false"`, HTTPS estrito (`cleartextTrafficPermitted="false"`) e limpeza imediata da lista da memória após gerar a fila.
- **Criptografia Autenticada Compacta (AES-256-GCM + AAD + Base62):**
  - Empacotamento binário v3 em **Base62 estritamente alfanumérico**, reduzindo a URL em ~45% e garantindo links 100% clicáveis em qualquer mensageiro;
  - Prefixo autenticado via **AAD (Additional Authenticated Data)** carregando a versão do protocolo e o estilo da meia de Natal;
  - Validação criptográfica contra adulteração (`400 Bad Request`) e expiração automática (`410 Gone`).
- **Hardening contra Abuso na API:** *Rate Limiting* em memória por IP (janela deslizante retornando `429 Too Many Requests` + `Retry-After`), limite máximo de *payload* de `64 KB` (`413 Content Too Large`), erros padronizados em **RFC 7807 (`ProblemDetail`)** sem vazamento de dados pessoais e isolamento condicional do endpoint de disparo automático (`WHATSAPP_PROVIDER=evolution`).
- **Eliminação de Cold Start & Edge Global:** front-end servido na borda global da **Cloudflare** em `nopeeksanta.app` + **Cloudflare Worker Cron Trigger** (`*/12 * * * *`) mantendo a API no Render sempre aquecida (`GET /api/v1/health`), somados ao container JRE 21 Alpine otimizado (`-XX:+UseSerialGC`, `-XX:+TieredCompilation`, `-XX:TieredStopAtLevel=1`, `lazy-initialization`) e ao *warm-up* silencioso ao abrir o app Android.

---

## 🧰 Stack Tecnológica

| Módulo | Tecnologias |
| --- | --- |
| **📱 Android** | Kotlin, Jetpack Compose, Material 3, Plus Jakarta Sans, Coroutines/StateFlow, Retrofit, OkHttp, `libphonenumber`, R8/ProGuard |
| **⚙️ Back-end** | Kotlin 2.4 (JVM 21), Spring Boot 4, Gradle Kotlin DSL, AES-256-GCM, `libphonenumber`, JUnit 5, Docker, Render |
| **🎄 Web & Edge** | React 19, TypeScript, Vite, Cloudflare Workers (Static Assets + Cron Trigger), SVGs vetoriais natalinos, i18n nativo (PT/ES/EN/FR), WCAG 2.2 |

---

## 🧪 Testes Automatizados

- **Back-end:** `cd backend && ./gradlew test` (sorteio com 10.000 iterações, exclusões mútuas e detecção de casos impossíveis, criptografia Base62 v3 + AAD, expiração, normalização internacional E.164 + celulares BR legados de 8 dígitos, *rate limiting* por IP e cliente HTTP mockado).
- **Front-end:** `cd frontend && npm run build` (validação TypeScript estrita + bundle de produção para Cloudflare Workers Static Assets).
- **Android:** suíte `DrawViewModelTest` executável via Gradle (`testDebugUnitTest`) ou diretamente no Android Studio (incluindo testes de inclusão rápida via `ContactsContract.Profile` e persistência local do perfil do organizador).
