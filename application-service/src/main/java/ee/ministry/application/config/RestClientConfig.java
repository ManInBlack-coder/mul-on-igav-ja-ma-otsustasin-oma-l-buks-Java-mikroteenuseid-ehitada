package ee.ministry.application.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient applicantRestClient(@Value("${applicant-service.base-url}") String baseUrl) {
        return RestClient.create(baseUrl);
    }

    @Bean
    public RestClient parcelRestClient(@Value("${parcel-service.base-url}") String baseUrl) {
        return RestClient.create(baseUrl);
    }
}
