package brajsf.controller;

import java.io.Serializable;

import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

import brajsf.model.TorcedorDTO;
import brajsf.service.TorcedorApiService;
import brajsf.utils.FacesUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Named
@SessionScoped
@Getter
@Setter 
public class LoginBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private TorcedorApiService torcedorApiService;

    private String email;
    private String senha;
    private TorcedorDTO torcedorLogado;

    public boolean isLogado() {
        return torcedorLogado != null && torcedorLogado.getId() != null;
    }

    public String redirecionarInicial() {
        return isLogado() ? "/atletas.xhtml?faces-redirect=true" : "/login.xhtml?faces-redirect=true";
    }

    public String autenticar() {
        log.info("Tentativa de login iniciada para o e-mail: {}", email);
        try {
            TorcedorDTO autenticado = torcedorApiService.autenticar(email, senha);
            if (autenticado != null) {
                this.torcedorLogado = autenticado;
                this.senha = null;
                log.info("Sessão iniciada para o torcedor: {} (id={})", autenticado.getNome(), autenticado.getId());
                return "/atletas.xhtml?faces-redirect=true";
            }
            FacesUtil.addError("Falha no login", "E-mail ou senha inválidos.");
            return null;
        } catch (Exception e) {
            log.error("Erro durante processo de login: {}", e.getMessage(), e);
            FacesUtil.addError("Erro de conexão", e.getMessage());
            return null;
        }
    }

    public String sair() {
        if (torcedorLogado != null) {
            log.info("Encerrando sessão do torcedor: {} (id={})", torcedorLogado.getNome(), torcedorLogado.getId());
        }
        this.torcedorLogado = null;
        this.email = null;
        this.senha = null;
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login.xhtml?faces-redirect=true";
    }
}