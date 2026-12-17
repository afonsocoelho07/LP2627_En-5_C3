package com.upt.lp.perdidosachadosclient.dto;

/**
 * Pedido JSON para criação de um novo local (POST /api/locais).
 */
public record CriarLocalPedido(
        String nomeEdificio,
        String descricaoLocal,
        String horaInicio,
        String horaFim) {
}
