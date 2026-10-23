# 🚗 Ride Booking Application

### Java Backend Development | Hibernate/JPA | PostgreSQL | Docker

A Java-based web application developed to practise backend development, database integration, and web application deployment.

## 🌐 Live Demo

**[🚀 View Ride Booking Application](https://ride-booking-app-8kzz.onrender.com)**

**[💻 View Source Code on GitHub](https://github.com/prashantmane1207/Ride-Booking-App)**

## 📌 Project Overview

The Ride Booking Application is a web application developed using Java, Hibernate/JPA, and PostgreSQL.

The application uses a Java HTTP server to handle web requests, Hibernate/JPA for database operations, and HTML, CSS, and JavaScript for the user interface.

The main objective of this project is to gain practical experience in Java backend development, database connectivity, application configuration, and deployment.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java | Backend development |
| Hibernate ORM | Object-relational mapping |
| JPA (Jakarta Persistence) | Database persistence |
| PostgreSQL | Relational database |
| HTML5 | Web page structure |
| CSS3 | Styling and layout |
| JavaScript | Frontend interactions |
| Apache Maven | Dependency management and build |
| Docker | Application containerization |
| Render | Cloud deployment |
| Git & GitHub | Version control |

## ✨ Features and Highlights

- Java-based web application development.
- PostgreSQL database integration.
- Hibernate/JPA for persistence operations.
- Environment variables for database configuration.
- Maven for dependency management and application packaging.
- Docker-based deployment configuration.
- Cloud deployment using Render.
- Source code management using Git and GitHub.

## 🏗️ Application Architecture

```text
User
  |
  v
HTML / CSS / JavaScript
  |
  v
Java HTTP Server
  |
  v
Hibernate / JPA
  |
  v
PostgreSQL Database
```

## ⚙️ Run Locally

### Prerequisites

- JDK 21
- Apache Maven
- PostgreSQL

### 1. Clone the Repository

```bash
git clone https://github.com/prashantmane1207/Ride-Booking-App.git
cd Ride-Booking-App
```

### 2. Configure Environment Variables

Configure the following environment variables for your PostgreSQL database:

```text
DB_URL=jdbc:postgresql://localhost:5432/ride_booking_db
DB_USER=your_database_username
DB_PASSWORD=your_database_password
RIDE_ADMIN_PASSWORD=your_secure_admin_password
```

Replace the example values with your local database credentials. Do not commit passwords or other sensitive information to GitHub.

### 3. Build the Project

```bash
mvn clean package
```

### 4. Run the Application

Follow the instructions in `HOW_TO_RUN.txt` and ensure that the required environment variables are configured.

## 📚 What I Learned

- Java backend application development.
- Hibernate ORM and JPA concepts.
- PostgreSQL database connectivity.
- Environment-based application configuration.
- Maven dependency management and packaging.
- Docker containerization.
- Application deployment using Render.
- Git and GitHub version control.

## 🔮 Future Enhancements

- Implement the backend using Spring Boot and Spring MVC.
- Introduce Controller, Service, and Repository layers.
- Develop REST APIs with validation and exception handling.
- Improve authentication and authorization.
- Add automated testing and API documentation.

## 👨‍💻 Developer

**Prashant Mane**

- **GitHub:** [prashantmane1207](https://github.com/prashantmane1207)
- **Project Repository:** [Ride Booking App](https://github.com/prashantmane1207/Ride-Booking-App)
- **Live Application:** [Ride Booking App](https://ride-booking-app-8kzz.onrender.com)
