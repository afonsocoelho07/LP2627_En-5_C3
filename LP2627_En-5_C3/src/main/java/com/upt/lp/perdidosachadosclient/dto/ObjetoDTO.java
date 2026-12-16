package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * dados de um objeto recebidos da api
 * os campos tem os mesmos nomes do json devolvido pela api
 * campos desconhecidos sao ignorados pelo jackson
 *
 * @param id identificador do objeto
 * @param dataHoraPerda data e hora da perda em formato iso
 * @param marca marca do objeto
 * @param tipo tipo do objeto
 * @param cor cor do objeto
 * @param estado estado atual do objeto
 * @param utilizadorId utilizador que registou o objeto
 * @param prateleiraId prateleira onde o objeto esta guardado
 * @param objetoAssociadoId objeto associado a este objeto
 * @param localRecolhaId edificio onde o objeto esta ou foi recolhido
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ObjetoDTO(
        Long id,
        String dataHoraPerda,
        String marca,
        String tipo,
        String cor,
        String estado,
        Long utilizadorId,
        Long prateleiraId,
        Long objetoAssociadoId,
        Long localRecolhaId) {

    /**
     * texto usado nas listas de selecao
     * mostra o id a marca o tipo e a cor
     *
     * @return descricao curta do objeto
     */
    public String descricao() {
        return id + " — " + marca + " · " + tipo + " · " + cor;
    }
}
