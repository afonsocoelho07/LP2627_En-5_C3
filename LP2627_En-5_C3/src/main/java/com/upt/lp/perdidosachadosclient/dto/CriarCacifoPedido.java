package com.upt.lp.perdidosachadosclient.dto;

/**
 * Pedido JSON para adicionar um cacifo a um ponto Locky (POST /api/locais/pontos-locky/{pontoId}/cacifos).
 */
public record CriarCacifoPedido(String codigoCacifo) {
}
