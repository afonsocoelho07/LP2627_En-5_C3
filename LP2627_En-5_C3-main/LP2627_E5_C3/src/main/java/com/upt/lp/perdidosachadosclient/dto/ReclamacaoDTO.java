package com.upt.lp.perdidosachadosclient.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * dados de uma reclamacao usados no fluxo de agendamento
 *
 * @param id identificador da reclamacao
 * @param dataReclamacao data da reclamacao
 * @param detalhes detalhes indicados pelo cliente
 * @param estado estado da reclamacao
 * @param motivoRejeicao motivo quando e rejeitada
 * @param utilizadorId identificador do cliente
 * @param objetoId identificador do objeto reclamado
 * @param tipoLevantamento modalidade de levantamento escolhida
 * @param localLevantamentoId local do levantamento presencial
 * @param pontoLockyId ponto locky escolhido
 */
@JsonIgnoreProperties(ignoreUnknown = true)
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
