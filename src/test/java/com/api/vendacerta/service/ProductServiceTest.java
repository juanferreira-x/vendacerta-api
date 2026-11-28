package com.api.vendacerta.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.api.vendacerta.dto.PageResponseDto;
import com.api.vendacerta.dto.ProductRequestDto;
import com.api.vendacerta.dto.ProductResponseDto;
import com.api.vendacerta.dto.ProductUpdateRequestDto;
import com.api.vendacerta.entity.PriceHistory;
import com.api.vendacerta.entity.Product;
import com.api.vendacerta.exception.InvalidSortException;
import com.api.vendacerta.exception.ResourceNotFoundException;
import com.api.vendacerta.repository.PriceHistoryRepository;
import com.api.vendacerta.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/**
 * Testes unitários do {@link ProductService} (listagem paginada, cadastro e edição com histórico de
 * preços), com os repositories como dublês.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PriceHistoryRepository priceHistoryRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    @DisplayName("Converte a página de entidades numa página de DTOs com os totais")
    void shouldReturnPageOfDtos() {
        PageRequest request = PageRequest.of(0, 2, Sort.by("price"));
        List<Product> products = List.of(
                new Product("Caneca", new BigDecimal("39.90"), 5), new Product("Vela", new BigDecimal("49.00"), 3));
        when(productRepository.findAll(request)).thenReturn(new PageImpl<>(products, request, 5));

        PageResponseDto<ProductResponseDto> page = productService.findAll(request);

        assertThat(page.content()).extracting(ProductResponseDto::name).containsExactly("Caneca", "Vela");
        assertThat(page.page()).isZero();
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.totalElements()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(3);
    }

    @Test
    @DisplayName("Recusa ordenação por campo fora da lista permitida, sem consultar o banco")
    void shouldRejectUnknownSortFieldWithoutQueryingDatabase() {
        PageRequest request = PageRequest.of(0, 20, Sort.by("version"));

        assertThatThrownBy(() -> productService.findAll(request)).isInstanceOf(InvalidSortException.class);
        verify(productRepository, never()).findAll(any(PageRequest.class));
    }

    @Test
    @DisplayName("Cadastrar produto grava o preço inicial no histórico")
    void shouldRecordInitialPriceOnCreate() {
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        productService.create(new ProductRequestDto("Caneca", new BigDecimal("39.90"), 5));

        ArgumentCaptor<PriceHistory> captor = ArgumentCaptor.forClass(PriceHistory.class);
        verify(priceHistoryRepository).save(captor.capture());
        assertThat(captor.getValue().getPrice()).isEqualByComparingTo("39.90");
    }

    @Test
    @DisplayName("Editar com preço novo grava uma linha no histórico com o preço novo")
    void shouldRecordHistoryWhenPriceChanges() {
        Product product = new Product("Caneca", new BigDecimal("39.90"), 5);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponseDto response =
                productService.update(1L, new ProductUpdateRequestDto("Caneca", new BigDecimal("44.90")));

        assertThat(response.price()).isEqualByComparingTo("44.90");
        ArgumentCaptor<PriceHistory> captor = ArgumentCaptor.forClass(PriceHistory.class);
        verify(priceHistoryRepository).save(captor.capture());
        assertThat(captor.getValue().getPrice()).isEqualByComparingTo("44.90");
    }

    @Test
    @DisplayName("Editar só o nome não grava histórico (evita linhas falsas na tabela)")
    void shouldNotRecordHistoryWhenOnlyNameChanges() {
        Product product = new Product("Caneca", new BigDecimal("39.90"), 5);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponseDto response =
                productService.update(1L, new ProductUpdateRequestDto("Caneca Grande", new BigDecimal("39.90")));

        assertThat(response.name()).isEqualTo("Caneca Grande");
        verify(priceHistoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Editar produto inexistente lança 404 e não grava nada")
    void shouldThrowNotFoundWhenUpdatingUnknownProduct() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.update(99L, new ProductUpdateRequestDto("Caneca", BigDecimal.ONE)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(priceHistoryRepository, never()).save(any());
    }
}
