package com.upt.lp.perdidosachadosclient.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Detalhe hierárquico de um local (edifício), incluindo horário, funcionários e armazéns.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LocalDetalhe(
        Long id,
        String nomeEdificio,
        String descricaoLocal,
        String horaInicio,
        String horaFim,
        List<FuncionarioResumo> funcionarios,
        List<ArmazemDetalhe> armazens) {
}
