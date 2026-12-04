package au.edu.ardc.rla.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class ResponseUtil {

    private static final Logger logger = LoggerFactory.getLogger(ResponseUtil.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
            .withZone(ZoneId.systemDefault());

    // Method to create JSON response with detailed status and data
    public static ResponseEntity<Map<String, Object>> createJsonResponse(HttpStatus status, String message, Object data, long total, int from, int size) {
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("timestamp", formatter.format(ZonedDateTime.now(ZoneId.systemDefault())));
        responseBody.put("status", status.value());

        if (status.isError()) {
            responseBody.put("error", message);
        } else {
            responseBody.put("message", message);
            responseBody.put("total", total);
            responseBody.put("size", size);
            responseBody.put("from", from);
            responseBody.put("data", data);
        }

        return new ResponseEntity<>(responseBody, status);
    }

    // Method to create a basic JSON response
    public static ResponseEntity<Map<String, Object>> createJsonResponse(HttpStatus status, String message) {
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("timestamp", formatter.format(ZonedDateTime.now(ZoneId.systemDefault())));
        responseBody.put("status", status.value());

        if (status.isError()) {
            responseBody.put("error", message);
        } else {
            responseBody.put("message", message);
        }

        return new ResponseEntity<>(responseBody, status);
    }

    public static boolean respondWithError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        ResponseEntity<Map<String, Object>> responseEntity = createJsonResponse(status, message);
        response.setStatus(responseEntity.getStatusCodeValue());
        response.setContentType("application/json");

        // Convert the Map to JSON string using ObjectMapper
        String jsonResponse = objectMapper.writeValueAsString(responseEntity.getBody());
        response.getWriter().write(jsonResponse);

        return false;
    }


}