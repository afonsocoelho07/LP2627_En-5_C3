package com.upt.lp.perdidosachadosclient.dto;

/**
 * credenciais enviadas no pedido post api utilizadores login
 *
 * @param identificador email ou contacto do utilizador
 * @param password palavra passe do utilizador
 */
public record LoginPedido(String identificador, String password) {
}
