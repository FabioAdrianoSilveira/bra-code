package com.example.bra_api.torcedor.service;

import com.example.bra_api.torcedor.model.Torcedor;
import com.example.bra_api.torcedor.model.TorcedorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Serviço responsável pela regra de negócio e manipulação dos Torcedores.
 * Implementa os cenários do caso de uso UC 01 - Manter cadastro.
 */
@Slf4j
@Service
public class TorcedorService {

    @Autowired
    private TorcedorRepository torcedorRepository;

    /**
     * Retorna todos os torcedores cadastrados.
     */
    public List<Torcedor> buscarTodos() {
        log.info("buscarTodos() torcedores");
        return torcedorRepository.findAll();
    }

    /**
     * Busca um torcedor pelo identificador único.
     */
    public Optional<Torcedor> buscarPorId(Long id) {
        log.debug("buscarPorId({})", id);
        return torcedorRepository.findById(id);
    }

    /**
     * Busca um torcedor pelo e-mail.
     */
    public Optional<Torcedor> buscarPorEmail(String email) {
        log.debug("buscarPorEmail({})", email);
        return torcedorRepository.findByEmail(email);
    }

    /**
     * Cadastra um novo torcedor aplicando validações de negócio.
     * Cenário 01 e 02 do UC 01.
     */
    public Torcedor cadastrar(Torcedor torcedor) {
        log.info("Cadastrando torcedor: {} ({}) - Clube: {}", torcedor.getNome(), torcedor.getEmail(), torcedor.getClube());

        if (torcedorRepository.existsByEmail(torcedor.getEmail())) {
            log.warn("Tentativa de cadastro com e-mail já existente: {}", torcedor.getEmail());
            throw new IllegalArgumentException("E-mail já cadastrado no sistema.");
        }

        return torcedorRepository.save(torcedor);
    }

    /**
     * Método de compatibilidade com o padrão Crud do modelo LP2.
     */
    public Torcedor save(Torcedor torcedor) {
        return cadastrar(torcedor);
    }

    /**
     * Atualiza os dados de um torcedor existente (ex: edição de clube, nome ou dados de perfil).
     * Cenário 03 do UC 01.
     */
    public Torcedor atualizar(Long id, Torcedor dados) {
        log.info("Atualizando torcedor ID {}: novo clube '{}'", id, dados.getClube());

        Torcedor torcedor = torcedorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Não foi possível encontrar o Torcedor."));

        if (dados.getEmail() != null && !dados.getEmail().equalsIgnoreCase(torcedor.getEmail())) {
            if (torcedorRepository.existsByEmailAndIdNot(dados.getEmail(), id)) {
                log.warn("E-mail duplicado na atualização: {}", dados.getEmail());
                throw new IllegalArgumentException("E-mail já cadastrado no sistema.");
            }
            torcedor.setEmail(dados.getEmail());
        }

        if (dados.getNome() != null && !dados.getNome().isBlank()) {
            torcedor.setNome(dados.getNome());
        }

        if (dados.getClube() != null && !dados.getClube().isBlank()) {
            torcedor.setClube(dados.getClube());
        }

        if (dados.getSenha() != null && !dados.getSenha().isBlank()) {
            torcedor.setSenha(dados.getSenha());
        }

        return torcedorRepository.save(torcedor);
    }

    /**
     * Exclui a conta do torcedor. Se informada a senha, valida antes da exclusão.
     * Cenário 04 do UC 01.
     */
    public void excluir(Long id, String senhaConfirmacao) {
        log.info("Solicitação de exclusão do torcedor ID {}", id);

        Torcedor torcedor = torcedorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Torcedor inexistente."));

        if (senhaConfirmacao != null && !senhaConfirmacao.isBlank()) {
            if (!torcedor.getSenha().equals(senhaConfirmacao)) {
                log.warn("Senha incorreta informada para exclusão da conta ID {}", id);
                throw new IllegalArgumentException("Senha incorreta para confirmação de exclusão.");
            }
        }

        torcedorRepository.deleteById(id);
        log.info("Torcedor ID {} excluído com sucesso.", id);
    }

    /**
     * Exclui diretamente pelo ID.
     */
    public void deleteById(Long id) throws Exception {
        if (!torcedorRepository.existsById(id)) {
            throw new IllegalArgumentException("Torcedor inexistente.");
        }
        torcedorRepository.deleteById(id);
    }

    /**
     * Autenticação de torcedor por login e senha.
     */
    public Optional<Torcedor> autenticar(String login, String senha) {
        log.info("Tentativa de autenticação para: {}", login);
        if (login == null || login.isBlank() || senha == null || senha.isBlank()) {
            return Optional.empty();
        }

        Optional<Torcedor> opt = torcedorRepository.findByNomeOrEmail(login.trim(), login.trim());
        if (opt.isPresent() && opt.get().getSenha().equals(senha)) {
            log.info("Autenticação bem-sucedida para o usuário: {}", opt.get().getNome());
            return opt;
        }

        log.warn("Falha na autenticação para: {}", login);
        return Optional.empty();
    }
}

