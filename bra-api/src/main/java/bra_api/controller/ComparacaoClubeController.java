package bra_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bra_api.dto.ComparacaoClubesResponseDTO;
import bra_api.service.ComparacaoClubeService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/clubes")
public class ComparacaoClubeController {

    private final ComparacaoClubeService comparacaoService;

    // Compara dois clubes da Serie A, retornando resumo dos clubes e chances de vitoria (UC 05).
    @Operation(summary = "Comparar dois clubes da Serie A")
    @GetMapping("/comparacao")
    public ResponseEntity<ComparacaoClubesResponseDTO> compararClubes(
        @RequestParam Long timeAId,
        @RequestParam Long timeBId
    ) {
        return ResponseEntity.ok(
            comparacaoService.compararClubes(timeAId, timeBId)
        );
    }
}