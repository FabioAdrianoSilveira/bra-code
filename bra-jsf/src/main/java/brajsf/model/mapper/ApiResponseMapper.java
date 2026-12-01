package brajsf.model.mapper;

import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@ApplicationScoped
public class ApiResponseMapper {

    private ObjectMapper objectMapper;

    @PostConstruct
    public void init() {
        this.objectMapper = new ObjectMapper();
        log.info("ApiResponseMapper (Jackson 3) inicializado.");
    }

    public <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            log.error("Falha ao desserializar JSON para {}: {}", clazz.getSimpleName(), e.getMessage(), e);
            throw new IllegalStateException("Erro ao interpretar resposta do servidor.", e);
        }
    }

    public <T> List<T> fromJsonList(String json, TypeReference<List<T>> typeRef) {
        try {
            if (json == null || json.isBlank()) {
                return Collections.emptyList();
            }
            return objectMapper.readValue(json, typeRef);
        } catch (Exception e) {
            log.error("Falha ao desserializar lista JSON: {}", e.getMessage(), e);
            throw new IllegalStateException("Erro ao interpretar lista retornada pelo servidor.", e);
        }
    }

    public String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("Falha ao serializar objeto para JSON: {}", e.getMessage(), e);
            throw new IllegalStateException("Erro ao preparar dados para envio ao servidor.", e);
        }
    }
}