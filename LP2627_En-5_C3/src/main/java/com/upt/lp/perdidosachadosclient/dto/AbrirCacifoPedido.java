package com.upt.lp.perdidosachadosclient.dto;

/**
 * Pedido JSON para abertura de cacifo com código de levantamento (POST /api/locais/cacifos/{cacifoId}/abertura).
 */
public record AbrirCacifoPedido(String codigo) {
}
