package au.edu.ardc.rla.service;

import au.edu.ardc.rla.config.ApplicationProperties;
import au.edu.ardc.rla.model.Dashboard;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
@Service
public class KibanaService {
    final ApplicationProperties applicationProperties;
    final RestTemplate restTemplate;
    final ObjectMapper objectMapper;

    private static final Logger logger = LoggerFactory.getLogger(KibanaService.class);
    private String kibanaUrl;
    public KibanaService(ApplicationProperties applicationProperties, RestTemplate restTemplate, ObjectMapper objectMapper){
        this.applicationProperties = applicationProperties;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.kibanaUrl = applicationProperties.getInternalKibanaUrl();
        if(!kibanaUrl.endsWith("/"))
            kibanaUrl += "/";
    }

    public List<Dashboard> listDashboards(String space) {
        List<Dashboard> dashboardModels = new ArrayList<>();
        try {
            String endpoint = kibanaUrl + "s/" + space + "/api/saved_objects/_find?type=dashboard";
            logger.debug(String.format("Loading Kibana dashboards from:%s", endpoint));
            String jsonResponse = restTemplate.getForObject(endpoint, String.class);
            // Parse the JSON response using Jackson
            Map<String, Object> responseMap = objectMapper.readValue(jsonResponse, Map.class);
            List<Map<String, Object>> dashboardObjects = (List<Map<String, Object>>) responseMap.get("saved_objects");

            // Extract the information you need and convert it to your model
            dashboardModels = mapToDashboard(dashboardObjects,space);
            return dashboardModels;
        } catch (Exception e) {
            // Handle exception appropriately
            logger.error(e.getMessage());
            return dashboardModels;
        }
    }

    public static List<Dashboard> mapToDashboard(List<Map<String, Object>> dashboardObjects,String space) {
        List<Dashboard> dashboardModels = new ArrayList<>();
        for (Map<String, Object> dashboardObject : dashboardObjects) {
            Dashboard dashboardModel = new Dashboard();
            dashboardModel.setId((String) dashboardObject.get("id"));

            // Extract the description attribute
            Map<String, Object> attributes = (Map<String, Object>) dashboardObject.get("attributes");
            if (attributes != null) {
                dashboardModel.setDescription((String) attributes.get("description"));
                dashboardModel.setTitle((String) attributes.get("title"));
            }
            dashboardModel.setSpace(space);
            dashboardModels.add(dashboardModel);
        }
        return dashboardModels;
    }
}
