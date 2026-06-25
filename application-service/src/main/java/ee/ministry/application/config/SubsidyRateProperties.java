package ee.ministry.application.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.Map;

@ConfigurationProperties(prefix = "subsidy")
public class SubsidyRateProperties {

    private Map<String, BigDecimal> ratePerHectare = Map.of();

    public Map<String, BigDecimal> getRatePerHectare() {
        return ratePerHectare;
    }

    public void setRatePerHectare(Map<String, BigDecimal> ratePerHectare) {
        this.ratePerHectare = ratePerHectare;
    }
}
