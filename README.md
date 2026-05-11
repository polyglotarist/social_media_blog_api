# Social Media Blog API

A RESTful backend for a micro-blogging platform built with Spring Boot and Spring Data JPA. Users can register, log in, post messages, and view messages by user or by ID.

## Features

- User registration and login
- Create, read, update, and delete messages
- Retrieve all messages or all messages by a specific user
- H2 in-memory database (zero setup — pre-seeded with test data on startup)
- Full integration test suite (JUnit 5 + Spring Boot Test)

## Tech Stack

- **Java 11**
- **Spring Boot 2.5**
- **Spring Data JPA** — repository layer
- **H2** — in-memory database
- **JUnit 5** — integration tests

## Run

```bash
mvn spring-boot:run
# API available at http://localhost:8080
# H2 console at http://localhost:8080/h2-console
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/register` | Register a new account |
| POST | `/login` | Log in |
| POST | `/messages` | Create a message |
| GET | `/messages` | Get all messages |
| GET | `/messages/{messageId}` | Get message by ID |
| PATCH | `/messages/{messageId}` | Update message text |
| DELETE | `/messages/{messageId}` | Delete a message |
| GET | `/accounts/{accountId}/messages` | Get all messages by user |

### Register — `POST /register`
```json
{ "username": "alice", "password": "pass123" }
```
Returns `200` with the created account, `409` if username is taken, `400` if username is blank or password is under 4 characters.

### Login — `POST /login`
```json
{ "username": "alice", "password": "pass123" }
```
Returns `200` with the account object, `401` if credentials are invalid.

### Create Message — `POST /messages`
```json
{ "postedBy": 1, "messageText": "Hello world!", "timePostedEpoch": 1669947792 }
```
Returns `200` with the created message. Returns `400` if the user does not exist, message text is blank, or exceeds 255 characters.

### Update Message — `PATCH /messages/{messageId}`
```json
{ "messageText": "Updated text" }
```
Returns `200` with number of rows modified (`1`). Returns `400` if message not found or text is invalid.

### Delete Message — `DELETE /messages/{messageId}`
Returns `200` with `1` if deleted, `200` with empty body if message was not found.

## Running Tests

```bash
mvn test
```

## Project Structure

```
src/main/java/com/example/
├── SocialMediaApp.java
├── controller/
│   └── SocialMediaController.java
├── entity/
│   ├── Account.java
│   └── Message.java
├── exception/
│   └── GlobalExceptionHandler.java
├── repository/
│   ├── AccountRepository.java
│   └── MessageRepository.java
└── service/
    ├── AccountService.java
    └── MessageService.java
```
