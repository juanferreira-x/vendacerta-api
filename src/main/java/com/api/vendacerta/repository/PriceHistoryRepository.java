package com.api.vendacerta.repository;

import com.api.vendacerta.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso ao banco para {@link PriceHistory}. O Spring Data gera a implementação em tempo
 * de execução (save, findById, findAll, ...).
 */
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {}
