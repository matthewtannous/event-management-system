# Event Manager
An event management system written in Java.

## Table of Contents
1. [Installation and Setup](#installation-and-setup)
2. [REST API Endpoints](#rest-api-endpoints)
3. [gRPC Services](#grpc-services)
4. [Database schema](#database-schema)
5. [Tools used](#tools-used)
6. [Testing](#testing)

## Installation and Setup
This project uses JDK 17 and Maven for both the frontend and backend.
The database is built with PostgreSQL.

To try it out:
1. Clone this repository
2. Configure [application.properties](Backend/src/main/resources/application.properties) to modify database settings
3. Create a database on your machine with PostgreSQL according to [application.properties](Backend/src/main/resources/application.properties) (created only the database, tables are created automatically)
4. Run the backend:
    - `cd Backend`
    - `./mvnw spring-boot:run`

    Or run it from your Java IDE

5. Run the frontend:
    - `cd Frontend`
    - `./mvnw javafx:run`

    Or run it from your Java IDE

## REST API Endpoints
While the backend is running, the API endpoints can be found as an HTML page at [http://localhost:8080/html-docs](http://localhost:8080/html-docs) or as a JSON file at [http://localhost:8080/json-docs](http://localhost:8080/json-docs).

This documentation is automatically generated using [swagger](https://swagger.io/).

## gRPC Services
- [common.proto](./Backend/src/main/proto/common.proto): Message types used in other services.
- [announcement.proto](./Backend/src/main/proto/announcement.proto): Handles CRUD operations for announcements and allows streaming announcements to users.
- [event.proto](./Backend/src/main/proto/event.proto): Handles CRUD operations for events.

## Database Schema
![database schema](/Backend/db_schema.png)

### What each table is used for:
- **users**: Stores user data to identify users and provide authentication
- **events**: Stores all events
- **organizers**: Links events to their organizer(s)
- **participants**: Links events to users participating in them
- **announcements**: Announcements made about events

## Tools and Third-Party Libraries
This project uses PostgreSQL for the database.

### Backend
The backend uses Spring Boot.
It uses Swagger to generate the REST API documentation, and Spring's `BCryptPasswordEncoder` for password hashing.

It also uses gRPC as an alternative to some REST endpoints. 

### Frontend
The frontend uses JavaFX.

It uses grpc-netty to send and receive gRPC data.

### Details
Detailed lists of dependencies can be found in the pom.xml files for both the [backend](/Backend/pom.xml) and the [frontend](/Frontend/pom.xml).

## Testing
To test the backend:
- `cd Backend`
- `./mvnw test`