# Payments Ledger Service

A full-stack payments ledger application built using Java 17,
Spring Boot, PostgreSQL and React.

## Application Dashboard

The React-based dashboard provides an overview of account balances, active accounts, and an interface for creating new accounts.

![Payments Ledger Dashboard](docs/dashboard.png)

## Technology Stack

### Backend
- Java 17
- Spring Boot
- Spring Data JPA
- Maven
- REST APIs

### Frontend
- React
- Vite
- JavaScript
- CSS

### Database and Infrastructure
- PostgreSQL 16
- Docker Compose

## Project Structure

payments-ledger-service/
├── backend/
├── frontend/
├── database/
├── docs/
├── docker-compose.yml
├── .env.example
└── README.md

## Features

- Account management
- Account balance persistence
- PostgreSQL database integration
- Ledger entry schema
- REST API integration
- React-based dashboard

## Prerequisites

- Java 17
- Node.js and npm
- Docker Desktop
- Git

## Backend Setup

cd backend
./mvnw spring-boot:run

## Frontend Setup

cd frontend
npm install
npm run dev

## Database Setup

From the project root:

docker compose up -d

Configure database credentials using your local environment.

## Backend Testing

cd backend
./mvnw test

## Current Release

Version: 1.0

Initial working release of the Payments Ledger application.

## Future Enhancements

- Money transfer functionality
- Transaction history API
- Transaction validation and rollback
- Dockerized backend and frontend
- Unit and integration testing
- Improved security and authentication
