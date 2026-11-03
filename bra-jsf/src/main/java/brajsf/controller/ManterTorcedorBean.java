package brajsf.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import brajsf.model.Torcedor;
import brajsf.service.TorcedorService;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.log4j.Log4j;

/**
 * Controller JSF para o caso de uso UC 01 - Manter cadastro.
 * Segue o modelo MVC apresentado pelo Prof. Murakami em ManterAlunoBean.
 */
@Log4j
@Getter
@Setter
@Named("manterTorcedorBean")
@ViewScoped
public class ManterTorcedorBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Torcedor> torcedores = new ArrayList<>();
    private Torcedor torcedor = new Torcedor();
    private String senhaConfirmacao;

    private List<String> clubes = Arrays.asList(
            "Athletico-PR",
            "Atlético-GO",
            "Atlético-MG",
            "Bahia",
            "Botafogo",
            "Corinthians",
            "Criciúma",
            "Cruzeiro",
            "Cuiabá",
            "Flamengo",
            "Fluminense",
            "Fortaleza",
            "Grêmio",
            "Internacional",
            "Juventude",
            "Palmeiras",
            "Red Bull Bragantino",
            "São Paulo",
            "Vasco da Gama",
            "Vitória"
    );

    @Inject
    private TorcedorService torcedorService;

    @PostConstruct
    public void inicializar() {
        log.info("ManterTorcedorBean inicializar()");
        carregarTorcedores();
    }

    public void carregarTorcedores() {
        try {
            this.torcedores = torcedorService.buscarTodos();
        } catch (Exception e) {
            log.error("Erro ao carregar torcedores", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Aviso",
                            "Não foi possível conectar à API de torcedores. Certifique-se de que a bra-api está em execução na porta 8081."));
        }
    }

    public void salvar() {
        log.info("Salvando torcedor: " + torcedor.getNome());
        try {
            if (this.torcedor.getId() == null) {
                torcedorService.salvar(this.torcedor);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Cadastro realizado com sucesso!"));
            } else {
                torcedorService.atualizar(this.torcedor);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Perfil atualizado com sucesso!"));
            }
            carregarTorcedores();
            limpar();
        } catch (Exception e) {
            log.error("Erro ao salvar torcedor", e);
            String msg = e.getMessage() != null ? e.getMessage() : "Erro inesperado ao salvar.";
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", msg));
        }
    }

    public void excluir() {
        log.info("Excluindo torcedor...");
        try {
            if (this.torcedor != null && this.torcedor.getId() != null) {
                torcedorService.excluir(this.torcedor.getId(), this.senhaConfirmacao);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Conta excluída com sucesso!"));
                carregarTorcedores();
                limpar();
            }
        } catch (Exception e) {
            log.error("Erro ao excluir torcedor", e);
            String msg = e.getMessage() != null ? e.getMessage() : "Erro ao excluir.";
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", msg));
        }
    }

    public void prepararExclusao(Torcedor t) {
        this.torcedor = t;
        this.senhaConfirmacao = "";
    }

    public void limpar() {
        this.torcedor = new Torcedor();
        this.senhaConfirmacao = "";
    }
}

