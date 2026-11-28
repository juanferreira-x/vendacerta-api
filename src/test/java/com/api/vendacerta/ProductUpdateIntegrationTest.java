package com.api.vendacerta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.api.vendacerta.entity.PriceHistory;
import com.api.vendacerta.repository.PriceHistoryRepository;
import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Edição de produto de ponta a ponta (HTTP → service → JPA → H2 com as migrations do Flyway),
 * conferindo as linhas que ficam de fato na tabela {@code price_history}.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProductUpdateIntegrationTest {

    private static final String PRODUCTS_URL = "/api/v1/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    @Test
    @DisplayName("Cadastro grava o preço inicial; só a troca de preço grava uma nova linha")
    void shouldKeepPriceHistoryAcrossCreateAndUpdates() throws Exception {
        String created = mockMvc.perform(post(PRODUCTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Luminária", "price": 89.90, "stockQuantity": 3}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long id = ((Number) JsonPath.read(created, "$.id")).longValue();

        mockMvc.perform(put(PRODUCTS_URL + "/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Luminária de Mesa", "price": 89.90}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Luminária de Mesa"))
                .andExpect(jsonPath("$.stockQuantity").value(3));

        mockMvc.perform(put(PRODUCTS_URL + "/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Luminária de Mesa", "price": 99.90}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(99.90));

        List<BigDecimal> prices = priceHistoryRepository.findAll().stream()
                .filter(history -> history.getProduct().getId() == id)
                .sorted(Comparator.comparing(PriceHistory::getId))
                .map(PriceHistory::getPrice)
                .toList();
        assertThat(prices)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(new BigDecimal("89.90"), new BigDecimal("99.90"));
    }
}
