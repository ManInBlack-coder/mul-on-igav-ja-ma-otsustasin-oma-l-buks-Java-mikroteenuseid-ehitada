# Põllumajandustoetuste haldussüsteem (harjutusprojekt)

Mikroteenuste harjutusprojekt, mis simuleerib põllumajandustoetuste taotlemise süsteemi (taotlejad, maatükid, toetustaotlused). Ehitatud Tarkvaraarendaja positsioonile kandideerimise harjutusena — eesmärk on läbi harjutada Java/Spring Boot, Angular, REST + SOAP, Docker, PostgreSQL, mikroteenuste arhitektuur ja CI/CD.

## Arhitektuur

| Teenus | Port | Kirjeldus |
|---|---|---|
| `applicant-service` | 8081 | Taotlejate (talunikud/ettevõtted) register, REST CRUD |
| `parcel-service` | 8082 | Maatükkide register, REST CRUD + SOAP (legacy maaregistri integratsiooni simulatsioon) |
| `application-service` | 8083 | Toetustaotluste äriloogika, kutsub teisi teenuseid REST kaudu |
| `gateway` | 8080 | Spring Cloud Gateway, ruutab frontend'i päringud teenustele |
| `frontend` | 4200 (dev) / 80 (Docker) | Angular SPA |
| `postgres` | 5432 | Üks Postgres konteiner, 3 loogilist andmebaasi |

Teenuste vahel ei kasutata otseseid andmebaasi võtmeid (foreign key) — viited (`applicantId`, `parcelId`) valideeritakse REST kõnedega rakenduskihis. See on tahtlik mikroteenuste disainiotsus.

## Eeltingimused

- JDK 21
- Maven (või kasuta iga teenuse `./mvnw` wrapper'it)
- Node 22+ / npm, `@angular/cli`
- Docker + Docker Compose

## Kohalik käivitamine

```bash
docker compose up
```

Käivitab kõik teenused + Postgres + frontend. Frontend on saadaval `http://localhost` (Docker) või `http://localhost:4200` (dev mode, `ng serve`).

## Ülesehitus

Projekt on ehitatud sammhaaval (vt `applicant-service` → `parcel-service` → `application-service` → `gateway` → `frontend` → `docker-compose.yml` → CI/CD), et igat tehnoloogiat (REST CRUD, SOAP, teenuste-vaheline suhtlus, Angular, Docker, GitHub Actions) saaks eraldi harjutada ja mõista.

## AI kasutus

Vt [AI_USAGE.md](AI_USAGE.md) — dokumenteeritud, kus ja kuidas AI-d (Claude Code) selle projekti arendamisel kasutati.
