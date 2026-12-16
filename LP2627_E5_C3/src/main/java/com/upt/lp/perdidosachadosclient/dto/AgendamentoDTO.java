package com.upt.lp.perdidosachadosclient.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * dados de um agendamento devolvidos pela api
 *
 * @param id identificador do agendamento
 * @param dataHora data e hora do levantamento
 * @param objetoId identificador do objeto
 * @param objetoDescricao descricao do objeto
 * @param localRecolha nome do local de recolha
 * @param utilizadorId identificador do cliente
 * @param utilizadorNome nome do cliente
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AgendamentoDTO(
        Long id,
        LocalDateTime dataHora,
        Long objetoId,
        String objetoDescricao,
        String localRecolha,
        Long utilizadorId,
        String utilizadorNome) {
}
