package bra_api.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.bind.annotation.RequestBody;

import bra_api.dto.IngestaoLoteRequestDTO;
import bra_api.dto.IngestaoResumoResponseDTO;
import bra_api.service.IngestaoBrasileiraoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Tag(
    name = "ingestoes-brasileirao",
    description = "Endpoints de ingestao de dados extraidos no UC 03."
)
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/ingestoes-brasileirao")
public class IngestaoBrasileiraoController {

    private final IngestaoBrasileiraoService ingestaoService;

    /**
     * Recebe um lote de clubes, atletas, goleiros e linhas e retorna o
     * resumo da persistencia.
     *
     * @param lote payload bruto validado
     * @return resposta HTTP 201 com resumo do processamento
     */
    @Operation(
        summary = "Ingerir lote de dados do UC 03",
        description = "Persiste e associa clubes, atletas, goleiros e linhas."
    )
    @PostMapping
    public ResponseEntity<IngestaoResumoResponseDTO> ingerirLote(
        @Valid @RequestBody IngestaoLoteRequestDTO lote
    ) {
        log.info("Recebida requisicao de ingestao do UC 03.");
        IngestaoResumoResponseDTO resumo = ingestaoService.ingerirLote(lote);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .build()
            .toUri();

        return ResponseEntity.created(location).body(resumo);
    }
}