package jar;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;

@SpringBootApplication
public class BajajappApplication implements CommandLineRunner {

    @Autowired
    private RestTemplate restTemplate;  // Use field injection instead of constructor injection

    public static void main(String[] args) {
        SpringApplication.run(BajajappApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Step 1: Send POST request to generate webhook
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        JSONObject body = new JSONObject();
        body.put("name", "John Doe");
        body.put("regNo", "REG12347");
        body.put("email", "john@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(body.toString(), headers);

        
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);

        
        JSONObject responseBody = new JSONObject(response.getBody());
        String webhookUrl = responseBody.getString("webhook");
        String accessToken = responseBody.getString("accessToken");

        
        String regNo = "REG12347";
        String finalQuery = getSQLQueryForRegNo(regNo);

     
        JSONObject finalQueryBody = new JSONObject();
        finalQueryBody.put("finalQuery", finalQuery);

        HttpHeaders finalQueryHeaders = new HttpHeaders();
        finalQueryHeaders.setContentType(MediaType.APPLICATION_JSON);
        finalQueryHeaders.set("Authorization", "Bearer " + accessToken);  // Ensure Bearer token is correctly formatted

        HttpEntity<String> finalQueryRequest = new HttpEntity<>(finalQueryBody.toString(), finalQueryHeaders);

        
        ResponseEntity<String> finalResponse = restTemplate.exchange(webhookUrl, HttpMethod.POST, finalQueryRequest, String.class);
        System.out.println("Response from webhook: " + finalResponse.getBody());
    }

    // Based on the last digits of regNo (even or odd), return SQL query
    private String getSQLQueryForRegNo(String regNo) {
        // Extract last digit of regNo to determine the question
        int lastDigit = Integer.parseInt(regNo.substring(regNo.length() - 1));

        if (lastDigit % 2 == 0) {
            return "SELECT * FROM users WHERE status = 'active';";  // For even regNo, Question 2
        } else {
            return "SELECT COUNT(*) FROM orders WHERE order_status = 'pending';";  // For odd regNo, Question 1
        }
    }
}
