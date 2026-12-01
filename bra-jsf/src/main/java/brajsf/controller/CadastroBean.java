package brajsf.controller;

import java.io.Serializable;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

import brajsf.model.ClubeDTO;
import brajsf.model.TorcedorDTO;
import brajsf.service.ClubeApiService;
import brajsf.service.TorcedorApiService;
import brajsf.utils.FacesUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Named
@ViewScoped
@Getter
@Setter
public class CadastroBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private TorcedorApiService torcedorApiService;

    @Inject
    private ClubeApiService clubeApiService;

    @Inject
    private LoginBean loginBean;

    private TorcedorDTO torcedorForm;

    private String confirmarSenha;
    
    private List<ClubeDTO> clubesDisponiveis;

    @PostConstruct
    public void init() {
        log.debug("Inicializando CadastroBean.");
        this.clubesDisponiveis = clubeApiService.listarClubes();

        if (loginBean.isLogado()) {
            TorcedorDTO atual = loginBean.getTorcedorLogado();
            this.torcedorForm = new TorcedorDTO();
            this.torcedorForm.setId(atual.getId());
            this.torcedorForm.setNome(atual.getNome());
            this.torcedorForm.setEmail(atual.getEmail());
            this.torcedorForm.setClubeCoracaoId(atual.getClubeCoracaoId());
            this.torcedorForm.setClubeCoracaoNome(atual.getClubeCoracaoNome());
            log.info("Modo de edição de cadastro carregado para torcedor id={}", atual.getId());
        } else {
            this.torcedorForm = new TorcedorDTO();
            log.info("Modo de criação de novo cadastro carregado.");
        }
    }

    public boolean isModoEdicao() {
        return loginBean.isLogado();
    }

    public String salvar() {
        if (torcedorForm.getSenha() != null && !torcedorForm.getSenha().isBlank()) {
            if (!torcedorForm.getSenha().equals(confirmarSenha)) {
                FacesUtil.addWarn("Senhas divergentes", "A senha e a confirmação de senha devem ser iguais.");
                return null;
            }
        } else if (!isModoEdicao()) {
            FacesUtil.addWarn("Senha obrigatória", "Informe uma senha para criar sua conta.");
            return null;
        }

        try {
            if (isModoEdicao()) {
                TorcedorDTO atualizado = torcedorApiService.atualizar(torcedorForm);
                loginBean.setTorcedorLogado(atualizado);
                this.confirmarSenha = null;
                this.torcedorForm.setSenha(null);
                FacesUtil.addInfo("Dados atualizados", "Seu cadastro foi atualizado com sucesso.");
                return null;
            } else {
                TorcedorDTO criado = torcedorApiService.cadastrar(torcedorForm);
                loginBean.setTorcedorLogado(criado);
                log.info("Novo torcedor autenticado automaticamente após cadastro: id={}", criado.getId());
                return "/atletas.xhtml?faces-redirect=true";
            }
        } catch (Exception e) {
            log.error("Erro ao salvar cadastro: {}", e.getMessage(), e);
            FacesUtil.addError("Erro ao salvar", e.getMessage());
            return null;
        }
    }

    public String excluirConta() {
        if (!isModoEdicao()) {
            return null;
        }
        try {
            Long id = loginBean.getTorcedorLogado().getId();
            torcedorApiService.excluir(id);
            return loginBean.sair();
        } catch (Exception e) {
            log.error("Erro ao excluir conta: {}", e.getMessage(), e);
            FacesUtil.addError("Erro ao excluir conta", e.getMessage());
            return null;
        }
    }
}