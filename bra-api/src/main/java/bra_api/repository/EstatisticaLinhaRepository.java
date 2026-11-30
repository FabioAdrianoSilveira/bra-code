package bra_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import bra_api.model.EstatisticaLinha;

public interface EstatisticaLinhaRepository
        extends JpaRepository<EstatisticaLinha, Long> {

    //  Busca estatistica de linha pelo ID do atleta.
    Optional<EstatisticaLinha> findByAtletaId(Long atletaId);
}
