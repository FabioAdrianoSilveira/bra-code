package brajsf.model;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * Mapper JSON para conversão entre Streams/Strings e instâncias de Torcedor.
 * Segue o padrão implementado pelo Prof. Murakami em AlunoMapper.
 */
public class TorcedorMapper {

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
}

