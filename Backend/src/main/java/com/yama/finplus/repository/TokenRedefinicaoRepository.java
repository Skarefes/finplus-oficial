package com.yama.finplus.repository;

import com.yama.finplus.infra.security.token.TokenRedefinicao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenRedefinicaoRepository extends JpaRepository<TokenRedefinicao, Long> {
    Optional<TokenRedefinicao> findByTokenHash(String tokenHash);
}
