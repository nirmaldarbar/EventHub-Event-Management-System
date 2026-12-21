# 🎉 EventHub – Event Management System

A modern full-stack Event Management System built using **React.js, Tailwind CSS, shadcn/ui, Java Spring Boot, and MySQL**.

EventHub provides a platform for discovering events, managing bookings, organizing events, and handling event-related activities through a modern and responsive interface.

## 🌐 Live Demo

- **Frontend:** [https://event-hub-event-management-system-1.vercel.app/](https://event-hub-event-management-system-1.vercel.app/)
- **Backend:** [https://eventhub-event-management-system.onrender.com](https://eventhub-event-management-system.onrender.com)

## 🔐 Demo Login

- **Email:** [admin@gmail.com](mailto\:admin@gmail.com)
- **Password:** Admin\@12345
- **Role:** Organizer

## ✨ Features

- User Registration and Login
- JWT Authentication
- Role-Based Access
- Event Management
- Event Booking Management
- Event Categories and Tags
- Ticket Type Management
- Event Image Management
- User Profile Management
- Notifications
- Reviews and Ratings
- Responsive UI Design
- REST API Integration

## 🛠️ Tech Stack

### Frontend

- React.js
- JavaScript
- Tailwind CSS
- shadcn/ui
- Axios
- HTML5

### Backend

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- RESTful APIs
- Maven

### Database

- MySQL
- TiDB Cloud

### Deployment & Tools

- Vercel – Frontend Deployment
- Render – Backend Deployment
- Git & GitHub
- Postman
- VS Code
- IntelliJ IDEA

## 🏗️ Project Architecture

text
             EventHub
                |
       React.js Frontend
                |
       Tailwind CSS
          shadcn/ui
                |
             Vercel
                |
          REST API
                |
       Java Spring Boot
                |
       Spring Security
                |
         JWT Authentication
                |
          Render Server
                |
          MySQL Database
                |
           TiDB Cloud


## ⚙️ Installation & Setup

### 1. Clone Repository

bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd YOUR_PROJECT_FOLDER


### 2. Frontend Setup

bash
npm install


Create a `.env` file in the frontend root:

env
REACT_APP_API_URL=http://localhost:8080/api/v1
REACT_APP_WS_URL=ws://localhost:8080/ws


Start frontend:

bash
npm start


### 3. Backend Setup

Configure database and JWT environment variables:

```env
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_strong_secret_at_least_32_characters
CORS_ALLOWED_ORIGINS=http://localhost:3000
```

Run Spring Boot:

```bash
mvn spring-boot:run
```

Backend runs at:

text
http://localhost:8080


## 🚀 Deployment

| Component | Platform   |
| --------- | ---------- |
| Frontend  | Vercel     |
| Backend   | Render     |
| Database  | TiDB Cloud |



**EventHub – Making Event Management Simple and Smart!** 🎉
