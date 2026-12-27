package com.example.orden_testing_lab;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.example.orden_testing_lab.domain.model.Order;
import com.example.orden_testing_lab.infraestructure.persistence.JpaOrderRepositoryAdapter;
import com.example.orden_testing_lab.infraestructure.rest.dto.CreateOrderRequest;
import com.github.tomakehurst.wiremock.WireMockServer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureRestTestClient
public class OrderItTest {

    private static final WireMockServer wireMock = new WireMockServer(wireMockConfig().dynamicPort());

    static {
        wireMock.start();
    }

    @DynamicPropertySource
    static void stockProperties(DynamicPropertyRegistry registry) {
        registry.add("stock.base-url", wireMock::baseUrl);
    }

    @AfterAll
    static void stopWireMock() {
        wireMock.stop();
    }

    @Autowired
    RestTestClient restTestClient;

    @Autowired
    JpaOrderRepositoryAdapter repository;

    @BeforeEach
    void clear() {
        repository.deleteAll();
    }

    @Test
    void createAndSaveOrder() {
        wireMock.stubFor(get(urlPathEqualTo("/stock"))
                .withQueryParam("quantity", equalTo("5"))
                .willReturn(okJson("""
                        {"available": true}
                        """)));

        restTestClient.post().uri("/orders")
                .contentType(MediaType.APPLICATION_JSON).body(new CreateOrderRequest(5L)).exchange().expectStatus()
                .isCreated().expectBody().jsonPath("$.quantity").isEqualTo(5L);

        assertThat(repository.findAll()).singleElement().extracting(Order::getQuantity).isEqualTo(5L);
        wireMock.verify(getRequestedFor(urlPathEqualTo("/stock"))
                .withQueryParam("quantity", equalTo("5")));
    }

}
