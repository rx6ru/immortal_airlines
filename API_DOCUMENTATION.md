# Immortal Airlines API Documentation

## Overview
The Immortal Airlines API provides comprehensive flight search, booking, and status tracking functionality similar to Google Flights. This documentation covers all available endpoints, request/response formats, and usage examples.

## Base URL
```
http://localhost:8080/api/v1
```

## Authentication
Most endpoints require authentication via JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

## API Endpoints

### Flight Search

#### Advanced Flight Search
Search for flights with advanced filtering options.

**Endpoint:** `POST /flights/search/advanced`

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

**Response:**
```json
{
  "content": [
    {
      "flightId": 1,
      "flightNumber": "AA101",
      "airline": "American Airlines",
      "airlineLogo": "https://example.com/aa-logo.png",
      "aircraft": "Boeing 737-800",
      "aircraftType": "NARROW_BODY",
      "departure": {
        "airport": {
          "code": "JFK",
          "name": "John F. Kennedy International Airport",
          "city": "New York"
        },
        "time": "2024-01-15T08:30:00",
        "terminal": "4",
        "gate": "B25"
      },
      "arrival": {
        "airport": {
          "code": "LAX",
          "name": "Los Angeles International Airport",
          "city": "Los Angeles"
        },
        "time": "2024-01-15T11:45:00",
        "terminal": "4",
        "gate": "42A"
      },
      "duration": 390,
      "price": 485.50,
      "currency": "USD",
      "stops": 0,
      "segments": [],
      "layovers": [],
      "seatType": "ECONOMY",
      "carbonEmissions": {
        "co2GramsPerPassenger": 285000,
        "co2KilogramsPerPassenger": 285,
        "offsetCost": 15.50
      },
      "baggage": {
        "carryOnBags": 1,
        "checkedBags": 0,
        "carryOnWeight": "7kg",
        "checkedWeight": "23kg"
      },
      "selfTransfer": false,
      "bookingToken": "eyJhbGciOiJIUzI1NiJ9..."
    }
  ],
  "page": {
    "size": 20,
    "number": 0,
    "totalElements": 45,
    "totalPages": 3
  }
}
```

#### Round-Trip Search
Search for round-trip flights with advanced filtering.

**Endpoint:** `POST /flights/search/round-trip`

**Request Body:**
```json
{
  "originId": "JFK",
  "destinationId": "LAX",
  "outboundDate": "2024-01-15",
  "returnDate": "2024-01-20",
  "passengers": {
    "adults": 2,
    "children": 1,
    "infants": 0
  },
  "travelClass": "PREMIUM_ECONOMY",
  "searchType": "BEST",
  "maxStops": 1,
  "priceRange": {
    "min": 800,
    "max": 2500
  },
  "outboundTimePreference": {
    "earliest": "08:00",
    "latest": "18:00"
  },
  "returnTimePreference": {
    "earliest": "09:00",
    "latest": "19:00"
  }
}
```

**Response:**
```json
{
  "outboundFlights": [...],
  "returnFlights": [...],
  "combinations": [
    {
      "outboundFlight": {...},
      "returnFlight": {...},
      "totalPrice": 1895.00,
      "totalDuration": 780,
      "totalStops": 1,
      "selfTransfer": false,
      "bookingToken": "eyJhbGciOiJIUzI1NiJ9..."
    }
  ],
  "searchId": "search-12345"
}
```

#### Multi-City Search
Search for multi-city itineraries.

**Endpoint:** `POST /flights/search/multi-city`

**Request Body:**
```json
{
  "segments": [
    {
      "departureId": "JFK",
      "arrivalId": "LHR",
      "departureDate": "2024-01-15"
    },
    {
      "departureId": "LHR",
      "arrivalId": "CDG",
      "departureDate": "2024-01-18"
    },
    {
      "departureId": "CDG",
      "arrivalId": "JFK",
      "departureDate": "2024-01-25"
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

#### Get Search Suggestions
Get airport and airline suggestions for search autocomplete.

**Endpoint:** `GET /flights/search/suggestions`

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
    },
    {
      "code": "LAX",
      "name": "Los Angeles International Airport",
      "city": "Los Angeles",
      "country": "United States"
    }
  ]
}
```

#### Get Airport List
Get list of supported airports.

**Endpoint:** `GET /flights/search/airports`

#### Get Airline List
Get list of supported airlines.

**Endpoint:** `GET /flights/search/airlines`

### Authentication

#### User Registration
Register a new user account.

**Endpoint:** `POST /auth/register`

**Request Body:**
```json
{
  "username": "john.doe@example.com",
  "password": "securePassword123",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890"
}
```

#### User Login
Authenticate user and receive JWT token.

**Endpoint:** `POST /auth/login`

**Request Body:**
```json
{
  "username": "john.doe@example.com",
  "password": "securePassword123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "john.doe@example.com",
  "roles": ["USER"],
  "expiresIn": 86400
}
```

### Booking

#### Create Booking
Create a new flight booking.

**Endpoint:** `POST /bookings`

**Request Body:**
```json
{
  "flightId": 1,
  "passengers": [
    {
      "firstName": "John",
      "lastName": "Doe",
      "dateOfBirth": "1985-05-15",
      "passportNumber": "A12345678",
      "nationality": "US",
      "seatPreference": "WINDOW"
    }
  ],
  "seatClass": "ECONOMY",
  "baggage": {
    "carryOnBags": 1,
    "checkedBags": 1
  },
  "contactInfo": {
    "email": "john.doe@example.com",
    "phone": "+1234567890"
  }
}
```

## Data Models

### TravelClass Enum
- `ECONOMY`
- `PREMIUM_ECONOMY`
- `BUSINESS`
- `FIRST`

### SearchType Enum
- `BEST` - Balanced search considering price, duration, and convenience
- `CHEAP` - Prioritizes lowest price
- `FAST` - Prioritizes shortest duration

### FlightStatus Enum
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

## Error Handling

All API endpoints return consistent error responses:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid departure date format",
  "path": "/api/v1/flights/search/advanced"
}
```

Common HTTP status codes:
- `200` - Success
- `201` - Created
- `400` - Bad Request
- `401` - Unauthorized
- `403` - Forbidden
- `404` - Not Found
- `500` - Internal Server Error

## Rate Limiting
API requests are rate-limited to prevent abuse:
- Unauthenticated requests: 100 requests per hour
- Authenticated requests: 1000 requests per hour

## WebSocket Real-time Updates
Connect to WebSocket for real-time flight status updates:

```javascript
const socket = new SockJS('http://localhost:8080/ws/flight-status');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to specific flight updates
    stompClient.subscribe('/topic/flight-status/123', function(message) {
        const update = JSON.parse(message.body);
        console.log('Flight status update:', update);
    });
    
    // Subscribe to general updates
    stompClient.subscribe('/topic/flight-status/general', function(message) {
        const update = JSON.parse(message.body);
        console.log('General flight update:', update);
    });
});
```

## Testing
The API includes comprehensive test coverage. Run tests with:
```bash
mvn test
```

## Support
For API support, please contact: api-support@immortalairlines.com