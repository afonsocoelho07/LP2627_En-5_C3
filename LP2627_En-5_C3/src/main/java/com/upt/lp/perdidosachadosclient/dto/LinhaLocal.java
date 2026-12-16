package com.upt.lp.perdidosachadosclient.dto;

/**
 * Representa uma linha da TreeTableView na pagina Gestao de locais.
 * Pode corresponder a um Edificio, a um Armazem ou a uma Prateleira.
 *
 * @param nomeOuCodigo nome do edificio/armazem ou codigo da prateleira
 * @param id identificador do registo
 * @param tipo Edificio, Armazem ou Prateleira
 * @param associadoA nome da entidade pai ou traco
 * @param numArmazens numero de armazens (apenas para edificios)
 * @param numPrateleiras numero de prateleiras (apenas para armazens)
 * @param lotacao lotacao maxima (apenas para prateleiras)
 * @param armazem referencia ao ArmazemDTO quando a linha e um armazem
 */
public record LinhaLocal(
        String nomeOuCodigo,
        String id,
        String tipo,
        String associadoA,
        String numArmazens,
        String numPrateleiras,
        String lotacao,
        ArmazemDTO armazem) {

    /** Traco usado quando uma coluna nao se aplica ao nivel da arvore. */
    private static final String TRACO = "—";

    /**
     * Cria uma linha para um edificio.
     *
     * @param local dados do edificio
     * @param totalArmazens numero de armazens associados
     * @return linha formatada para a TreeTableView
     */
    public static LinhaLocal deEdificio(LocalResumoDTO local, int totalArmazens) {
        return new LinhaLocal(
                "▤  " + local.nomeEdificio(),
                String.valueOf(local.id()),
                "Edifício",
                TRACO,
                String.valueOf(totalArmazens),
                TRACO,
                TRACO,
                null);
    }

    /**
     * Cria uma linha para um armazem.
     *
     * @param armazem dados do armazem
     * @param nomeEdificio nome do edificio associado
     * @param totalPrateleiras numero de prateleiras associadas
     * @return linha formatada para a TreeTableView
     */
    public static LinhaLocal deArmazem(
            ArmazemDTO armazem,
            String nomeEdificio,
            int totalPrateleiras) {
        return new LinhaLocal(
                "◇  " + armazem.nomeArmazem(),
                String.valueOf(armazem.id()),
                "Armazém",
                nomeEdificio,
                TRACO,
                String.valueOf(totalPrateleiras),
                TRACO,
                armazem);
    }

    /**
     * Cria uma linha para uma prateleira.
     *
     * @param prateleira dados da prateleira
     * @param nomeArmazem nome do armazem associado
     * @return linha formatada para a TreeTableView
     */
    public static LinhaLocal dePrateleira(
            PrateleiraDTO prateleira,
            String nomeArmazem) {
        String lotacaoTexto = prateleira.lotacaoPrateleira() == null
                ? TRACO
                : String.valueOf(prateleira.lotacaoPrateleira());

        return new LinhaLocal(
                "▥  " + prateleira.codigoPrateleira(),
                String.valueOf(prateleira.id()),
                "Prateleira",
                nomeArmazem,
                TRACO,
                TRACO,
                lotacaoTexto,
                null);
    }

    /**
     * Indica se esta linha representa um armazem.
     *
     * @return verdadeiro quando a linha e um armazem
     */
    public boolean isArmazem() {
        return armazem != null;
    }
}
