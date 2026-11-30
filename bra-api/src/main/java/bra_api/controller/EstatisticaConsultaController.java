package bra_api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bra_api.dto.AtletaDetalheResponseDTO;
import bra_api.dto.AtletaResumoDTO;
import bra_api.dto.ClubeResumoDTO;
import bra_api.service.EstatisticaConsultaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(
    name = "estatisticas",
    description = "Consulta de clubes, elencos filtrados por posicao e estatisticas."
)
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1")
public class EstatisticaConsultaController {

    private final EstatisticaConsultaService consultaService;

    // Lista todos os clubes da Serie A (UC 02).
    @Operation(summary = "Listar clubes da Serie A")
    @GetMapping("/clubes")
    public ResponseEntity<List<ClubeResumoDTO>> listarClubes() {
        return ResponseEntity.ok(consultaService.listarClubes());
    }

    // Lista atletas de um clube com filtro de posicao (UC 03).
    @Operation(summary = "Listar atletas de um clube por posicao")
    @GetMapping("/clubes/{clubeId}/atletas")
    public ResponseEntity<List<AtletaResumoDTO>> listarAtletasPorClube(
        @PathVariable Long clubeId,
        @RequestParam(required = false) String posicao,
        @RequestParam(required = false) Long torcedorId
    ) {
        return ResponseEntity.ok(
            consultaService.listarAtletasPorClube(clubeId, posicao, torcedorId)
        );
    }

    // Consulta estatisticas individuais de um atleta (UC 03).
    @Operation(summary = "Consultar estatisticas individuais do atleta")
    @GetMapping("/atletas/{atletaId}/estatisticas")
    public ResponseEntity<AtletaDetalheResponseDTO> buscarEstatisticasAtleta(
        @PathVariable Long atletaId,
        @RequestParam(required = false) Long torcedorId
    ) {
        return ResponseEntity.ok(
            consultaService.buscarEstatisticasAtleta(atletaId, torcedorId)
        );
    }
}