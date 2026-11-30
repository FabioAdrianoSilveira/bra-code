package bra_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import bra_api.model.Atleta;

public interface AtletaRepository extends JpaRepository<Atleta, Long> {

    // Busca atleta por nome dentro de um clube especifico.
    Optional<Atleta> findByNomeAndClubeId(String nome, Long clubeId);
}