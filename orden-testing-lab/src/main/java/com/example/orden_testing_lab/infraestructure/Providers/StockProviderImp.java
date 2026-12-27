package com.example.orden_testing_lab.infraestructure.Providers;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.example.orden_testing_lab.domain.Provider.StockProvider;

@Component
public class StockProviderImp implements StockProvider {

    private final RestClient restClient;

    public StockProviderImp(@Value("${stock.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(2));
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    @Override
    public boolean hasStock(Long quantity) {
        StockResponse stock = restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/stock").queryParam("quantity", quantity).build()).retrieve()
                .body(StockResponse.class);
        if (stock == null || stock.available() == null) {
            throw new IllegalStateException("Stock provider returned an invalid response");
        }
        return stock.available();
    }

    record StockResponse(Boolean available) {
    }
}
