# Yu-Gi-Oh! Deck Builder Backend

Backend REST API for a **Yu-Gi-Oh! Deck Builder** application that provides card management, deck building, and user collection functionality.

This repository contains the server-side application built with Spring Boot, responsible for handling business logic, database communication, and API endpoints.

## Features

- REST API for card searching and management
- Card details retrieval
- Deck creation and management
- User collection management
- User-related data handling
- User authentication and authorization using JWT tokens
- Database integration
- Communication with frontend application

## Technologies

- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT Authentication
- REST API
- MySQL
- Maven

## API

The backend provides REST endpoints used by the frontend application.

Main functionality includes:

- Card management
- Deck management
- User collection management
- User data handling

## Frontend

This backend API is consumed by the Yu-Gi-Oh! Deck Builder frontend application.

[Yu-Gi-Oh! Deck Builder Frontend](https://github.com/milos1909/yugioh-deckbuilder-frontend)

## Project Setup

### Local configuration

Run Spring Boot from the backend folder. Set the environment variables below or
copy `.env.example` to `.env` in that folder and fill in the values. Spring Boot
reads this optional file as Java properties. Process environment variables take
precedence. Keep `.env` out of Git and use unquoted values.

| Variable | Value |
| --- | --- |
| `DECKBUILDER_DB_URL` | JDBC URL for the existing MySQL database |
| `DECKBUILDER_DB_USERNAME` | MySQL username |
| `DECKBUILDER_DB_PASSWORD` | MySQL password, empty only for a local account with no password |
| `DECKBUILDER_JWT_SECRET` | Base64 encoding of at least 32 random bytes |

For a new checkout, generate a signing key in PowerShell and paste the result
into the local `.env` file. Replacing this key invalidates existing login tokens.

```powershell
$bytes = [byte[]]::new(32)
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
[Convert]::ToBase64String($bytes)
```

In VS Code, open the backend folder as the workspace and run `DemoApplication`.
Restart the application after changing configuration.

### Card catalogue

The catalogue searches the existing MySQL `card` table. For example, try
`GET /card/get-page-list?searchTerm=Dragon&pageNumber=0&pageSize=30`.
Page numbers start at zero. `GET /card/{id}` returns the details of a single card.

Start Spring Boot from the backend project root. It serves local files from `public/images/`
without downloading missing images. Place the JPEGs in the following folders.

| Image | Local file | Public URL path |
| --- | --- | --- |
| Card | `public/images/cards/89631139.jpg` | `/images/cards/89631139.jpg` |
| Cropped card | `public/images/cards_cropped/89631139.jpg` | `/images/cards_cropped/89631139.jpg` |
| Set | `public/images/sets/LOB.jpg` | `/images/sets/LOB.jpg` |

Git ignores `public/images/`. Keep a separate backup. Files added while the server is running
are available on the next request.

### Email verification

For local development, `app.email-verification.enabled=false` skips email delivery and allows login without verification.
Accounts created this way have no code and remain unverified. Before enabling verification again, plan to issue codes
for any development accounts you intend to keep.

To enable verification, set `app.email-verification.enabled=true` in `application.properties` and restart.

Set `GMAIL_USER` to the sending Gmail address and `GMAIL_PASSWORD` to its app password
in the environment of the process that starts Spring Boot. Restart the backend after changing them.
Keep credentials out of version control. The default SMTP configuration uses STARTTLS on port 587.
The application can start without credentials, but signup returns HTTP 503 and rolls back if mail cannot be sent.

With verification enabled, `POST /auth/signup` sends a six-digit code to the registered email address.
Use `PUT /auth/verify/{code}` with no request body to verify the account and enable login.
Successful verification clears the code and returns HTTP 204. An unknown or used code returns HTTP 404.

### Install dependencies

If using Maven:

```sh
mvn install
```

### Run Application

The application can be started using the Spring Boot run configuration in an IDE such as Visual Studio Code or IntelliJ IDEA.

Alternatively, if Maven is configured:

```sh
mvn spring-boot:run
```
