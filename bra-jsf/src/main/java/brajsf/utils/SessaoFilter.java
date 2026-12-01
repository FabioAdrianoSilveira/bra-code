package brajsf.utils;


import java.io.IOException;

import javax.inject.Inject;
import javax.servlet.*;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import brajsf.controller.LoginBean;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@WebFilter(urlPatterns = {"/atletas.xhtml", "/comparador.xhtml"})
public class SessaoFilter implements Filter {

    @Inject
    private LoginBean loginBean;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        boolean autenticado = (loginBean != null && loginBean.isLogado());
        if (!autenticado) {
            log.warn("Acesso bloqueado à rota protegida {} - torcedor não autenticado.", req.getRequestURI());
            res.sendRedirect(req.getContextPath() + "/login.xhtml");
            return;
        }

        chain.doFilter(request, response);
    }
}