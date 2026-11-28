package com.api.vendacerta.entity;

import com.api.vendacerta.exception.InsufficientStockException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;

/**
 * Produto disponível para venda. Mapeado para a tabela {@code products}.
 *
 * <p>Modelo interno: nunca atravessa a fronteira HTTP. Os clientes recebem
 * {@link com.api.vendacerta.dto.ProductResponseDto} no lugar.</p>
 *
 * <p>O campo {@code version} ativa o lock otimista: se duas vendas alterarem o mesmo produto
 * ao mesmo tempo, a segunda é recusada em vez de sobrescrever o estoque calculado pela primeira.</p>
 */
@Entity
@Table(name = "products")
public class Product {

    public static final int NAME_MAX_LENGTH = 120;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stockQuantity;

    @Version
    @Column(nullable = false)
    private long version;

    protected Product() {}
    /**
     * Cria um produto já válido: o objeto nunca existe com dados inválidos,
     * mesmo que seja criado fora do fluxo HTTP (que já é validado pelo DTO).
     *
     * @throws IllegalArgumentException se o nome for vazio ou longo demais,
     *                                  se o preço for nulo/negativo ou se o estoque for negativo
     */
    public Product(String name, BigDecimal price, int stockQuantity) {
        validateName(name);
        validatePrice(price);

        if (stockQuantity < 0) {
            throw new IllegalArgumentException("O estoque inicial não pode ser negativo.");
        }
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Valida se o nome não é nulo, vazio ou grande demais.
     *
     * @throws IllegalArgumentException se o nome for inválido
     */
    private void validateName(String name) {
        if (name == null || name.isBlank() || name.length() > NAME_MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "O nome é obrigatório e deve ter até " + NAME_MAX_LENGTH + " caracteres.");
        }
    }

    /**
     * Valida se o preço não é nulo ou negativo.
     *
     * @throws IllegalArgumentException se o preço for inválido
     */
    private void validatePrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("O preço não pode ser nulo nem negativo.");
        }
    }

    /**
     * Abate a quantidade vendida do estoque.
     * A regra mora aqui (e não no service) para que o estoque nunca fique inválido,
     * não importa quem chame: venda hoje, outras operações no futuro.
     *
     * @param quantity quantidade a abater (já validada como positiva no DTO)
     * @throws IllegalArgumentException   se a quantidade não for positiva (erro de programação)
     * @throws InsufficientStockException se não houver unidades suficientes (regra de negócio)
     */
    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade a abater deve ser positiva.");
        }
        if (stockQuantity < quantity) {
            throw new InsufficientStockException(name, stockQuantity, quantity);
        }
        stockQuantity -= quantity;
    }

    /**
     * Atualiza o nome e o preço do produto após validar os novos valores.
     * Devolve um boolean indicando se o preço sofreu alteração para que o
     * serviço possa registrar um novo item no histórico de preços apenas quando houver mudança.
     *
     * @return true se o preço mudou (o service usa isso para registrar o histórico)
     * @throws IllegalArgumentException se o nome ou o preço forem inválidos
     */
    public boolean update(String name, BigDecimal price) {
        validateName(name);
        validatePrice(price);
        boolean priceChanged = this.price.compareTo(price) != 0;
        this.name = name;
        this.price = price;
        return priceChanged;
    }
}
