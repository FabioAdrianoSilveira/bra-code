package com.example.bra_api.torcedor.controller;

import com.example.bra_api.torcedor.dto.LoginDTO;
import com.example.bra_api.torcedor.dto.MensagemRespostaDTO;
import com.example.bra_api.torcedor.dto.TorcedorDTO;
import com.example.bra_api.torcedor.model.Torcedor;
import com.example.bra_api.torcedor.model.TorcedorRepository;
import com.example.bra_api.torcedor.service.TorcedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * Controller REST para o gerenciamento de contas e preferências de torcedores.
 * Segue o padrão MVC e o modelo apresentado pelo Prof. Murakami para LP2.
 */
@Tag(name = "bra-api", description = "API para manter cadastro de torcedores no Brasileirão Analyst.")
@Log4j2
@CrossOrigin(origins = "*")
@RequestMapping(path = "/bra-api")
@RestController
public class TorcedorController {

    @Autowired
    private TorcedorService torcedorService;

    @Autowired
    private TorcedorRepository torcedorRepository;

    @Operation(summary = "Criar torcedor com parametros.", description = "Cadastra torcedor via parâmetros de formulário/URL.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Cadastro realizado com sucesso!"),
        @ApiResponse(responseCode = "400", description = "E-mail já cadastrado no sistema ou parâmetros inválidos."),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor.")
    })
    @PostMapping(path = "/torcedores/param")
    public ResponseEntity<?> createString(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam String clube) {

        log.debug("createString(nome={}, email={}, clube={})", nome, email, clube);

        try {
            Torcedor t = new Torcedor(nome, email, senha, clube);
            Torcedor salvo = torcedorService.cadastrar(t);
            return new ResponseEntity<>(MensagemRespostaDTO.ok("Cadastro realizado com sucesso!"), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.warn("Erro de validação em createString: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(MensagemRespostaDTO.erro(e.getMessage()));
        } catch (Exception e) {
            log.error("Erro inesperado em createString", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Criar torcedor com objeto JSON.", description = "Cadastra novo torcedor com validação de dados.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Torcedor cadastrado com sucesso!"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já cadastrado."),
        @ApiResponse(responseCode = "500", description = "Erro interno.")
    })
    @PostMapping(path = "/torcedores")
    public ResponseEntity<?> create(@Valid @RequestBody TorcedorDTO torcedorDTO) {
        log.info("create( {} )", torcedorDTO);

        try {
            Torcedor t = torcedorDTO.toEntity();
            Torcedor salvo = torcedorService.cadastrar(t);
            return new ResponseEntity<>(TorcedorDTO.from(salvo), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.warn("Erro de negócio ao cadastrar torcedor: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(MensagemRespostaDTO.erro(e.getMessage()));
        } catch (Exception e) {
            log.error("Erro inesperado ao cadastrar torcedor", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Recuperar torcedores.", description = "Retorna a lista de todos os torcedores cadastrados.")
    @GetMapping("/torcedores")
    public @ResponseBody Iterable<Torcedor> getAll() {
        log.info("getAll()");
        return torcedorRepository.findAll();
    }

    @Operation(summary = "Recuperar torcedor por Id.", description = "Retorna os detalhes de um torcedor específico.")
    @GetMapping("/torcedores/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        log.info("getById( Id {} )", id);

        Optional<Torcedor> torcedor = torcedorService.buscarPorId(id);
        if (torcedor.isPresent()) {
            return ResponseEntity.ok(TorcedorDTO.from(torcedor.get()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(MensagemRespostaDTO.erro("Torcedor não encontrado."));
        }
    }

    @Operation(summary = "Atualizar torcedor com objeto.", description = "Atualiza preferências e dados do torcedor (ex: clube).")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfil atualizado com sucesso!"),
        @ApiResponse(responseCode = "400", description = "E-mail já existente ou dados inválidos."),
        @ApiResponse(responseCode = "404", description = "Não foi possível encontrar o Torcedor.")
    })
    @PutMapping("/torcedores/{id}")
    public ResponseEntity<?> update(@RequestBody TorcedorDTO torcedorDTO, @PathVariable Long id) {
        log.info("update( {}, Id {} )", torcedorDTO, id);

        try {
            Torcedor atualizado = torcedorService.atualizar(id, torcedorDTO.toEntity());
            return ResponseEntity.ok(MensagemRespostaDTO.ok("Perfil atualizado com sucesso!"));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Não foi possível encontrar")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(MensagemRespostaDTO.erro(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(MensagemRespostaDTO.erro(e.getMessage()));
        } catch (Exception e) {
            log.error("Erro ao atualizar torcedor ID {}", id, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Exclui um torcedor por Id.", description = "Exclui a conta do torcedor, opcionalmente conferindo a senha.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Conta excluída com sucesso!"),
        @ApiResponse(responseCode = "400", description = "Senha incorreta para confirmação de exclusão."),
        @ApiResponse(responseCode = "404", description = "Torcedor inexistente.")
    })
    @DeleteMapping("/torcedores/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, @RequestParam(required = false) String senha) {
        log.info("delete( Id {}, senhaInformada={} )", id, senha != null);

        try {
            torcedorService.excluir(id, senha);
            return ResponseEntity.ok(MensagemRespostaDTO.ok("Conta excluída com sucesso!"));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("inexistente")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(MensagemRespostaDTO.erro(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(MensagemRespostaDTO.erro(e.getMessage()));
        } catch (Exception e) {
            log.error("Erro ao excluir torcedor ID {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(MensagemRespostaDTO.erro("Não foi possível excluir o Torcedor."));
        }
    }

    @Operation(summary = "Autenticar torcedor.", description = "Valida as credenciais de login do torcedor.")
    @PostMapping("/torcedores/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("login( login={} )", loginDTO.login());

        Optional<Torcedor> opt = torcedorService.autenticar(loginDTO.login(), loginDTO.senha());
        if (opt.isPresent()) {
            return ResponseEntity.ok(TorcedorDTO.from(opt.get()));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(MensagemRespostaDTO.erro("E-mail ou senha inválidos."));
        }
    }
}

