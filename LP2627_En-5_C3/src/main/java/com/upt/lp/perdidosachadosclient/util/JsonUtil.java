package com.upt.lp.perdidosachadosclient.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * disponibiliza a configuracao comum de conversao entre json e objetos java
 */
public final class JsonUtil {

    /** conversor partilhado com suporte para datas do java time */
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /**
     * classe apenas com o conversor partilhado
     */
    private JsonUtil() {
    }
}
