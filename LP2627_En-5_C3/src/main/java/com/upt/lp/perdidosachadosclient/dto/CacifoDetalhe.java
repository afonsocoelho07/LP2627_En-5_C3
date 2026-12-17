package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Detalhe completo de um cacifo Locky, incluindo indicação de elegibilidade
 * aparente para desbloqueio por administrador.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CacifoDetalhe(
        Long id,
        String codigoCacifo,
        String estado,
        boolean portaAberta,
        @JsonAlias({"pontoId", "pontoLockyId"}) Long pontoLockyId,
        @JsonAlias({"pontoNome", "pontoLockyNome", "nomePonto"}) String pontoLockyNome,
        Long localId,
        @JsonAlias({"nomeEdificio", "localNome"}) String nomeEdificio,
        Long reclamacaoId,
        Long objetoId,
        String prazoLevantamento) {

    /**
     * Indica se o cacifo cumpre as condições visíveis no DTO para desbloqueio:
     * estado OCUPADO, porta fechada e prazo de levantamento definido.
     * O contador de tentativas falhadas não é exposto pelo DTO da API.
     */
    public boolean isElegivelAparenteDesbloqueio() {
        return "OCUPADO".equalsIgnoreCase(estado)
                && !portaAberta
                && prazoLevantamento != null
                && !prazoLevantamento.isBlank();
    }

    /**
     * Devolve texto curto para apresentação na tabela de cacifos.
     */
    public String resumoElegibilidadeTabela() {
        return isElegivelAparenteDesbloqueio() ? "Elegível (aparente)" : "Não elegível";
    }

    /**
     * Devolve explicação detalhada da elegibilidade aparente para o painel de detalhe.
     */
    public String descricaoElegibilidadeDesbloqueio() {
        if (isElegivelAparenteDesbloqueio()) {
            return "Elegível (aparente): estado OCUPADO, porta fechada e prazo definido. "
                    + "Nota: o contador de tentativas falhadas não é exposto pelo DTO, "
                    + "pelo que a validação final é feita pela API.";
        }
        return "Não elegível (aparente): requer estado OCUPADO, porta fechada e prazo de levantamento definido "
                + "(nota: o contador de tentativas falhadas não é exposto pelo DTO).";
    }
}
