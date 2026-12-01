package brajsf.controller;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import brajsf.model.AtletaDTO;
import brajsf.model.ClubeDTO;
import brajsf.service.AtletaApiService;
import brajsf.service.ClubeApiService;
import brajsf.utils.FacesUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Named
@ViewScoped
@Getter
@Setter
public class AtletaBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private ClubeApiService clubeApiService;

    @Inject
    private AtletaApiService atletaApiService;

    @Inject
    private LoginBean loginBean;

    private List<ClubeDTO> clubes;
    private List<AtletaDTO> atletasFiltrados;
    private Long clubeSelecionadoId;
    private String posicaoSelecionada; // "Goleiro" ou "Linha"
    private Long atletaSelecionadoId;
    private AtletaDTO atletaAtual;

    @PostConstruct
    public void init() {
        log.debug("Inicializando AtletaBean.");
        this.clubes = clubeApiService.listarClubes();
        this.atletasFiltrados = Collections.emptyList();

        if (loginBean.isLogado() && loginBean.getTorcedorLogado().getClubeCoracaoId() != null) {
            this.clubeSelecionadoId = loginBean.getTorcedorLogado().getClubeCoracaoId();
            log.info("Pré-selecionado clube do coração id={} para o torcedor.", this.clubeSelecionadoId);
        }
    }

    public void onFiltroChange() {
        log.info("Filtro alterado: clubeId={}, posicao={}", clubeSelecionadoId, posicaoSelecionada);
        this.atletaSelecionadoId = null;
        this.atletaAtual = null;

        if (clubeSelecionadoId != null && posicaoSelecionada != null && !posicaoSelecionada.isBlank()) {
            Long torcedorId = loginBean.isLogado() ? loginBean.getTorcedorLogado().getId() : null;
            this.atletasFiltrados = atletaApiService.listarPorClubeEPosicao(clubeSelecionadoId, posicaoSelecionada, torcedorId);
        } else {
            this.atletasFiltrados = Collections.emptyList();
        }
    }

    public void onAtletaChange() {
        if (atletaSelecionadoId == null) {
            this.atletaAtual = null;
            return;
        }
        log.info("Atleta selecionado id={}", atletaSelecionadoId);
        Long torcedorId = loginBean.isLogado() ? loginBean.getTorcedorLogado().getId() : null;
        this.atletaAtual = atletaApiService.buscarDetalhes(atletaSelecionadoId, torcedorId);
    }

    public void alternarFavorito() {
        if (atletaAtual == null || !loginBean.isLogado()) {
            return;
        }
        Long torcedorId = loginBean.getTorcedorLogado().getId();
        Long atletaId = atletaAtual.getId();

        boolean sucesso = atletaApiService.alternarFavorito(torcedorId, atletaId, atletaAtual.isFavoritado());
        if (sucesso) {
            // Recarrega a lista para que o back-end retorne os favoritados no topo
            this.atletasFiltrados = atletaApiService.listarPorClubeEPosicao(clubeSelecionadoId, posicaoSelecionada, torcedorId);
            this.atletaAtual = atletaApiService.buscarDetalhes(atletaId, torcedorId);
            String msg = atletaAtual.isFavoritado()
                    ? atletaAtual.getNome() + " adicionado aos favoritos."
                    : atletaAtual.getNome() + " removido dos favoritos.";
            FacesUtil.addInfo("Favoritos", msg);
        } else {
            FacesUtil.addError("Erro", "Não foi possível atualizar o status de favorito.");
        }
    }

    public boolean isExibirEstatistica() {
        return atletaAtual != null;
    }
}