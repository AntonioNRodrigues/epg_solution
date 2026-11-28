# EPG SOLUTION

REST API in Java/Spring Boot to provide EPG information.

## Tech Stack

- Java 25
- Spring Boot 4.1.1
- Maven
- H2 (runtime database)

## Build, Run, and Test

Requires JDK 25.

```bash
# Build
mvn -B clean package

# Run
mvn spring-boot:run

# Test
mvn -B test
```

## Endpoints

### Channels API
- `POST /channels/create` - Create a channel
- `GET /channels` - List all channels

### Programs API
- `POST /programs/create` - Create a program
- `GET /programs/channel/{id}` - List programs by channel id
- `GET /programs/{id}` - Get program detail by id
- `DELETE /programs/{id}` - Delete program by id
- `PUT /programs/{id}` - Update program by id
