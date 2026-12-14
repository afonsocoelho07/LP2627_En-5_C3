package com.upt.lp.perdidosachadosclient.util;

/**
 * tipos de utilizador usados no projeto
 * internamente usa os valores da componente 2
 * na interface mostra administrador funcionario e cliente
 */
public final class Perfis {

    /** tipo do administrador na api */
    public static final String ADMIN = "Admin";

    /** tipo do funcionario na api */
    public static final String FUNCIONARIO = "Funcionario";

    /** tipo do cliente na api */
    public static final String CLIENTE = "Cliente";

    /**
     * classe apenas com metodos estaticos
     */
    private Perfis() {
    }

    /**
     * devolve o tipo da api escrito como no projeto
     * a api compara os tipos sem distinguir maiusculas
     *
     * @param tipo tipo recebido
     * @return admin funcionario cliente ou null se o tipo for desconhecido
     */
    public static String normalizar(String tipo) {

        if (tipo == null) {
            return null;
        }

        if (ADMIN.equalsIgnoreCase(tipo)) {
            return ADMIN;
        }

        if (FUNCIONARIO.equalsIgnoreCase(tipo)) {
            return FUNCIONARIO;
        }

        if (CLIENTE.equalsIgnoreCase(tipo)) {
            return CLIENTE;
        }

        // qualquer outro tipo e desconhecido
        return null;
    }

    /**
     * nome do tipo mostrado na interface
     *
     * @param tipo tipo da api
     * @return nome a mostrar ao utilizador
     */
    public static String nomeApresentado(String tipo) {

        if (ADMIN.equals(tipo)) {
            return "Administrador";
        }

        if (FUNCIONARIO.equals(tipo)) {
            return "Funcionário";
        }

        if (CLIENTE.equals(tipo)) {
            return "Cliente";
        }

        return "Desconhecido";
    }
}
