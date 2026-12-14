package com.upt.lp.perdidosachadosclient.session;

public class Sessao {

    private static Long utilizadorId;
    private static String nome;
    private static String perfil;

    public static void iniciar(Long id, String nomeUtilizador,
            String perfilUtilizador) {

        utilizadorId = id;
        nome = nomeUtilizador;
        perfil = perfilUtilizador;
    }

    public static Long getUtilizadorId() {
        return utilizadorId;
    }

    public static String getNome() {
        return nome;
    }

    public static String getPerfil() {
        return perfil;
    }

    public static boolean estaAtiva() {
        return utilizadorId != null;
    }

    public static void terminar() {
        utilizadorId = null;
        nome = null;
        perfil = null;
    }
}