# CES - Citizen Engagement System

A Spring Boot application designed to facilitate citizen engagement and participation in democratic processes.

## 🚀 Overview

The Citizen Engagement System (CES) is a modern web application built with Spring Boot that provides a platform for citizens to engage with their government and community. The system offers secure, scalable solutions for civic participation.

## 🛠️ Technology Stack

- **Framework**: Spring Boot 3.5.4
- **Java Version**: 21
- **Database**: H2 (In-Memory) - Development Phase
- **Authentication**: JWT (JSON Web Tokens)
- **Build Tool**: Gradle
- **Testing**: JUnit 5, Spring Security Test, Reactor Test

## 📋 Features

- **Web API**: RESTful services with Spring Web
- **Reactive Programming**: WebFlux support for asynchronous operations
- **Security**: Spring Security with JWT authentication
- **Data Persistence**: JPA with H2 database
- **Validation**: Input validation with Spring Boot Validation
- **Monitoring**: Spring Boot Actuator for application monitoring
- **AOP**: Aspect-Oriented Programming capabilities

## 🔧 Prerequisites

- Java 21 or higher
- Gradle 8.x (or use the included wrapper)
- IDE (IntelliJ IDEA, Eclipse, VS Code)

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd ces
```

### 2. Build the Project

```bash
./gradlew build
```

### 3. Run the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

### 4. Access H2 Database Console

During development, you can access the H2 database console at:
```
http://localhost:8080/h2-console
```

Default connection settings:
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (leave empty)

## 🏗️ Project Structure

```
src/
├── main/
│   ├── java/com/genoyves/
│   │   └── [Java source files]
│   └── resources/
│       ├── application.yml
│       └── [Other resources]
└── test/
    └── java/com/genoyves/
        └── [Test files]
```

## 📊 Monitoring & Health Checks

The application includes Spring Boot Actuator endpoints for monitoring:

- Health Check: `http://localhost:8080/actuator/health`
- Application Info: `http://localhost:8080/actuator/info`
- Metrics: `http://localhost:8080/actuator/metrics`

## 🔒 Security

- JWT-based authentication and authorization
- Spring Security configuration for endpoint protection
- Input validation for all user inputs

## 🧪 Testing

Run tests using:

```bash
./gradlew test
```

The project includes:
- Unit tests with JUnit 5
- Integration tests with Spring Boot Test
- Security tests with Spring Security Test
- Reactive tests with Reactor Test

## 📝 Development Status

- ✅ **Current**: In-memory H2 database for rapid development
- 🔄 **Planned**: Docker containerization
- 🔄 **Planned**: Production database integration
- 🔄 **Planned**: Additional features and enhancements

## 📚 Documentation

- [API Documentation](./api.md) - REST API endpoints and usage

[//]: # (- [Architecture Guide]&#40;./docs/architecture.md&#41; - System design and architecture)
- [Database Schema](./DATABASE.md) - Database structure and relationships

[//]: # (- [Contributing Guidelines]&#40;./docs/contribution.md&#41; - How to contribute to the project)

## 🤝 Contributing

We welcome contributions! Please see our [Contributing Guidelines](./docs/contribution.md) for details on how to get started.



## 📞 Support

For questions and support, please [create an issue](../../issues) or contact the development team.

---

**Note**: This project is currently in active development. The H2 in-memory database is used for development purposes and will be replaced with a persistent database solution in production.