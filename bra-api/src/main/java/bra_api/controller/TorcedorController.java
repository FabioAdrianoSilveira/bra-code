package bra_api.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import bra_api.dto.TorcedorAtualizacaoRequestDTO;
import bra_api.dto.TorcedorCadastroRequestDTO;
import bra_api.dto.TorcedorResponseDTO;
import bra_api.service.TorcedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(
    name = "torcedores",
    description = "Cadastro, edicao, exclusao de conta e favoritos do torcedor."
)
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/torcedores")
public class TorcedorController {

    private final TorcedorService torcedorService;

    // Cadastra um novo torcedor (UC 01).
    @Operation(summary = "Cadastrar torcedor")
    @PostMapping
    public ResponseEntity<TorcedorResponseDTO> cadastrar(
        @Valid @RequestBody TorcedorCadastroRequestDTO request
    ) {
        TorcedorResponseDTO criado = torcedorService.cadastrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(criado.id())
            .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    // Busca o perfil de um torcedor pelo ID (UC 01).
    @Operation(summary = "Consultar perfil do torcedor")
    @GetMapping("/{id}")
    public ResponseEntity<TorcedorResponseDTO> buscarPorId(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(torcedorService.buscarPorId(id));
    }

    //    Atualiza os dados cadastrais de um torcedor (UC 01).
    @Operation(summary = "Editar cadastro do torcedor")
    @PutMapping("/{id}")
    public ResponseEntity<TorcedorResponseDTO> atualizar(
        @PathVariable Long id,
        @Valid @RequestBody TorcedorAtualizacaoRequestDTO request
    ) {
        return ResponseEntity.ok(torcedorService.atualizar(id, request));
    }

    // Exclui a conta de um torcedor (UC 01).
    @Operation(summary = "Excluir conta do torcedor")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        torcedorService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // Favorita um atleta para o torcedor (UC 04).
    @Operation(summary = "Favoritar atleta")
    @PostMapping("/{id}/favoritos/{atletaId}")
    public ResponseEntity<TorcedorResponseDTO> favoritarAtleta(
        @PathVariable Long id,
        @PathVariable Long atletaId
    ) {
        return ResponseEntity.ok(torcedorService.favoritarAtleta(id, atletaId));
    }

    // Desfavorita um atleta para o torcedor (UC 04).
    @Operation(summary = "Desfavoritar atleta")
    @DeleteMapping("/{id}/favoritos/{atletaId}")
    public ResponseEntity<TorcedorResponseDTO> desfavoritarAtleta(
        @PathVariable Long id,
        @PathVariable Long atletaId
    ) {
        return ResponseEntity.ok(
            torcedorService.desfavoritarAtleta(id, atletaId)
        );
    }
}