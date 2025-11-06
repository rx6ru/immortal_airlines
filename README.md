# Immortal Airlines - Flight Search & Status API

## Overview
This is a comprehensive Spring Boot application for flight search, status tracking, and real-time updates. The system provides advanced flight search capabilities including round-trip, multi-city searches, and real-time flight status monitoring with WebSocket support.

## Features

### Flight Search
- **Round-trip Search**: Search for outbound and return flights
- **Multi-city Search**: Search for complex itineraries with multiple destinations
- **Advanced Filtering**: Filter by price, duration, stops, airlines, and more
- **Sorting Options**: Best, cheapest, fastest flight options
- **Real-time Availability**: Live flight availability and pricing

### Flight Status & Real-time Updates
- **Real-time Status Tracking**: Monitor flight status changes (ON_TIME, DELAYED, CANCELLED, etc.)
- **Gate Information**: Track gate assignments and terminal changes
- **Delay Notifications**: Automatic delay notifications and updates
- **WebSocket Integration**: Real-time updates via WebSocket connections
- **Historical Status**: Access to flight status history

### API Endpoints

#### Flight Search Endpoints
```
POST /api/v1/flights/search/round-trip
POST /api/v1/flights/search/multi-city
GET  /api/v1/flights/search/airports
GET  /api/v1/flights/search/airlines
```

#### Flight Status Endpoints
```
GET  /api/v1/flights/status/{flightId}
GET  /api/v1/flights/status/{flightId}/history
GET  /api/v1/flights/status/recent
PUT  /api/v1/flights/status/{flightId}/update
PUT  /api/v1/flights/status/{flightId}/gate
GET  /api/v1/flights/status/significant
GET  /api/v1/flights/status/recent-changes
GET  /api/v1/flights/status/statistics
GET  /api/v1/flights/status/airport/{airportCode}
GET  /api/v1/flights/status/websocket-info
```

### WebSocket Configuration
- **WebSocket URL**: `ws://localhost:8080/ws/flight-status`
- **STOMP Protocol**: Full STOMP protocol support
- **Topics**: `/topic/flight-status`, `/topic/flight-updates`
- **Application Destinations**: `/app/flight-status`

## Getting Started

### Prerequisites
- Java 11 or higher
- Maven 3.6+
- MySQL 8.0+ (or compatible database)

### Installation
1. Clone the repository
2. Configure database connection in `application.properties`
3. Run `mvn clean install`
4. Start the application with `mvn spring-boot:run`

### Configuration
Key configuration properties:
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/immortal_airlines
spring.datasource.username=your_username
spring.datasource.password=your_password

# WebSocket Configuration
spring.websocket.message-size-limit=65536
spring.websocket.send-time-limit=10000

# Flight Status Update Settings
flight.status.update.interval=30000
flight.status.simulation.enabled=true
```

## Testing
The application includes comprehensive test suites:
- **Unit Tests**: Service and controller layer tests
- **Integration Tests**: Full endpoint testing with MockMvc
- **WebSocket Tests**: Real-time update testing

Run tests with: `mvn test`

## API Documentation
Detailed API documentation is available in `API_DOCUMENTATION.md` file, including:
- Complete endpoint descriptions
- Request/response examples
- Error handling
- Rate limiting information
- WebSocket usage examples

## Architecture
- **Spring Boot**: Main application framework
- **Spring Data JPA**: Database persistence
- **Spring WebSocket**: Real-time communication
- **Hibernate**: ORM framework
- **Maven**: Build and dependency management

## Contributing
1. Fork the repository
2. Create a feature branch
3. Write tests for new features
4. Ensure all tests pass
5. Submit a pull request

## License
This project is licensed under the MIT License - see the LICENSE file for details.