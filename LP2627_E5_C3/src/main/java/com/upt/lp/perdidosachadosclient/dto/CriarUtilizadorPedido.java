package com.upt.lp.perdidosachadosclient.dto;

/**
  representa os dados enviados para criar um utilizador
 */
    /**
      executa a operação indicada pelo método
     */
public record CriarUtilizadorPedido(
        String tipoUtilizador,
        String password,
        String nomeUtilizador,
        String email,
        int contacto,
        Long localTrabalhoId) {
}
