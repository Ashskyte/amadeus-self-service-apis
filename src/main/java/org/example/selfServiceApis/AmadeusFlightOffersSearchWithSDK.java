package org.example.selfServiceApis;

import com.amadeus.Amadeus;
import com.amadeus.Params;
import com.amadeus.exceptions.ResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Java implementation of Amadeus Flight Offers Search API client using the official Amadeus Java SDK
 * This API helps search for flight offers based on origin, destination, and dates
 */
public class AmadeusFlightOffersSearchWithSDK {
    
    private final Amadeus amadeus;
    private final ObjectMapper mapper = new ObjectMapper();
    private static final String FLIGHT_OFFERS_ENDPOINT = "/v2/shopping/flight-offers";
    
    /**
     * Constructor with API credentials
     */
    public AmadeusFlightOffersSearchWithSDK(String apiKey, String apiSecret) {
        // Initialize the Amadeus SDK with your credentials
        amadeus = Amadeus.builder(apiKey, apiSecret)
                .setHostname("test") // Use test environment, use .build() for production
                .build();
    }
    
    /**
     * Search for flight offers with basic parameters
     * 
     * @param originLocationCode Origin location code
     * @param destinationLocationCode Destination location code
     * @param departureDate Departure date (YYYY-MM-DD)
     * @param adults Number of adults
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchFlightOffers(
            String originLocationCode, 
            String destinationLocationCode, 
            String departureDate, 
            int adults) throws ResponseException {
        
        // Use the SDK to make the API call
        return amadeus.get(FLIGHT_OFFERS_ENDPOINT,
                Params.with("originLocationCode", originLocationCode)
                      .and("destinationLocationCode", destinationLocationCode)
                      .and("departureDate", departureDate)
                      .and("adults", Integer.toString(adults))
                      .and("max", "20")).getBody();
    }
    
    /**
     * Search for flight offers with advanced parameters
     * 
     * @param originLocationCode Origin location code
     * @param destinationLocationCode Destination location code
     * @param departureDate Departure date (YYYY-MM-DD)
     * @param returnDate Return date (YYYY-MM-DD), null for one-way
     * @param adults Number of adults
     * @param children Number of children
     * @param infants Number of infants
     * @param travelClass Travel class (ECONOMY, PREMIUM_ECONOMY, BUSINESS, FIRST)
     * @param nonStop Filter for direct flights only
     * @param currencyCode Currency code (e.g., "USD", "EUR")
     * @param maxPrice Maximum price
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchFlightOffersAdvanced(
            String originLocationCode, 
            String destinationLocationCode, 
            String departureDate, 
            String returnDate, 
            int adults, 
            Integer children, 
            Integer infants, 
            String travelClass, 
            Boolean nonStop, 
            String currencyCode, 
            Integer maxPrice) throws ResponseException {
        
        // Create parameter builder
        Params params = Params.with("originLocationCode", originLocationCode)
                              .and("destinationLocationCode", destinationLocationCode)
                              .and("departureDate", departureDate)
                              .and("adults", Integer.toString(adults))
                              .and("max", "20");
        
        // Add optional parameters if provided
        if (returnDate != null) {
            params.and("returnDate", returnDate);
        }
        if (children != null) {
            params.and("children", children.toString());
        }
        if (infants != null) {
            params.and("infants", infants.toString());
        }
        if (travelClass != null) {
            params.and("travelClass", travelClass);
        }
        if (nonStop != null) {
            params.and("nonStop", nonStop.toString());
        }
        if (currencyCode != null) {
            params.and("currencyCode", currencyCode);
        }
        if (maxPrice != null) {
            params.and("maxPrice", maxPrice.toString());
        }
        
        // Use the SDK to make the API call
        try {
            return amadeus.get(FLIGHT_OFFERS_ENDPOINT, params).getBody();
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            System.out.println("Request to: " + FLIGHT_OFFERS_ENDPOINT);
            System.out.println("Request Parameters: " + params.toString());
            throw e; // Re-throw the exception after logging
        }
    }
    
    /**
     * Pretty print the flight offers search results
     * 
     * @param jsonResponse JSON response from the API
     */
    public void prettyPrintResults(String jsonResponse) {
        try {
            JsonNode rootNode = mapper.readTree(jsonResponse);
            
            System.out.println("Flight Offers Search Results:");
            System.out.println("===========================");
            
            if (rootNode.has("data") && rootNode.get("data").isArray()) {
                JsonNode dataArray = rootNode.get("data");
                
                for (int i = 0; i < dataArray.size(); i++) {
                    JsonNode offer = dataArray.get(i);
                    
                    System.out.println("Offer #" + (i + 1));
                    
                    // Price information
                    if (offer.has("price")) {
                        JsonNode price = offer.get("price");
                        String total = price.has("total") ? price.get("total").asText() : "N/A";
                        String currency = price.has("currency") ? price.get("currency").asText() : "EUR";
                        System.out.println("Price: " + total + " " + currency);
                    }
                    
                    // Itineraries
                    if (offer.has("itineraries") && offer.get("itineraries").isArray()) {
                        JsonNode itineraries = offer.get("itineraries");
                        
                        for (int j = 0; j < itineraries.size(); j++) {
                            JsonNode itinerary = itineraries.get(j);
                            
                            System.out.println(j == 0 ? "Outbound:" : "Return:");
                            
                            if (itinerary.has("segments") && itinerary.get("segments").isArray()) {
                                JsonNode segments = itinerary.get("segments");
                                
                                for (int k = 0; k < segments.size(); k++) {
                                    JsonNode segment = segments.get(k);
                                    
                                    if (segment.has("departure") && segment.has("arrival")) {
                                        JsonNode departure = segment.get("departure");
                                        JsonNode arrival = segment.get("arrival");
                                        
                                        String departureIata = departure.has("iataCode") ? departure.get("iataCode").asText() : "N/A";
                                        String departureTime = departure.has("at") ? departure.get("at").asText() : "N/A";
                                        
                                        String arrivalIata = arrival.has("iataCode") ? arrival.get("iataCode").asText() : "N/A";
                                        String arrivalTime = arrival.has("at") ? arrival.get("at").asText() : "N/A";
                                        
                                        System.out.println("  Segment " + (k + 1) + ": " + 
                                                         departureIata + " (" + departureTime + ") -> " + 
                                                         arrivalIata + " (" + arrivalTime + ")");
                                        
                                        if (segment.has("carrierCode")) {
                                            String carrierCode = segment.get("carrierCode").asText();
                                            String flightNumber = segment.has("number") ? segment.get("number").asText() : "";
                                            System.out.println("    Flight: " + carrierCode + flightNumber);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    System.out.println("---------------------------");
                }
            } else {
                System.out.println("No flight offers found in the response.");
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
        String apiSecret = "yourapisecret";
        
        try {
            AmadeusFlightOffersSearchWithSDK flightSearch = new AmadeusFlightOffersSearchWithSDK(apiKey, apiSecret);
            
            // Example search for one-way flights from New York to Paris
            System.out.println("Searching for flights from New York to Paris...");
            String results = flightSearch.searchFlightOffers(
                "NYC",           // Origin (New York)
                "PAR",           // Destination (Paris)
                "2025-10-01",    // Departure date
                1                // Number of adults
            );
            
            flightSearch.prettyPrintResults(results);
            
        } catch (Exception e) {
            System.out.println("Error occurred: ");
            e.printStackTrace();
        }
    }
}
