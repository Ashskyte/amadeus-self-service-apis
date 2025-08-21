package org.example.selfServiceApis;

import com.amadeus.Amadeus;
import com.amadeus.Response;
import com.amadeus.exceptions.ResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

/**
 * Java implementation of Amadeus Transfer Search API client using the official Amadeus Java SDK
 * This API helps find transfer options (including car transfers) from one location to another
 */
public class AmdeusCarTransferSearchWithSdk {
    
    private final Amadeus amadeus;
    private final ObjectMapper mapper = new ObjectMapper();
    
    // API endpoint
    private static final String TRANSFER_OFFERS_ENDPOINT = "/v1/shopping/transfer-offers";
    
    /**
     * Constructor with API credentials
     */
    public AmdeusCarTransferSearchWithSdk(String apiKey, String apiSecret) {
        // Initialize the Amadeus SDK with your credentials
        amadeus = Amadeus.builder(apiKey, apiSecret)
                .setHostname("test") // Use test environment, use .build() for production
                .build();
    }
    
    /**
     * Search for transfer options using the Transfer Search API
     * 
     * @param startLocationCode Starting location code (e.g., airport IATA code)
     * @param endAddressLine End address line
     * @param endCityName End city name
     * @param endZipCode End ZIP code
     * @param endCountryCode End country code
     * @param endName End location name
     * @param endGeoCode End geo coordinates (latitude,longitude)
     * @param transferType Transfer type (e.g., PRIVATE)
     * @param startDateTime Start date/time in ISO format
     * @param passengers Number of passengers
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchTransfers(
            String startLocationCode, 
            String endAddressLine,
            String endCityName,
            String endZipCode,
            String endCountryCode,
            String endName,
            String endGeoCode,
            String transferType,
            String startDateTime,
            int passengers) throws ResponseException {
        
        try {
            // Create the JSON request body
            ObjectNode requestBody = mapper.createObjectNode();
            
            // Add basic parameters
            requestBody.put("startLocationCode", startLocationCode);
            requestBody.put("endAddressLine", endAddressLine);
            requestBody.put("endCityName", endCityName);
            requestBody.put("endZipCode", endZipCode);
            requestBody.put("endCountryCode", endCountryCode);
            requestBody.put("endName", endName);
            requestBody.put("endGeoCode", endGeoCode);
            requestBody.put("transferType", transferType);
            requestBody.put("startDateTime", startDateTime);
            requestBody.put("passengers", passengers);
            
            System.out.println("Request body for transfer search: " + requestBody.toString());
            
            // Use direct API call
            Response response = amadeus.post(TRANSFER_OFFERS_ENDPOINT, requestBody.toString());
            return response.getBody();
            
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            throw e; // Re-throw the exception after logging
        }
    }
    
    /**
     * Advanced search for transfer options with stopover and connected segment
     */
    public String searchTransfersAdvanced(
            String startLocationCode, 
            String endAddressLine,
            String endCityName,
            String endZipCode,
            String endCountryCode,
            String endName,
            String endGeoCode,
            String transferType,
            String startDateTime,
            int passengers,
            // Connected flight parameters
            String flightNumber,
            String departureIataCode,
            String departureDateTime,
            String arrivalIataCode,
            String arrivalDateTime,
            // Stopover parameters
            String stopoverDuration,
            String stopoverAddressLine,
            String stopoverCityName,
            String stopoverZipCode,
            String stopoverCountryCode,
            String stopoverName,
            String stopoverGeoCode) throws ResponseException {
        
        try {
            // Create the JSON request body
            ObjectNode requestBody = mapper.createObjectNode();
            
            // Add basic parameters
            requestBody.put("startLocationCode", startLocationCode);
            requestBody.put("endAddressLine", endAddressLine);
            requestBody.put("endCityName", endCityName);
            requestBody.put("endZipCode", endZipCode);
            requestBody.put("endCountryCode", endCountryCode);
            requestBody.put("endName", endName);
            requestBody.put("endGeoCode", endGeoCode);
            requestBody.put("transferType", transferType);
            requestBody.put("startDateTime", startDateTime);
            requestBody.put("passengers", passengers);
            
            // Add stopover if provided
            if (stopoverAddressLine != null && !stopoverAddressLine.isEmpty()) {
                ArrayNode stopOvers = mapper.createArrayNode();
                ObjectNode stopOver = mapper.createObjectNode();
                stopOver.put("duration", stopoverDuration);
                stopOver.put("sequenceNumber", 1);
                stopOver.put("addressLine", stopoverAddressLine);
                stopOver.put("countryCode", stopoverCountryCode);
                stopOver.put("cityName", stopoverCityName);
                stopOver.put("zipCode", stopoverZipCode);
                stopOver.put("name", stopoverName);
                stopOver.put("geoCode", stopoverGeoCode);
                stopOver.put("stateCode", stopoverCountryCode); // Using country code as state code
                stopOvers.add(stopOver);
                requestBody.set("stopOvers", stopOvers);
            }
            
            // Add connected segment (flight information) if provided
            if (flightNumber != null && !flightNumber.isEmpty()) {
                ObjectNode startConnectedSegment = mapper.createObjectNode();
                startConnectedSegment.put("transportationType", "FLIGHT");
                startConnectedSegment.put("transportationNumber", flightNumber);
                
                // Add departure details
                ObjectNode departure = mapper.createObjectNode();
                departure.put("localDateTime", departureDateTime);
                departure.put("iataCode", departureIataCode);
                startConnectedSegment.set("departure", departure);
                
                // Add arrival details
                ObjectNode arrival = mapper.createObjectNode();
                arrival.put("localDateTime", arrivalDateTime);
                arrival.put("iataCode", arrivalIataCode);
                startConnectedSegment.set("arrival", arrival);
                
                requestBody.set("startConnectedSegment", startConnectedSegment);
            }
            
            // Add passenger characteristics
            ArrayNode passengerCharacteristics = mapper.createArrayNode();
            ObjectNode adultPassenger = mapper.createObjectNode();
            adultPassenger.put("passengerTypeCode", "ADT");
            adultPassenger.put("age", 30);  // Default adult age
            passengerCharacteristics.add(adultPassenger);
            
            // If more than one passenger, add a child passenger
            if (passengers > 1) {
                ObjectNode childPassenger = mapper.createObjectNode();
                childPassenger.put("passengerTypeCode", "CHD");
                childPassenger.put("age", 10);  // Default child age
                passengerCharacteristics.add(childPassenger);
            }
            
            requestBody.set("passengerCharacteristics", passengerCharacteristics);
            
            System.out.println("Request body for transfer search: " + requestBody.toString());
            
            // Use direct API call
            Response response = amadeus.post(TRANSFER_OFFERS_ENDPOINT, requestBody.toString());
            return response.getBody();
            
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            throw e; // Re-throw the exception after logging
        }
    }
    
    /**
     * Pretty print the transfer search results
     * 
     * @param jsonResponse JSON response from the API
     */
    public void prettyPrintResults(String jsonResponse) {
        try {
            if (jsonResponse == null || jsonResponse.equals("{}")) {
                System.out.println("No transfer offers found.");
                return;
            }
            
            JsonNode rootNode = mapper.readTree(jsonResponse);
            
            System.out.println("Transfer Search Results:");
            System.out.println("===========================");
            
            // Print a snippet of the raw response for debugging
            System.out.println("Raw response snippet: " + 
                jsonResponse.substring(0, Math.min(200, jsonResponse.length())) + "...");
            
            if (rootNode.has("data") && rootNode.get("data").isArray()) {
                JsonNode dataArray = rootNode.get("data");
                System.out.println("Found " + dataArray.size() + " transfer offers.");
                
                for (int i = 0; i < dataArray.size(); i++) {
                    JsonNode offer = dataArray.get(i);
                    
                    System.out.println("Transfer Offer #" + (i + 1));
                    
                    // Extract transfer type
                    if (offer.has("transferType")) {
                        System.out.println("Transfer Type: " + offer.get("transferType").asText());
                    }
                    
                    // Extract vehicle type/category
                    if (offer.has("vehicle")) {
                        JsonNode vehicle = offer.get("vehicle");
                        String category = vehicle.has("category") ? vehicle.get("category").asText() : "N/A";
                        String name = vehicle.has("name") ? vehicle.get("name").asText() : "N/A";
                        String description = vehicle.has("description") ? vehicle.get("description").asText() : "N/A";
                        
                        System.out.println("Vehicle: " + category + " - " + name);
                        System.out.println("Description: " + description);
                    }
                    
                    // Extract price information
                    if (offer.has("price")) {
                        JsonNode price = offer.get("price");
                        String amount = price.has("amount") ? price.get("amount").asText() : "N/A";
                        String currency = price.has("currencyCode") ? price.get("currencyCode").asText() : "EUR";
                        
                        System.out.println("Price: " + amount + " " + currency);
                    }
                    
                    // Extract provider information
                    if (offer.has("provider")) {
                        JsonNode provider = offer.get("provider");
                        String name = provider.has("name") ? provider.get("name").asText() : "N/A";
                        System.out.println("Provider: " + name);
                    }
                    
                    // Extract estimated duration if available
                    if (offer.has("serviceTime")) {
                        System.out.println("Service Time: " + offer.get("serviceTime").asText());
                    }
                    
                    System.out.println("---------------------------");
                }
            } else {
                System.out.println("No transfer offers found in the response or unexpected response format.");
                System.out.println("Raw response structure: " + rootNode.toString().substring(0, Math.min(rootNode.toString().length(), 300)) + "...");
            }
            
        } catch (Exception e) {
            System.out.println("Error parsing or printing results: " + e.getMessage());
            System.out.println("Raw response: " + jsonResponse);
        }
    }
    
    /**
     * Creates a full example request matching the example from the docs
     */
    public String createFullExampleRequest() throws ResponseException {
        // Create the JSON request body exactly matching the example
        ObjectNode requestBody = mapper.createObjectNode();
        
        // Add basic parameters with future date (2 years from now)
        requestBody.put("startLocationCode", "CDG");
        requestBody.put("endAddressLine", "Avenue Anatole France, 5");
        requestBody.put("endCityName", "Paris");
        requestBody.put("endZipCode", "75007");
        requestBody.put("endCountryCode", "FR");
        requestBody.put("endName", "Souvenirs De La Tour");
        requestBody.put("endGeoCode", "48.859466,2.2976965");
        requestBody.put("transferType", "PRIVATE");
        requestBody.put("startDateTime", "2026-04-10T10:30:00"); // Using future date
        requestBody.put("passengers", 2);
        
        // Add stopover
        ArrayNode stopOvers = mapper.createArrayNode();
        ObjectNode stopOver = mapper.createObjectNode();
        stopOver.put("duration", "PT2H30M");
        stopOver.put("sequenceNumber", 1);
        stopOver.put("addressLine", "Avenue de la Bourdonnais, 19");
        stopOver.put("countryCode", "FR");
        stopOver.put("cityName", "Paris");
        stopOver.put("zipCode", "75007");
        stopOver.put("name", "De La Tours");
        stopOver.put("geoCode", "48.859477,2.2976985");
        stopOver.put("stateCode", "FR");
        stopOvers.add(stopOver);
        requestBody.set("stopOvers", stopOvers);
        
        // Add connected segment (flight information) with future date
        ObjectNode startConnectedSegment = mapper.createObjectNode();
        startConnectedSegment.put("transportationType", "FLIGHT");
        startConnectedSegment.put("transportationNumber", "AF380");
        
        // Add departure details
        ObjectNode departure = mapper.createObjectNode();
        departure.put("localDateTime", "2026-04-10T09:00:00"); // Using future date
        departure.put("iataCode", "NCE");
        startConnectedSegment.set("departure", departure);
        
        // Add arrival details
        ObjectNode arrival = mapper.createObjectNode();
        arrival.put("localDateTime", "2026-04-10T10:00:00"); // Using future date
        arrival.put("iataCode", "CDG");
        startConnectedSegment.set("arrival", arrival);
        
        requestBody.set("startConnectedSegment", startConnectedSegment);
        
        // Add passenger characteristics
        ArrayNode passengerCharacteristics = mapper.createArrayNode();
        
        ObjectNode adultPassenger = mapper.createObjectNode();
        adultPassenger.put("passengerTypeCode", "ADT");
        adultPassenger.put("age", 20);
        passengerCharacteristics.add(adultPassenger);
        
        ObjectNode childPassenger = mapper.createObjectNode();
        childPassenger.put("passengerTypeCode", "CHD");
        childPassenger.put("age", 10);
        passengerCharacteristics.add(childPassenger);
        
        requestBody.set("passengerCharacteristics", passengerCharacteristics);
        
        System.out.println("Full example request body: " + requestBody.toString());
        
        // Use direct API call
        Response response = amadeus.post(TRANSFER_OFFERS_ENDPOINT, requestBody.toString());
        return response.getBody();
    }
    
    /**
     * Main method for demonstration
     */
    public static void main(String[] args) {
        // Replace with your actual API credentials
        String apiKey = "yourapikey";
        String apiSecret = "yourapisecret";
        
        try {
            AmdeusCarTransferSearchWithSdk searcher = new AmdeusCarTransferSearchWithSdk(apiKey, apiSecret);
            
            System.out.println("Searching for car transfers using the exact example from documentation...");
            try {
                String result = searcher.createFullExampleRequest();
                searcher.prettyPrintResults(result);
            } catch (Exception e) {
                System.out.println("Error with full example: " + e.getMessage());
                
                // Try a simpler request
                System.out.println("\nTrying a simpler transfer search...");
                String result = searcher.searchTransfers(
                    "CDG",                       // Charles de Gaulle Airport Paris
                    "Avenue Anatole France, 5",  // Eiffel Tower address
                    "Paris",                     // City
                    "75007",                     // ZIP code
                    "FR",                        // Country code (France)
                    "Eiffel Tower",              // End location name
                    "48.859466,2.2976965",       // Coordinates
                    "PRIVATE",                   // Transfer type
                    "2025-10-15T10:30:00",       // Future date
                    2                            // Number of passengers
                );
                searcher.prettyPrintResults(result);
            }
            
        } catch (Exception e) {
            System.out.println("Error occurred: ");
            e.printStackTrace();
        }
    }
}
