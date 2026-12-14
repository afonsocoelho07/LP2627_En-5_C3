package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ObjetoDTO(
        Long id,
        String dataHoraPerda,
        String marca,
        String tipo,
        String cor,
        String estado,
        Long utilizadorId,
        Long prateleiraId,
        Long objetoAssociadoId,
        Long localRecolhaId) {
}