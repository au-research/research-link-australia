package au.edu.ardc.rla.config;

import lombok.Getter;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.RestClients;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.http.HttpHeaders;

import java.time.Duration;

@Getter
@Configuration
@ConfigurationProperties(prefix = "elasticsearch")
public class ElasticSearchConfig {

    @Value("${elasticsearch.host:localhost}")
    private String elasticsearchHost;
    @Value("${elasticsearch.port:9200}")
    private String elasticsearchPort;

    @Bean
    public RestHighLevelClient client() {
        HttpHeaders defaultHeaders = new HttpHeaders();
        defaultHeaders.add("Accept", "application/vnd.elasticsearch+json;compatible-with=7");
        defaultHeaders.add("Content-Type", "application/vnd.elasticsearch+json;compatible-with=7");
        ClientConfiguration clientConfiguration
                = ClientConfiguration.builder()
                .connectedTo(String.format("%s:%s", elasticsearchHost, elasticsearchPort))
                .withSocketTimeout(Duration.ofSeconds(70))
                .withConnectTimeout(Duration.ofSeconds(90))
                .build();

        return RestClients.create(clientConfiguration).rest();
    }

    @Bean
    public ElasticsearchOperations elasticsearchTemplate() {
        return new ElasticsearchRestTemplate(client());
    }

    public void setPort(String elasticsearchPort) {
        this.elasticsearchPort = elasticsearchPort;
    }

    public void setUrl(String elasticsearchHost) {
        this.elasticsearchHost = elasticsearchHost;
    }
}