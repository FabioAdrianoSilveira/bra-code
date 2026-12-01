package brajsf.utils;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class FacesUtil {

    private FacesUtil() {
    }

    public static void addInfo(String summary, String detail) {
        log.info("FacesMessage [INFO]: {} - {}", summary, detail);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, summary, detail));
    }

    public static void addWarn(String summary, String detail) {
        log.warn("FacesMessage [WARN]: {} - {}", summary, detail);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, summary, detail));
    }

    public static void addError(String summary, String detail) {
        log.error("FacesMessage [ERROR]: {} - {}", summary, detail);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, detail));
    }

    public static boolean isPostback() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        return ctx != null && ctx.isPostback();
    }
}
