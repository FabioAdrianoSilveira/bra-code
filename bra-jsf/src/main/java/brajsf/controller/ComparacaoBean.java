package brajsf.controller;

import java.io.Serializable;
import java.util.List;
import java.util.Locale;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import brajsf.model.ClubeDTO;
import brajsf.model.ComparacaoDTO;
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
public class ComparacaoBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private ClubeApiService clubeApiService;

    private List<ClubeDTO> clubes;
    private Long clubeAId;
    private Long clubeBId;
    private ComparacaoDTO resultado;

    @PostConstruct
    public void init() {
        log.debug("Inicializando ComparacaoBean.");
        this.clubes = clubeApiService.listarClubes();
    }

    public void comparar() {
        if (clubeAId == null || clubeBId == null) {
            this.resultado = null;
            return;
        }
        if (clubeAId.equals(clubeBId)) {
            this.resultado = null;
            FacesUtil.addWarn("Seleção inválida", "Selecione dois clubes diferentes para realizar a comparação.");
            return;
        }

        try {
            log.info("Executando comparação entre clubeAId={} e clubeBId={}", clubeAId, clubeBId);
            this.resultado = clubeApiService.compararClubes(clubeAId, clubeBId);
        } catch (Exception e) {
            this.resultado = null;
            FacesUtil.addError("Erro na comparação", e.getMessage());
        }
    }

    public String formatarPercentual(double valor) {
        return String.format(Locale.US, "%.1f%%", valor);
    }
}