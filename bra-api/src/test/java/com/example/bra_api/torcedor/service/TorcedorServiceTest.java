package com.example.bra_api.torcedor.service;

import com.example.bra_api.torcedor.model.Torcedor;
import com.example.bra_api.torcedor.model.TorcedorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para o TorcedorService baseados nos Casos de Teste do UC 01.
 */
@ExtendWith(MockitoExtension.class)
class TorcedorServiceTest {

    @Mock
    private TorcedorRepository torcedorRepository;

    @InjectMocks
    private TorcedorService torcedorService;

    private Torcedor torcedorPadrao;

    @BeforeEach
    void setUp() {
        torcedorPadrao = new Torcedor(1L, "João Silva", "joao@email.com", "Senha123", "Flamengo");
    }

    @Test
    @DisplayName("CT01 - Cadastrar novo torcedor com dados válidos")
    void testCadastrarNovoTorcedorComDadosValidos() {
        when(torcedorRepository.existsByEmail("joao@email.com")).thenReturn(false);
        when(torcedorRepository.save(any(Torcedor.class))).thenReturn(torcedorPadrao);

        Torcedor novo = new Torcedor("João Silva", "joao@email.com", "Senha123", "Flamengo");
        Torcedor salvo = torcedorService.cadastrar(novo);

        assertNotNull(salvo);
        assertEquals(1L, salvo.getId());
        assertEquals("João Silva", salvo.getNome());
        assertEquals("joao@email.com", salvo.getEmail());
        assertEquals("Flamengo", salvo.getClube());
        verify(torcedorRepository, times(1)).save(novo);
    }

    @Test
    @DisplayName("CT02 - Cadastrar torcedor com e-mail já existente deve lançar exceção")
    void testCadastrarTorcedorComEmailExistente() {
        when(torcedorRepository.existsByEmail("joao@email.com")).thenReturn(true);

        Torcedor duplicado = new Torcedor("Outro Nome", "joao@email.com", "OutraSenha", "Corinthians");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            torcedorService.cadastrar(duplicado);
        });

        assertEquals("E-mail já cadastrado no sistema.", ex.getMessage());
        verify(torcedorRepository, never()).save(any());
    }

    @Test
    @DisplayName("CT03 - Editar clube no perfil do usuário")
    void testEditarClubeNoPerfilDoUsuario() {
        when(torcedorRepository.findById(1L)).thenReturn(Optional.of(torcedorPadrao));
        when(torcedorRepository.save(any(Torcedor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Torcedor alteracao = new Torcedor(null, null, null, null, "Palmeiras");
        Torcedor atualizado = torcedorService.atualizar(1L, alteracao);

        assertEquals("Palmeiras", atualizado.getClube());
        assertEquals("João Silva", atualizado.getNome());
        assertEquals("joao@email.com", atualizado.getEmail());
        verify(torcedorRepository, times(1)).save(torcedorPadrao);
    }

    @Test
    @DisplayName("CT04 - Excluir a conta do torcedor com confirmação de senha")
    void testExcluirContaComConfirmacaoDeSenha() {
        when(torcedorRepository.findById(1L)).thenReturn(Optional.of(torcedorPadrao));

        assertDoesNotThrow(() -> torcedorService.excluir(1L, "Senha123"));
        verify(torcedorRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("CT04 (Falha) - Excluir a conta com senha incorreta deve lançar exceção")
    void testExcluirContaComSenhaIncorreta() {
        when(torcedorRepository.findById(1L)).thenReturn(Optional.of(torcedorPadrao));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            torcedorService.excluir(1L, "SenhaErrada");
        });

        assertEquals("Senha incorreta para confirmação de exclusão.", ex.getMessage());
        verify(torcedorRepository, never()).deleteById(anyLong());
    }
}

