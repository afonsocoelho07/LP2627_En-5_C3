package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Detalhe de uma prateleira pertencente a um armazém.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PrateleiraDetalhe(
        Long id,
        @JsonAlias({"codigo", "nome", "codigoPrateleira", "numero"}) String codigo,
        String descricao,
        @JsonAlias({"capacidade", "capacidadeMaxima", "lotacao"}) Integer capacidade,
        @JsonAlias({"ocupacao", "quantidadeObjetos", "ocupados", "objetosCount"}) Integer ocupacao,
        Boolean cheia) {
}
