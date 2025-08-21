package org.example.selfServiceApis;

import org.apache.http.client.utils.URIBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.apache.http.message.BasicNameValuePair;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.HashMap;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Java implementation of Amadeus Trip Purpose Prediction API client
 */
public class AmadeusTripPurposePredictor {
    
    private static final String TOKEN_URL = "https://test.api.amadeus.com/v1/security/oauth2/token";
    private static final String API_URL = "https://test.api.amadeus.com/v1/travel/predictions/trip-purpose";

    private String clientId;
    private String clientSecret;
    
    public AmadeusTripPurposePredictor(String clientId, String clientSecret) {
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
     * Predicts the purpose of a trip (business or leisure)
     * 
     * @param originLocationCode Origin airport code
     * @param destinationLocationCode Destination airport code
     * @param departureDate Departure date (YYYY-MM-DD)
     * @param returnDate Return date (YYYY-MM-DD)
     * @return The API response as a string
     * @throws IOException If there's an error in the HTTP request
     * @throws URISyntaxException If there's an error building the URI
     */
    public String predictTripPurpose(String originLocationCode, String destinationLocationCode, 
                                    String departureDate, String returnDate) 
            throws IOException, URISyntaxException {
        
        // Get access token
        String token = getToken();
        
        // Build request parameters
        Map<String, String> params = new HashMap<>();
        params.put("originLocationCode", originLocationCode);
        params.put("destinationLocationCode", destinationLocationCode);
        params.put("departureDate", departureDate);
        params.put("returnDate", returnDate);
        
        // Build URL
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
     * Main method for demonstration
     */
    public static void main(String[] args) {
        // Replace with your actual API credentials
        String clientId = "yourclientId";
        String clientSecret = "yoursecret";
        
        try {
            AmadeusTripPurposePredictor predictor = new AmadeusTripPurposePredictor(clientId, clientSecret);
            
            String result = predictor.predictTripPurpose(
                "SYD",   // Origin
                "BKK",   // Destination
                "2025-10-02",  // Departure date
                "2025-10-06"   // Return date
            );
            
            System.out.println("API Response:");
            System.out.println(result);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
