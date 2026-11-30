package bra_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import bra_api.model.Clube;

public interface ClubeRepository extends JpaRepository<Clube, Long> {

    // Busca um clube pelo nome.
    Optional<Clube> findByNome(String nome);
}
