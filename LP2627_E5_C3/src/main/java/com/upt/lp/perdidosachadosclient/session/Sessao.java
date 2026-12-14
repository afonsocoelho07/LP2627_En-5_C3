package com.upt.lp.perdidosachadosclient.session;

import com.upt.lp.perdidosachadosclient.util.Perfis;

/**
 * guarda os dados do utilizador que iniciou sessao
 * os dados ficam disponiveis para todas as paginas
 * o perfil e guardado com o tipo da api admin funcionario ou cliente
 */
public class Sessao {

    /** identificador do utilizador autenticado */
    private static Long utilizadorId;

    /** nome do utilizador autenticado */
    private static String nome;

    /** tipo do utilizador na api admin funcionario ou cliente */
    private static String perfil;

    /**
     * inicia a sessao com os dados do utilizador
     * um tipo desconhecido nao e aceite
     *
     * @param id identificador do utilizador
     * @param nomeUtilizador nome do utilizador
     * @param perfilUtilizador tipo do utilizador devolvido pela api
     * @throws IllegalArgumentException quando o tipo e desconhecido
     */
    public static void iniciar(Long id, String nomeUtilizador,
            String perfilUtilizador) {

        // aceita apenas admin funcionario e cliente
        String tipo = Perfis.normalizar(perfilUtilizador);

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "Tipo de utilizador desconhecido: " + perfilUtilizador);
        }

        // guarda os dados recebidos
        utilizadorId = id;
        nome = nomeUtilizador;
        perfil = tipo;
    }

    /**
     * devolve o identificador do utilizador
     *
     * @return identificador do utilizador
     */
    public static Long getUtilizadorId() {
        return utilizadorId;
    }

    /**
     * devolve o nome do utilizador
     *
     * @return nome do utilizador
     */
    public static String getNome() {
        return nome;
    }

    /**
     * devolve o tipo do utilizador na api
     *
     * @return admin funcionario ou cliente
     */
    public static String getPerfil() {
        return perfil;
    }

    /**
     * indica se existe uma sessao iniciada
     *
     * @return verdadeiro se existir um utilizador autenticado
     */
    public static boolean estaAtiva() {
        return utilizadorId != null;
    }

    /**
     * termina a sessao e apaga os dados do utilizador
     */
    public static void terminar() {

        // limpa os dados guardados
        utilizadorId = null;
        nome = null;
        perfil = null;
    }
}
