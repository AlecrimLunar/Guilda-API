package br.com.avesderapina.guilda.repository;

import br.com.avesderapina.guilda.domain.usuario.TokenRecuperacaoSenha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenRecuperacaoRepository extends JpaRepository<TokenRecuperacaoSenha, Long> {
    Optional<TokenRecuperacaoSenha> findByTokenHash(String tokenHash);
}
