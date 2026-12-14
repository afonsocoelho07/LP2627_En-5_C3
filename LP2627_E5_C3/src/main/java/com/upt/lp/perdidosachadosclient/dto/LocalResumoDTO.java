package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
/**
  representa os dados essenciais de um edifício
 */
    /**
      executa a operação indicada pelo método
     */
public record LocalResumoDTO(
        Long id,
        String nomeEdificio,
        String descricaoLocal,
        String horaInicio,
        String horaFim) {

    @Override
    /**
      devolve uma representação textual do objeto
     */
    public String toString() {
        return id + " — " + nomeEdificio;
    }
}
