package com.upt.lp.perdidosachadosclient.dto;

/**
 * dados enviados para a api ao registar ou editar um objeto
 * o id e o estado nao sao enviados porque sao definidos pela api
 *
 * @param dataHoraPerda data e hora da perda em formato iso
 * @param marca marca do objeto
 * @param tipo tipo do objeto
 * @param cor cor do objeto
 * @param utilizadorId utilizador que regista o objeto
 * @param localRecolhaId edificio da perda que e opcional
 */
public record ObjetoRequest(
        String dataHoraPerda,
        String marca,
        String tipo,
        String cor,
        Long utilizadorId,
        Long localRecolhaId) {
}
