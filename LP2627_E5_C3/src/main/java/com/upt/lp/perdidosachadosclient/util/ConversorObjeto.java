package com.upt.lp.perdidosachadosclient.util;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;

import javafx.util.StringConverter;

/**
 * define o texto mostrado por cada objeto numa combobox
 */
public class ConversorObjeto extends StringConverter<ObjetoDTO> {

    /**
     * converte o objeto em texto
     *
     * @param objeto objeto a mostrar
     * @return descricao do objeto ou texto vazio
     */
    @Override
    public String toString(ObjetoDTO objeto) {
        return objeto == null ? "" : objeto.descricao();
    }

    /**
     * nao e usado porque as combobox nao sao editaveis
     *
     * @param texto texto escrito
     * @return sempre null
     */
    @Override
    public ObjetoDTO fromString(String texto) {
        return null;
    }
}
