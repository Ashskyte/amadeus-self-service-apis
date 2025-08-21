package org.example.selfServiceApis;

import com.amadeus.Amadeus;
import com.amadeus.Params;
import com.amadeus.exceptions.ResponseException;
import com.amadeus.resources.Resource;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Java implementation of Amadeus Flight Dates API client using the official Amadeus Java SDK
 * This API helps find the cheapest dates for a given origin-destination pair
 */
public class AmadeusFlightDatesSearchWithSDK {
    
    private final Amadeus amadeus;
    private final ObjectMapper mapper = new ObjectMapper();
    private static final String FLIGHT_DATES_ENDPOINT = "/v1/shopping/flight-dates";
    
    /**
     * Constructor with API credentials
     */
    public AmadeusFlightDatesSearchWithSDK(String apiKey, String apiSecret) {
        // Initialize the Amadeus SDK with your credentials
        amadeus = Amadeus.builder(apiKey, apiSecret)
                .setHostname("test") // Use test environment, use .build() for production
                .build();
    }
    
    /**
     * Search for flight dates with basic parameters
     * 
     * @param origin Origin location code
     * @param destination Destination location code
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchFlightDates(String origin, String destination) throws ResponseException {
        // Use the SDK to make the API call
        return amadeus.get(FLIGHT_DATES_ENDPOINT,
                Params.with("origin", origin)
                      .and("destination", destination)).getBody();
    }
    
    /**
     * Search for flight dates with advanced parameters
     * 
     * @param origin Origin location code
     * @param destination Destination location code
     * @param departureDate Month or specific dates (YYYY-MM or YYYY-MM-DD,YYYY-MM-DD)
     * @param oneWay Whether the trip is one-way
     * @param nonStop Filter for direct flights only
     * @param maxPrice Maximum price limit
     * @param currency Currency code (e.g., "USD", "EUR")
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchFlightDatesAdvanced(
            String origin, 
            String destination, 
            String departureDate, 
            Boolean oneWay, 
            Boolean nonStop, 
            Integer maxPrice, 
            String currency) throws ResponseException {
        
        // Create parameter builder
        Params params = Params.with("origin", origin)
                              .and("destination", destination);
        
        // Add optional parameters if provided
        if (departureDate != null) {
            params.and("departureDate", departureDate);
        }
        if (oneWay != null) {
            params.and("oneWay", oneWay.toString());
        }
        if (nonStop != null) {
            params.and("nonStop", nonStop.toString());
        }
        if (maxPrice != null) {
            params.and("maxPrice", maxPrice.toString());
        }
        if (currency != null) {
            params.and("currency", currency);
        }
        
        // Use the SDK to make the API call
        try {
            return amadeus.get(FLIGHT_DATES_ENDPOINT, params).getBody();
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            
            // For debugging: print the request parameters
            System.out.println("Request to: " + FLIGHT_DATES_ENDPOINT);
            System.out.println("Request Parameters: " + params.toString());
            
            throw e; // Re-throw the exception after logging
        }
    }
    
    /**
     * Pretty print the flight dates search results
     * 
     * @param jsonResponse JSON response from the API
     */
    public void prettyPrintResults(String jsonResponse) {
        try {
            JsonNode rootNode = mapper.readTree(jsonResponse);
            
            System.out.println("Flight Dates Search Results:");
            System.out.println("===========================");
            
            if (rootNode.has("data")) {
                JsonNode dataNode = rootNode.get("data");
                for (JsonNode flightData : dataNode) {
                    if (flightData.has("type") && flightData.has("origin") && flightData.has("destination") &&
                        flightData.has("departureDate") && flightData.has("price")) {
                        
                        String type = flightData.get("type").asText();
                        String origin = flightData.get("origin").asText();
                        String destination = flightData.get("destination").asText();
                        String departureDate = flightData.get("departureDate").asText();
                        String returnDate = flightData.has("returnDate") ? flightData.get("returnDate").asText() : "N/A";
                        
                        JsonNode priceNode = flightData.get("price");
                        String totalPrice = priceNode.has("total") ? priceNode.get("total").asText() : "N/A";
                        String currency = priceNode.has("currency") ? priceNode.get("currency").asText() : "EUR";
                        
                        System.out.println("Flight: " + origin + " → " + destination);
                        System.out.println("Departure Date: " + departureDate);
                        System.out.println("Return Date: " + returnDate);
                        System.out.println("Price: " + totalPrice + " " + currency);
                        System.out.println("---------------------------");
                    }
                }
            } else {
                System.out.println("No flight data found in the response.");
                System.out.println("Raw response: " + jsonResponse);
            }
            
        } catch (Exception e) {
            System.out.println("Error parsing or printing results: " + e.getMessage());
            System.out.println("Raw response: " + jsonResponse);
        }
    }
    
    /**
     * Main method for demonstration
     */
    public static void main(String[] args) {
        // Replace with your actual API credentials
        String apiKey = "yourapikey";
        String apiSecret = "yoursecret";
        
        try {
            AmadeusFlightDatesSearchWithSDK searcher = new AmadeusFlightDatesSearchWithSDK(apiKey, apiSecret);
            
            // Use the specific parameters from the URL
            // https://test.api.amadeus.com/v1/shopping/flight-dates?nonStop=false&origin=PAR&destination=LIS&departureDate=2025-08-22%2C2025-08-30&maxPrice=0&oneWay=true
            System.out.println("Performing flight dates search with specific parameters...");
            String result = searcher.searchFlightDatesAdvanced(
                "PAR",              // Paris
                "LIS",              // Lisbon
                "2025-08-22,2025-08-30", // Departure dates
                true,               // One way
                false,              // Allow connections (nonStop=false)
                0,                  // Maximum price (0)
                null                // Default currency
            );
            searcher.prettyPrintResults(result);
            
        } catch (Exception e) {
            System.out.println("Error occurred: ");
            e.printStackTrace();
        }
    }
}
