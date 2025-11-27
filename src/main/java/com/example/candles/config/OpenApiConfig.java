package com.example.candles.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration.
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI candleAggregationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Candle Aggregation Service API")
                        .description("Aggregates bid/ask events into OHLC candlesticks")
                        .version("1.0.0")
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")))
                .servers(List.of(new Server().url("http://localhost:" + serverPort).description("Local")))
                .tags(List.of(
                        new Tag().name("History API").description("Historical candlestick data"),
                        new Tag().name("Metadata API").description("Symbols and intervals")));
    }
}
