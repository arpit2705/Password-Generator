<<<<<<< HEAD
# Password-Generator
=======
# CipherKey Password Generator

CipherKey is a Dockerized password generator with a Java Spring Boot backend and a cyberpunk-themed frontend. It supports random passwords, bulk generation, passphrases, and password analysis with entropy/strength scoring.

## Project Structure

```
password-generator/
├── backend/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── index.html
│   ├── signin.html
│   ├── signup.html
│   ├── app.html
│   ├── css/
│   │   └── styles.css
│   ├── js/
│   │   ├── matrix.js
│   │   └── auth.js
│   ├── nginx.conf
│   └── Dockerfile
└── docker-compose.yml
```

## Prerequisites

- Docker Desktop (or Docker Engine + Docker Compose)

## Run with Docker Compose

From the project root:

```
docker compose up --build
```

Ports (current configuration):
- Frontend: http://localhost:5173
- Backend: http://localhost:18080

To stop:

```
docker compose down
```

## Frontend Pages

- Landing: http://localhost:5173/index.html
- Sign in: http://localhost:5173/signin.html
- Sign up: http://localhost:5173/signup.html
- App: http://localhost:5173/app.html

## Backend API

Base URL: http://localhost:18080

### GET /api/generate
Params: length (4-128), uppercase, lowercase, numbers, special, excludeAmbiguous

Response:
```
{ "password": "...", "entropy": 87, "strength": "VERY STRONG" }
```

### GET /api/bulk
Params: count (2-50), length, uppercase, lowercase, numbers, special, excludeAmbiguous

Response:
```
{ "passwords": ["...", "..."], "count": 10 }
```

### GET /api/passphrase
Params: words (2-8), separator (default "-"), appendNumber (default true)

Response:
```
{ "password": "horse-battery-staple-42", "wordCount": 3 }
```

### POST /api/analyze
Body:
```
{ "password": "myPassword123!" }
```

Response:
```
{ "entropy": 65, "strength": "STRONG", "crackTime": "3 centuries",
  "hasUpper": true, "hasLower": true, "hasNumbers": true, "hasSpecial": true, "length": 14 }
```

## Notes

- If ports 18080 or 5173 are in use, update docker-compose.yml and the API base URL in frontend/app.html to match.
- Nginx proxies /api/ to the backend container for same-origin calls.
>>>>>>> 96a2889 (java project)
