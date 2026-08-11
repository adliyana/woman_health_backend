# Woman Health Lifestyle Backend

## Overview

The **Woman Health Lifestyle Backend** is a RESTful backend application developed to support the **Woman Health Lifestyle mobile application**. It provides the server-side functionality for managing user accounts, menstrual cycle tracking, health symptoms, health-related information, and community communication.

The backend is developed using **Java and Spring Boot** and communicates with the mobile application through **REST APIs**. It uses **MySQL** as the database and implements **Spring Data JPA** for database operations. Security is handled using **Spring Security and JWT (JSON Web Token)** for user authentication and authorization.

The backend also includes **WebSocket** functionality to support real-time communication for the community chat feature.

## Key Features

* 👤 **User Management**

  * User registration and login
  * User profile management
  * Secure authentication and authorization

* 🔐 **Authentication & Security**

  * Spring Security
  * JWT-based authentication
  * Protected API endpoints

* 🌸 **Menstrual Cycle Tracking**

  * Record menstrual periods
  * Manage period-related information
  * Retrieve menstrual cycle data

* 🩺 **Health Symptom Management**

  * Record health symptoms
  * Retrieve and manage symptom information

* 💬 **Community Chat**

  * Group and message management
  * Real-time communication using WebSocket
  * Chat-related REST APIs

* 🔄 **REST API**

  * Provides APIs for communication between the backend and Flutter mobile application
  * Uses JSON for request and response data

* 🗄️ **Database Management**

  * MySQL database
  * Spring Data JPA
  * Repository-based database operations

## Technology Stack

| Technology      | Purpose                               |
| --------------- | ------------------------------------- |
| Java            | Backend programming language          |
| Spring Boot     | Backend framework                     |
| Spring Security | Authentication and security           |
| JWT             | Token-based authentication            |
| Spring Data JPA | Database interaction                  |
| MySQL           | Relational database                   |
| REST API        | Communication with mobile application |
| WebSocket       | Real-time chat communication          |
| Maven           | Project and dependency management     |
| Eclipse IDE     | Development environment               |
| Git & GitHub    | Version control                       |

## Project Architecture

The backend follows a layered architecture:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
MySQL Database
```

### Controller Layer

Handles HTTP requests and provides REST API endpoints for features such as users, periods, symptoms, groups, messages, and chat.

### Service Layer

Contains the application's business logic and processes requests received from the controller layer.

### Repository Layer

Handles communication with the MySQL database using **Spring Data JPA**.

### Model Layer

Contains the application's entities and data models, including:

* User
* Period
* Symptom
* Chat
* Message
* UserResponse

## Mobile Application Integration

The backend is designed to work with the **Woman Health Lifestyle mobile application**, which was developed using **Flutter**.

The communication flow is:

```text
Flutter Mobile Application
          ↓
       REST API
          ↓
   Spring Boot Backend
          ↓
     Service Layer
          ↓
    Repository Layer
          ↓
      MySQL Database
```

For real-time community chat:

```text
Flutter Mobile Application
          ↕
       WebSocket
          ↕
   Spring Boot Backend
```

## Project Purpose

The main purpose of this backend is to provide a secure and reliable server-side system for the Woman Health Lifestyle application. It centralizes user data and health-related information while providing APIs that allow the mobile application to access and manage the required functionality.

## Development

This project was developed as part of a **Woman Health Lifestyle application**, with the backend focusing on REST API development, database management, authentication, and real-time communication.

## Repository

**GitHub Repository:** `woman_health_backend`
