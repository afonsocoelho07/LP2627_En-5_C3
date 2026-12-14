package com.upt.lp.perdidosachadosclient.dto;

import java.util.Locale;

/**
 * estatistica de entregas mostrada nos dashboards
 * a taxa vem do pedido de estatistica de entregas da api
 * o total vem da lista de todos os objetos
 *
 * @param total numero total de objetos registados
 * @param taxa percentagem de entregas calculada pela api
 */
public record EstatisticaEntregas(int total, double taxa) {

    /** idioma usado para mostrar a virgula decimal */
    private static final Locale PT = Locale.of("pt", "PT");

    /**
     * numero de objetos contabilizados nas entregas
     * a api so devolve a percentagem por isso o valor e obtido da taxa
     *
     * @return numero de objetos contabilizados
     */
    public long contabilizados() {
        return Math.round(taxa * total / 100.0);
    }

    /**
     * numero de objetos ainda nao contabilizados
     *
     * @return total menos contabilizados
     */
    public long restantes() {
        return total - contabilizados();
    }

    /**
     * percentagem com uma casa decimal por exemplo 16 virgula 7
     *
     * @return percentagem formatada
     */
    public String taxaFormatada() {
        return String.format(PT, "%.1f%%", taxa);
    }
}
