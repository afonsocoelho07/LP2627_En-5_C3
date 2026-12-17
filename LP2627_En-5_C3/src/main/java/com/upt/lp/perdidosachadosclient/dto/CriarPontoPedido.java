package com.upt.lp.perdidosachadosclient.dto;

/**
 * Pedido JSON para criação de um ponto Locky com cacifos (POST /api/locais/pontos-locky).
 */
public record CriarPontoPedido(
        String nome,
        String descricao,
        Long localId,
        int quantidade) {

    public CriarPontoPedido(String nome, Long localId, int quantidade) {
        this(nome, null, localId, quantidade);
    }
}
