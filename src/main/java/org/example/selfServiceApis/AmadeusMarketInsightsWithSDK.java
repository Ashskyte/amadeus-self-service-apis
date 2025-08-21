package org.example.selfServiceApis;

import com.amadeus.Amadeus;
import com.amadeus.Params;
import com.amadeus.exceptions.ResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Java implementation of Amadeus Market Insights API client using the official Amadeus Java SDK
 * These APIs provide travel insights like flight demand, destination popularity, and booking analytics
 */
public class AmadeusMarketInsightsWithSDK {
    
    private final Amadeus amadeus;
    private final ObjectMapper mapper = new ObjectMapper();
    private static final String FLIGHT_MOST_TRAVELED_ENDPOINT = "/v1/travel/analytics/air-traffic/traveled";
    private static final String FLIGHT_MOST_BOOKED_ENDPOINT = "/v1/travel/analytics/air-traffic/booked";
    private static final String FLIGHT_BUSIEST_PERIOD_ENDPOINT = "/v1/travel/analytics/air-traffic/busiest-period";
    
    /**
     * Constructor with API credentials
     */
    public AmadeusMarketInsightsWithSDK(String apiKey, String apiSecret) {
        // Initialize the Amadeus SDK with your credentials
        amadeus = Amadeus.builder(apiKey, apiSecret)
                .setHostname("test") // Use test environment, use .build() for production
                .build();
    }
    
    /**
     * Get most traveled destinations from an origin
     * 
     * @param originCityCode IATA code of the origin city
     * @param period Period of search (e.g., "2023-01")
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String getMostTraveledDestinations(String originCityCode, String period) throws ResponseException {
        // Use the SDK to make the API call
        return amadeus.get(FLIGHT_MOST_TRAVELED_ENDPOINT,
                Params.with("originCityCode", originCityCode)
                      .and("period", period)).getBody();
    }
    
    /**
     * Get most traveled destinations with advanced parameters
     * 
     * @param originCityCode IATA code of the origin city
     * @param period Period of search (e.g., "2023-01")
     * @param sort Sorting parameter (e.g., "analytics.travelers.score")
     * @param max Maximum number of results
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String getMostTraveledDestinationsAdvanced(
            String originCityCode, 
            String period, 
            String sort,
            Integer max) throws ResponseException {
        
        // Create parameter builder
        Params params = Params.with("originCityCode", originCityCode)
                              .and("period", period);
        
        // Add optional parameters if provided
        if (sort != null) {
            params.and("sort", sort);
        }
        if (max != null) {
            params.and("max", max.toString());
        }
        
        // Use the SDK to make the API call
        try {
            return amadeus.get(FLIGHT_MOST_TRAVELED_ENDPOINT, params).getBody();
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            System.out.println("Request to: " + FLIGHT_MOST_TRAVELED_ENDPOINT);
            System.out.println("Request Parameters: " + params.toString());
            throw e; // Re-throw the exception after logging
        }
    }
    
    /**
     * Get most booked destinations from an origin
     * 
     * @param originCityCode IATA code of the origin city
     * @param period Period of search (e.g., "2023-01")
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String getMostBookedDestinations(String originCityCode, String period) throws ResponseException {
        // Use the SDK to make the API call
        return amadeus.get(FLIGHT_MOST_BOOKED_ENDPOINT,
                Params.with("originCityCode", originCityCode)
                      .and("period", period)).getBody();
    }
    
    /**
     * Get busiest traveling periods for a city
     * 
     * @param cityCode IATA city code
     * @param period Period of search (e.g., "2023")
     * @param direction Direction of travel ("ARRIVING" or "DEPARTING")
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String getBusiestTravelPeriod(String cityCode, String period, String direction) throws ResponseException {
        // Validate direction parameter - must be uppercase
        String validDirection = direction.toUpperCase();
        if (!validDirection.equals("ARRIVING") && !validDirection.equals("DEPARTING")) {
            throw new IllegalArgumentException("Direction must be either 'ARRIVING' or 'DEPARTING'");
        }
        
        try {
            // Use the SDK to make the API call
            return amadeus.get(FLIGHT_BUSIEST_PERIOD_ENDPOINT,
                    Params.with("cityCode", cityCode)
                          .and("period", period)
                          .and("direction", validDirection)).getBody();
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            System.out.println("Request to: " + FLIGHT_BUSIEST_PERIOD_ENDPOINT);
            System.out.println("Request Parameters: cityCode=" + cityCode + ", period=" + period + ", direction=" + validDirection);
            throw e; // Re-throw the exception after logging
        }
    }
    
    /**
     * Pretty print the most traveled destinations results
     * 
     * @param jsonResponse JSON response from the API
     */
    public void prettyPrintMostTraveledResults(String jsonResponse) {
        try {
            JsonNode rootNode = mapper.readTree(jsonResponse);
            
            System.out.println("Most Traveled Destinations:");
            System.out.println("===========================");
            
            if (rootNode.has("data") && rootNode.get("data").isArray() && rootNode.get("data").size() > 0) {
                JsonNode dataArray = rootNode.get("data");
                System.out.println("Found " + dataArray.size() + " destinations.");
                
                for (int i = 0; i < dataArray.size(); i++) {
                    JsonNode destination = dataArray.get(i);
                    
                    String destinationCityCode = "N/A";
                    int travelers = 0;
                    
                    if (destination.has("destination")) {
                        destinationCityCode = destination.get("destination").asText();
                    }
                    
                    if (destination.has("analytics") && destination.get("analytics").has("travelers") && 
                        destination.get("analytics").get("travelers").has("score")) {
                        travelers = destination.get("analytics").get("travelers").get("score").asInt();
                    }
                    
                    System.out.println((i + 1) + ". " + destinationCityCode + " - " + travelers + " travelers");
                }
            } else {
                System.out.println("No destination data found in the response.");
                // Print raw JSON response for debugging (limited to first 500 chars)
                System.out.println("Raw response (truncated): " + 
                    jsonResponse.substring(0, Math.min(500, jsonResponse.length())) + 
                    (jsonResponse.length() > 500 ? "..." : ""));
                
                // Check for warnings or meta information
                if (rootNode.has("meta")) {
                    System.out.println("Meta information:");
                    System.out.println(rootNode.get("meta").toString());
                }
                
                if (rootNode.has("warnings")) {
                    System.out.println("Warnings:");
                    System.out.println(rootNode.get("warnings").toString());
                }
                
                if (rootNode.has("errors")) {
                    System.out.println("Errors:");
                    System.out.println(rootNode.get("errors").toString());
                }
            }
            
        } catch (Exception e) {
            System.out.println("Error parsing or printing results: " + e.getMessage());
            System.out.println("Raw response: " + jsonResponse);
        }
    }
    
    /**
     * Pretty print the busiest period results
     * 
     * @param jsonResponse JSON response from the API
     */
    public void prettyPrintBusiestPeriodResults(String jsonResponse) {
        try {
            JsonNode rootNode = mapper.readTree(jsonResponse);
            
            System.out.println("Busiest Travel Periods:");
            System.out.println("===========================");
            
            if (rootNode.has("data") && rootNode.get("data").isArray() && rootNode.get("data").size() > 0) {
                JsonNode dataArray = rootNode.get("data");
                System.out.println("Found " + dataArray.size() + " periods.");
                
                for (int i = 0; i < dataArray.size(); i++) {
                    JsonNode period = dataArray.get(i);
                    
                    String periodDate = "N/A";
                    int travelers = 0;
                    
                    if (period.has("period")) {
                        periodDate = period.get("period").asText();
                    }
                    
                    if (period.has("analytics") && period.get("analytics").has("travelers") && 
                        period.get("analytics").get("travelers").has("score")) {
                        travelers = period.get("analytics").get("travelers").get("score").asInt();
                    }
                    
                    System.out.println((i + 1) + ". " + periodDate + " - " + travelers + " travelers");
                }
            } else {
                System.out.println("No period data found in the response.");
                // Print raw JSON response for debugging (limited to first 500 chars)
                System.out.println("Raw response (truncated): " + 
                    jsonResponse.substring(0, Math.min(500, jsonResponse.length())) + 
                    (jsonResponse.length() > 500 ? "..." : ""));
                
                // Check for warnings or meta information
                if (rootNode.has("meta")) {
                    System.out.println("Meta information:");
                    System.out.println(rootNode.get("meta").toString());
                }
                
                if (rootNode.has("warnings")) {
                    System.out.println("Warnings:");
                    System.out.println(rootNode.get("warnings").toString());
                }
                
                if (rootNode.has("errors")) {
                    System.out.println("Errors:");
                    System.out.println(rootNode.get("errors").toString());
                }
            }
            
        } catch (Exception e) {
            System.out.println("Error parsing or printing results: " + e.getMessage());
            System.out.println("Raw response: " + jsonResponse);
        }
    }
    
    /**
     * Try multiple periods to find data for most traveled destinations
     * This is useful for test environments where data might only exist for specific periods
     * 
     * @param originCityCode IATA code of the origin city
     * @param max Maximum number of results
     * @return JSON response as a string with data, or empty response if no data found
     */
    public String findMostTraveledWithData(String originCityCode, Integer max) {
        System.out.println("Searching for most traveled data across multiple periods...");
        String[] periods = {
            "2023-01", "2023-02", "2023-03", "2023-04", 
            "2023-05", "2023-06", "2023-07", "2023-08",
            "2024-01", "2024-02", "2025-01"
        };
        
        String bestResponse = "{}";
        int maxDataItems = 0;
        
        for (String period : periods) {
            try {
                System.out.println("  Trying period: " + period);
                String response = getMostTraveledDestinationsAdvanced(originCityCode, period, null, max);
                
                // Check if this response has more data items than previous best
                JsonNode rootNode = mapper.readTree(response);
                if (rootNode.has("data") && rootNode.get("data").isArray()) {
                    int dataCount = rootNode.get("data").size();
                    if (dataCount > maxDataItems) {
                        maxDataItems = dataCount;
                        bestResponse = response;
                        System.out.println("  Found " + dataCount + " items for period " + period);
                        
                        // If we found a good amount of data, we can stop searching
                        if (dataCount >= 5) {
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("  Period " + period + " failed: " + e.getMessage());
            }
        }
        
        if (maxDataItems > 0) {
            System.out.println("Best period found with " + maxDataItems + " data items.");
        } else {
            System.out.println("No data found across all periods.");
        }
        
        return bestResponse;
    }
    
    /**
     * Try multiple periods to find busiest period data
     * 
     * @param cityCode IATA city code
     * @param direction Direction of travel (must be "ARRIVING" or "DEPARTING")
     * @return JSON response as a string with data, or empty response if no data found
     */
    public String findBusiestPeriodWithData(String cityCode, String direction) {
        System.out.println("Searching for busiest period data across multiple year periods...");
        String[] periods = {"2023", "2024", "2025", "2022", "2021"};
        
        String bestResponse = "{}";
        int maxDataItems = 0;
        
        // Ensure direction is uppercase
        String validDirection = direction.toUpperCase();
        if (!validDirection.equals("ARRIVING") && !validDirection.equals("DEPARTING")) {
            throw new IllegalArgumentException("Direction must be either 'ARRIVING' or 'DEPARTING'");
        }
        
        for (String period : periods) {
            try {
                System.out.println("  Trying period: " + period);
                String response = getBusiestTravelPeriod(cityCode, period, validDirection);
                
                // Check if this response has more data items than previous best
                JsonNode rootNode = mapper.readTree(response);
                if (rootNode.has("data") && rootNode.get("data").isArray()) {
                    int dataCount = rootNode.get("data").size();
                    if (dataCount > maxDataItems) {
                        maxDataItems = dataCount;
                        bestResponse = response;
                        System.out.println("  Found " + dataCount + " items for period " + period);
                        
                        // If we found a good amount of data, we can stop searching
                        if (dataCount >= 5) {
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("  Period " + period + " failed: " + e.getMessage());
            }
        }
        
        if (maxDataItems > 0) {
            System.out.println("Best period found with " + maxDataItems + " data items.");
        } else {
            System.out.println("No data found across all periods.");
        }
        
        return bestResponse;
    }
    
    /**
     * Main method for demonstration
     */
    public static void main(String[] args) {
        // Replace with your actual API credentials
        String apiKey = "yourapikey";
        String apiSecret = "yourapisecret";
        
        try {
            AmadeusMarketInsightsWithSDK insights = new AmadeusMarketInsightsWithSDK(apiKey, apiSecret);
            
            // Try to find most traveled destinations data using multiple periods
            System.out.println("Looking for most traveled destinations from New York...");
            String traveledResult = insights.findMostTraveledWithData("NYC", 10);
            insights.prettyPrintMostTraveledResults(traveledResult);
            
            // Try to find busiest period data using multiple periods
            System.out.println("\nLooking for busiest travel periods for Paris...");
            String busiestResult = insights.findBusiestPeriodWithData("PAR", "DEPARTING");
            insights.prettyPrintBusiestPeriodResults(busiestResult);
            
        } catch (Exception e) {
            System.out.println("Error occurred: ");
            e.printStackTrace();
        }
    }
}
