package bra_api.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import bra_api.dto.ClubeResumoDTO;
import bra_api.dto.LoginRequestDTO;
import bra_api.dto.LoginResponseDTO;
import bra_api.dto.TorcedorAtualizacaoRequestDTO;
import bra_api.dto.TorcedorCadastroRequestDTO;
import bra_api.dto.TorcedorResponseDTO;
import bra_api.exception.ConflitoDadosException;
import bra_api.exception.CredenciaisInvalidasException;
import bra_api.exception.RecursoNaoEncontradoException;
import bra_api.model.Atleta;
import bra_api.model.Clube;
import bra_api.model.Torcedor;
import bra_api.repository.AtletaRepository;
import bra_api.repository.ClubeRepository;
import bra_api.repository.TorcedorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class TorcedorService {

    private final TorcedorRepository torcedorRepository;
    private final ClubeRepository clubeRepository;
    private final AtletaRepository atletaRepository;
    private final PasswordEncoder passwordEncoder;

    // Cadastra um novo torcedor (UC 01).
    @Transactional
    public TorcedorResponseDTO cadastrar(TorcedorCadastroRequestDTO request) {
        String emailLimpo = request.email().trim().toLowerCase();
        if (torcedorRepository.existsByEmailIgnoreCase(emailLimpo)) {
            throw new ConflitoDadosException(
                "Ja existe uma conta cadastrada com este e-mail."
            );
        }

        Clube clubeCoracao = resolverClubeOpcional(request.clubeCoracaoId());
        String senhaHash = passwordEncoder.encode(request.senha());

        Torcedor torcedor = new Torcedor(
            request.nome().trim(),
            emailLimpo,
            senhaHash,
            clubeCoracao
        );

        Torcedor salvo = torcedorRepository.save(torcedor);
        log.info("Torcedor cadastrado com ID {}.", salvo.getId());
        return converterParaResponse(salvo);
    }

    /**
     * Busca os dados cadastrais de um torcedor pelo ID (UC 01).
     *
     * @param id identificador do torcedor
     * @return DTO do torcedor
     */
    @Transactional(readOnly = true)
    public TorcedorResponseDTO buscarPorId(Long id) {
        Torcedor torcedor = buscarEntidadePorId(id);
        return converterParaResponse(torcedor);
    }

    // Atualiza os dados cadastrais de um torcedor (UC 01).
    @Transactional
    public TorcedorResponseDTO atualizar(
        Long id,
        TorcedorAtualizacaoRequestDTO request
    ) {
        Torcedor torcedor = buscarEntidadePorId(id);
        String emailLimpo = request.email().trim().toLowerCase();

        if (torcedorRepository.existsByEmailIgnoreCaseAndIdNot(emailLimpo, id)) {
            throw new ConflitoDadosException(
                "O e-mail informado ja esta em uso por outra conta."
            );
        }

        torcedor.setNome(request.nome().trim());
        torcedor.setEmail(emailLimpo);
        torcedor.setClubeCoracao(resolverClubeOpcional(request.clubeCoracaoId()));

        if (request.novaSenha() != null && !request.novaSenha().isBlank()) {
            torcedor.setSenha(passwordEncoder.encode(request.novaSenha()));
        }

        Torcedor atualizado = torcedorRepository.save(torcedor);
        log.info("Cadastro do torcedor ID {} atualizado.", atualizado.getId());
        return converterParaResponse(atualizado);
    }

    // Exclui uma conta de torcedor pelo ID (UC 01).
    @Transactional
    public void excluir(Long id) {
        Torcedor torcedor = buscarEntidadePorId(id);
        torcedorRepository.delete(torcedor);
        log.info("Conta do torcedor ID {} excluida.", id);
    }

    // Autentica um torcedor com e-mail e senha (UC 02).
    @Transactional(readOnly = true)
    public LoginResponseDTO autenticar(LoginRequestDTO request) {
        String emailLimpo = request.email().trim().toLowerCase();
        Torcedor torcedor = torcedorRepository.findByEmailIgnoreCase(emailLimpo)
            .orElseThrow(() -> new CredenciaisInvalidasException(
                "E-mail ou senha invalidos."
            ));

        if (!passwordEncoder.matches(request.senha(), torcedor.getSenha())) {
            throw new CredenciaisInvalidasException(
                "E-mail ou senha invalidos."
            );
        }

        log.info("Login realizado com sucesso para torcedor ID {}.", torcedor.getId());
        return new LoginResponseDTO(
            converterParaResponse(torcedor),
            "Login realizado com sucesso."
        );
    }

    // Favorita um atleta para o torcedor (UC 04).
    @Transactional
    public TorcedorResponseDTO favoritarAtleta(Long torcedorId, Long atletaId) {
        Torcedor torcedor = buscarEntidadePorId(torcedorId);
        Atleta atleta = atletaRepository.findById(atletaId)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Atleta nao encontrado com ID: " + atletaId
            ));

        torcedor.favoritarAtleta(atleta);
        Torcedor salvo = torcedorRepository.save(torcedor);
        return converterParaResponse(salvo);
    }

    // Remove um atleta dos favoritos do torcedor (UC 04).
    @Transactional
    public TorcedorResponseDTO desfavoritarAtleta(Long torcedorId, Long atletaId) {
        Torcedor torcedor = buscarEntidadePorId(torcedorId);
        Atleta atleta = atletaRepository.findById(atletaId)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Atleta nao encontrado com ID: " + atletaId
            ));

        torcedor.desfavoritarAtleta(atleta);
        Torcedor salvo = torcedorRepository.save(torcedor);
        return converterParaResponse(salvo);
    }

    private Torcedor buscarEntidadePorId(Long id) {
        return torcedorRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Torcedor nao encontrado com ID: " + id
            ));
    }

    private Clube resolverClubeOpcional(Long clubeId) {
        if (clubeId == null) {
            return null;
        }
        return clubeRepository.findById(clubeId)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Clube do coracao nao encontrado com ID: " + clubeId
            ));
    }

    private TorcedorResponseDTO converterParaResponse(Torcedor torcedor) {
        ClubeResumoDTO clubeDto = null;
        if (torcedor.getClubeCoracao() != null) {
            Clube clube = torcedor.getClubeCoracao();
            clubeDto = new ClubeResumoDTO(
                clube.getId(),
                clube.getNome(),
                clube.getTotalPartidas(),
                clube.getVitorias(),
                clube.getEmpates(),
                clube.getDerrotas(),
                clube.getGolsMarcados(),
                clube.getGolsSofridos()
            );
        }

        List<Long> favoritosIds = torcedor.getAtletasFavoritos()
            .stream()
            .map(Atleta::getId)
            .sorted(Comparator.naturalOrder())
            .toList();

        return new TorcedorResponseDTO(
            torcedor.getId(),
            torcedor.getNome(),
            torcedor.getEmail(),
            clubeDto,
            favoritosIds
        );
    }
}