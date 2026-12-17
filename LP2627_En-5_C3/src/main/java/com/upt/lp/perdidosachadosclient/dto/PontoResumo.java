package com.upt.lp.perdidosachadosclient.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Resumo de um ponto Locky devolvido pela API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PontoResumo(
        Long id,
        String nome,
        Long localId,
        @JsonAlias({"nomeEdificio", "localNome", "nomeLocal"}) String nomeEdificio,
        @JsonAlias({"totalCacifos", "quantidadeCacifos", "quantidade"}) Integer totalCacifos,
        @JsonAlias({"cacifosLivres", "livres"}) Integer cacifosLivres,
        List<CacifoResumo> cacifos) {

    @Override
    public String toString() {
        if (nomeEdificio != null && !nomeEdificio.isBlank()) {
            return id + " — " + nome + " (" + nomeEdificio + ")";
        }
        return id + " — " + nome;
    }
}
