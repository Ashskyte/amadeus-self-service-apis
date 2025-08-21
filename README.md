# Amadeus Travel APIs Java Integration

This project demonstrates integration with various Amadeus travel APIs using the official Amadeus Java SDK. It provides ready-to-use implementations for flight search, hotel booking, car rentals, transfers, and travel analytics functionalities.

## Project Overview

The Amadeus Travel APIs Java Integration project provides a comprehensive set of Java classes that showcase how to interact with the Amadeus Self-Service APIs. Each class focuses on a specific travel domain and demonstrates proper request construction, error handling, and response parsing.

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven
- An Amadeus API key and secret (register at [Amadeus for Developers](https://developers.amadeus.com/))

### Dependencies

The project uses the following main dependencies:
- Amadeus Java SDK (v10.0.0)
- Jackson for JSON processing
- Google Gson for JSON operations

### Configuration

1. Clone this repository
2. Update your Amadeus API key and secret in the main methods of each class
3. Run `mvn compile` to build the project
4. Run specific examples using `mvn exec:java -Dexec.mainClass="org.example.ClassNameHere"`

## API Implementation Classes

### 1. AmadeusFlightOffersSearchWithSDK

**Purpose**: Search for available flights between origin and destination.

**Features**:
- Basic and advanced flight search options
- Support for one-way, round-trip, and multi-city flights
- Cabin class selection
- Passenger count specification
- Pretty printing of flight search results

**Main Endpoints**:
- `/v2/shopping/flight-offers`

**Usage Example**:
```java
AmadeusFlightOffersSearchWithSDK flightSearch = new AmadeusFlightOffersSearchWithSDK(apiKey, apiSecret);
String results = flightSearch.searchFlights("NYC", "PAR", "2025-10-01", "2025-10-10", 1);
flightSearch.prettyPrintResults(results);
```

### 2. AmadeusHotelSearchWithSDK

**Purpose**: Find and book hotel accommodations.

**Features**:
- Search hotels by city code or geo coordinates
- Retrieve hotel offers with pricing and availability
- Filter by hotel ratings, amenities, and price range
- Detailed response parsing with room and rate information

**Main Endpoints**:
- `/v1/reference-data/locations/hotels/by-city`
- `/v3/shopping/hotel-offers/by-hotel`
- `/v3/shopping/hotel-offers`

**Usage Example**:
```java
AmadeusHotelSearchWithSDK hotelSearch = new AmadeusHotelSearchWithSDK(apiKey, apiSecret);
String hotelIds = hotelSearch.searchHotelsByCityCode("PAR");
String offers = hotelSearch.getHotelOffersByHotelIds(hotelIds, "2025-09-15", "2025-09-20", 1, 2);
hotelSearch.prettyPrintResults(offers);
```

### 3. AmdeusCarTransferSearchWithSdk

**Purpose**: Book car transfers between locations (e.g., airport to hotel).

**Features**:
- Search for private car transfers with exact pickup/dropoff locations
- Support for stopovers and connected flight segments
- Vehicle type selection
- Passenger characteristics specification

**Main Endpoints**:
- `/v1/shopping/transfer-offers`

**Usage Example**:
```java
AmdeusCarTransferSearchWithSdk transferSearch = new AmdeusCarTransferSearchWithSdk(apiKey, apiSecret);
String result = transferSearch.searchTransfers(
    "CDG",                      // Airport code
    "Avenue Anatole France, 5", // Destination address
    "Paris",                    // City
    "75007",                    // ZIP code
    "FR",                       // Country code
    "Eiffel Tower",             // Location name
    "48.859466,2.2976965",      // Geo coordinates
    "PRIVATE",                  // Transfer type
    "2025-10-15T10:30:00",      // Pickup time
    2                           // Passenger count
);
transferSearch.prettyPrintResults(result);
```

### 4. AmadeusCarRentalWithSDK

**Purpose**: Search for car rentals at travel destinations.

**Features**:
- Demonstrates API limitations with car rental endpoints
- Alternative implementation using flight search as fallback
- Error handling and response interpretation

**Main Endpoints**:
- `/v1/shopping/availability/car-rental` (Note: Limited availability in test environment)

**Usage Notes**:
This class demonstrates how to handle API limitations and provides alternatives when certain endpoints are not available.

### 5. AmadeusDestinationExperiencesWithSDK

**Purpose**: Discover points of interest and activities at travel destinations.

**Features**:
- Search for points of interest by geo coordinates
- Filter by categories (museums, landmarks, etc.)
- Radius-based searches
- Activity booking information

**Main Endpoints**:
- `/v1/shopping/activities`
- `/v1/reference-data/locations/pois`

**Usage Example**:
```java
AmadeusDestinationExperiencesWithSDK experiences = new AmadeusDestinationExperiencesWithSDK(apiKey, apiSecret);
String pois = experiences.searchPointsOfInterest("48.8566", "2.3522", 5, "SIGHTS"); // Paris
experiences.prettyPrintPOIResults(pois);
```

### 6. AmadeusFlightDatesSearch & AmadeusFlightDatesSearchWithSDK

**Purpose**: Search for cheapest flight dates between locations.

**Features**:
- Find best dates for flight booking
- Compare prices across date ranges
- Support for one-way and round trips
- Flexible date options

**Main Endpoints**:
- `/v1/shopping/flight-dates`
- `/v2/shopping/flight-offers`

**Usage Example**:
```java
AmadeusFlightDatesSearchWithSDK flightDates = new AmadeusFlightDatesSearchWithSDK(apiKey, apiSecret);
String dates = flightDates.searchFlightDates("NYC", "PAR");
flightDates.prettyPrintResults(dates);
```

### 7. AmadeusMarketInsightsWithSDK

**Purpose**: Analyze travel trends and market data.

**Features**:
- Get most traveled destinations from an origin
- Find busiest travel periods for a city
- Multi-period searching to find available data
- Robust error handling and fallback options

**Main Endpoints**:
- `/v1/travel/analytics/air-traffic/traveled`
- `/v1/travel/analytics/air-traffic/booked`
- `/v1/travel/analytics/air-traffic/busiest-period`

**Usage Example**:
```java
AmadeusMarketInsightsWithSDK insights = new AmadeusMarketInsightsWithSDK(apiKey, apiSecret);
String data = insights.findMostTraveledWithData("NYC", 10);
insights.prettyPrintMostTraveledResults(data);
```

### 8. AmadeusTripPurposePredictor

**Purpose**: Predict whether a trip is for leisure or business.

**Features**:
- AI-based trip purpose prediction
- Analysis of travel patterns
- Origin-destination pair evaluation

**Main Endpoints**:
- `/v1/travel/predictions/trip-purpose`

**Usage Example**:
```java
AmadeusTripPurposePredictor predictor = new AmadeusTripPurposePredictor(apiKey, apiSecret);
String purpose = predictor.predictTripPurpose("NYC", "PAR", "2025-10-01", "2025-10-05");
predictor.prettyPrintResults(purpose);
```

## Common Issues and Solutions

### 1. API Authentication

If you encounter authentication errors:
- Verify your API key and secret
- Ensure you're using the correct environment (test vs. production)
- Check if your account has access to the specific APIs you're calling

### 2. 404 Errors

Some endpoints may not be available in the test environment or may have been deprecated:
- Check the [Amadeus API documentation](https://developers.amadeus.com/self-service/apis-docs) for the latest endpoints
- Use the alternative implementations provided in the classes

### 3. Rate Limiting

Amadeus APIs have rate limits, especially in the test environment:
- Implement appropriate waiting periods between calls
- Use the built-in retry mechanisms in the classes
- Handle 429 errors gracefully

### 4. Data Availability

Test environments may have limited data:
- Use the multi-period search methods to find available data (especially for analytics)
- Try different parameters if no results are returned
- Use future dates for availability searches

## Best Practices Demonstrated

1. **Proper Error Handling**: All implementations include try-catch blocks and detailed error logging
2. **Parameter Validation**: Input parameters are validated before making API calls
3. **Flexible Options**: Most methods include basic and advanced versions
4. **Pretty Printing**: Each class provides formatted output of API responses
5. **Fallback Mechanisms**: Alternative approaches when primary methods fail

## Further Development

Potential enhancements for this project:
- Implement booking confirmation endpoints
- Add flight price analysis functionality
- Create a unified client for all APIs
- Add more comprehensive test coverage
- Develop a simple UI to interact with the APIs

## License

This project is licensed for educational and demonstration purposes only. To use Amadeus APIs in production, you must register and comply with Amadeus's terms and conditions.
