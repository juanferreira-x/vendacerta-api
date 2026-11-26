package com.api.vendacerta.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Histórico de preços para consultas. Mapeado para a tabela. cada mudança de preço vira uma linha nova, nunca alterada nem apagada (append-only)".{@code price_history}.
 *
 * <p>Modelo interno: Apenas consultas internas das alterações de preços dos produtos</p>
 */
@Entity
@Table(name = "price_history")
public class PriceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Instant changedAt;

    protected PriceHistory() {}

    public PriceHistory(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("O produto do histórico é obrigatório.");
        }
        this.product = product;
        this.price = product.getPrice();
        this.changedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Instant getChangedAt() {
        return changedAt;
    }
}
