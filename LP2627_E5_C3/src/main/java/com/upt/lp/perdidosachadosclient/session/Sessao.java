package com.upt.lp.perdidosachadosclient.session;

import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;

/**
  guarda os dados do utilizador autenticado durante a utilização da aplicação
 */
public final class Sessao {

    private static Long utilizadorId;
    private static String nome;
    private static String perfil;
    private static Long localTrabalhoId;
    private static String nomeLocalTrabalho;

    private Sessao() {
    }

    /**
      inicia a sessão com os dados do utilizador
     */
    public static void iniciar(Long id, String nomeUtilizador, String perfilUtilizador) {
        if (id == null) {
            throw new IllegalArgumentException("O utilizador autenticado tem de possuir um ID.");
        }
        utilizadorId = id;
        nome = nomeUtilizador;
        perfil = normalizarPerfil(perfilUtilizador);
        localTrabalhoId = null;
        nomeLocalTrabalho = null;
    }

    /**
      inicia a sessão com os dados do utilizador
     */
    public static void iniciar(UtilizadorDTO utilizador) {
        if (utilizador == null || utilizador.id() == null) {
            throw new IllegalArgumentException("A resposta de autenticação não identifica um utilizador.");
        }
        utilizadorId = utilizador.id();
        nome = utilizador.nomeUtilizador();
        perfil = normalizarPerfil(utilizador.tipoUtilizador());
        localTrabalhoId = utilizador.localTrabalhoId();
        nomeLocalTrabalho = utilizador.nomeLocalTrabalho();
    }

    /**
      normaliza o perfil recebido da api para utilização na interface
     */
    public static String normalizarPerfil(String perfilApi) {
        if (perfilApi == null) return null;
        String valor = perfilApi.trim();
        if (valor.equalsIgnoreCase("Admin") || valor.equalsIgnoreCase("Administrador")) {
            return "Administrador";
        }
        if (valor.equalsIgnoreCase("Funcionario") || valor.equalsIgnoreCase("Funcionário")) {
            return "Funcionário";
        }
        if (valor.equalsIgnoreCase("Cliente")) {
            return "Cliente";
        }
        return null;
    }

    /**
      converte o perfil da interface para o valor esperado pela api
     */
    public static String tipoParaApi(String perfilInterface) {
        String perfilNormalizado = normalizarPerfil(perfilInterface);
        if (perfilNormalizado == null) {
            throw new IllegalArgumentException("Perfil de utilizador não suportado.");
        }
        return switch (perfilNormalizado) {
            case "Administrador" -> "Administrador";
            case "Funcionário" -> "Funcionario";
            case "Cliente" -> "Cliente";
            default -> throw new IllegalArgumentException("Perfil de utilizador não suportado.");
        };
    }

    /**
      devolve o valor da propriedade indicada pelo nome do método
     */
    public static Long getUtilizadorId() { return utilizadorId; }
    /**
      devolve o valor da propriedade indicada pelo nome do método
     */
    public static String getNome() { return nome; }
    /**
      devolve o valor da propriedade indicada pelo nome do método
     */
    public static String getPerfil() { return perfil; }
    /**
      devolve o valor da propriedade indicada pelo nome do método
     */
    public static Long getLocalTrabalhoId() { return localTrabalhoId; }
    /**
      devolve o valor da propriedade indicada pelo nome do método
     */
    public static String getNomeLocalTrabalho() { return nomeLocalTrabalho; }
    /**
      verifica se existe uma sessão iniciada
     */
    public static boolean estaAtiva() { return utilizadorId != null; }

    /**
      termina a sessão e limpa os dados guardados
     */
    public static void terminar() {
        utilizadorId = null;
        nome = null;
        perfil = null;
        localTrabalhoId = null;
        nomeLocalTrabalho = null;
    }
}
