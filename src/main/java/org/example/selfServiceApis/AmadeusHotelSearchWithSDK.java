package org.example.selfServiceApis;

import com.amadeus.Amadeus;
import com.amadeus.Params;
import com.amadeus.exceptions.ResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;

/**
 * Java implementation of Amadeus Hotel Search API client using the official Amadeus Java SDK
 * This API helps find hotel offers based on location and other search criteria
 */
public class AmadeusHotelSearchWithSDK {
    
    private final Amadeus amadeus;
    private final ObjectMapper mapper = new ObjectMapper();
    private static final String HOTEL_LIST_ENDPOINT = "/v1/reference-data/locations/hotels/by-city";
    private static final String HOTEL_OFFERS_SEARCH_ENDPOINT = "/v3/shopping/hotel-offers/search";
    private static final String HOTEL_OFFERS_ENDPOINT = "/v3/shopping/hotel-offers";
    private static final String HOTEL_OFFER_ENDPOINT = "/v3/shopping/hotel-offers/by-hotel";
    
    /**
     * Constructor with API credentials
     */
    public AmadeusHotelSearchWithSDK(String apiKey, String apiSecret) {
        // Initialize the Amadeus SDK with your credentials
        amadeus = Amadeus.builder(apiKey, apiSecret)
                .setHostname("test") // Use test environment, use .build() for production
                .build();
    }
    
    /**
     * Search for hotels by city code
     * 
     * @param cityCode IATA city code
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchHotelsByCity(String cityCode) throws ResponseException {
        // Use the SDK to make the API call
        return amadeus.get(HOTEL_LIST_ENDPOINT,
                Params.with("cityCode", cityCode)).getBody();
    }
    
    /**
     * Search for hotel offers with basic parameters
     * 
     * @param cityCode IATA city code
     * @param checkInDate Check-in date in YYYY-MM-DD format
     * @param checkOutDate Check-out date in YYYY-MM-DD format
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     * @throws IOException If there's an error parsing the JSON response
     */
    public String searchHotelOffers(String cityCode, String checkInDate, String checkOutDate) 
            throws ResponseException, IOException {
        // First, get hotel IDs by city
        String hotelsInCityResponse = searchHotelsByCity(cityCode);
        JsonNode rootNode = mapper.readTree(hotelsInCityResponse);
        
        StringBuilder hotelIds = new StringBuilder();
        if (rootNode.has("data") && rootNode.get("data").isArray()) {
            JsonNode hotels = rootNode.get("data");
            for (int i = 0; i < Math.min(5, hotels.size()); i++) { // Limit to 5 hotels
                if (i > 0) hotelIds.append(",");
                hotelIds.append(hotels.get(i).get("hotelId").asText());
            }
        } else {
            throw new IllegalStateException("No hotels found for city code: " + cityCode);
        }
        
        // Then search offers for these hotels
        return amadeus.get(HOTEL_OFFERS_ENDPOINT,
                Params.with("hotelIds", hotelIds.toString())
                      .and("checkInDate", checkInDate)
                      .and("checkOutDate", checkOutDate)).getBody();
    }
    
    /**
     * Search for hotel offers with advanced parameters
     * 
     * @param cityCode IATA city code
     * @param checkInDate Check-in date in YYYY-MM-DD format
     * @param checkOutDate Check-out date in YYYY-MM-DD format
     * @param adults Number of adults
     * @param roomQuantity Number of rooms
     * @param priceRange Price range in local currency (e.g., "100-200")
     * @param currency Currency code (e.g., "USD", "EUR")
     * @param ratings Hotel ratings (e.g., "3,4,5")
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchHotelOffersAdvanced(
            String cityCode, 
            String checkInDate, 
            String checkOutDate, 
            Integer adults, 
            Integer roomQuantity, 
            String priceRange, 
            String currency, 
            String ratings) throws ResponseException, IOException {
        
        try {
            // First, get hotel IDs by city
            String hotelsInCityResponse = searchHotelsByCity(cityCode);
            JsonNode rootNode = mapper.readTree(hotelsInCityResponse);
            
            StringBuilder hotelIds = new StringBuilder();
            if (rootNode.has("data") && rootNode.get("data").isArray()) {
                JsonNode hotels = rootNode.get("data");
                for (int i = 0; i < Math.min(5, hotels.size()); i++) { // Limit to 5 hotels
                    if (i > 0) hotelIds.append(",");
                    hotelIds.append(hotels.get(i).get("hotelId").asText());
                }
            } else {
                throw new IllegalStateException("No hotels found for city code: " + cityCode);
            }
            
            if (hotelIds.length() == 0) {
                throw new IllegalStateException("No hotel IDs found for city code: " + cityCode);
            }
            
            System.out.println("Found hotel IDs: " + hotelIds.toString());
            
            // Create parameter builder
            Params params = Params.with("hotelIds", hotelIds.toString())
                                .and("checkInDate", checkInDate)
                                .and("checkOutDate", checkOutDate);
            
            // Add optional parameters if provided
            if (adults != null) {
                params.and("adults", adults.toString());
            }
            if (roomQuantity != null) {
                params.and("roomQuantity", roomQuantity.toString());
            }
            if (currency != null) {
                params.and("currency", currency);
            }
            
            // Note: priceRange and ratings are typically used when searching, not when getting offers
            
            // Use the SDK to make the API call
            return amadeus.get(HOTEL_OFFERS_ENDPOINT, params).getBody();
        } catch (IOException e) {
            System.out.println("Failed to parse hotel search response: " + e.getMessage());
            throw e;
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            System.out.println("Request to: " + HOTEL_OFFERS_ENDPOINT);
            throw e; // Re-throw the exception after logging
        }
    }
    
    /**
     * Search for hotel offers using the search endpoint (more flexible than by hotel IDs)
     * 
     * @param cityCode IATA city code
     * @param checkInDate Check-in date in YYYY-MM-DD format
     * @param checkOutDate Check-out date in YYYY-MM-DD format
     * @param adults Number of adults
     * @param roomQuantity Number of rooms
     * @param priceRange Price range in local currency (e.g., "100-200")
     * @param currency Currency code (e.g., "USD", "EUR")
     * @param ratings Hotel ratings (e.g., "3,4,5")
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String searchHotelOffersWithSearch(
            String cityCode, 
            String checkInDate, 
            String checkOutDate, 
            Integer adults, 
            Integer roomQuantity, 
            String priceRange, 
            String currency, 
            String ratings) throws ResponseException {
        
        // Create parameter builder
        Params params = Params.with("cityCode", cityCode)
                              .and("checkInDate", checkInDate)
                              .and("checkOutDate", checkOutDate);
        
        // Add optional parameters if provided
        if (adults != null) {
            params.and("adults", adults.toString());
        }
        if (roomQuantity != null) {
            params.and("roomQuantity", roomQuantity.toString());
        }
        if (priceRange != null) {
            params.and("priceRange", priceRange);
        }
        if (currency != null) {
            params.and("currency", currency);
        }
        if (ratings != null) {
            params.and("ratings", ratings);
        }
        
        // Use the SDK to make the API call
        try {
            return amadeus.get(HOTEL_OFFERS_SEARCH_ENDPOINT, params).getBody();
        } catch (ResponseException e) {
            System.out.println("API Error: " + e.getCode() + " - " + e.getDescription());
            System.out.println("Request to: " + HOTEL_OFFERS_SEARCH_ENDPOINT);
            System.out.println("Request Parameters: " + params.toString());
            throw e; // Re-throw the exception after logging
        }
    }
    
    /**
     * Search for hotel offers by specific hotel ID
     * 
     * @param hotelId Hotel ID
     * @param checkInDate Check-in date in YYYY-MM-DD format
     * @param checkOutDate Check-out date in YYYY-MM-DD format
     * @param adults Number of adults
     * @param roomQuantity Number of rooms
     * @return JSON response as a string
     * @throws ResponseException If there's an error in the API response
     */
    public String getHotelOffersByHotel(
            String hotelId, 
            String checkInDate, 
            String checkOutDate, 
            Integer adults, 
            Integer roomQuantity) throws ResponseException {
        
        System.out.println("Using hotel ID: " + hotelId);
        System.out.println("Check-in: " + checkInDate + ", Check-out: " + checkOutDate);
        
        Params params = Params.with("hotelId", hotelId)
                              .and("checkInDate", checkInDate)
                              .and("checkOutDate", checkOutDate);
                              
        if (adults != null) {
            params.and("adults", adults.toString());
        }
        if (roomQuantity != null) {
            params.and("roomQuantity", roomQuantity.toString());
        }
        
        // Debug the URL that would be called
        try {
            return amadeus.get(HOTEL_OFFER_ENDPOINT, params).getBody();
        } catch (ResponseException e) {
            System.out.println("Error calling hotel offers endpoint with params: " + params);
            System.out.println("Error code: " + e.getCode() + ", Description: " + e.getDescription());
            throw e;
        }
    }
    
    /**
     * Pretty print the hotel offers search results
     * 
     * @param jsonResponse JSON response from the API
     */
    public void prettyPrintHotelOffers(String jsonResponse) {
        try {
            JsonNode rootNode = mapper.readTree(jsonResponse);
            
            System.out.println("Hotel Offers Search Results:");
            System.out.println("===========================");
            
            if (rootNode.has("data")) {
                JsonNode dataNode = rootNode.get("data");
                for (JsonNode hotelData : dataNode) {
                    if (hotelData.has("hotel")) {
                        JsonNode hotel = hotelData.get("hotel");
                        String hotelName = hotel.has("name") ? hotel.get("name").asText() : "Unknown Hotel";
                        String hotelId = hotel.has("hotelId") ? hotel.get("hotelId").asText() : "Unknown ID";
                        
                        System.out.println("Hotel: " + hotelName + " (ID: " + hotelId + ")");
                        
                        if (hotel.has("address")) {
                            JsonNode address = hotel.get("address");
                            String cityName = address.has("cityName") ? address.get("cityName").asText() : "";
                            String countryCode = address.has("countryCode") ? address.get("countryCode").asText() : "";
                            System.out.println("Location: " + cityName + ", " + countryCode);
                        }
                        
                        if (hotelData.has("offers") && hotelData.get("offers").isArray()) {
                            JsonNode offers = hotelData.get("offers");
                            if (offers.size() > 0) {
                                JsonNode firstOffer = offers.get(0);
                                if (firstOffer.has("price")) {
                                    JsonNode price = firstOffer.get("price");
                                    String total = price.has("total") ? price.get("total").asText() : "N/A";
                                    String currency = price.has("currency") ? price.get("currency").asText() : "EUR";
                                    System.out.println("Starting Price: " + total + " " + currency);
                                }
                                
                                if (firstOffer.has("room")) {
                                    JsonNode room = firstOffer.get("room");
                                    String roomType = room.has("typeEstimated") && room.get("typeEstimated").has("category") 
                                        ? room.get("typeEstimated").get("category").asText() : "Standard";
                                    System.out.println("Room Type: " + roomType);
                                }
                            }
                        }
                        
                        System.out.println("---------------------------");
                    }
                }
            } else {
                System.out.println("No hotel offers found in the response.");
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
            AmadeusHotelSearchWithSDK hotelSearch = new AmadeusHotelSearchWithSDK(apiKey, apiSecret);
            
            // First, find hotels in Paris
            System.out.println("Searching for hotels in Paris...");
            String hotelsResult = hotelSearch.searchHotelsByCity("PAR");
            
            // Debug output to see the entire response
            System.out.println("Hotels API response snippet: " + 
                (hotelsResult.length() > 300 ? hotelsResult.substring(0, 300) + "..." : hotelsResult));
            
            // Then search for offers using the first hotel ID from the results
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode;
            try {
                rootNode = mapper.readTree(hotelsResult);
                
                if (rootNode.has("data") && rootNode.get("data").isArray() && rootNode.get("data").size() > 0) {
                    // Print all hotel IDs for debugging
                    JsonNode hotels = rootNode.get("data");
                    System.out.println("Found " + hotels.size() + " hotels. Available hotel IDs:");
                    for (int i = 0; i < Math.min(5, hotels.size()); i++) {
                        String id = hotels.get(i).get("hotelId").asText();
                        String name = hotels.get(i).has("name") ? hotels.get(i).get("name").asText() : "Unknown";
                        System.out.println("  - " + id + " (" + name + ")");
                    }
                    
                    // Use the first hotel ID
                    String hotelId = rootNode.get("data").get(0).get("hotelId").asText();
                    
                    // Try using the search by hotel list endpoint instead
                    System.out.println("Trying to search for offers using hotelIds parameter...");
                    String result = hotelSearch.searchHotelOffersAdvanced(
                        "PAR",              // Paris - we need city code for the initial search only
                        "2025-10-10",       // Check-in date
                        "2025-10-12",       // Check-out date
                        2,                  // Number of adults
                        1,                  // Number of rooms
                        null,               // Price range
                        "EUR",              // Currency
                        null                // Ratings
                    );
                    hotelSearch.prettyPrintHotelOffers(result);
                } else {
                    System.out.println("No hotels found in Paris to search offers for.");
                }
            } catch (IOException e) {
                System.out.println("Error parsing hotel search results: " + e.getMessage());
            }
            
            // Alternative: try using the search endpoint
            System.out.println("\nTrying alternative search method...");
            try {
                String searchResult = hotelSearch.searchHotelOffersWithSearch(
                    "PAR",              // Paris
                    "2025-10-10",       // Check-in date
                    "2025-10-12",       // Check-out date
                    2,                  // Number of adults
                    1,                  // Number of rooms
                    "100-300",          // Price range
                    "EUR",              // Currency
                    "4,5"               // Ratings (4 and 5 star hotels)
                );
                hotelSearch.prettyPrintHotelOffers(searchResult);
            } catch (ResponseException e) {
                System.out.println("Alternative search also failed: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.out.println("Error occurred: ");
            e.printStackTrace();
        }
    }
}
