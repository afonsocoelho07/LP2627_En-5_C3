package com.upt.lp.perdidosachadosclient.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
/**
  representa os dados de um agendamento devolvidos pela api
 */
    /**
      executa a operação indicada pelo método
     */
public record AgendamentoDTO(
        Long id,
        LocalDateTime dataHora,
        Long objetoId,
        String objetoDescricao,
        String localRecolha,
        Long utilizadorId,
        String utilizadorNome) {
}
