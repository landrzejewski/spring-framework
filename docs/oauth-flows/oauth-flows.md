---
marp: true
lang: pl
title: OAuth 2.0 / 2.1 i OpenID Connect — wszystkie flow
description: Przegląd wszystkich wariantów flow OAuth 2.0 / 2.1 oraz OpenID Connect — do samodzielnej nauki
paginate: true
size: 16:9
style: |
  :root {
    --ink: #1d2433;
    --muted: #5b6478;
    --accent: #2f5bd3;
    --accent-soft: #e8eefc;
    --ok: #1f7a4d;
    --ok-soft: #e3f4ea;
    --warn: #9a5b00;
    --warn-soft: #fdf1dc;
    --bad: #b3261e;
    --bad-soft: #fbe4e2;
    --line: #dde2ec;
  }
  section {
    font-family: "Inter", "Segoe UI", system-ui, -apple-system, sans-serif;
    color: var(--ink);
    background: #ffffff;
    font-size: 21px;
    line-height: 1.42;
    padding: 36px 60px 40px;
    justify-content: flex-start;
  }
  section::after { color: var(--muted); font-size: 15px; }
  h1 { color: var(--ink); font-size: 36px; margin: 0 0 10px; letter-spacing: -0.01em; }
  h2 { color: var(--accent); font-size: 17px; text-transform: uppercase; letter-spacing: .08em; margin: 0 0 4px; font-weight: 600; }
  h3 { font-size: 22px; margin: 8px 0 4px; }
  p { margin: 6px 0; }
  strong { color: var(--ink); }
  a { color: var(--accent); }
  code { background: #f1f3f8; color: #24324f; border-radius: 4px; padding: 0 .25em; font-size: .88em; }
  pre { background: #f5f7fb; border: 1px solid var(--line); border-radius: 10px; padding: 10px 16px; font-size: 15px; line-height: 1.45; margin: 6px 0; }
  pre code { background: transparent; color: #1d2433; padding: 0; }
  table { border-collapse: collapse; font-size: 16px; width: 100%; display: table; margin: 6px 0; }
  th { background: var(--accent-soft); color: var(--ink); text-align: left; }
  th, td { border: 1px solid var(--line); padding: 4px 9px; vertical-align: top; }
  tr:nth-child(even) td { background: #fafbfd; }
  ul, ol { margin: 4px 0; padding-left: 1.2em; }
  li { margin: 2px 0; }
  blockquote { border-left: 4px solid var(--accent); background: var(--accent-soft); color: var(--ink); margin: 10px 0; padding: 8px 16px; font-style: normal; }
  blockquote p { margin: 2px 0; }
  .badge { display: inline-block; font-size: 13px; font-weight: 700; letter-spacing: .06em; text-transform: uppercase; padding: 2px 10px; border-radius: 999px; vertical-align: middle; margin-left: 8px; }
  .ok   { background: var(--ok-soft);   color: var(--ok); }
  .warn { background: var(--warn-soft); color: var(--warn); }
  .bad  { background: var(--bad-soft);  color: var(--bad); }
  .cols { display: grid; grid-template-columns: 1fr 1fr; gap: 32px; }
  .cols3 { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 20px; }
  .cols4 { display: grid; grid-template-columns: 1fr 1fr 1fr 1fr; gap: 16px; }
  .card { border: 1px solid var(--line); border-radius: 12px; padding: 8px 14px; background: #fbfcfe; }
  .card h3 { margin-top: 2px; }
  .muted { color: var(--muted); }
  .lead { font-size: 1.05em; color: var(--ink); }
  .mermaid { display: flex; justify-content: center; margin-top: 2px; line-height: normal; }
  .mermaid:not([data-done]) { visibility: hidden; }
  .mermaid svg { width: 100%; height: 470px; }
  .mermaid.mid svg { height: 400px; }
  .mermaid.short svg { height: 340px; }
  .mermaid.tiny svg { height: 230px; }
  .mermaid.roles svg { height: 300px; }
  section.small { font-size: 18px; }
  section.small h1 { font-size: 32px; }
  section.small pre { font-size: 14px; }
  section.small table { font-size: 14.5px; }
---

<script type="module">
import mermaid from 'https://cdn.jsdelivr.net/npm/mermaid@11/dist/mermaid.esm.min.mjs';
mermaid.initialize({
  startOnLoad: false,
  theme: 'base',
  securityLevel: 'loose',
  themeVariables: {
    fontFamily: 'Inter, Segoe UI, system-ui, sans-serif',
    fontSize: '15px',
    primaryColor: '#e8eefc',
    primaryBorderColor: '#2f5bd3',
    primaryTextColor: '#1d2433',
    lineColor: '#5b6478',
    actorBkg: '#e8eefc',
    actorBorder: '#2f5bd3',
    noteBkgColor: '#fdf1dc',
    noteBorderColor: '#d9a441',
    signalColor: '#1d2433',
    signalTextColor: '#1d2433'
  },
  sequence: { mirrorActors: false, messageMargin: 26, boxMargin: 8, noteMargin: 8, actorMargin: 70 }
});
const nodes = document.querySelectorAll('.mermaid');
let i = 0;
for (const el of nodes) {
  const src = el.textContent;
  try {
    const { svg } = await mermaid.render('mmd-' + (i++), src);
    el.innerHTML = svg;
  } catch (e) {
    el.textContent = 'Mermaid: ' + String(e);
  }
  el.setAttribute('data-done', '');
}
</script>

## Wprowadzenie

# Jaki problem rozwiązuje OAuth?

<p class="lead">Wyobraź sobie aplikację do drukowania zdjęć, która potrzebuje dostępu do Twoich zdjęć w usłudze chmurowej. Jak dać jej ten dostęp?</p>

<div class="cols">
<div class="card">

### Podejście naiwne: oddaj hasło

Aplikacja prosi o login i hasło do chmury, a potem loguje się jako Ty.

- dostaje **pełny** dostęp do konta, choć potrzebuje tylko zdjęć
- nie da się ograniczyć, **co** może zrobić i **jak długo**
- żeby odebrać dostęp, musisz zmienić hasło, co wyloguje też wszystkie inne aplikacje
- Twoje hasło leży teraz w bazie kolejnej firmy, a jej wyciek to wyciek Twojego konta

</div>
<div class="card">

### OAuth: deleguj dostęp

Aplikacja przekierowuje Cię do chmury. Tam logujesz się i zgadzasz na „odczyt zdjęć”. Chmura wydaje aplikacji **token dostępu**.

- token daje tylko wybrany zakres, np. `photos.read`
- token wygasa po kilku minutach lub godzinach
- dostęp odbierasz jednym kliknięciem w ustawieniach chmury
- hasło widzi **wyłącznie** chmura, aplikacja nigdy go nie poznaje

</div>
</div>

> **OAuth 2.0** (RFC 6749) to standard **delegowania dostępu** (autoryzacji): odpowiada na pytanie „co ta aplikacja może zrobić w moim imieniu?”. Nie mówi, *kto* jest zalogowany. Do tego służy nakładka **OpenID Connect**, omówiona na końcu.

---

<!-- _class: small -->

## Podstawy

# Cztery role w OAuth

<p>Ogólny schemat z RFC 6749. Każdy flow omawiany dalej to inny sposób realizacji kroków B–C, czyli tego, jaki „dowód zgody” klient pokazuje serwerowi.</p>

<div class="mermaid roles">
sequenceDiagram
  participant C as Client (aplikacja)
  participant RO as Resource Owner (użytkownik)
  participant AS as Authorization Server
  participant RS as Resource Server (API)
  C->>RO: A. prośba o dostęp
  RO-->>C: B. zgoda (authorization grant)
  C->>AS: C. grant + uwierzytelnienie klienta
  AS-->>C: D. access token
  C->>RS: E. żądanie z access tokenem
  RS-->>C: F. chroniony zasób
</div>

<div class="cols4">
<div class="card">

### Resource Owner
Właściciel danych, zwykle człowiek. To on decyduje, czy aplikacja dostanie dostęp, i wyraża **zgodę** (consent).

</div>
<div class="card">

### Client
Aplikacja, która chce dostępu (WWW, SPA, mobile, backend). „Klient” to aplikacja, **nie** użytkownik.

</div>
<div class="card">

### Authorization Server
Loguje użytkownika, pyta o zgodę i **wydaje tokeny**. Np. Keycloak, Auth0, Okta, Entra ID.

</div>
<div class="card">

### Resource Server
API z danymi. Przyjmuje żądania z tokenem i sprawdza: czy token jest ważny, czy jest dla mnie (`aud`), czy ma właściwy `scope`.

</div>
</div>

---

## Podstawy

# Typy klientów: confidential i public

<p class="lead">Najważniejsze pytanie przy wyborze flow brzmi: <strong>czy aplikacja potrafi bezpiecznie przechować sekret?</strong></p>

<div class="cols">
<div class="card">

### Confidential client <span class="badge ok">ma sekret</span>

Kod działa **na serwerze**, do którego użytkownik nie ma dostępu. Dlatego aplikacja może trzymać `client_secret` albo klucz prywatny i udowodnić serwerowi autoryzacji, że to naprawdę ona.

- aplikacje webowe z backendem (np. Spring MVC, Thymeleaf)
- usługi backendowe komunikujące się ze sobą (M2M)
- sposoby uwierzytelnienia: `client_secret`, `private_key_jwt`, certyfikat mTLS

</div>
<div class="card">

### Public client <span class="badge warn">nie ma sekretu</span>

Kod działa **u użytkownika**: w przeglądarce, na telefonie, na komputerze. Każdy może go pobrać, zdekompilować albo podejrzeć w DevTools, więc „sekret” wpisany w kod nie jest żadnym sekretem.

- SPA (React, Angular), aplikacje mobilne i desktopowe, CLI
- nie uwierzytelnia się sekretem, bo nie może
- ochronę zapewniają **PKCE** i ścisłe sprawdzanie `redirect_uri`

</div>
</div>

**Rejestracja klienta.** Zanim aplikacja użyje OAuth, administrator rejestruje ją w serwerze autoryzacji. Klient dostaje identyfikator `client_id`, a serwer zapisuje: typ klienta, dozwolone adresy powrotu `redirect_uri`, dozwolone flow (grant types) i zakresy (`scope`).

---

<!-- _class: small -->

## Podstawy

# Kanały komunikacji i endpointy

<div class="cols">
<div>

### Front channel
Komunikacja **przez przeglądarkę użytkownika**, czyli przekierowania HTTP 302 i parametry w URL. Wygodna, ale niezaufana: URL-e trafiają do historii, logów i nagłówka `Referer`, a użytkownik lub złośliwe rozszerzenie mogą je zmienić. Przez front channel przesyła się więc tylko rzeczy krótkotrwałe i bezużyteczne same w sobie, np. jednorazowy `code`.

</div>
<div>

### Back channel
**Bezpośrednie połączenie HTTPS** między serwerem klienta a serwerem autoryzacji, bez udziału przeglądarki. Tutaj klient może się uwierzytelnić i tędy przekazywane są tokeny. Cała sztuka bezpiecznego OAuth polega na tym, żeby tokeny szły back channelem.

</div>
</div>

| Endpoint | Kanał | Do czego służy |
|---|---|---|
| `/authorize` | front | logowanie użytkownika i ekran zgody, zwraca `code` |
| `/token` | back | wymiana grantu (kodu, refresh tokenu, poświadczeń) na tokeny |
| `/device_authorization` | back | rozpoczęcie flow dla urządzeń bez przeglądarki (RFC 8628) |
| `/par` | back | wcześniejsze przesłanie parametrów autoryzacji (RFC 9126) |
| `/introspect` | back | API pyta: „czy ten token jest ważny i co zawiera?” (RFC 7662) |
| `/revoke` | back | unieważnienie tokenu, np. przy wylogowaniu (RFC 7009) |
| `/userinfo` | back | dane profilu zalogowanego użytkownika (OIDC) |
| `/.well-known/openid-configuration` | back | metadane serwera: adresy endpointów, algorytmy, obsługiwane flow |
| `jwks_uri` | back | klucze publiczne do sprawdzania podpisów tokenów JWT |

---

<!-- _class: small -->

## Podstawy

# Tokeny

<div class="cols3">
<div class="card">

### Access token
**Przepustka do API.** Klient dołącza go do każdego żądania w nagłówku `Authorization: Bearer ...`.

- żyje krótko (zwykle 5–60 minut)
- **JWT**: API sprawdza podpis lokalnie, kluczem z JWKS
- **opaque** (losowy ciąg): API pyta serwer przez `/introspect`
- zawiera `scope` (uprawnienia), `aud` (dla którego API), `exp` (ważność)
- jest przeznaczony **dla API**; klient nie powinien go interpretować

</div>
<div class="card">

### Refresh token
**Służy do zdobycia nowego access tokenu** bez ponownego logowania użytkownika.

- żyje dłużej (godziny, dni)
- wysyłany **wyłącznie** do `/token`, nigdy do API
- jest cenniejszy niż access token, więc wymaga lepszej ochrony: rotacji albo powiązania z klientem
- nie każdy flow go wydaje

</div>
<div class="card">

### ID token (OIDC)
**Potwierdzenie zalogowania**: informuje klienta, kto i kiedy się zalogował.

- zawsze JWT, podpisany przez serwer
- przeznaczony **dla klienta**, nie dla API
- pola: `iss`, `sub`, `aud`, `exp`, `nonce`, `auth_time`
- istnieje tylko w OpenID Connect

</div>
</div>

> **Bearer** znaczy „okaziciel”: kto ma token, ten może go użyć, tak jak z gotówką. Dlatego tokeny muszą żyć krótko, podróżować tylko po HTTPS i, gdzie się da, być powiązane z kluczem klienta (DPoP, mTLS).

---

<!-- _class: small -->

## Podstawy

# Kluczowe parametry, które zobaczysz w każdym flow

| Parametr | Gdzie | Znaczenie |
|---|---|---|
| `client_id` | wszędzie | publiczny identyfikator aplikacji, nadany przy rejestracji |
| `client_secret` | `/token` | hasło aplikacji; mają je tylko klienci confidential |
| `response_type` | `/authorize` | czego klient oczekuje z `/authorize`: `code` (kod autoryzacji), dawniej też `token` |
| `grant_type` | `/token` | jakim „dowodem” klient wymienia się na token: `authorization_code`, `client_credentials`, `refresh_token`… |
| `redirect_uri` | `/authorize`, `/token` | adres, na który serwer odeśle przeglądarkę z kodem; musi **dokładnie** pasować do zarejestrowanego |
| `scope` | `/authorize`, `/token` | lista żądanych uprawnień rozdzielona spacjami, np. `openid profile orders.read` |
| `state` | `/authorize` → callback | losowa wartość od klienta, odsyłana bez zmian; chroni przed CSRF, czyli podrzuceniem cudzego kodu |
| `code` | callback → `/token` | jednorazowy, krótkotrwały (~1 min) kod autoryzacji wymieniany na tokeny |
| `code_challenge` / `code_verifier` | `/authorize` / `/token` | para PKCE: skrót sekretu wysłany na początku i sam sekret wysłany na końcu |
| `nonce` | `/authorize` → ID token | losowa wartość wiążąca ID token z konkretną próbą logowania (OIDC) |
| `audience` / `resource` | `/authorize`, `/token` | dla którego API ma być token (RFC 8707) |

---

<!-- _class: small -->

## Przegląd

# Mapa wszystkich flow (grant types)

**Flow** (albo *grant*) to scenariusz, w którym klient zdobywa token. Różnią się tym, czy jest użytkownik, jaki to typ klienta i co klient przedstawia jako dowód.

| Flow | `grant_type` w `/token` | Użytkownik | Typ klienta | Status |
|---|---|---|---|---|
| Authorization Code + PKCE | `authorization_code` | tak, w przeglądarce | każdy | <span class="badge ok">zalecany</span> |
| Client Credentials | `client_credentials` | nie ma | confidential | <span class="badge ok">zalecany</span> |
| Device Authorization | `…:grant-type:device_code` | tak, na innym urządzeniu | każdy | <span class="badge ok">zalecany</span> |
| Refresh Token | `refresh_token` | już się zalogował | każdy | <span class="badge ok">zalecany</span> |
| Token Exchange | `…:grant-type:token-exchange` | pośrednio (jego token) | confidential | <span class="badge warn">specjalistyczny</span> |
| JWT / SAML Bearer | `…:grant-type:jwt-bearer` / `saml2-bearer` | pośrednio (asercja) | confidential | <span class="badge warn">specjalistyczny</span> |
| CIBA | `urn:openid:params:grant-type:ciba` | tak, na telefonie | confidential | <span class="badge warn">specjalistyczny</span> |
| Implicit | brak (`response_type=token`) | tak | public | <span class="badge bad">przestarzały</span> |
| Password (ROPC) | `password` | tak, podaje hasło klientowi | każdy | <span class="badge bad">przestarzały</span> |

<span class="muted">`…` = `urn:ietf:params:oauth`.</span>
**Zalecany**: używaj w nowych projektach. **Specjalistyczny**: dla konkretnych scenariuszy. **Przestarzały**: usunięty w OAuth 2.1, nie używaj w nowych projektach.

---

## Authorization Code <span class="badge ok">zalecany</span>

# Authorization Code: przebieg

<p>Najważniejszy flow OAuth. Użytkownik loguje się <strong>na stronie serwera autoryzacji</strong>, a aplikacja dostaje tylko jednorazowy kod, który wymienia na tokeny bezpośrednim połączeniem serwer–serwer.</p>

<div class="mermaid">
sequenceDiagram
  autonumber
  actor U as Użytkownik
  participant B as Przeglądarka
  participant C as Klient (backend)
  participant AS as Authorization Server
  participant RS as Resource Server
  U->>B: klika „Zaloguj”
  B->>C: GET /login
  C-->>B: 302 do /authorize (client_id, redirect_uri, scope, state)
  B->>AS: GET /authorize?response_type=code...
  AS->>U: ekran logowania i zgody
  U->>AS: login + zgoda
  AS-->>B: 302 do redirect_uri?code=...&amp;state=...
  B->>C: GET /callback?code=...&amp;state=...
  Note over C: sprawdza state
  C->>AS: POST /token (code, redirect_uri, client_id + client_secret)
  AS-->>C: access_token, refresh_token (+ id_token)
  C->>RS: GET /api, Authorization: Bearer access_token
  RS-->>C: dane
</div>

---

<!-- _class: small -->

## Authorization Code <span class="badge ok">zalecany</span>

# Authorization Code: krok po kroku

<div class="cols">
<div>

1. Użytkownik klika „Zaloguj” w aplikacji.
2. Przeglądarka wysyła żądanie do backendu aplikacji.
3. Backend generuje losowy `state`, zapisuje go w sesji i **przekierowuje** przeglądarkę na `/authorize` serwera autoryzacji. W URL są `client_id`, `redirect_uri`, `scope` i `state`.
4. Przeglądarka otwiera stronę serwera autoryzacji. Od tej chwili użytkownik jest „u” serwera, nie u aplikacji.
5. Serwer pokazuje formularz logowania (hasło, MFA, passkey…) i ekran zgody: „Aplikacja X chce: odczyt zamówień”.
6. Użytkownik loguje się i akceptuje. **Aplikacja nie widzi hasła.**

</div>
<div>

<ol start="7">
<li>Serwer przekierowuje przeglądarkę z powrotem na <code>redirect_uri</code>, dołączając jednorazowy <code>code</code> i oryginalny <code>state</code>.</li>
<li>Przeglądarka trafia na callback aplikacji. Backend sprawdza, czy <code>state</code> zgadza się z tym w sesji. Jeśli nie, przerywa (to może być atak CSRF).</li>
<li>Backend wysyła <strong>back channelem</strong> <code>POST /token</code> z kodem, uwierzytelniając się swoim <code>client_secret</code>.</li>
<li>Serwer sprawdza kod (czy ważny, czy nieużyty, czy dla tego klienta i tego <code>redirect_uri</code>) i zwraca tokeny. <strong>Tokeny nigdy nie przechodzą przez przeglądarkę.</strong></li>
<li>Backend wywołuje API, dołączając access token w nagłówku.</li>
<li>API weryfikuje token (podpis, <code>exp</code>, <code>aud</code>, <code>scope</code>) i zwraca dane.</li>
</ol>

</div>
</div>

> **Dlaczego dwa etapy?** Kod przechodzi przez niezaufaną przeglądarkę, ale sam w sobie jest bezużyteczny: żeby wymienić go na token, trzeba się uwierzytelnić jako klient. Token przechodzi już tylko bezpiecznym kanałem.

---

<!-- _class: small -->

## Authorization Code <span class="badge ok">zalecany</span>

# Authorization Code: żądania HTTP

**Krok 3–4:** przekierowanie na `/authorize` (wartości w URL są zakodowane, `%20` = spacja)

```http
GET /authorize?response_type=code&client_id=shop-web&state=af0ifjsldkj
    &redirect_uri=https%3A%2F%2Fshop.example.com%2Fcallback&scope=openid%20orders.read   HTTP/1.1
Host: auth.example.com
```

**Krok 7:** serwer odsyła przeglądarkę z kodem

```http
HTTP/1.1 302 Found
Location: https://shop.example.com/callback?code=SplxlOBeZQQYbYS6WxSbIA&state=af0ifjsldkj
```

**Krok 9–10:** wymiana kodu na tokeny (back channel, klient uwierzytelnia się nagłówkiem Basic `client_id:client_secret`)

```http
POST /token HTTP/1.1
Host: auth.example.com
Authorization: Basic c2hvcC13ZWI6c2VjcmV0
Content-Type: application/x-www-form-urlencoded

grant_type=authorization_code&code=SplxlOBeZQQYbYS6WxSbIA&redirect_uri=https%3A%2F%2Fshop.example.com%2Fcallback
```

```json
{ "access_token": "eyJhbGciOiJSUzI1NiIs...", "token_type": "Bearer", "expires_in": 300,
  "refresh_token": "8xLOxBtZp8...", "scope": "openid orders.read", "id_token": "eyJhbGciOi..." }
```

---

<!-- _class: small -->

## Authorization Code <span class="badge ok">zalecany</span>

# Authorization Code: kiedy używać i na co uważać

<div class="cols">
<div>

### Kiedy
- aplikacja webowa z backendem (klasyczne MVC, BFF)
- użytkownik loguje się w przeglądarce
- aplikacja ma działać **w imieniu użytkownika** i potrzebuje refresh tokenu
- w połączeniu z PKCE: **każdy** klient z użytkownikiem, także SPA i mobile

### Dlaczego jest bezpieczny
- tokeny idą back channelem, więc nie trafiają do historii przeglądarki ani logów
- `code` jest jednorazowy i żyje około minuty
- wymiana `code` wymaga uwierzytelnienia klienta (albo PKCE)
- logowanie odbywa się na stronie serwera autoryzacji, więc MFA, passkeys i SSO działają „za darmo”

</div>
<div>

### Typowe ataki i obrona

**CSRF na callbacku.** Atakujący podsuwa ofierze link z **własnym** kodem, a ofiara zostaje zalogowana na konto atakującego.
→ losowy `state` powiązany z sesją, sprawdzany w kroku 8.

**Przechwycenie kodu** (logi, `Referer`, złośliwa aplikacja z tym samym schematem URL).
→ **PKCE** (następny flow).

**Open redirect.** Atakujący podmienia `redirect_uri` na swój serwer i dostaje kod.
→ serwer porównuje `redirect_uri` znak po znaku z zarejestrowanym.

**Mix-up.** Przy kilku serwerach autoryzacji klient wysyła kod do niewłaściwego.
→ parametr `iss` w odpowiedzi (RFC 9207).

> W **OAuth 2.1** Authorization Code występuje **zawsze z PKCE**, także dla klientów confidential.

</div>
</div>

---

<!-- _class: small -->

## Authorization Code + PKCE <span class="badge ok">zalecany</span>

# PKCE: jaki problem rozwiązuje? (RFC 7636)

<div class="cols">
<div>

### Problem
W zwykłym Authorization Code przechwycony `code` jest bezużyteczny, bo do jego wymiany potrzebny jest `client_secret`.

Ale **klient public** (SPA, aplikacja mobilna) nie ma sekretu. Gdyby atakujący przechwycił kod, mógłby go wymienić na token tak samo jak prawdziwa aplikacja.

Jak można przechwycić kod?
- na telefonie złośliwa aplikacja rejestruje ten sam schemat URL (`myapp://callback`) i dostaje przekierowanie
- kod wycieka przez logi serwera proxy, historię przeglądarki lub nagłówek `Referer`
- złośliwe rozszerzenie przeglądarki czyta URL

</div>
<div>

### Rozwiązanie: jednorazowy sekret na każde logowanie
**PKCE** (Proof Key for Code Exchange, wymawiane „piksi”):

1. Przed logowaniem klient losuje tajną wartość **`code_verifier`** i trzyma ją tylko u siebie, w pamięci.
2. Do `/authorize` wysyła tylko jej **skrót SHA-256**, czyli `code_challenge`. Ze skrótu nie da się odtworzyć oryginału.
3. Serwer zapamiętuje skrót razem z wydanym kodem.
4. Przy wymianie kodu klient wysyła **oryginał**. Serwer liczy jego skrót i porównuje.

> Atakujący, który przechwycił kod, **nie zna `code_verifier`**, bo ten nigdy nie przeszedł przez przeglądarkę. Bez niego kod jest bezwartościowy.

PKCE działa jak sekret klienta, ale tworzony na nowo przy każdym logowaniu. Nie trzeba go nigdzie przechowywać na stałe.

</div>
</div>

---

## Authorization Code + PKCE <span class="badge ok">zalecany</span>

# PKCE: przebieg

<p>Ten sam Authorization Code co wcześniej, tylko z dodatkową parą <code>code_challenge</code> / <code>code_verifier</code>. Żółte notatki to obliczenia wykonywane lokalnie.</p>

<div class="mermaid">
sequenceDiagram
  autonumber
  participant C as Klient (SPA / mobile)
  participant B as Przeglądarka
  participant AS as Authorization Server
  Note over C: code_verifier = losowe 43–128 znaków
  Note over C: code_challenge = BASE64URL(SHA256(code_verifier))
  C->>B: przekierowanie do /authorize
  B->>AS: /authorize?response_type=code, code_challenge, code_challenge_method=S256, state
  Note over AS: zapamiętuje code_challenge razem z code
  AS-->>B: 302 redirect_uri?code=...&amp;state=...
  B->>C: code
  C->>AS: POST /token (code, code_verifier, client_id)
  Note over AS: SHA256(code_verifier) == code_challenge?
  AS-->>C: access_token (+ refresh_token)
</div>

---

<!-- _class: small -->

## Authorization Code + PKCE <span class="badge ok">zalecany</span>

# PKCE: krok po kroku

<div class="cols">
<div>

**Przed krokiem 1.** Klient generuje kryptograficznie losowy `code_verifier` i oblicza z niego `code_challenge`.

1. Klient przekierowuje przeglądarkę na `/authorize`.
2. W URL oprócz zwykłych parametrów są `code_challenge` i `code_challenge_method=S256`. Serwer zapisuje challenge razem z kodem, który zaraz wyda.
3. Po zalogowaniu użytkownika serwer odsyła `code` jak zwykle.
4. Aplikacja odbiera kod z przekierowania i sprawdza `state`.
5. Klient wysyła `POST /token` z kodem i **oryginalnym** `code_verifier`. Klient public nie podaje sekretu, tylko `client_id`.
6. Serwer liczy `SHA256(code_verifier)`. Jeśli wynik zgadza się z zapamiętanym `code_challenge`, wydaje tokeny, a jeśli nie, odrzuca żądanie.

</div>
<div>

```js
// przed krokiem 1 — klient generuje parę
const verifier  = base64url(randomBytes(32));
const challenge = base64url(sha256(verifier));

// krok 2 — /authorize dostaje tylko challenge
//   code_challenge=E9Melhoa2Owv...
//   code_challenge_method=S256

// krok 5 — /token dostaje verifier
//   grant_type=authorization_code
//   code=SplxlOBeZQQY...
//   code_verifier=dBjftJeZ4CVP...
//   client_id=shop-spa
```

### Zasady
- zawsze metoda `S256`; `plain` (bez skrótu) tylko, gdy SHA-256 jest niedostępne
- nowy `code_verifier` przy **każdym** logowaniu
- u klienta confidential PKCE **uzupełnia** sekret, nie zastępuje go
- zastosowanie: SPA, aplikacje mobilne i desktopowe (redirect na `localhost`, własny schemat URL lub universal link), CLI

</div>
</div>

---

## Client Credentials <span class="badge ok">zalecany</span>

# Client Credentials: komunikacja maszyna–maszyna

<p>Najprostszy flow. <strong>Nie ma użytkownika.</strong> Aplikacja prosi o token we własnym imieniu, podając swoje poświadczenia. Typowy przypadek: usługa zamówień wywołuje usługę magazynu.</p>

<div class="mermaid mid">
sequenceDiagram
  autonumber
  participant S as Usługa A (klient)
  participant AS as Authorization Server
  participant RS as Usługa B (Resource Server)
  S->>AS: POST /token, grant_type=client_credentials, scope=inventory.write + uwierzytelnienie klienta
  AS-->>S: access_token (bez refresh_token)
  S->>RS: POST /api/stock, Authorization: Bearer access_token
  RS-->>S: 200 OK
  Note over S: przed wygaśnięciem po prostu pobiera nowy token
</div>

---

<!-- _class: small -->

## Client Credentials <span class="badge ok">zalecany</span>

# Client Credentials: krok po kroku

<div class="cols">
<div>

1. Usługa A wysyła `POST /token` z `grant_type=client_credentials` i żądanym `scope`, uwierzytelniając się swoim `client_id` i sekretem (albo podpisanym JWT lub certyfikatem).
2. Serwer sprawdza poświadczenia i to, czy klient może dostać ten `scope`, i zwraca access token. **Refresh tokenu zwykle nie ma**, bo nie jest potrzebny: klient zawsze może poprosić o nowy token tymi samymi poświadczeniami.
3. Usługa A wywołuje API usługi B z tokenem.
4. Usługa B weryfikuje token i obsługuje żądanie.

```http
POST /token HTTP/1.1
Authorization: Basic b3JkZXJzLXN2YzpzZWNyZXQ=
Content-Type: application/x-www-form-urlencoded

grant_type=client_credentials&scope=inventory.write
```

W tokenie `sub` to zwykle `client_id`. Token reprezentuje **aplikację**, nie człowieka.

</div>
<div>

### Kiedy używać
- komunikacja serwis–serwis w mikroserwisach
- zadania wsadowe, crony, integracje systemów
- wszędzie tam, gdzie aplikacja działa **we własnym imieniu**

### Kiedy nie
- gdy operacja ma być wykonana **w imieniu konkretnego użytkownika** (np. „pokaż zamówienia Jana”). Wtedy potrzebny jest Authorization Code albo Token Exchange.

### Dobre praktyki
- tylko dla klientów **confidential**; nigdy w SPA ani aplikacji mobilnej
- zamiast współdzielonego sekretu lepiej `private_key_jwt` (RFC 7523) albo **mTLS** (RFC 8705)
- minimalny `scope` i osobne `aud` dla każdej usługi docelowej
- **buforuj** token do upływu `expires_in`, zamiast pobierać go przy każdym żądaniu

</div>
</div>

---

## Device Authorization Grant <span class="badge ok">zalecany</span>

# Device Code: urządzenia bez przeglądarki (RFC 8628)

<p>Dla urządzeń, na których trudno się zalogować: Smart TV, konsola, drukarka, narzędzie w terminalu. Urządzenie pokazuje krótki kod, a użytkownik loguje się <strong>na telefonie lub komputerze</strong>.</p>

<div class="mermaid">
sequenceDiagram
  autonumber
  participant D as Urządzenie (TV, CLI)
  participant AS as Authorization Server
  actor U as Użytkownik (telefon)
  D->>AS: POST /device_authorization (client_id, scope)
  AS-->>D: device_code, user_code=WDJB-MJHT, verification_uri, interval=5
  D->>U: „Wejdź na example.com/device i wpisz WDJB-MJHT” (lub kod QR)
  loop co interval sekund
    D->>AS: POST /token (grant_type=...device_code, device_code)
    AS-->>D: 400 authorization_pending
  end
  U->>AS: otwiera verification_uri, loguje się, wpisuje user_code, zgoda
  D->>AS: POST /token (device_code)
  AS-->>D: access_token, refresh_token
</div>

---

<!-- _class: small -->

## Device Authorization Grant <span class="badge ok">zalecany</span>

# Device Code: krok po kroku

<div class="cols">
<div>

1. Urządzenie prosi serwer o rozpoczęcie autoryzacji.
2. Serwer zwraca dwa kody:
   - `device_code`: długi i tajny, zostaje w urządzeniu i służy do odpytywania
   - `user_code`: krótki i czytelny (`WDJB-MJHT`), dla człowieka

   Zwraca też adres `verification_uri` i odstęp odpytywania `interval`.
3. Urządzenie wyświetla adres i `user_code`, często także jako kod QR.
4. Urządzenie co `interval` sekund pyta `/token`: „czy już?”.
5. Dopóki użytkownik nie skończy, serwer odpowiada `authorization_pending`.
6. Użytkownik na telefonie otwiera adres, loguje się, wpisuje `user_code` i akceptuje dostęp.
7. Przy kolejnym zapytaniu urządzenia…
8. …serwer zwraca tokeny. Urządzenie jest zalogowane.

</div>
<div>

```http
POST /device_authorization
client_id=tv-app&scope=video.watch
```
```json
{ "device_code": "GmRhmhcxhwAzkoEqiMEg_DnyEysNkuNhszIySk9eS",
  "user_code": "WDJB-MJHT",
  "verification_uri": "https://example.com/device",
  "expires_in": 1800, "interval": 5 }
```
```http
POST /token
grant_type=urn:ietf:params:oauth:grant-type:device_code
&device_code=GmRhmhcx...&client_id=tv-app
```

### Możliwe odpowiedzi podczas odpytywania
- `authorization_pending`: użytkownik jeszcze nie skończył, czekaj
- `slow_down`: pytasz za często, zwiększ odstęp o 5 s
- `access_denied`: użytkownik odmówił
- `expired_token`: minął czas, zacznij od nowa

**Przykłady:** logowanie w aplikacjach na Smart TV, `gh auth login`, `az login --use-device-code`.
**Ryzyko:** phishing. Atakujący zaczyna flow i namawia ofiarę do wpisania **jego** kodu, więc serwer musi jasno pokazać, kto prosi o dostęp.

</div>
</div>

---

## Refresh Token <span class="badge ok">zalecany</span>

# Refresh Token: odnawianie dostępu

<p>Access token żyje krótko, żeby ograniczyć skutki jego kradzieży. Żeby użytkownik nie musiał co 5 minut logować się ponownie, klient wymienia <strong>refresh token</strong> na nowy access token w tle.</p>

<div class="mermaid mid">
sequenceDiagram
  autonumber
  participant C as Klient
  participant AS as Authorization Server
  participant RS as Resource Server
  C->>RS: GET /api (wygasły access_token)
  RS-->>C: 401 invalid_token
  C->>AS: POST /token, grant_type=refresh_token, refresh_token=RT1
  Note over AS: rotacja: RT1 unieważniony
  AS-->>C: nowy access_token + refresh_token=RT2
  C->>RS: GET /api (nowy access_token)
  RS-->>C: 200 OK
</div>

---

<!-- _class: small -->

## Refresh Token <span class="badge ok">zalecany</span>

# Refresh Token: krok po kroku i bezpieczeństwo

<div class="cols">
<div>

1. Klient wywołuje API z tokenem, który już wygasł.
2. API odpowiada `401` z błędem `invalid_token`.
3. Klient wysyła do `/token` swój refresh token `RT1`. Lepiej odświeżać **zawczasu**, gdy zbliża się `expires_in`, zamiast czekać na błąd.
4. Serwer wydaje nowy access token, a przy **rotacji** także nowy refresh token `RT2`, unieważniając `RT1`.
5. Klient ponawia żądanie z nowym tokenem…
6. …i dostaje dane.

```http
POST /token
grant_type=refresh_token&refresh_token=RT1
&client_id=shop-spa&scope=orders.read
```

Grant `refresh_token` nigdy nie występuje samodzielnie. Zawsze **kontynuuje** inny flow, zwykle Authorization Code albo Device.

</div>
<div>

### Zasady
- przy odświeżeniu można prosić o **węższy** `scope`, nigdy o szerszy
- refresh token unieważniany jest przez `/revoke`, wylogowanie, zmianę hasła lub decyzję administratora
- serwer ustala limity: maksymalny czas bezczynności i maksymalny czas życia sesji

### Klienci public (SPA, mobile)
Refresh token w przeglądarce można ukraść (np. przez XSS). OAuth 2.1 wymaga więc jednego z dwóch zabezpieczeń:

**Rotacja.** Każdy refresh token działa **raz**. Gdy serwer zobaczy ponowne użycie starego tokenu, wie, że ktoś go ukradł, i unieważnia całą „rodzinę” tokenów. Złodziej i ofiara tracą dostęp, a ofiara loguje się ponownie.

**Powiązanie z nadawcą** (DPoP, mTLS). Token działa tylko razem z kluczem prywatnym klienta, więc sam skradziony token jest bezużyteczny.

</div>
</div>

---

<!-- _class: small -->

## Implicit <span class="badge bad">przestarzały</span>

# Implicit: token prosto w przeglądarce

<div class="mermaid tiny">
sequenceDiagram
  autonumber
  participant SPA as SPA (JavaScript)
  participant B as Przeglądarka
  participant AS as Authorization Server
  SPA->>B: przekierowanie do /authorize?response_type=token
  B->>AS: logowanie i zgoda
  AS-->>B: 302 redirect_uri, fragment: access_token=...&amp;expires_in=3600
  B->>SPA: JS odczytuje token z location.hash
</div>

<div class="cols">
<div>

### Jak działa
1. SPA przekierowuje na `/authorize` z `response_type=token`, czyli prosi od razu o token, a nie o kod.
2. Użytkownik loguje się i wyraża zgodę.
3. Serwer odsyła **access token bezpośrednio w URL**, we fragmencie po znaku `#`.
4. JavaScript odczytuje token z `location.hash`.

Nie ma kroku z `/token`, uwierzytelnienia klienta ani refresh tokenu.

</div>
<div>

### Skąd się wziął?
Powstał w 2012 roku, gdy przeglądarki nie obsługiwały **CORS**. JavaScript nie mógł wtedy wysłać `POST /token` do innej domeny, więc token trzeba było „przemycić” w przekierowaniu.

Dziś CORS działa wszędzie, więc ten powód zniknął. Implicit był kompromisem wymuszonym przez ograniczenia przeglądarek, a nie dobrym projektem.

</div>
</div>

---

<!-- _class: small -->

## Implicit <span class="badge bad">przestarzały</span>

# Dlaczego Implicit nie należy już używać

<div class="cols">
<div>

### Problemy
**Token w URL.** Adres z tokenem trafia do historii przeglądarki, może wyciec przez nagłówek `Referer`, logi albo rozszerzenia przeglądarki. Access token jest **gotową przepustką**, w przeciwieństwie do kodu.

**Wstrzyknięcie tokenu.** Klient nie ma jak sprawdzić, czy token we fragmencie został wydany dla niego. Atakujący może podsunąć token zdobyty w innej aplikacji.

**Brak powiązania z klientem.** Tokenu nie da się związać z kluczem (DPoP), bo klient nie wykonuje żadnego żądania do serwera.

**Brak refresh tokenów.** Odnawianie sesji wymagało „cichego” logowania w ukrytym iframe, które dziś psuje blokada ciasteczek stron trzecich w przeglądarkach.

</div>
<div>

### Status
- **OAuth 2.0 Security Best Current Practice (RFC 9700)**: *SHOULD NOT*, czyli nie należy używać
- **OAuth 2.1**: całkowicie usunięty ze specyfikacji

### Czym zastąpić
**Authorization Code + PKCE.** SPA wymienia kod na token zwykłym żądaniem `fetch` z obsługą CORS.

**Jeszcze lepiej: wzorzec BFF** (Backend for Frontend). Mały backend obok SPA prowadzi flow OAuth jako klient confidential i przechowuje tokeny u siebie. Przeglądarka dostaje tylko ciasteczko sesji `HttpOnly`, niedostępne dla JavaScriptu. Nawet udany atak XSS nie wykradnie wtedy tokenów.

</div>
</div>

---

<!-- _class: small -->

## Resource Owner Password Credentials <span class="badge bad">przestarzały</span>

# Password grant (ROPC): klient zbiera hasło

<div class="mermaid tiny">
sequenceDiagram
  autonumber
  actor U as Użytkownik
  participant C as Klient
  participant AS as Authorization Server
  U->>C: login i hasło (w formularzu klienta)
  C->>AS: POST /token, grant_type=password, username, password
  AS-->>C: access_token (+ refresh_token)
  Note over U,C: klient widzi hasło użytkownika
</div>

<div class="cols">
<div>

### Jak działa
1. Aplikacja pokazuje **własny** formularz logowania, a użytkownik wpisuje tam login i hasło.
2. Aplikacja przesyła je do `/token` z `grant_type=password`.
3. Serwer sprawdza hasło i zwraca tokeny.

```http
POST /token
grant_type=password&username=jan&password=Secret123
&scope=orders.read&client_id=legacy-app
```

</div>
<div>

### Skąd się wziął?
Miał ułatwić **migrację** starych aplikacji, które i tak trzymały hasła użytkowników, do świata tokenów. Nigdy nie był przeznaczony dla nowych projektów.

Wygląda prosto i dlatego był popularny w aplikacjach mobilnych i wewnętrznych narzędziach. Ale to dokładnie ten scenariusz „oddaj hasło aplikacji”, przed którym OAuth miał chronić.

</div>
</div>

---

<!-- _class: small -->

## Resource Owner Password Credentials <span class="badge bad">przestarzały</span>

# Dlaczego nie używać ROPC

<div class="cols">
<div>

### Łamie podstawową ideę OAuth
**Klient zna hasło.** Każda aplikacja z tym flow to kolejne miejsce, z którego hasło może wyciec.

**Uczy złych nawyków.** Użytkownik przyzwyczaja się wpisywać hasło w cudzych formularzach, co jest pożywką dla phishingu.

**Blokuje nowoczesne logowanie.** Jest tylko login i hasło, więc nie działają MFA, passkeys, logowanie przez Google lub firmowe SSO, CAPTCHA ani wykrywanie podejrzanych logowań.

**Brak zgody.** Serwer autoryzacji nie pokazuje ekranu zgody, więc użytkownik nie wie, jakie uprawnienia dostaje aplikacja.

</div>
<div>

### Status
- **RFC 9700**: *MUST NOT*, czyli nie wolno używać
- **OAuth 2.1**: usunięty

### Czym zastąpić
- aplikacja z użytkownikiem (web, SPA, mobile, desktop) → **Authorization Code + PKCE**
- usługa działająca bez użytkownika → **Client Credentials**
- urządzenie bez klawiatury → **Device Code**
- testy automatyczne → osobny klient testowy z Client Credentials albo zautomatyzowany flow w przeglądarce (np. Playwright)

> Jeżeli w projekcie jest ROPC, traktuj go jako dług techniczny i zaplanuj migrację.

</div>
</div>

---

## Token Exchange <span class="badge warn">specjalistyczny</span>

# Token Exchange: wymiana tokenu na inny (RFC 8693)

<p>Usługa dostała token użytkownika, ale musi wywołać <strong>kolejną</strong> usługę. Zamiast przekazywać dalej ten sam token, wymienia go na nowy: dla innego odbiorcy (<code>aud</code>) i z węższymi uprawnieniami.</p>

<div class="mermaid mid">
sequenceDiagram
  autonumber
  participant C as Frontend
  participant A as API Gateway / Usługa A
  participant AS as Authorization Server
  participant B as Usługa B
  C->>A: żądanie z tokenem T1 (aud=A)
  A->>AS: POST /token, grant_type=...token-exchange, subject_token=T1, audience=B
  AS-->>A: token T2 (aud=B, węższy scope)
  A->>B: żądanie z tokenem T2
  B-->>A: odpowiedź
</div>

---

<!-- _class: small -->

## Token Exchange <span class="badge warn">specjalistyczny</span>

# Token Exchange: krok po kroku, delegacja i impersonacja

<div class="cols">
<div>

1. Frontend wywołuje usługę A z tokenem użytkownika `T1`, przeznaczonym dla A.
2. Usługa A wysyła do `/token`:
   - `grant_type=urn:ietf:params:oauth:grant-type:token-exchange`
   - `subject_token=T1` (czyj to dostęp) i `subject_token_type`
   - `audience=B` (dla kogo nowy token) i opcjonalnie węższy `scope`
   - opcjonalnie `actor_token`: token samej usługi A, która działa w imieniu użytkownika
3. Serwer sprawdza politykę („czy A może prosić o tokeny dla B?”) i wydaje `T2`.
4. Usługa A wywołuje B z tokenem `T2`.
5. B widzi token wystawiony dla siebie, z tożsamością użytkownika.

**Po co?** Gdyby A przekazała dalej `T1`, B musiałaby akceptować tokeny przeznaczone dla A, a każda usługa w łańcuchu mogłaby używać tokenu w dowolnej innej usłudze.

</div>
<div>

<div class="card">

### Impersonacja
Usługa A występuje **jako** użytkownik. Nowy token wygląda tak samo jak token użytkownika i nie zdradza, że w środku była A.
```json
{ "sub": "jan", "aud": "service-b" }
```

</div>

<div class="card">

### Delegacja
Usługa A działa **w imieniu** użytkownika, a token to odnotowuje w polu `act` (actor). B wie, kto jest użytkownikiem i kto go reprezentuje. To lepsze do audytu.
```json
{ "sub": "jan", "aud": "service-b",
  "act": { "sub": "service-a" } }
```

</div>

Inne zastosowania: zamiana tokenu z zewnętrznego dostawcy tożsamości na token wewnętrzny, zmiana formatu tokenu.

</div>
</div>

---

<!-- _class: small -->

## JWT Bearer i SAML Bearer <span class="badge warn">specjalistyczny</span>

# Asercje: podpisany dokument zamiast hasła (RFC 7521 / 7523 / 7522)

<p><strong>Asercja</strong> to podpisany cyfrowo dokument (JWT albo SAML), w którym ktoś zaufany stwierdza: „to jest X, ważne do godziny Y”. OAuth pozwala użyć asercji na dwa różne sposoby.</p>

<div class="cols">
<div class="card">

### 1. Asercja jako grant (flow)
Klient wymienia asercję **bezpośrednio na access token**, bez kodu i bez udziału przeglądarki.

```http
POST /token
grant_type=urn:ietf:params:oauth:grant-type:jwt-bearer
&assertion=eyJhbGciOiJSUzI1NiJ9...
```

Co zawiera JWT:
- `iss`: kto wystawił asercję (np. konto serwisowe)
- `sub`: kogo dotyczy, czyli w czyim imieniu ma być token
- `aud`: adres serwera autoryzacji, `exp`: krótka ważność

**Przykład:** konta serwisowe Google Cloud. Aplikacja podpisuje JWT kluczem z pliku JSON i dostaje token.
**Wariant SAML** (`saml2-bearer`): asercja SAML z firmowego systemu SSO wymieniana na token OAuth.

</div>
<div class="card">

### 2. JWT jako uwierzytelnienie klienta
To **nie jest osobny flow**. Zastępuje `client_secret` w **dowolnym** flow. W OIDC nazywa się `private_key_jwt`.

```http
POST /token
grant_type=client_credentials
&client_assertion_type=
  urn:ietf:params:oauth:client-assertion-type:jwt-bearer
&client_assertion=eyJhbGciOiJSUzI1NiJ9...
```

- klient podpisuje krótki JWT swoim **kluczem prywatnym**
- serwer zna tylko jego **klucz publiczny** (z rejestracji lub JWKS)
- brak współdzielonego sekretu: wyciek z bazy serwera nic nie daje
- JWT jest jednorazowy (`jti`) i krótko ważny

</div>
</div>

---

## CIBA <span class="badge warn">specjalistyczny</span>

# CIBA: logowanie zatwierdzane na telefonie

<p><strong>Client-Initiated Backchannel Authentication.</strong> Klient i użytkownik są w <em>różnych miejscach</em>. Klient wie, kogo chce uwierzytelnić (np. konsultant w call center zna numer klienta), a użytkownik zatwierdza żądanie w aplikacji na swoim telefonie. Przeglądarka nie bierze w tym udziału.</p>

<div class="mermaid mid">
sequenceDiagram
  autonumber
  participant C as Klient (np. terminal w oddziale banku)
  participant AS as Authorization Server
  actor U as Użytkownik (aplikacja na telefonie)
  C->>AS: POST /bc-authorize (login_hint=jan, binding_message=„Przelew 500 zł”, scope)
  AS-->>C: auth_req_id, expires_in, interval
  AS->>U: powiadomienie push do aplikacji
  U->>AS: zatwierdza (biometria)
  C->>AS: POST /token, grant_type=urn:openid:params:grant-type:ciba, auth_req_id
  AS-->>C: access_token, id_token
</div>

---

<!-- _class: small -->

## CIBA <span class="badge warn">specjalistyczny</span>

# CIBA: krok po kroku

<div class="cols">
<div>

1. Klient (confidential) wysyła żądanie do endpointu backchannel z identyfikatorem użytkownika (`login_hint`, np. login, e-mail, telefon) i `binding_message`, czyli krótkim tekstem do pokazania na obu urządzeniach („Przelew 500 zł”).
2. Serwer potwierdza przyjęcie żądania i zwraca jego identyfikator `auth_req_id`.
3. Serwer wysyła powiadomienie do aplikacji użytkownika na telefonie.
4. Użytkownik widzi ten sam `binding_message`, więc wie, co zatwierdza, i potwierdza np. odciskiem palca.
5. Klient pyta `/token`, podając `auth_req_id`.
6. Po zatwierdzeniu serwer zwraca tokeny.

Podobieństwo do Device Code: klient czeka, aż użytkownik zatwierdzi dostęp na innym urządzeniu. Różnica polega na tym, że w CIBA **klient wie, kim jest użytkownik**, i serwer sam go powiadamia. Nie trzeba przepisywać kodu.

</div>
<div>

### Tryby przekazania wyniku
| Tryb | Jak klient dostaje token |
|---|---|
| **poll** | odpytuje `/token` co `interval` sekund (jak w Device Code) |
| **ping** | serwer wywołuje callback klienta: „gotowe”, a klient pobiera token z `/token` |
| **push** | serwer od razu wysyła tokeny na callback klienta |

### Zastosowania
- bankowość: autoryzacja operacji w oddziale lub przez telefon (profil FAPI-CIBA)
- call center: potwierdzenie tożsamości dzwoniącego
- terminale płatnicze i kasy

### Na co uważać
Użytkownik może dostać powiadomienie, którego się nie spodziewał. `binding_message` i jasny opis żądania są kluczowe, żeby nie zatwierdził czegoś odruchowo.

</div>
</div>

---

<!-- _class: small -->

## Wzmocnienia

# PAR i JAR: zabezpieczenie żądania autoryzacji

<p>W Authorization Code wszystkie parametry (<code>client_id</code>, <code>scope</code>, <code>redirect_uri</code>…) jadą przez przeglądarkę w URL. Można je podejrzeć i zmodyfikować, a długie żądania nie mieszczą się w URL. Dwa rozszerzenia to naprawiają.</p>

<div class="cols">
<div class="card">

### PAR: Pushed Authorization Requests (RFC 9126)
1. Klient **najpierw** wysyła wszystkie parametry back channelem na `/par`, uwierzytelniając się.
2. Serwer zapisuje je i zwraca krótki identyfikator `request_uri` (ważny około minuty).
3. Przeglądarka idzie na `/authorize` tylko z `client_id` i `request_uri`.

```http
POST /par
client_id=shop-web&response_type=code&scope=...&code_challenge=...

{ "request_uri": "urn:ietf:params:oauth:request_uri:6esc_11ACC5bwc", "expires_in": 60 }

GET /authorize?client_id=shop-web&request_uri=urn:ietf:params:oauth:request_uri:6esc_11ACC5bwc
```

**Zysk:** parametrów nie da się podmienić w przeglądarce, serwer zna klienta jeszcze przed logowaniem, a URL jest krótki.

</div>
<div class="card">

### JAR: JWT-Secured Authorization Request (RFC 9101)
Klient pakuje parametry żądania w **podpisany JWT** i wysyła go jako parametr `request=` (albo przez PAR).

```json
{ "iss": "shop-web", "aud": "https://auth.example.com",
  "response_type": "code", "client_id": "shop-web",
  "redirect_uri": "https://shop.example.com/callback",
  "scope": "openid payments", "state": "af0ifjsldkj",
  "code_challenge": "E9Melhoa...", "code_challenge_method": "S256" }
```

**Zysk:** serwer ma dowód, że żądanie pochodzi od tego klienta i że nikt go po drodze nie zmienił (integralność i niezaprzeczalność). JWT może być też zaszyfrowany, jeśli parametry są poufne.

</div>
</div>

<span class="muted">Profil **FAPI 2.0** (bankowość, open banking) wymaga: Authorization Code + PKCE + **PAR** + powiązania tokenów z nadawcą (**DPoP** lub **mTLS**).</span>

---

<!-- _class: small -->

## Wzmocnienia

# DPoP i mTLS: tokeny, których nie da się użyć po kradzieży

<p>Zwykły token typu <strong>bearer</strong> działa w rękach każdego, kto go ma. <strong>Sender-constrained token</strong> (token powiązany z nadawcą) działa tylko razem z kluczem prywatnym klienta, którego złodziej nie ma.</p>

<div class="cols">
<div class="card">

### DPoP: Demonstrating Proof of Possession (RFC 9449)
1. Klient generuje parę kluczy (w przeglądarce przez WebCrypto).
2. Do każdego żądania dołącza nagłówek `DPoP`: krótki JWT podpisany kluczem prywatnym (metoda HTTP, URL, czas, `jti`).
3. Serwer zapisuje w tokenie odcisk klucza publicznego: `"cnf": { "jkt": "..." }`.
4. API sprawdza, czy dowód DPoP podpisano **tym samym** kluczem.

```http
GET /api/orders
Authorization: DPoP eyJhbGciOiJFUzI1NiIs...
DPoP: eyJ0eXAiOiJkcG9wK2p3dCIsImFsZyI6IkVTMjU2Ii...
```

**Zaleta:** działa także w SPA i aplikacjach mobilnych.

</div>
<div class="card">

### mTLS: Mutual TLS (RFC 8705)
W zwykłym HTTPS tylko serwer pokazuje certyfikat. W **mutual TLS** klient też przedstawia swój certyfikat.

Dwa zastosowania w OAuth:
- **uwierzytelnienie klienta**: certyfikat zamiast `client_secret`
- **powiązanie tokenu**: serwer zapisuje w tokenie odcisk certyfikatu (`"cnf": { "x5t#S256": "..." }`), a API sprawdza, czy połączenie przyszło z tym samym certyfikatem

**Zaleta:** silne bezpieczeństwo na poziomie transportu, bez zmian w kodzie aplikacji.
**Wada:** wymaga infrastruktury certyfikatów (PKI), a w przeglądarkach jest niewygodne. Typowo stosowane w bankowości i komunikacji serwis–serwis.

</div>
</div>

---

<!-- _class: small -->

## OpenID Connect

# OIDC: warstwa tożsamości nad OAuth 2.0

<div class="cols">
<div>

### Dlaczego OAuth to za mało do logowania
OAuth daje klientowi **access token do API**, ale nie mówi klientowi, *kto* się zalogował. Access token jest przeznaczony dla API, a jego format nie jest ustandaryzowany. Dawniej aplikacje „logowały przez OAuth”, wołając np. `/me` w API, co prowadziło do luk bezpieczeństwa i niekompatybilnych rozwiązań.

**OpenID Connect** (OIDC) standaryzuje logowanie, dokładając do OAuth:

- scope **`openid`**, który włącza OIDC w zwykłym flow OAuth
- **ID token**: podpisany JWT z informacją, kto, kiedy i jak się zalogował
- endpoint **`/userinfo`**: profil użytkownika (imię, e-mail…)
- standardowe scope: `profile`, `email`, `address`, `phone`
- **discovery**: `/.well-known/openid-configuration` opisuje cały serwer
- parametry: `nonce`, `prompt=login` (wymuś logowanie), `max_age`, `login_hint`, `acr_values` (wymagany poziom uwierzytelnienia, np. z MFA)

</div>
<div>

### Przykładowy ID token (zdekodowany)
```json
{
  "iss": "https://auth.example.com/realms/shop",
  "sub": "f1c3a9e2-7b1d-4c3e-9a55-2b8f0e6d1a77",
  "aud": "shop-web",
  "exp": 1764000000,
  "iat": 1763999700,
  "auth_time": 1763999690,
  "nonce": "n-0S6_WzA2Mj",
  "acr": "1",
  "email": "jan@example.com"
}
```

> W skrócie: **OAuth** odpowiada na pytanie *„co aplikacja może zrobić?”*, a **OIDC** na pytanie *„kto jest zalogowany?”*. W praktyce prawie zawsze używa się obu razem: logowanie przez OIDC plus access token do API przez OAuth.

</div>
</div>

---

<!-- _class: small -->

## OpenID Connect

# ID token: co zawiera i co klient musi sprawdzić

| Claim | Znaczenie | Co sprawdza klient |
|---|---|---|
| `iss` | issuer: kto wystawił token (adres serwera) | musi być równy oczekiwanemu serwerowi |
| `sub` | subject: **stały, unikalny identyfikator użytkownika** w tym serwerze | używaj go jako klucza użytkownika, nie e-maila (e-mail może się zmienić) |
| `aud` | audience: dla kogo token | musi zawierać **własny** `client_id` |
| `exp` / `iat` | czas wygaśnięcia / wystawienia | token nie może być przeterminowany |
| `nonce` | wartość wysłana przez klienta w `/authorize` | musi być równa tej z sesji, co chroni przed powtórzeniem starego tokenu |
| `auth_time` | kiedy użytkownik faktycznie się uwierzytelnił | ważne przy `max_age`, np. „hasło wpisane nie dawniej niż 5 min temu” |
| `acr` / `amr` | poziom i metody uwierzytelnienia (np. `pwd`, `otp`, `hwk`) | czy logowanie spełnia wymagania, np. czy było MFA |
| `azp` | authorized party: klient, który dostał token | przy wielu odbiorcach musi być równy własnemu `client_id` |

**Podpis.** Klient sprawdza podpis kluczem publicznym z `jwks_uri` i odrzuca token bez podpisu (`alg: none`) oraz algorytmy, których się nie spodziewa.

> **Częsty błąd:** wysyłanie **ID tokenu do API** zamiast access tokenu. ID token ma `aud` = `client_id` aplikacji, nie API. Jest dowodem logowania dla klienta, a nie przepustką do zasobów.

---

<!-- _class: small -->

## OpenID Connect

# Flow w OIDC: wartości `response_type`

OIDC nie wprowadza nowych grantów, tylko używa istniejących. To, który flow jest używany, wynika z parametru `response_type` w `/authorize`, czyli z tego, co ma wrócić z przeglądarką.

| Flow OIDC | `response_type` | Co wraca z `/authorize` | Status |
|---|---|---|---|
| **Authorization Code** | `code` | tylko `code`; tokeny klient pobiera z `/token` back channelem | <span class="badge ok">zalecany</span> |
| Implicit | `id_token` | ID token we fragmencie URL (samo logowanie, bez dostępu do API) | <span class="badge bad">przestarzały</span> |
| Implicit | `id_token token` | ID token i access token we fragmencie URL | <span class="badge bad">przestarzały</span> |
| Hybrid | `code id_token` | `code` i ID token od razu (ID token zawiera `c_hash`, czyli skrót kodu) | <span class="badge warn">specjalistyczny</span> |
| Hybrid | `code token` | `code` i access token | <span class="badge bad">przestarzały</span> |
| Hybrid | `code id_token token` | `code`, ID token i access token | <span class="badge bad">przestarzały</span> |

- **Hybrid** `code id_token`: klient od razu dostaje podpisany ID token i może sprawdzić, że `code` pochodzi z tej samej transakcji (`c_hash`). Był wymagany w FAPI 1.0, a dziś tę samą ochronę dają PKCE, PAR i parametr `iss`.
- **`response_mode`** określa, *jak* odpowiedź wraca do klienta: `query` (w URL po `?`, domyślnie dla `code`), `fragment` (po `#`) albo `form_post` (przeglądarka wysyła POST z ukrytym formularzem, więc nic nie trafia do URL ani historii).
- **Zalecenie dla każdego nowego klienta:** `response_type=code` + PKCE + `nonce` + `state`.

---

<!-- _class: small -->

## OpenID Connect

# Wylogowanie w świecie SSO

<p>Przy logowaniu przez OIDC istnieją <strong>dwie sesje</strong>: sesja w aplikacji (np. ciasteczko <code>JSESSIONID</code>) i sesja SSO na serwerze autoryzacji. Wylogowanie tylko z aplikacji nie kończy sesji SSO: przy następnym kliknięciu „Zaloguj” użytkownik wejdzie bez podawania hasła.</p>

<div class="cols3">
<div class="card">

### RP-Initiated Logout
Aplikacja (RP, *Relying Party*) kończy swoją sesję i przekierowuje przeglądarkę na `end_session_endpoint` serwera:

```
/logout?id_token_hint=eyJ...
&post_logout_redirect_uri=
  https://shop.example.com/
&state=xyz
```

Serwer kończy sesję SSO i odsyła użytkownika z powrotem do aplikacji.

</div>
<div class="card">

### Front-Channel Logout
Gdy użytkownik wyloguje się w jednym miejscu, serwer autoryzacji ładuje w **ukrytych iframe'ach** adresy wylogowania **wszystkich** aplikacji, w których użytkownik był zalogowany.

<span class="muted">Prosty, ale zawodny: przeglądarki coraz częściej blokują ciasteczka w iframe'ach z innych domen.</span>

</div>
<div class="card">

### Back-Channel Logout
Serwer autoryzacji wysyła **bezpośrednio do backendu** każdej aplikacji `POST` z `logout_token`: podpisanym JWT z identyfikatorem sesji (`sid`) lub użytkownika (`sub`). Aplikacja usuwa wskazaną sesję.

<span class="muted">Najbardziej niezawodny, bo nie zależy od przeglądarki. Wymaga backendu, który potrafi znaleźć i zakończyć sesję po `sid`.</span>

</div>
</div>

Pełne wylogowanie to zwykle: zakończenie sesji lokalnej, unieważnienie refresh tokenu (`/revoke`) i RP-Initiated Logout.

---

<!-- _class: small -->

## Podsumowanie

# OAuth 2.1: co się zmienia

<p>OAuth 2.0 (2012) przez dekadę obrastał w rozszerzenia i zalecenia bezpieczeństwa rozproszone po wielu dokumentach. <strong>OAuth 2.1</strong> (szkic IETF) zbiera to w jedną specyfikację. Nie dodaje nowych flow, tylko <strong>usuwa niebezpieczne opcje</strong> i <strong>wymaga dobrych praktyk</strong>.</p>

<div class="cols">
<div class="card">

### Usunięte
- **Implicit grant** (`response_type=token`), bo tokeny w URL wyciekają
- **Resource Owner Password Credentials**, bo klient nie powinien znać hasła
- **bearer token w URL** (`?access_token=...`); token wolno przesyłać tylko w nagłówku `Authorization` albo w body POST
- **dopasowanie `redirect_uri` wzorcem** (wildcardy, prefiksy), bo to częste źródło wycieku kodów

</div>
<div class="card">

### Obowiązkowe
- **PKCE dla każdego** Authorization Code, także u klientów confidential
- **dokładne porównanie `redirect_uri`**, znak po znaku; wyjątek to port dla `localhost` w aplikacjach natywnych, bo port bywa losowy
- **refresh tokeny klientów public** muszą być rotowane **albo** powiązane z nadawcą (DPoP, mTLS)
- zalecenia z **OAuth 2.0 Security BCP (RFC 9700)** stają się częścią specyfikacji

</div>
</div>

> Po OAuth 2.1 zostają trzy podstawowe flow: **Authorization Code + PKCE** (użytkownik), **Client Credentials** (usługa) i **Refresh Token** (odnawianie). Do tego dochodzą rozszerzenia z osobnych RFC: Device Code, Token Exchange, asercje JWT oraz CIBA z OIDC.

---

<!-- _class: small -->

## Podsumowanie

# Który flow wybrać?

Odpowiadaj na pytania od góry. Pierwszy pasujący wiersz wskazuje flow. Dla zdecydowanej większości aplikacji odpowiedź brzmi: **Authorization Code + PKCE** dla użytkowników i **Client Credentials** dla usług.

| Sytuacja | Przykład | Flow |
|---|---|---|
| Użytkownik loguje się w przeglądarce lub aplikacji, która może ją otworzyć | aplikacja webowa, SPA, aplikacja mobilna lub desktopowa | **Authorization Code + PKCE** (z OIDC, jeśli potrzebna tożsamość) |
| Użytkownik jest obecny, ale urządzenie nie ma wygodnej przeglądarki ani klawiatury | Smart TV, konsola, CLI, IoT | **Device Authorization Grant** |
| Klient wie, kim jest użytkownik, ale ten zatwierdza operację na innym urządzeniu | terminal w oddziale banku, call center | **CIBA** |
| Brak użytkownika, aplikacja działa we własnym imieniu | mikroserwis, batch, cron, integracja | **Client Credentials** (najlepiej z `private_key_jwt` lub mTLS) |
| Usługa ma token użytkownika i musi wywołać kolejną usługę w jego imieniu | API Gateway → mikroserwis | **Token Exchange** |
| Klient ma podpisaną asercję od zaufanego wystawcy | konto serwisowe w chmurze, asercja SAML z SSO | **JWT / SAML Bearer** |
| Sesja trwa, a access token wygasa | każdy z powyższych z użytkownikiem | **Refresh Token** (z rotacją lub DPoP dla klientów public) |

**Wysokie wymagania bezpieczeństwa** (bankowość, dane medyczne): do Authorization Code dołóż **PAR** i tokeny powiązane z nadawcą (**DPoP** lub **mTLS**), zgodnie z profilem FAPI 2.0.

**Nigdy w nowych projektach:** Implicit i Password (ROPC).

---

<!-- _class: small -->

## Podsumowanie

# Najczęstsze błędy przy wdrażaniu OAuth

<div class="cols">
<div>

**Brak `state` lub PKCE.** Otwiera drogę do CSRF (zalogowanie ofiary na konto atakującego) i do użycia przechwyconego kodu. Używaj obu zawsze.

**Luźne `redirect_uri`.** Wildcardy (`https://*.example.com`) lub dopasowanie po prefiksie pozwalają atakującemu przekierować kod do siebie. Rejestruj pełne adresy.

**Tokeny w `localStorage`.** Każdy skrypt na stronie (także wstrzyknięty przez XSS albo zewnętrzną bibliotekę) może je odczytać. Lepiej użyć wzorca BFF albo trzymać tokeny tylko w pamięci, najlepiej z DPoP.

**ID token używany do API.** Ma zły `aud` i nie jest do tego przeznaczony. Do API wysyła się access token.

**Brak pełnej walidacji JWT w API.** Trzeba sprawdzić podpis, `iss`, `aud`, `exp` i dozwolony algorytm, w tym odrzucić `alg: none`. Najlepiej użyć sprawdzonej biblioteki.

</div>
<div>

**Za szerokie `scope` i jeden token do wszystkiego.** Wyciek takiego tokenu daje dostęp do wszystkich usług. Proś o minimum i rozdzielaj `aud`.

**Długo żyjące access tokeny.** Token ważny 24 h trudno odwołać, bo JWT jest weryfikowany lokalnie. Lepiej krótkie access tokeny z refresh tokenem.

**Sekret klienta we frontendzie, aplikacji mobilnej lub repozytorium.** Taki sekret jest publiczny. Klient public nie ma sekretu, a sekrety backendu trzymaj w menedżerze sekretów, nie w `application.yml` w Gicie.

**Implicit lub Password w nowych projektach.** Oba są usunięte w OAuth 2.1.

**Tylko lokalne wylogowanie przy SSO.** Użytkownik „wylogowany” z aplikacji wraca bez hasła. Dodaj RP-Initiated Logout.

</div>
</div>

> **Zasada nadrzędna:** przeglądarka i urządzenie użytkownika to teren niezaufany. Wszystko, co tam trafia (URL, `localStorage`, kod aplikacji), może zostać odczytane lub zmienione.
