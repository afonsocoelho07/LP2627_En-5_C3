package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Resumo de um funcionário associado a um local na vista detalhada de locais.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FuncionarioResumo(
        Long id,
        @JsonAlias({"nome", "nomeUtilizador"}) String nomeUtilizador,
        String email,
        Integer contacto) {
}
