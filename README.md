# LinkedIn Clone - Monolithic Social Media Application

A comprehensive LinkedIn-like social networking platform built with Spring Boot, featuring feed generation with Kafka, Redis caching, PostgreSQL database, and full observability stack.

## Features

- **User Management**: User profiles, authentication, and profile updates
- **Posts**: Create, like, and comment on posts
- **Connections**: Send, accept, and manage professional connections
- **Jobs**: Post jobs and apply for positions
- **Feed Generation**: Real-time feed generation using Kafka streams
- **Caching**: Redis-based caching for improved performance
- **Observability**: Full tracing with Zipkin and logging with ELK Stack
- **Activity Logging**: Comprehensive audit trail of all user actions

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Database**: PostgreSQL 15
- **Cache**: Redis 7
- **Messaging**: Apache Kafka
- **Tracing**: Zipkin
- **Logging**: ELK Stack (Elasticsearch, Logstash, Kibana)
- **Build Tool**: Maven
- **Java Version**: 17

## Prerequisites

- Docker and Docker Compose
- Maven 3.9+
- Java 17+

## Getting Started

### 1. Start Infrastructure Services

Start all required services (PostgreSQL, Kafka, Redis, Zipkin, ELK Stack):

```bash
docker-compose up -d postgres kafka redis zipkin elasticsearch logstash kibana
```

Wait for all services to be healthy (check with `docker-compose ps`).

### 2. Build and Run the Application

#### Option A: Using Docker

```bash
docker-compose up --build linkedin-app
```

#### Option B: Local Development

1. Ensure PostgreSQL, Kafka, and Redis are running (from step 1)
2. Build the project:
   ```bash
   mvn clean package
   ```
3. Run the application:
   ```bash
   java -jar target/LinkedIn-Clone-0.0.1-SNAPSHOT.jar
   ```

The application will be available at `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new user

### Users
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user profile

### Posts
- `POST /api/posts` - Create a new post
- `GET /api/posts/{id}` - Get post by ID
- `GET /api/posts/user/{userId}` - Get user's posts
- `POST /api/posts/{postId}/like` - Like a post
- `DELETE /api/posts/{postId}/like` - Unlike a post
- `POST /api/posts/{postId}/comments` - Add a comment

### Connections
- `POST /api/connections/request?toUserId={id}` - Send connection request
- `POST /api/connections/{connectionId}/accept` - Accept connection
- `POST /api/connections/{connectionId}/reject` - Reject connection
- `GET /api/connections/pending` - Get pending connections

### Jobs
- `POST /api/jobs` - Create a job posting
- `GET /api/jobs` - Get all active jobs (with optional search)
- `GET /api/jobs/{id}` - Get job by ID
- `POST /api/jobs/{jobId}/apply` - Apply for a job

### Feed
- `GET /api/feed` - Get personalized feed for user

## Request Headers

Most endpoints require the `X-User-Id` header to identify the current user:
```
X-User-Id: 1
```

## Observability

### Zipkin Tracing
- Access Zipkin UI at: `http://localhost:9411`
- View distributed traces across all service calls

### Kibana Dashboard
- Access Kibana at: `http://localhost:5601`
- View and analyze application logs
- Create custom dashboards for monitoring

### Actuator Endpoints
- Health: `http://localhost:8080/actuator/health`
- Metrics: `http://localhost:8080/actuator/metrics`
- Prometheus: `http://localhost:8080/actuator/prometheus`

## Kafka Topics

- `post-created`: Published when a new post is created
- `post-liked`: Published when a post is liked

## Caching Strategy

- **User Data**: Cached for 10 minutes
- **Posts**: Cached for 10 minutes
- **User Feeds**: Cached for 10 minutes
- **Jobs**: Cached for 10 minutes

Cache is automatically invalidated on updates.

## Database Schema

The application uses JPA/Hibernate with auto-ddl enabled. Tables are automatically created on startup:
- `users`
- `posts`
- `post_likes`
- `comments`
- `connections`
- `jobs`
- `job_applications`
- `activity_logs`

## Development

### Running Tests
```bash
mvn test
```

### Building for Production
```bash
mvn clean package -DskipTests
```

## Project Structure

```
src/
├── main/
│   ├── java/com/linkedInClone/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── kafka/           # Kafka consumers
│   │   ├── model/           # Entity models
│   │   ├── repository/      # JPA repositories
│   │   └── service/         # Business logic
│   └── resources/
│       ├── application.properties
│       └── logback-spring.xml
└── test/
```

## License

This project is for educational purposes.

