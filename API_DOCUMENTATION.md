# Immortal Airlines API Documentation

## Overview
The Immortal Airlines API provides comprehensive flight search, booking, and status tracking functionality. This documentation covers all available endpoints, request/response formats, and usage examples for the current MVP implementation.

## Base URL
```
http://localhost:8080/api/v1
```

## Authentication
Most endpoints require authentication via JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

Public endpoints:
- `GET /api/v1/status` - Health check
- `POST /auth/register` - User registration
- `POST /auth/login` - User login
- `GET /api/v1/flights` - Get all flights
- `GET /api/v1/flights/search` - Basic flight search

## API Endpoints

### System Status

#### Health Check
Check if the API is operational.

**Endpoint:** `GET /api/v1/status`

**Access:** Public

**Response:**
```json
{
  "status": "UP",
  "message": "Immortal Airlines Backend Operational",
  "javaVersion": "17.0.7",
  "apiVersion": "v1.0-MVP"
}
```

### Flight Search

#### Basic Flight Search
Search for flights with basic parameters.

**Endpoint:** `GET /api/v1/flights/search`

**Access:** Public

**Parameters:**
- `origin` (required): Origin airport code (e.g., "JFK")
- `destination` (required): Destination airport code (e.g., "LAX")
- `departureDate` (required): Departure date in ISO format (YYYY-MM-DD)
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 10)
- `sortBy` (optional): Sort field (default: "departureTime")
- `sortDirection` (optional): Sort direction - ASC or DESC (default: "ASC")

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "flightNumber": "AA101",
      "airline": "American Airlines",
      "aircraft": "Boeing 737-800",
      "origin": "JFK",
      "destination": "LAX",
      "departureTime": "2024-01-15T08:30:00",
      "arrivalTime": "2024-01-15T11:45:00",
      "duration": 390,
      "basePrice": 485.50,
      "availableSeats": 150,
      "totalSeats": 180,
      "status": "SCHEDULED"
    }
  ],
  "pageable": {
    "sort": {
      "sorted": true,
      "ascending": true
    },
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 45,
  "totalPages": 5,
  "first": true,
  "last": false
}
```

#### Get All Flights
Retrieve all available flights.

**Endpoint:** `GET /api/v1/flights`

**Access:** Public

**Response:** Array of Flight objects (same structure as search results)

#### Advanced Flight Search
Search for flights with advanced filtering options.

**Endpoint:** `POST /api/v1/flights/search/advanced`

**Access:** Public

**Request Body:**
```json
{
  "originId": "JFK",
  "destinationId": "LAX",
  "departureDate": "2024-01-15",
  "returnDate": "2024-01-20",
  "passengers": {
    "adults": 1,
    "children": 0,
    "infants": 0
  },
  "travelClass": "ECONOMY",
  "searchType": "BEST",
  "maxStops": 2,
  "priceRange": {
    "min": 200,
    "max": 1000
  },
  "durationRange": {
    "min": 180,
    "max": 720
  },
  "airline": ["AA", "DL", "UA"],
  "timePreferences": {
    "departure": {
      "earliest": "06:00",
      "latest": "20:00"
    }
  },
  "page": 0,
  "size": 20
}
```

**Response:** Paginated list of AdvancedFlightSearchResponse objects with detailed flight information, pricing, and booking tokens.

#### Round-Trip Search
Search for round-trip flights with advanced filtering.

**Endpoint:** `POST /api/v1/flights/search/round-trip`

**Access:** Public

**Request Body:** Similar to advanced search with outbound/return date parameters.

**Response:** RoundTripSearchResponse with outbound flights, return flights, and combinations.

#### Multi-City Search
Search for multi-city itineraries.

**Endpoint:** `POST /api/v1/flights/search/multi-city`

**Access:** Public

**Request Body:**
```json
{
  "segments": [
    {
      "departureId": "JFK",
      "arrivalId": "LHR",
      "departureDate": "2024-01-15"
    }
  ],
  "travelClass": "BUSINESS",
  "passengers": {
    "adults": 1,
    "children": 0,
    "infants": 0
  }
}
```

**Response:** MultiCitySearchResponse with available routes and combinations.

#### Get Airport List
Get list of supported airports for autocomplete.

**Endpoint:** `GET /api/v1/flights/search/airports`

**Access:** Public

**Parameters:**
- `query` (optional): Search query to filter airports
- `limit` (optional): Maximum results (default: 20)

**Response:**
```json
[
  {
    "id": "JFK",
    "name": "John F. Kennedy International Airport",
    "city": "New York",
    "country": "USA"
  }
]
```

#### Get Airline List
Get list of supported airlines.

**Endpoint:** `GET /api/v1/flights/search/airlines`

**Access:** Public

**Parameters:**
- `query` (optional): Search query to filter airlines
- `limit` (optional): Maximum results (default: 20)

**Response:**
```json
[
  {
    "id": "AA",
    "name": "American Airlines",
    "logo": "/assets/airlines/aa.png"
  }
]
```

### User Dashboard

#### Get User Upcoming Flights
Get upcoming flights for the authenticated user.

**Endpoint:** `GET /api/user/dashboard/upcoming-flights`

**Access:** Authenticated users

**Headers:**
- `Authorization: Bearer {token}`

**Response:** Array of flight objects with booking details

#### Get User Flight History
Get flight history for the authenticated user.

**Endpoint:** `GET /api/user/dashboard/flight-history`

**Access:** Authenticated users

**Headers:**
- `Authorization: Bearer {token}`

**Response:** Array of flight objects with booking details

### Flight Status

#### Get Current Flight Status
Get real-time status of a specific flight.

**Endpoint:** `GET /flights/status/{flightId}`

**Response:**
```json
{
  "flightId": 1,
  "flightNumber": "AA101",
  "status": "ON_TIME",
  "statusDisplayName": "On Time",
  "gate": "B25",
  "terminal": "4",
  "scheduledDeparture": "2024-01-15T08:30:00",
  "scheduledArrival": "2024-01-15T11:45:00",
  "estimatedDeparture": "2024-01-15T08:30:00",
  "estimatedArrival": "2024-01-15T11:45:00",
  "actualDeparture": null,
  "actualArrival": null,
  "delayMinutes": 0,
  "delayReason": null,
  "lastUpdated": "2024-01-15T07:45:00",
  "source": "AIRLINE",
  "isSignificant": false
}
```

#### Get Flight Status History
Get historical status updates for a flight.

**Endpoint:** `GET /flights/status/{flightId}/history`

#### Update Flight Status
Update flight status (admin only).

**Endpoint:** `POST /flights/status/{flightId}/update`

**Parameters:**
- `status`: FlightStatus enum value
- `source`: Update source (AIRLINE, AIRPORT, MANUAL)

#### Update Gate Information
Update gate and terminal information.

**Endpoint:** `POST /flights/status/{flightId}/gate`

**Parameters:**
- `gate`: Gate number (optional)
- `terminal`: Terminal number (optional)

#### Get Significant Updates
Get significant status updates across all flights.

**Endpoint:** `GET /flights/status/significant`

**Parameters:**
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)

#### WebSocket Subscription
Subscribe to real-time flight status updates.

**WebSocket Endpoint:** `ws://localhost:8080/ws/flight-status`

**Subscription Topics:**
- `/topic/flight-status/{flightId}` - Specific flight updates
- `/topic/flight-status/general` - General flight updates

### Flight Information

#### Get Carbon Emissions
Get carbon emissions information for a flight.

**Endpoint:** `GET /flights/carbon-emissions/{flightId}`

**Response:**
```json
{
  "flightId": 1,
  "co2GramsPerPassenger": 285000,
  "co2KilogramsPerPassenger": 285,
  "offsetCost": 15.50,
  "emissionFactor": "MEDIUM_HAUL",
  "aircraftMultiplier": 1.0,
  "distanceKm": 3980,
  "loadFactor": 0.85
}
```

#### Get Price History
Get historical price data for a flight.

**Endpoint:** `GET /flights/price-history/{flightId}`

**Response:**
```json
{
  "flightId": 1,
  "currentPrice": 485.50,
  "priceHistory": [
    {
      "date": "2024-01-01",
      "price": 520.00
    },
    {
      "date": "2024-01-08",
      "price": 495.00
    },
    {
      "date": "2024-01-14",
      "price": 485.50
    }
  ],
  "priceTrend": "DECREASING",
  "averagePrice": 500.00,
  "lowestPrice": 485.50,
  "highestPrice": 520.00
}
```

### Flight Status

#### Get Current Flight Status
Get real-time status of a specific flight.

**Endpoint:** `GET /api/v1/flights/status/{flightId}`

**Access:** Public

**Response:**
```json
{
  "flightId": 1,
  "flightNumber": "AA101",
  "status": "ON_TIME",
  "statusDisplayName": "On Time",
  "gate": "B25",
  "terminal": "4",
  "scheduledDeparture": "2024-01-15T08:30:00",
  "scheduledArrival": "2024-01-15T11:45:00",
  "estimatedDeparture": "2024-01-15T08:30:00",
  "estimatedArrival": "2024-01-15T11:45:00",
  "actualDeparture": null,
  "actualArrival": null,
  "delayMinutes": 0,
  "delayReason": null,
  "lastUpdated": "2024-01-15T07:45:00",
  "source": "AIRLINE",
  "isSignificant": false
}
```

#### Update Flight Status
Update flight status (admin only).

**Endpoint:** `POST /api/v1/flights/status/{flightId}/update`

**Access:** Admin only

**Parameters:**
- `status` (required): FlightStatus enum value (SCHEDULED, ON_TIME, BOARDING, DEPARTED, IN_FLIGHT, ARRIVED, CANCELLED, DELAYED, DIVERTED, UNKNOWN)
- `source` (optional): Update source - AIRLINE, AIRPORT, or MANUAL (default: "MANUAL")

**Response:** Updated FlightStatusResponse object

#### Update Gate Information
Update gate and terminal information.

**Endpoint:** `POST /api/v1/flights/status/{flightId}/gate`

**Access:** Admin only

**Parameters:**
- `gate` (optional): Gate number
- `terminal` (optional): Terminal number

**Response:** Updated FlightStatusResponse object

### Flight Information

#### Get Flight Seats
Get available seats for a specific flight.

**Endpoint:** `GET /api/v1/flights/{flightId}/seats`

**Access:** Public

**Response:** Array of Seat objects

#### Get Carbon Emissions
Get carbon emissions information for a flight.

**Endpoint:** `GET /api/v1/flights/carbon-emissions/{flightId}`

**Access:** Public

**Response:**
```json
{
  "flightId": 1,
  "co2GramsPerPassenger": 285000,
  "co2KilogramsPerPassenger": 285,
  "offsetCost": 15.50,
  "emissionFactor": "MEDIUM_HAUL",
  "aircraftMultiplier": 1.0,
  "distanceKm": 3980,
  "loadFactor": 0.85
}
```

#### Get Price History
Get historical price data for a flight.

**Endpoint:** `GET /api/v1/flights/price-history/{flightId}`

**Access:** Public

**Response:**
```json
{
  "flightId": 1,
  "currentPrice": 485.50,
  "priceHistory": [
    {
      "date": "2024-01-01",
      "price": 520.00
    },
    {
      "date": "2024-01-08",
      "price": 495.00
    }
  ],
  "priceTrend": "DECREASING",
  "averagePrice": 500.00,
  "lowestPrice": 485.50,
  "highestPrice": 520.00
}
```

### Authentication

#### Register User
Register a new user account.

**Endpoint:** `POST /auth/register`

**Access:** Public

**Parameters:**
- `email`: User email
- `password`: User password (min 8 characters)
- `firstName`: First name
- `lastName`: Last name
- `phoneNumber`: Phone number
- `role` (optional): User role (USER or ADMIN, default: USER)

**Response:**
```json
{
  "userId": 1,
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

#### Login User
Authenticate user and get access token.

**Endpoint:** `POST /auth/login`

**Access:** Public

**Parameters:**
- `email`: User email
- `password`: User password

**Response:**
```json
{
  "userId": 1,
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Booking

#### Create Booking
Create a new flight booking.

**Endpoint:** `POST /api/reservations/book`

**Access:** Authenticated users

**Headers:**
- `Authorization: Bearer {token}`

**Parameters:**
- `flightId`: Flight ID
- `passengerDetails`: Array of passenger information
- `seatIds`: Array of seat IDs
- `travelClass`: Travel class (ECONOMY, BUSINESS, FIRST)

**Response:**
```json
{
  "bookingId": "BK12345678",
  "status": "CONFIRMED",
  "totalAmount": 485.50,
  "bookingDate": "2024-01-15T10:30:00",
  "flightDetails": {
    "flightNumber": "AA101",
    "departure": "2024-01-20T08:30:00",
    "arrival": "2024-01-20T11:45:00",
    "origin": "JFK",
    "destination": "LAX"
  },
  "passengers": [
    {
      "passengerId": 1,
      "firstName": "John",
      "lastName": "Doe",
      "seatNumber": "12A"
    }
  ]
}
```

## Data Models

### Flight
```json
{
  "flightId": 1,
  "flightNumber": "AA101",
  "airline": "American Airlines",
  "aircraftType": "Boeing 737-800",
  "origin": {
    "code": "JFK",
    "name": "John F. Kennedy International Airport",
    "city": "New York",
    "country": "United States"
  },
  "destination": {
    "code": "LAX",
    "name": "Los Angeles International Airport",
    "city": "Los Angeles",
    "country": "United States"
  },
  "scheduledDeparture": "2024-01-15T08:30:00Z",
  "scheduledArrival": "2024-01-15T11:45:00Z",
  "duration": "6h 15m",
  "price": 485.50,
  "availableSeats": 150,
  "totalSeats": 180,
  "travelClasses": ["ECONOMY", "BUSINESS", "FIRST"]
}
```

### Airport
```json
{
  "code": "JFK",
  "name": "John F. Kennedy International Airport",
  "city": "New York",
  "country": "United States",
  "timezone": "America/New_York",
  "latitude": 40.6413,
  "longitude": -73.7781
}
```

### Booking
```json
{
  "bookingId": "BK12345678",
  "userId": 1,
  "flightId": 1,
  "status": "CONFIRMED",
  "totalAmount": 485.50,
  "bookingDate": "2024-01-15T10:30:00Z",
  "travelClass": "ECONOMY",
  "passengers": [
    {
      "passengerId": 1,
      "firstName": "John",
      "lastName": "Doe",
      "dateOfBirth": "1985-05-15",
      "passportNumber": "A12345678",
      "nationality": "US",
      "seatNumber": "12A"
    }
  ]
}
```

### Flight Status Response
```json
{
  "flightId": 1,
  "flightNumber": "AA101",
  "status": "ON_TIME",
  "statusDisplayName": "On Time",
  "gate": "B25",
  "terminal": "4",
  "scheduledDeparture": "2024-01-15T08:30:00Z",
  "scheduledArrival": "2024-01-15T11:45:00Z",
  "estimatedDeparture": "2024-01-15T08:30:00Z",
  "estimatedArrival": "2024-01-15T11:45:00Z",
  "actualDeparture": null,
  "actualArrival": null,
  "delayMinutes": 0,
  "delayReason": null,
  "lastUpdated": "2024-01-15T07:45:00Z",
  "source": "AIRLINE",
  "isSignificant": false
}
```

### Carbon Emissions Response
```json
{
  "flightId": 1,
  "co2GramsPerPassenger": 285000,
  "co2KilogramsPerPassenger": 285,
  "offsetCost": 15.50,
  "emissionFactor": "MEDIUM_HAUL",
  "aircraftMultiplier": 1.0,
  "distanceKm": 3980,
  "loadFactor": 0.85
}
```

### Price History Response
```json
{
  "flightId": 1,
  "currentPrice": 485.50,
  "priceHistory": [
    {
      "date": "2024-01-01",
      "price": 520.00
    },
    {
      "date": "2024-01-08",
      "price": 495.00
    }
  ],
  "priceTrend": "DECREASING",
  "averagePrice": 500.00,
  "lowestPrice": 485.50,
  "highestPrice": 520.00
}
```

### Enums

#### TravelClass
- `ECONOMY`
- `PREMIUM_ECONOMY`
- `BUSINESS`
- `FIRST`

#### FlightStatus
- `SCHEDULED`
- `ON_TIME`
- `BOARDING`
- `DEPARTED`
- `IN_FLIGHT`
- `ARRIVED`
- `CANCELLED`
- `DELAYED`
- `DIVERTED`
- `UNKNOWN`

#### SearchType
- `BEST` - Balanced search considering price, duration, and convenience
- `CHEAP` - Prioritizes lowest price
- `FAST` - Prioritizes shortest duration

#### UpdateSource
- `AIRLINE`
- `AIRPORT`
- `MANUAL`

## Error Handling

All API endpoints return consistent error responses:

### Error Response Format
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid departure date format",
  "path": "/api/v1/flights/search/advanced"
}
```

### Common Error Codes
- `200` - Success
- `201` - Created
- `400` - Bad Request: Invalid parameters or request format
- `401` - Unauthorized: Missing or invalid authentication token
- `403` - Forbidden: Insufficient permissions
- `404` - Not Found: Resource not found
- `429` - Too Many Requests: Rate limit exceeded
- `500` - Internal Server Error: Server error

## Rate Limiting

The API implements rate limiting to prevent abuse:

- **Public endpoints**: 100 requests per minute per IP
- **Authenticated endpoints**: 1000 requests per minute per user
- **WebSocket connections**: 10 connections per user

Rate limit headers are included in responses:
```
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 87
X-RateLimit-Reset: 1642240800
```

When rate limit is exceeded, the API returns:
```json
{
  "error": "RATE_LIMIT_EXCEEDED",
  "message": "Rate limit exceeded. Please try again later.",
  "retryAfter": 60
}
```

## WebSocket Real-time Updates
Connect to WebSocket for real-time flight status updates:

```javascript
const socket = new WebSocket('ws://localhost:8080/ws/flight-updates');

socket.onmessage = function(event) {
  const update = JSON.parse(event.data);
  console.log('Flight update:', update);
};
```

**Update Message Format:**
```json
{
  "type": "FLIGHT_STATUS_UPDATE",
  "flightId": 1,
  "flightNumber": "AA101",
  "status": "DELAYED",
  "delayMinutes": 45,
  "gate": "B25",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Admin Endpoints

#### Get Admin Dashboard
Get admin dashboard data (admin only).

**Endpoint:** `GET /api/admin`

**Access:** Admin only

**Headers:**
- `Authorization: Bearer {token}`

**Response:** Admin dashboard data including system statistics, recent bookings, and flight status summaries

### Additional Search Features

#### Get Search Suggestions
Get airport and airline suggestions for search autocomplete.

**Endpoint:** `GET /flights/search/suggestions`

**Access:** Public

**Parameters:**
- `query`: Search query
- `type`: "airport" or "airline"

**Response:**
```json
{
  "suggestions": [
    {
      "code": "JFK",
      "name": "John F. Kennedy International Airport",
      "city": "New York",
      "country": "United States"
    }
  ]
}
```

#### Get Airport List
Get list of supported airports.

**Endpoint:** `GET /flights/search/airports`

**Access:** Public

**Response:** Array of airport objects

#### Get Airline List
Get list of supported airlines.

**Endpoint:** `GET /flights/search/airlines`

**Access:** Public

**Response:** Array of airline objects

## Testing
The API includes comprehensive test coverage. Run tests with:
```bash
mvn test
```

## Support
For API support, please contact: api-support@immortalairlines.com