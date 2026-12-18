# Smart Parking API

API REST per la gestione di un parcheggio "smart": ingressi/uscite, calcolo tariffe, abbonamenti,
capienza in tempo reale e report incassi. Autenticazione **stateless JWT** con tre profili utente.

**Stack:** Java 21 · Spring Boot 4.1 · Spring Web · Spring Data JPA · Spring Security · Bean Validation ·
H2 · Lombok · MapStruct · jjwt 0.12 · JUnit 5 / Mockito / MockMvc

## Avvio rapido

```bash
mvn test                # esegue tutti i test
mvn spring-boot:run     # avvia l'API su http://localhost:8080
```

Il profilo `dev` è attivo di default e abilita la console H2:
<http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:smartparking`, utente `sa`, password vuota).
In produzione avviare con `--spring.profiles.active=prod` e impostare `JWT_SECRET` (chiave Base64 ≥ 256 bit).

## Utenti di test (da `data.sql`)

| Username   | Password       | Ruolo           | Note                                               |
|------------|----------------|-----------------|----------------------------------------------------|
| `admin`    | `Admin123!`    | `ROLE_ADMIN`    | posti, tariffe, abbonamenti, tutte le sessioni, report |
| `operator` | `Operator123!` | `ROLE_OPERATOR` | ingressi/uscite manuali, capienza, sessioni attive  |
| `mario`    | `User123!`     | `ROLE_USER`     | abbonamento attivo per la targa `AB123CD` (in sosta in A-01) |
| `luigi`    | `User123!`     | `ROLE_USER`     | in sosta con la targa `EF456GH` (M-01)              |

Dati iniziali: 12 posti (3 MOTO, 6 AUTO, 3 FURGONE; A-01 e M-01 `OCCUPIED`, F-03 `MAINTENANCE`),
2 sessioni attive, 3 sessioni completate negli ultimi giorni (una a cavallo della mezzanotte), 1 abbonamento.

## Endpoint

| Metodo | Path | Ruoli | Descrizione |
|---|---|---|---|
| POST | `/api/auth/register` | pubblico | registra un utente (sempre `ROLE_USER`) |
| POST | `/api/auth/login` | pubblico | restituisce `accessToken`, `tokenType`, `expiresIn`, `role` |
| GET | `/api/auth/me` | autenticato | profilo corrente |
| POST | `/api/parking/check-in` | USER, OPERATOR | ingresso `{licensePlate, vehicleType}` |
| POST | `/api/parking/check-out` | USER, OPERATOR | uscita `{licensePlate}` (USER: solo proprie soste) |
| GET | `/api/parking/capacity` | OPERATOR, ADMIN | capienza in tempo reale |
| GET | `/api/parking/sessions/active` | OPERATOR, ADMIN | soste in corso |
| GET | `/api/parking/sessions/me` | USER | storico personale |
| GET | `/api/parking/sessions?status=` | ADMIN | tutte le soste |
| GET | `/api/parking/sessions/{id}` | autenticato | dettaglio (USER: solo proprie, altrimenti 404) |
| GET | `/api/subscriptions/me` | USER | propri abbonamenti |
| GET/POST | `/api/admin/subscriptions` | ADMIN | elenco / creazione abbonamenti |
| PATCH | `/api/admin/subscriptions/{id}/deactivate` | ADMIN | disattiva |
| GET/POST | `/api/admin/spots` | ADMIN | elenco / creazione posti |
| PATCH | `/api/admin/spots/{id}/status` | ADMIN | `FREE` ↔ `MAINTENANCE` |
| DELETE | `/api/admin/spots/{id}` | ADMIN | elimina (solo se libero e senza storico) |
| GET | `/api/admin/tariffs` | ADMIN | tariffe orarie |
| PUT | `/api/admin/tariffs/{vehicleType}` | ADMIN | aggiorna `{hourlyRate}` |
| GET | `/api/admin/reports/revenue?from=&to=` | ADMIN | incassi (default ultimi 30 giorni) |

Gli errori sono restituiti in formato RFC 9457 (`application/problem+json`): 400 validazione,
401 non autenticato, 403 ruolo insufficiente, 404 non trovato, 409 conflitto (targa già presente,
parcheggio pieno, duplicati).

## Esempi `curl`

```bash
# Login (con jq per estrarre il token)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"operator","password":"Operator123!"}' | jq -r .accessToken)

# Capienza in tempo reale (OPERATOR)
curl -s http://localhost:8080/api/parking/capacity -H "Authorization: Bearer $TOKEN"

# Ingresso manuale di un furgone (OPERATOR)
curl -s -X POST http://localhost:8080/api/parking/check-in \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"licensePlate":"ZZ 321-AA","vehicleType":"FURGONE"}'

# Uscita (calcolo tariffa, posto liberato)
curl -s -X POST http://localhost:8080/api/parking/check-out \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"licensePlate":"ZZ321AA"}'

# Utente con abbonamento: uscita a costo 0.00 e storico personale
USER_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"mario","password":"User123!"}' | jq -r .accessToken)
curl -s -X POST http://localhost:8080/api/parking/check-out \
  -H "Authorization: Bearer $USER_TOKEN" -H "Content-Type: application/json" \
  -d '{"licensePlate":"AB123CD"}'
curl -s http://localhost:8080/api/parking/sessions/me -H "Authorization: Bearer $USER_TOKEN"

# Registrazione di un nuovo utente
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"anna","email":"anna@example.com","password":"Password1!"}'

# ADMIN: report incassi e modifica tariffa
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123!"}' | jq -r .accessToken)
curl -s "http://localhost:8080/api/admin/reports/revenue" -H "Authorization: Bearer $ADMIN_TOKEN"
curl -s -X PUT http://localhost:8080/api/admin/tariffs/AUTO \
  -H "Authorization: Bearer $ADMIN_TOKEN" -H "Content-Type: application/json" \
  -d '{"hourlyRate":3.50}'

# 403: un ROLE_USER su un endpoint ADMIN
curl -i http://localhost:8080/api/admin/spots -H "Authorization: Bearer $USER_TOKEN"
```

## Regole tariffarie

- Abbonamento attivo e valido nel giorno di uscita per la targa → **0.00 €**.
- Altrimenti: ogni ora o frazione d'ora iniziata si paga intera (minimo 1 ora):
  MOTO 1,50 €/h · AUTO 3,00 €/h · FURGONE 4,50 €/h (modificabili dall'ADMIN).
- Calcolo continuo su data+ora: soste oltre 24 h o a cavallo della mezzanotte non hanno casi speciali.
- `exitTime` precedente a `entryTime` → `InvalidParkingTimeException` (400).
- Le targhe sono normalizzate (maiuscolo, senza spazi/trattini): `ab 123-cd` = `AB123CD`.

## Architettura

```
com.example.smartparking
├── config/      SecurityConfig, JwtProperties, ApplicationConfig (PasswordEncoder, AuthenticationManager, Clock)
├── security/    JwtService, JwtAuthenticationFilter, CustomUserDetailsService, RestAuthenticationEntryPoint, RestAccessDeniedHandler
├── entity/      User, Role, ParkingSpot, ParkingSession, Subscription, Tariff + enum
├── dto/         record di request/response con Bean Validation
├── mapper/      MapStruct (Entity -> DTO) + ReportMapper manuale per gli aggregati
├── repository/  JpaRepository con query derivate, @Query JPQL, EntityGraph, proiezioni
├── service/     logica di business transazionale; TariffCalculatorService puro
├── facade/      orchestrazione service + mapper, restituisce DTO
├── controller/  REST controller snelli con @PreAuthorize
└── exception/   eccezioni di dominio + @RestControllerAdvice (ProblemDetail)
```

## Test

| Classe | Tipo | Cosa verifica |
|---|---|---|
| `TariffCalculatorServiceTest` | unit puro, `@ParameterizedTest` + `@CsvSource` | frazioni d'ora, cambio giorno/mese/anno, > 24 h, abbonamento, eccezione |
| `ParkingServiceTest` | Mockito | ingresso riuscito, parcheggio pieno, targa già presente, uscite |
| `ParkingControllerTest` | `@WebMvcTest` + security reale | 200/201, 400, 401, 403, 404, 409 |
| `ParkingRepositoryTest` | `@DataJpaTest` | primo posto libero, sessioni attive, conteggi, incassi, abbonamenti |
| `SmartParkingIntegrationTest` | `@SpringBootTest` | login reale con BCrypt del seed, JWT, flusso completo |
