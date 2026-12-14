package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
/**
  representa os dados de um utilizador devolvidos pela api
 */
    /**
      executa a operação indicada pelo método
     */
public record UtilizadorDTO(
        Long id,
        String tipoUtilizador,
        String password,
        String nomeUtilizador,
        String email,
        Integer contacto,
        Long localTrabalhoId,
        String nomeLocalTrabalho) {
}
