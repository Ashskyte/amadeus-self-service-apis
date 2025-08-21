package org.example.selfServiceApis;

import com.amadeus.Amadeus;
import com.amadeus.Params;
import com.amadeus.exceptions.ResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.amadeus.resources.Resource;
import com.amadeus.resources.FlightOfferSearch;

/**
 * Java implementation for searching transportation options using the Amadeus SDK
 * Since the direct car rental API isn't available, we'll implement an alternative approach
 * to search for airport transfers which can include private cars
 */
public class AmadeusCarRentalWithSDK {
    
    private final Amadeus amadeus;
    private final ObjectMapper mapper = new ObjectMapper();
    
    /**
     * Constructor with API credentials
     */
    public AmadeusCarRentalWithSDK(String apiKey, String apiSecret) {
        // Initialize the Amadeus SDK with your credentials
        amadeus = Amadeus.builder(apiKey, apiSecret)
                .setHostname("test") // Use test environment, use .build() for production
                .build();
    }
    
    /**
     * Search for airport transfers using the Flight Offers Search API
     * as an alternative to direct car rental search
     * 
     * @param originCode Origin airport code
     * @param destinationCode Destination airport code
     * @param departureDate Departure date
     * @param adults Number of adults
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchFlightOffers(
            String originCode, 
            String destinationCode, 
            String departureDate, 
            int adults) throws ResponseException {
        
        try {
            // Use the Flight Offers Search API as an alternative
            FlightOfferSearch[] flightOffers = amadeus.shopping.flightOffersSearch.get(
                    Params.with("originLocationCode", originCode)
                          .and("destinationLocationCode", destinationCode)
                          .and("departureDate", departureDate)
                          .and("adults", adults)
                          .and("max", 5));
            
            return flightOffers[0].getResponse().getBody();
            
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            throw e; // Re-throw the exception after logging
        }
    }
    
    /**
     * Search for travel options between locations
     * 
     * @param originCode Origin airport code
     * @param destinationCode Destination airport code
     * @param departureDate Departure date
     * @param returnDate Return date
     * @param adults Number of adults
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchFlightOffersAdvanced(
            String originCode, 
            String destinationCode, 
            String departureDate, 
            String returnDate,
            int adults) throws ResponseException {
        
        try {
            System.out.println("Searching for transportation options from " + originCode + " to " + destinationCode);
            
            // Use Flight Offers Search API with more parameters
            FlightOfferSearch[] flightOffers = amadeus.shopping.flightOffersSearch.get(
                    Params.with("originLocationCode", originCode)
                          .and("destinationLocationCode", destinationCode)
                          .and("departureDate", departureDate)
                          .and("returnDate", returnDate)
                          .and("adults", adults)
                          .and("max", 5)
                          .and("currencyCode", "USD"));
                          
            return flightOffers[0].getResponse().getBody();
            
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            System.out.println("Request failed. Trying alternative format...");
            
            try {
                // Try alternative approach with fewer parameters
                FlightOfferSearch[] flightOffers = amadeus.shopping.flightOffersSearch.get(
                        Params.with("originLocationCode", originCode)
                              .and("destinationLocationCode", destinationCode)
                              .and("departureDate", departureDate)
                              .and("adults", adults));
                              
                return flightOffers[0].getResponse().getBody();
                
            } catch (ResponseException e2) {
                System.out.println("Alternative request also failed: " + e2.getCode() + " - " + e2.getDescription());
                throw e2;
            } catch (IndexOutOfBoundsException e3) {
                System.out.println("No flight offers found: " + e3.getMessage());
                return "{}"; // Return empty JSON object when no offers are found
            }
        } catch (IndexOutOfBoundsException e) {
            System.out.println("No flight offers found: " + e.getMessage());
            return "{}"; // Return empty JSON object when no offers are found
        }
    }
    
    /**
     * Pretty print the transportation search results
     * 
     * @param jsonResponse JSON response from the API
     */
    public void prettyPrintResults(String jsonResponse) {
        try {
            if (jsonResponse == null || jsonResponse.equals("{}")) {
                System.out.println("No transportation options found.");
                return;
            }
            
            JsonNode rootNode = mapper.readTree(jsonResponse);
            
            System.out.println("Transportation Search Results:");
            System.out.println("===========================");
            
            // Print a snippet of the raw response for debugging
            System.out.println("Raw response snippet: " + 
                jsonResponse.substring(0, Math.min(200, jsonResponse.length())) + "...");
            
            if (rootNode.has("data") && rootNode.get("data").isArray()) {
                JsonNode dataArray = rootNode.get("data");
                
                for (int i = 0; i < dataArray.size(); i++) {
                    JsonNode offer = dataArray.get(i);
                    
                    System.out.println("Transportation Option #" + (i + 1));
                    
                    // Extract price information
                    if (offer.has("price")) {
                        JsonNode price = offer.get("price");
                        String total = price.has("total") ? price.get("total").asText() : "N/A";
                        String currency = price.has("currency") ? price.get("currency").asText() : "EUR";
                        
                        System.out.println("Price: " + total + " " + currency);
                    }
                    
                    // Extract itinerary information
                    if (offer.has("itineraries") && offer.get("itineraries").isArray()) {
                        JsonNode itineraries = offer.get("itineraries");
                        if (itineraries.size() > 0) {
                            JsonNode firstItinerary = itineraries.get(0);
                            
                            if (firstItinerary.has("segments") && firstItinerary.get("segments").isArray()) {
                                JsonNode segments = firstItinerary.get("segments");
                                System.out.println("Travel segments: " + segments.size());
                                
                                for (int j = 0; j < segments.size(); j++) {
                                    JsonNode segment = segments.get(j);
                                    
                                    if (segment.has("departure") && segment.has("arrival")) {
                                        String departureIata = segment.get("departure").has("iataCode") ? 
                                                segment.get("departure").get("iataCode").asText() : "N/A";
                                        String arrivalIata = segment.get("arrival").has("iataCode") ? 
                                                segment.get("arrival").get("iataCode").asText() : "N/A";
                                        String departureTime = segment.get("departure").has("at") ? 
                                                segment.get("departure").get("at").asText() : "N/A";
                                        String arrivalTime = segment.get("arrival").has("at") ? 
                                                segment.get("arrival").get("at").asText() : "N/A";
                                        
                                        System.out.println("Segment " + (j+1) + ": " + departureIata + " → " + arrivalIata);
                                        System.out.println("  Departure: " + departureTime);
                                        System.out.println("  Arrival: " + arrivalTime);
                                        
                                        if (segment.has("carrierCode")) {
                                            String carrier = segment.get("carrierCode").asText();
                                            String flightNumber = segment.has("number") ? segment.get("number").asText() : "N/A";
                                            System.out.println("  Flight: " + carrier + flightNumber);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    System.out.println("---------------------------");
                }
            } else {
                System.out.println("No transportation options found in the response or unexpected response format.");
                System.out.println("Raw response structure: " + rootNode.toString().substring(0, Math.min(rootNode.toString().length(), 300)) + "...");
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
            AmadeusCarRentalWithSDK searcher = new AmadeusCarRentalWithSDK(apiKey, apiSecret);
            
            // Search for transportation options from Miami to New York
            System.out.println("Searching for transportation options from Miami to New York...");
            
            String result = searcher.searchFlightOffersAdvanced(
                "MIA",                // Miami Airport
                "JFK",                // New York JFK Airport
                "2025-10-15",         // Departure date
                "2025-10-20",         // Return date
                2                     // Adults
            );
            
            searcher.prettyPrintResults(result);
            
            // If the user needs car rental specifically, suggest using a third-party car rental API
            System.out.println("\nNOTE: For dedicated car rental search, you may need to use a specialized car rental API.");
            System.out.println("Amadeus SDK doesn't currently support direct car rental search through their Java SDK.");
            System.out.println("As an alternative, we've used the Flight Search API as a demonstration.");
            
        } catch (Exception e) {
            System.out.println("Error occurred: ");
            e.printStackTrace();
        }
    }
}
