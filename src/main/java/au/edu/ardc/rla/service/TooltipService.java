package au.edu.ardc.rla.service;

import au.edu.ardc.rla.model.Tooltips;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;

@Service
public class TooltipService {
    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;

    @Value("${tooltips_json_file_path:codeFiles/tooltips.json}")
    private String tooltipsJsonFilePath;

    public TooltipService(ResourceLoader resourceLoader, ObjectMapper objectMapper) {
        this.resourceLoader = resourceLoader;
        this.objectMapper = objectMapper;
    }

    public Tooltips loadTooltipModel() throws IOException {
        // Load the JSON file from the classpath using ResourceLoader
        Resource resource = resourceLoader.getResource("classpath:" + tooltipsJsonFilePath);

        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, Tooltips.class);
        }
    }
}
