package com.example.orden_testing_lab.infraestructure.providers;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.SocketTimeoutException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.example.orden_testing_lab.infraestructure.Providers.StockProviderImp;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

public class StockProviderTest {

    @RegisterExtension
    WireMockExtension wireMock = WireMockExtension.newInstance().options(wireMockConfig().dynamicPort()).build();

    @ParameterizedTest
    @ValueSource(longs = { 1L, 5L, 100L })
    void isNotEnoughtStock(Long quantity) {

        wireMock.stubFor(get(urlPathEqualTo("/stock"))
                .withQueryParam("quantity", equalTo(String.valueOf(quantity)))
                .willReturn(okJson("""
                        {"available": false}
                        """)));
        var adapter = new StockProviderImp(wireMock.baseUrl());

        assertFalse(adapter.hasStock(quantity));
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 5L, 100L })
    void isEnoughtStock(Long quantity) {

        wireMock.stubFor(get(urlPathEqualTo("/stock"))
                .withQueryParam("quantity", equalTo(String.valueOf(quantity)))
                .willReturn(okJson("""
                        {"available": true}
                        """)));
        var adapter = new StockProviderImp(wireMock.baseUrl());

        assertTrue(adapter.hasStock(quantity));
    }

    @Test
    void throwsWhenProviderReturnsServerError() {
        wireMock.stubFor(get(urlPathEqualTo("/stock"))
                .withQueryParam("quantity", equalTo("5"))
                .willReturn(serverError()));
        var adapter = new StockProviderImp(wireMock.baseUrl());

        assertThrows(HttpServerErrorException.class, () -> adapter.hasStock(5L));
    }

    @Test
    void throwsWhenProviderIsTooSlow() {
        wireMock.stubFor(get(urlPathEqualTo("/stock"))
                .withQueryParam("quantity", equalTo("5"))
                .willReturn(okJson("""
                        {"available": true}
                        """).withFixedDelay(4000)));
        var adapter = new StockProviderImp(wireMock.baseUrl());

        ResourceAccessException exception = assertThrows(ResourceAccessException.class, () -> adapter.hasStock(5L));
        assertInstanceOf(SocketTimeoutException.class, exception.getMostSpecificCause());
    }

    @Test
    void throwsWhenProviderReturnsEmptyBody() {
        wireMock.stubFor(get(urlPathEqualTo("/stock"))
                .withQueryParam("quantity", equalTo("5"))
                .willReturn(aResponse().withStatus(200)));
        var adapter = new StockProviderImp(wireMock.baseUrl());

        assertThrows(IllegalStateException.class, () -> adapter.hasStock(5L));
    }

    @Test
    void throwsWhenAvailabilityIsMissing() {
        wireMock.stubFor(get(urlPathEqualTo("/stock"))
                .withQueryParam("quantity", equalTo("5"))
                .willReturn(okJson("{}")));
        var adapter = new StockProviderImp(wireMock.baseUrl());

        assertThrows(IllegalStateException.class, () -> adapter.hasStock(5L));
    }
}
