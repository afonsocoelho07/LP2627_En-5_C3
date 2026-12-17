package com.upt.lp.perdidosachadosclient.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Detalhe de um armazém e respetivas prateleiras.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ArmazemDetalhe(
        Long id,
        @JsonAlias({"nome", "nomeArmazem", "codigo"}) String nome,
        @JsonAlias({"descricao", "descricaoArmazem"}) String descricao,
        List<PrateleiraDetalhe> prateleiras) {
}
