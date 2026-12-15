package com.upt.lp.perdidosachadosclient.dto;

/**
 * dados enviados no pedido post api utilizadores
 *
 * @param tipoUtilizador tipo da api admin funcionario ou cliente
 * @param password palavra passe do utilizador
 * @param nomeUtilizador nome do utilizador
 * @param email email do utilizador
 * @param contacto contacto com nove algarismos
 * @param localTrabalhoId local de trabalho do funcionario ou null
 */
public record CriarUtilizadorPedido(
        String tipoUtilizador,
        String password,
        String nomeUtilizador,
        String email,
        int contacto,
        Long localTrabalhoId) {
}
