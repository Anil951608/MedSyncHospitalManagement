# 🏥 MedSync – Hospital Management System

A comprehensive **Hospital Management System** built using Java and Spring Boot. MedSync provides REST APIs to manage hospital operations, including patient registration, doctor and staff management, appointment scheduling, doctor availability, room management, and bed allocation.

The application follows a layered architecture with Spring Security and JWT-based authentication to manage secure access to hospital resources.

---

## 🚀 Key Features

### 👨‍⚕️ Doctor Management
- Register and manage doctor information.
- Update doctor details.
- Retrieve doctor information by ID.
- Search and view available doctors.
- Manage doctor availability and unavailable dates.

### 🧑‍🤝‍🧑 Patient Management
- Register new patients.
- Update patient information.
- Retrieve patient details.
- Search and view registered patients.
- Delete patient records.

### 👥 Staff Management
- Register hospital staff.
- Update staff information.
- Retrieve staff details.
- Search and manage staff records.

### 📅 Appointment Management
- Book patient appointments with doctors.
- Reschedule existing appointments.
- Cancel appointments.
- Retrieve appointment details.
- View appointments by doctor.
- Retrieve appointments based on a specific date.
- Validate appointment dates and check scheduling conflicts.
- Send appointment confirmation emails.

### 🕒 Doctor Availability Management
- Mark doctors unavailable for specific dates.
- Remove unavailable dates.
- Check doctor availability before appointment scheduling.

### 🏨 Room & Bed Management
- Create and manage hospital rooms.
- Add beds to rooms.
- Update and delete room and bed details.
- Assign beds to patients.
- Vacate assigned beds.
- View available beds.
- Retrieve bed allocation details for patients.
- Maintain bed assignment history.

### 🔐 Authentication & Security
- User authentication using JWT.
- Secure password storage using BCrypt.
- Spring Security integration.
- Role-based authorization.
- Protected REST API endpoints.

---

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 17 |
| Backend Framework | Spring Boot 4.2.0 |
| Web Layer | Spring MVC |
| ORM Framework | Hibernate |
| Persistence | Spring Data JPA |
| Database | H2 Database, MySQL Driver |
| Security | Spring Security |
| Authentication | JSON Web Token (JWT) |
| Password Encryption | BCrypt |
| Validation | Jakarta Bean Validation |
| Email Service | Spring Boot Mail |
| API Documentation | Swagger / OpenAPI |
| Build Tool | Maven |
| Code Simplification | Lombok |
| Testing | JUnit 5, Spring Boot Test |

---

## 🏗️ Project Architecture

The application follows a layered architecture to separate responsibilities and maintain modularity.

```text
MedSyncHospitalManagement
│
├── src/main/java/com/hospital
│   │
│   ├── builder
│   │   └── Entity and DTO Builders
│   │
│   ├── controller
│   │   └── REST API Controllers
│   │
│   ├── dao
│   │   └── Spring Data JPA Repositories
│   │
│   ├── dto
│   │   └── Data Transfer Objects
│   │
│   ├── exception
│   │   └── Custom Exceptions
│   │       Global Exception Handler
│   │
│   ├── model
│   │   └── JPA Entity Classes
│   │
│   ├── notification
│   │   └── Email Service
│   │
│   ├── security
│   │   ├── Security Configuration
│   │   ├── JWT Authentication Filter
│   │   ├── JWT Service
│   │   └── Swagger Configuration
│   │
│   ├── service
│   │   └── Service Interfaces
│   │
│   ├── service/impl
│   │   └── Business Logic Implementations
│   │
│   └── util
│       └── Application Constants
│
├── src/main/resources
│   ├── application.properties
│   ├── application-dev.yml
│   └── banner.txt
│
├── src/test
│
├── pom.xml
└── README.md
```

---

## 🗄️ Database Design

The project uses Hibernate and JPA annotations to map Java entities to relational database tables.

### Main Entities

| Entity | Description |
|---|---|
| User | Stores authentication-related information |
| Staff | Stores hospital staff information |
| Doctor | Stores doctor-specific information |
| Patient | Stores patient information |
| Address | Stores address details |
| Appointment | Manages patient appointments |
| DoctorSchedule | Manages doctor availability |
| Room | Stores hospital room information |
| Bed | Manages hospital beds |
| BedAssignmentHistory | Tracks patient bed allocation history |

### Entity Relationships

- Doctor inherits from Staff using JOINED inheritance.
- Staff has a one-to-one relationship with User.
- Staff has a one-to-one relationship with Address.
- Patient has a one-to-one relationship with Address.
- Patient has a one-to-many relationship with Appointment.
- Appointment has many-to-one relationships with Doctor and Patient.
- DoctorSchedule has a many-to-one relationship with Doctor.
- Room has a one-to-many relationship with Bed.
- Bed has a many-to-one relationship with Room.
- Bed can be associated with a Patient.
- BedAssignmentHistory maintains references to Bed and Patient.

---

## 🌐 REST API Modules

The following are the main API routes implemented in the project.

### Authentication APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/login` | User login |
| POST | `/auth/reset-password` | Password reset |

### Patient APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/patient/register` | Register patient |
| PUT | `/patient/update/{id}` | Update patient |
| GET | `/patient/getPatientById/{id}` | Get patient by ID |
| GET | `/patient/getAllPatients` | Get all patients |
| GET | `/patient/search` | Search patients |
| DELETE | `/patient/{patientId}` | Delete patient |

### Doctor APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/doctor/register` | Register doctor |
| PUT | `/doctor/update/{id}` | Update doctor |
| GET | `/doctor/getDoctor/{id}` | Get doctor by ID |
| GET | `/doctor/all` | Get all doctors |
| GET | `/doctor/search` | Search doctors |
| DELETE | `/doctor/{id}` | Delete doctor |

### Staff APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/staff/register` | Register staff |
| PUT | `/staff/update/{staffId}` | Update staff |
| GET | `/staff/{id}` | Get staff by ID |
| GET | `/staff/all` | Get all staff |
| GET | `/staff/search` | Search staff |
| DELETE | `/staff/{id}` | Delete staff |

### Appointment APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/appointment/book-appointment` | Book appointment |
| PUT | `/appointment/reschedule/{appointmentId}` | Reschedule appointment |
| GET | `/appointment/{appointmentId}` | Get appointment details |
| GET | `/appointment/all` | Get all appointments |
| GET | `/appointment/doctor/{doctorId}` | Get doctor appointments |
| GET | `/appointment/doctor/{doctorId}/date` | Get appointments by date |
| PUT | `/appointment/cancel/{appointmentId}` | Cancel appointment |

### Doctor Schedule APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/doctor-schedule/mark-unavailable/{doctorId}` | Mark doctor unavailable |
| DELETE | `/doctor-schedule/remove-unavailable/{doctorId}` | Remove unavailable dates |
| GET | `/doctor-schedule/is-available/{doctorId}` | Check doctor availability |

### Room & Bed APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/room` | Create room |
| POST | `/room/beds/{roomNumber}` | Add bed |
| PUT | `/room/update` | Update room |
| DELETE | `/room/delete` | Delete room |
| PUT | `/room/beds/update` | Update bed |
| DELETE | `/room/beds/delete` | Delete bed |
| POST | `/room/beds/assign` | Assign bed to patient |
| POST | `/room/beds/vacate` | Vacate bed |
| GET | `/room/beds/available` | Get available beds by room |
| GET | `/room/beds/all-available` | Get all available beds |
| GET | `/room/beds/patient/{patientId}` | Get patient bed details |

---

## ⚙️ Installation & Setup

### Prerequisites

Make sure you have installed:

- Java Development Kit (JDK) 17
- Maven
- Eclipse / IntelliJ IDEA
- Git
- H2 Database (included as a project dependency)

### Step 1: Clone the Repository

```bash
git clone https://github.com/Anil951608/MedSyncHospitalManagement.git
```

### Step 2: Navigate to the Project Directory

```bash
cd MedSyncHospitalManagement
```

Open the directory containing `pom.xml` in your preferred IDE.

### Step 3: Configure Application Properties

The supplied development profile uses an in-memory H2 database.

Review `src/main/resources/application-dev.yml` before running the application.

Configure database and email credentials using environment variables or a local configuration file. Never commit actual passwords or secret keys.

### Step 4: Build the Application

```bash
mvn clean install
```

### Step 5: Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or run the main application class:

```text
MedSyncAiHosptialManagementApplication.java
```

The application runs on:

```text
http://localhost:8080
```

---

## 📖 API Documentation

The project includes Springdoc OpenAPI for REST API documentation.

After starting the application, access:

**Swagger UI**

```text
http://localhost:8080/swagger-ui/index.html
```

**OpenAPI JSON**

```text
http://localhost:8080/v3/api-docs
```

**H2 Database Console**

```text
http://localhost:8080/h2-console
```

The H2 console is enabled in the development configuration. It should not be exposed publicly.

---

## 🧪 Testing

The project includes Spring Boot testing dependencies and a basic application context-loading test.

Run the available tests using:

```bash
mvn test
```

---

## 🔮 Future Enhancements

- Implement secure email or OTP verification for password reset.
- Add comprehensive unit and integration tests.
- Introduce database migration management using Flyway or Liquibase.
- Add pagination and sorting to listing APIs.
- Improve appointment concurrency handling.
- Add Docker support for deployment.
- Integrate GitHub Actions for automated builds and testing.
- Improve audit logging and access control.
- Add a frontend application for hospital staff and administrators.

---

## 🎯 Learning Outcomes

This project demonstrates practical implementation of:

- Java object-oriented programming.
- Spring Boot application development.
- RESTful API design.
- Layered architecture.
- Spring Data JPA and Hibernate ORM.
- Entity relationships and inheritance mapping.
- JWT-based authentication and authorization.
- Role-based access control.
- DTO and Builder patterns.
- Exception handling and validation.
- Email integration.
- Maven dependency management.

---

## ⚠️ Disclaimer

MedSync is an educational and development project. It is not certified for handling real patient information or production healthcare operations. Additional security, privacy, compliance, and reliability measures are required before any real-world deployment.

---

## 👨‍💻 Author

**Anil Ama**

GitHub: [@Anil951608](https://github.com/Anil951608)

Project Repository: [MedSync Hospital Management](https://github.com/Anil951608/MedSyncHospitalManagement)

---

⭐ If you find this project useful, consider giving the repository a star!
