package com.upt.lp.perdidosachadosclient.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
/**
  representa os dados de uma reclamação necessários ao fluxo de agendamento
 */
    /**
      executa a operação indicada pelo método
     */
public record ReclamacaoDTO(
        Long id,
        LocalDateTime dataReclamacao,
        String detalhes,
        String estado,
        String motivoRejeicao,
        Long utilizadorId,
        Long objetoId,
        String tipoLevantamento,
        Long localLevantamentoId,
        Long pontoLockyId) {
}
