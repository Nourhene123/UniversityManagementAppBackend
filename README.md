# Plateform Universitaire - Backend

A comprehensive university management system backend API built with **Spring Boot 3.5**, providing secure RESTful services for managing students, teachers, courses, grades, and more.

## 🚀 Features

### Core Modules

| Module | Description |
|--------|-------------|
| **Authentication & Security** | JWT-based authentication with role-based access control (Admin, Enseignant, Etudiant) |
| **Student Management** | CRUD operations for students with enrollment tracking |
| **Teacher Management** | Teacher profiles with assigned subjects and classes |
| **Course Management** | Subject (Matière) management with coefficients and note types |
| **Grade Management** | Comprehensive grade tracking (DS, Examen, TP) with weighted averages |
| **Class Management** | Class organization with section assignments |
| **Parcours Management** | Academic pathway management with semester organization |
| **Panier (Course Bundle)** | Grouping subjects into course bundles for programs |
| **Enrollment System** | Student enrollment in parcours and classes |

### Technical Features
- ✅ JWT Authentication & Authorization
- ✅ RESTful API design
- ✅ DTO pattern with MapStruct mappers
- ✅ Input validation
- ✅ PostgreSQL database
- ✅ Swagger/OpenAPI documentation
- ✅ CORS configuration for frontend integration

## 🛠️ Tech Stack

- **Java**: 17
- **Spring Boot**: 3.5.0
- **Spring Security**: JWT-based authentication
- **Spring Data JPA**: Database access
- **PostgreSQL**: Database
- **MapStruct**: DTO mapping
- **Lombok**: Boilerplate code reduction
- **Maven**: Build tool
- **OpenAPI/Swagger**: API documentation

## 📁 Project Structure

```
src/main/java/org/example/plateformuniversitairebackend/
├── Config/               # Configuration classes (CORS, Security)
├── DTO/                  # Data Transfer Objects
├── Entity/               # JPA Entities
│   ├── Utilisateur       # Base user entity
│   ├── Etudiant          # Student entity
│   ├── Enseignant        # Teacher entity
│   ├── Adminstrateur     # Administrator entity
│   ├── Matiere           # Subject/Course entity
│   ├── Classe            # Class entity
│   ├── Parcour           # Academic pathway entity
│   ├── Panier            # Course bundle entity
│   ├── Note              # Grade entity
│   ├── Semestre          # Semester entity
│   └── ...
├── Mapper/               # MapStruct mappers
├── Repository/           # Spring Data JPA repositories
├── RestController/       # REST API controllers
├── Services/             # Service layer (Interface + Implementation)
│   ├── Implementation/   # Service implementations
│   └── ...               # Service interfaces
├── Security/             # Security configuration & JWT
└── PlateformUniversitaireBackendApplication.java
```

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+

### Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd plateform-universitaire-backend
```

2. **Configure database**

Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/universite_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

3. **Build the project**
```bash
mvn clean install
```

4. **Run the application**
```bash
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080`

### Alternative: Using Maven Wrapper
```bash
./mvnw spring-boot:run    # Linux/Mac
mvnw.cmd spring-boot:run  # Windows
```

## 📚 API Documentation

Once the application is running, access the Swagger UI:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

## 🔐 Authentication

The API uses JWT tokens for authentication:

1. **Login** to receive a JWT token:
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password"
}
```

2. **Use the token** in subsequent requests:
```http
Authorization: Bearer <your-jwt-token>
```

### User Roles
- `ADMIN`: Full system access
- `ENSEIGNANT`: Teacher access (manage grades, view classes)
- `ETUDIANT`: Student access (view grades, profile)

## 🔌 Main API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | User login |
| POST | `/api/auth/register` | User registration |

### Students (Étudiants)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/etudiants` | List all students |
| GET | `/api/etudiants/{id}` | Get student by ID |
| POST | `/api/etudiants` | Create student |
| PUT | `/api/etudiants/{id}` | Update student |
| DELETE | `/api/etudiants/{id}` | Delete student |

### Teachers (Enseignants)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/enseignants` | List all teachers |
| GET | `/api/enseignants/{id}/matieres` | Get teacher's subjects |

### Courses (Matières)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/matieres` | List all subjects |
| GET | `/api/matieres/{id}` | Get subject by ID |
| POST | `/api/matieres` | Create subject |
| PUT | `/api/matieres/{id}` | Update subject |
| GET | `/api/matieres/enseignant/{enseignantId}` | Get subjects by teacher |

### Grades (Notes)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/notes` | List all grades |
| GET | `/api/notes/etudiant/{etudiantId}` | Get student grades |
| POST | `/api/notes` | Create grade |
| PUT | `/api/notes/{id}` | Update grade |

### Parcours
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/parcours` | List all parcours |
| GET | `/api/parcours/{id}` | Get parcours by ID |
| POST | `/api/parcours` | Create parcours |
| GET | `/api/parcours/enseignant/{enseignantId}` | Get parcours by teacher |
| GET | `/api/parcours/etudiant/{etudiantId}` | Get parcours by student |

### Classes
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/classes` | List all classes |
| GET | `/api/classes/parcour/{parcourId}` | Get classes by parcours |
| GET | `/api/classes/{id}/etudiants` | Get students in class |

## 📊 Database Schema

The system manages the following main entities:

- **Users**: `Utilisateur` (base), `Etudiant`, `Enseignant`, `Adminstrateur`
- **Academic Structure**: `Parcour`, `Classe`, `Semestre`
- **Courses**: `Matiere`, `Panier`, `TypeNote`, `TypeNoteCoefficient`
- **Grades**: `Note`, `Inscription`

## 🧪 Running Tests

```bash
mvn test
```

## 📝 Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | Database URL | `jdbc:postgresql://localhost:5432/universite_db` |
| `SPRING_DATASOURCE_USERNAME` | DB Username | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | DB Password | - |
| `JWT_SECRET` | JWT signing secret | - |
| `JWT_EXPIRATION` | Token expiration (ms) | `86400000` |

## 🔗 Frontend Integration

This backend is designed to work with the Angular frontend at:
- **Frontend URL**: `http://localhost:4200` (configured in CORS)

## 📄 License

This project is for educational purposes.

## 👥 Authors

Developed as part of a university internship project (Stage d'été).

---

For more information, please refer to the API documentation or contact the development team.
