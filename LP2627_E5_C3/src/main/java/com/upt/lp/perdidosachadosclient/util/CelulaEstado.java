package com.upt.lp.perdidosachadosclient.util;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;

import javafx.scene.control.Label;
import javafx.scene.control.TableCell;

/**
 * celula da coluna estado das tabelas de objetos
 * mostra o estado numa etiqueta colorida como nas imagens
 * as cores servem apenas para leitura e nao mudam regras
 */
public class CelulaEstado extends TableCell<ObjetoDTO, String> {

    /**
     * atualiza a celula com o estado do objeto
     *
     * @param estado estado do objeto
     * @param vazia verdadeiro quando a linha nao tem objeto
     */
    @Override
    protected void updateItem(String estado, boolean vazia) {

        super.updateItem(estado, vazia);

        // linha vazia nao mostra nada
        if (vazia || estado == null) {
            setGraphic(null);
            setText(null);
            return;
        }

        Label etiqueta = new Label(estado);
        etiqueta.getStyleClass().addAll("estado", classeCor(estado));

        setText(null);
        setGraphic(etiqueta);
    }

    /**
     * escolhe a cor da etiqueta conforme o estado
     *
     * @param estado estado do objeto
     * @return classe css da cor
     */
    private static String classeCor(String estado) {

        // estados em armazem ou processo terminado
        if (estado.equals("Em Armazém") || estado.equals("Concluído")) {
            return "estado-verde";
        }

        // objeto ainda perdido
        if (estado.equals("Perdido")) {
            return "estado-laranja";
        }

        // objetos expirados ou com destino final
        if (estado.equals("Expirado (No Armazém)")
                || estado.equals("Doado/Eliminado")) {
            return "estado-alerta";
        }

        // restantes estados
        return "estado-neutro";
    }
}
