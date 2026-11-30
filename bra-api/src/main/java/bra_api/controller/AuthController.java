package bra_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bra_api.dto.LoginRequestDTO;
import bra_api.dto.LoginResponseDTO;
import bra_api.service.TorcedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(
    name = "autenticacao",
    description = "Endpoint de autenticacao de torcedores."
)
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final TorcedorService torcedorService;

    // Autentica um torcedor com email e senha, retornando um token JWT (UC 01).
    @Operation(summary = "Realizar login do torcedor")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
        @Valid @RequestBody LoginRequestDTO request
    ) {
        return ResponseEntity.ok(torcedorService.autenticar(request));
    }
}