package com.upt.lp.perdidosachadosclient.dto;

/**
 * dados enviados para a api na pesquisa de correspondencias
 * corresponde ao correspondenciadto da api
 *
 * @param marca marca do objeto procurado
 * @param cor cor do objeto procurado
 * @param tipo tipo do objeto procurado
 * @param localRecolhaId local de trabalho do funcionario
 */
public record CorrespondenciaRequest(
        String marca,
        String cor,
        String tipo,
        Long localRecolhaId) {
}
