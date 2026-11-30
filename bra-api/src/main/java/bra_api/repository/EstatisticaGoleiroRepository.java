package bra_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import bra_api.model.EstatisticaGoleiro;

public interface EstatisticaGoleiroRepository
        extends JpaRepository<EstatisticaGoleiro, Long> {

    //  Busca estatistica de goleiro pelo ID do atleta.
    Optional<EstatisticaGoleiro> findByAtletaId(Long atletaId);
}
