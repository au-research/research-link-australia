package au.edu.ardc.rla.service;

import au.edu.ardc.rla.config.ApplicationProperties;
import au.edu.ardc.rla.model.Record;
import au.edu.ardc.rla.model.PaginatedSearchResult;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Objects;



@Slf4j
@Service
public class RegistryService {

    final ApplicationProperties applicationProperties;

    public RegistryService(ApplicationProperties applicationProperties) {
        this.applicationProperties = applicationProperties;
    }

    /**
     * Uses the n API to obtain XML or JSONLD of a given
     * identifierValue
     * @param roId the registryObject.id
     * @return string of the response
     * @throws IOException when requests fail
     */
    public Record getRecord(String roId) throws IOException {
        Record record = null;

        OkHttpClient client = getClient();
        HttpUrl url = Objects.requireNonNull(HttpUrl.parse(String.format("%s/api/registry/records/%s/%s?api_key=%s",
                applicationProperties.getRegistryUrl(),
                roId ,
                applicationProperties.getPortalDTO(),
                applicationProperties.getRegistryApiKey()))).newBuilder().build();
        log.debug(String.format("GET url: %s", url.url()));
        Request request = new Request.Builder().url(url).build();
        PaginatedSearchResult paginatedSearchResult = new PaginatedSearchResult();
        try {
            Response response = client.newCall(request).execute();
            int responseCode = response.code();
            if(responseCode != 200){
                throw new RuntimeException("Record is deleted");
            }
            assert response.body() != null;
            String result = response.body().string();
            log.debug(result);
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
            record = objectMapper.readValue(result, Record.class);

        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

        return record;
    }



    public OkHttpClient getClient() {
        return new OkHttpClient.Builder().build();
    }


}

