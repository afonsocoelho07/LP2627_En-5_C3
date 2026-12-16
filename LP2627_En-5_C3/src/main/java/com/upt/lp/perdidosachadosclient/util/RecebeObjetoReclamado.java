package com.upt.lp.perdidosachadosclient.util;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;

/**
 * ponto de integracao com as reclamacoes do diogo cardoso
 * o controller da pagina de nova reclamacao deve implementar esta interface
 * assim recebe o objeto escolhido nos objetos disponiveis
 * o id do objeto corresponde ao campo objetoid da reclamacao na api
 */
public interface RecebeObjetoReclamado {

    /**
     * recebe o objeto que o cliente quer reclamar
     *
     * @param objeto objeto selecionado na tabela
     */
    void definirObjetoReclamado(ObjetoDTO objeto);
}
