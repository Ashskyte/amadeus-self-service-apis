package org.example.selfServiceApis;

import org.apache.http.client.utils.URIBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.HashMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * Java implementation of Amadeus Flight Dates API client
 * This API helps find the cheapest dates for a given origin-destination pair
 */
public class AmadeusFlightDatesSearch {
    
    private static final String TOKEN_URL = "https://test.api.amadeus.com/v1/security/oauth2/token";
    private static final String API_URL = "https://test.api.amadeus.com/v1/shopping/flight-dates";
    
    private String clientId;
    private String clientSecret;
    
    /**
     * Constructor with API credentials
     */
    public AmadeusFlightDatesSearch(String clientId, String clientSecret) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }
    
    /**
     * Gets an OAuth2 token from Amadeus API
     * 
     * @return The access token string
     * @throws IOException If there's an error in the HTTP request
     */
    public String getToken() throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(TOKEN_URL);
            
            // Add headers
            request.setHeader("Content-Type", "application/x-www-form-urlencoded");
            
            // Add form parameters
            String formData = String.format("grant_type=client_credentials&client_id=%s&client_secret=%s", 
                                           clientId, clientSecret);
            request.setEntity(new StringEntity(formData));
            
            // Execute request
            HttpResponse response = httpClient.execute(request);
            String responseBody = EntityUtils.toString(response.getEntity());
            
            // Parse JSON response to get token
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> jsonMap = mapper.readValue(responseBody, Map.class);
            return (String) jsonMap.get("access_token");
        }
    }
    
    /**
     * Builds a URL with query parameters
     * 
     * @param baseUrl The base URL
     * @param params Map of query parameters
     * @return The complete URL string
     * @throws URISyntaxException If there's an error building the URI
     */
    public String buildUrl(String baseUrl, Map<String, String> params) throws URISyntaxException {
        URIBuilder builder = new URIBuilder(baseUrl);
        
        for (Map.Entry<String, String> entry : params.entrySet()) {
            builder.addParameter(entry.getKey(), entry.getValue());
        }
        
        return builder.build().toString();
    }
    
    /**
     * Search for flight dates with basic parameters
     * 
     * @param origin Origin location code
     * @param destination Destination location code
     * @return JSON response as a string
     * @throws IOException If there's an error in the HTTP request
     * @throws URISyntaxException If there's an error building the URI
     */
    public String searchFlightDates(String origin, String destination) throws IOException, URISyntaxException {
        // Create basic parameters map
        Map<String, String> params = new HashMap<>();
        params.put("origin", origin);
        params.put("destination", destination);
        
        return executeFlightDatesSearch(params);
    }
    
    /**
     * Search for flight dates with advanced parameters
     * 
     * @param params Map of all query parameters including required and optional ones
     * @return JSON response as a string
     * @throws IOException If there's an error in the HTTP request
     * @throws URISyntaxException If there's an error building the URI
     */
    public String searchFlightDatesAdvanced(Map<String, String> params) throws IOException, URISyntaxException {
        return executeFlightDatesSearch(params);
    }
    
    /**
     * Execute the flight dates search with the given parameters
     * 
     * @param params Map of all query parameters
     * @return JSON response as a string
     * @throws IOException If there's an error in the HTTP request
     * @throws URISyntaxException If there's an error building the URI
     */
    private String executeFlightDatesSearch(Map<String, String> params) throws IOException, URISyntaxException {
        // Get access token
        String token = getToken();
        
        // Build URL with parameters
        String url = buildUrl(API_URL, params);
        
        // Make API request
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(url);
            
            // Add headers
            request.setHeader("cache-control", "no-cache");
            request.setHeader("Authorization", "Bearer " + token);
            
            // Execute request
            HttpResponse response = httpClient.execute(request);
            return EntityUtils.toString(response.getEntity());
        }
    }
    
    /**
     * Pretty print the flight dates search results
     * 
     * @param jsonResponse JSON response from the API
     */
    public void prettyPrintResults(String jsonResponse) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(jsonResponse);
            
            System.out.println("Flight Dates Search Results:");
            System.out.println("===========================");
            
            if (rootNode.has("data")) {
                JsonNode dataNode = rootNode.get("data");
                for (JsonNode flightData : dataNode) {
                    if (flightData.has("type") && flightData.has("origin") && flightData.has("destination") &&
                        flightData.has("departureDate") && flightData.has("returnDate") && flightData.has("price")) {
                        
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
        String clientId = "yourclientId";
        String clientSecret = "yourclientsecret";
        
        try {
            AmadeusFlightDatesSearch searcher = new AmadeusFlightDatesSearch(clientId, clientSecret);
            
            // Basic search example
            System.out.println("Performing basic flight dates search...");
            String basicResult = searcher.searchFlightDates("MAD", "PAR"); // Madrid to Paris
            searcher.prettyPrintResults(basicResult);
            
            // Advanced search example with more parameters
            System.out.println("\nPerforming advanced flight dates search...");
            Map<String, String> advancedParams = new HashMap<>();
            advancedParams.put("origin", "NYC");           // New York
            advancedParams.put("destination", "LON");      // London
            advancedParams.put("departureDate", "2025-11");// November 2025
            advancedParams.put("oneWay", "false");         // Round trip
            advancedParams.put("nonStop", "false");        // Allow connections
            advancedParams.put("maxPrice", "500");         // Maximum price
            advancedParams.put("currency", "USD");         // Currency
            
            String advancedResult = searcher.searchFlightDatesAdvanced(advancedParams);
            searcher.prettyPrintResults(advancedResult);
            
        } catch (Exception e) {
            System.out.println("Error occurred: ");
            e.printStackTrace();
        }
    }
}
