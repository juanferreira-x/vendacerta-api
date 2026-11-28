package com.api.vendacerta.dto;

import static com.api.vendacerta.entity.Product.NAME_MAX_LENGTH;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Corpo da requisição para editar um produto (espelho do {@link ProductRequestDto}, sem o estoque).
 * As mensagens de validação são chaves do {@code messages.properties}.
 *
 * <p>Os limites ({@code @Size} e {@code @Digits}) espelham as colunas do banco: sem eles, um valor
 * grande demais só seria barrado pelo banco, gerando um erro 500 em vez de um 400 claro.</p>
 *
 * <p>Não existe {@code stockQuantity} aqui de propósito: o estoque só muda por venda ou entrada de
 * mercadoria. O que não está no DTO o cliente não consegue alterar (proteção contra mass assignment).</p>
 */
public record ProductUpdateRequestDto(
        @NotBlank(message = "{product.name.not-blank}") @Size(max = NAME_MAX_LENGTH, message = "{product.name.size}")
        String name,

        @NotNull(message = "{product.price.not-null}")
        @PositiveOrZero(message = "{product.price.positive-or-zero}")
        @Digits(integer = 10, fraction = 2, message = "{product.price.digits}")
        BigDecimal price) {}
