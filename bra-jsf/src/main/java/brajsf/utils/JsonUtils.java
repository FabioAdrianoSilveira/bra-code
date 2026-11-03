package brajsf.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import brajsf.model.Torcedor;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * Utilitários para comunicação JSON e definição de endpoints da API de Torcedores.
 * Segue o modelo de LP2 (JsonUtils).
 */
public class JsonUtils {

    public static final String TORCEDOR_API = "http://localhost:8081/bra-api/torcedores";
    public static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static List<Torcedor> toList(InputStream inputStream) throws IOException {
        try {
            return OBJECT_MAPPER.readValue(inputStream, new TypeReference<List<Torcedor>>() {});
        } catch (JacksonException exc) {
            throw new IOException(exc);
        }
    }

    public static Torcedor toObject(InputStream inputStream) throws IOException {
        try {
            return OBJECT_MAPPER.readValue(inputStream, Torcedor.class);
        } catch (JacksonException exc) {
            throw new IOException(exc);
        }
    }

    public static String toJson(Torcedor t) throws IOException {
        try {
            return OBJECT_MAPPER.writeValueAsString(t);
        } catch (JacksonException exc) {
            throw new IOException(exc);
        }
    }

    public static Torcedor buildTorcedorExemplo() {
        return new Torcedor("João Silva", "joao@email.com", "Senha123", "Flamengo");
    }
}

