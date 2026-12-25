# Smart Attendance Management System

A role-based attendance system where teachers show a **QR code that changes every 30 seconds**, and students must scan it **from inside the classroom** to be marked present. This makes proxy attendance (marking it for a friend) hard to get away with.

Built with Spring Boot, Spring Security (JWT), Spring Data JPA, MySQL and plain HTML/CSS/JS.

## Features
- **Three roles:** Admin, Teacher, Student, with role-based access on every endpoint
- **Rotating QR code:** HMAC-signed, expires every 30 seconds
- **Location check:** student must be within 100 m of the classroom (Haversine formula)
- **Rules enforced:** enrolled students only, one mark per class, no marking after class ends
- **Attendance %:** per student per course, flagged when below 75%
- **Email alerts:** students under 75% are notified when a class ends
- **Security:** BCrypt password hashing, stateless JWT login, secrets in environment variables
- **Tests:** 13 JUnit and Mockito tests

## Screenshots
| Login | Teacher (live QR) |
|---|---|
| ![Login](docs/login.png) | ![Teacher](docs/teacher.png) |

| Student | Admin |
|---|---|
| ![Student](docs/student.png) | ![Admin](docs/admin.png) |

![Tests](docs/tests.png)

## Tech stack
| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5 |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL, Spring Data JPA |
| Frontend | HTML, CSS, JavaScript |
| Testing | JUnit 5, Mockito |

## How the anti-proxy check works
1. The teacher starts a class; the browser GPS position becomes the classroom location.
2. The server creates a code from `HMAC(secret, sessionId + 30-second time slot)`. Only the server knows the secret.
3. The student scans the QR. The server checks the signature, expiry, distance, enrollment and duplicates.
4. A photo of the QR sent to a friend expires in seconds and fails the location check.

## Run locally
**Requirements:** Java 21, Maven, MySQL

1. Clone the repo
2. Set environment variables:
   ```
   DB_PASSWORD=your_mysql_password
   JWT_SECRET=random-string-of-32-or-more-characters
   QR_SECRET=another-random-string-of-32-or-more-characters
   ```
3. Run `./mvnw spring-boot:run`
4. Open `http://localhost:8080/login.html`

**Default admin login:** `admin@example.com` / `admin123` (created automatically on first start)

## API overview
| Method | Endpoint | Who |
|---|---|---|
| POST | `/api/auth/login` | everyone |
| POST | `/api/users`, `/api/courses`, `/api/enrollments` | Admin |
| POST | `/api/sessions` | Teacher |
| GET | `/api/sessions/{id}/qr` | Teacher of that course |
| PUT | `/api/sessions/{id}/end` | Teacher |
| POST | `/api/attendance/mark` | Student |
| GET | `/api/attendance/summary?courseId=` | Student, Teacher, Admin |

## Possible improvements
Delete users, reminders, Docker deployment, Swagger docs.