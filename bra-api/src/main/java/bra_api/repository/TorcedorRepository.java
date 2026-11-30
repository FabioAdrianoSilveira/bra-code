package bra_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import bra_api.model.Torcedor;

public interface TorcedorRepository extends JpaRepository<Torcedor, Long> {

    // Busca torcedor pelo e-mail
    Optional<Torcedor> findByEmailIgnoreCase(String email);

    // Verifica se já existe torcedor com o e-mail informado
    boolean existsByEmailIgnoreCase(String email);

    // Verifica se já existe torcedor com o e-mail informado, ignorando o torcedor com o id informado
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}