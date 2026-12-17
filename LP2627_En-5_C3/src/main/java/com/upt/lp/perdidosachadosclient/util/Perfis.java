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

        String valor = tipo.trim();

        if (ADMIN.equalsIgnoreCase(valor)
                || "Administrador".equalsIgnoreCase(valor)) {
            return ADMIN;
        }

        if (FUNCIONARIO.equalsIgnoreCase(valor)
                || "Funcionário".equalsIgnoreCase(valor)) {
            return FUNCIONARIO;
        }

        if (CLIENTE.equalsIgnoreCase(valor)) {
            return CLIENTE;
        }

        // qualquer outro tipo e desconhecido
        return null;
    }

    /**
     * converte o nome mostrado na interface no tipo da api
     * aceita tambem o proprio tipo da api
     *
     * @param nome nome apresentado ou tipo da api
     * @return admin funcionario cliente ou null se o nome for desconhecido
     */
    public static String doNomeApresentado(String nome) {

        // o valor ja e um tipo da api
        String tipo = normalizar(nome);

        if (tipo != null) {
            return tipo;
        }

        // procura o tipo cujo nome apresentado e igual
        for (String possivel : new String[] {ADMIN, FUNCIONARIO, CLIENTE}) {

            if (nomeApresentado(possivel).equals(nome)) {
                return possivel;
            }
        }

        return null;
    }

    /**
     * nome do tipo mostrado na interface
     *
     * @param tipo tipo da api
     * @return nome a mostrar ao utilizador
     */
    public static String nomeApresentado(String tipo) {

        String normalizado = normalizar(tipo);

        if (ADMIN.equals(normalizado)) {
            return "Administrador";
        }

        if (FUNCIONARIO.equals(normalizado)) {
            return "Funcionário";
        }

        if (CLIENTE.equals(normalizado)) {
            return "Cliente";
        }

        return "Desconhecido";
    }
}
