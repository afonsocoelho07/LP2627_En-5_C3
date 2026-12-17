package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Resumo de um cacifo devolvido pela API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CacifoResumo(
        Long id,
        String codigoCacifo) {
}
