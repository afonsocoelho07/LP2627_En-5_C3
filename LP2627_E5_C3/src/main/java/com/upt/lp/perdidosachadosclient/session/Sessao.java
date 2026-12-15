package com.upt.lp.perdidosachadosclient.session;

import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.util.Perfis;

/**
 * guarda os dados do utilizador autenticado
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
     * inicia a sessao com os dados do utilizador
     */
    public static void iniciar(Long id, String nomeUtilizador,
            String perfilUtilizador) {

        String tipo = Perfis.normalizar(perfilUtilizador);

        if (id == null) {
            throw new IllegalArgumentException(
                    "O utilizador tem de possuir um ID.");
        }

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "Tipo de utilizador desconhecido.");
        }

        utilizadorId = id;
        nome = nomeUtilizador;
        perfil = tipo;
        localTrabalhoId = null;
        nomeLocalTrabalho = null;
    }

    /**
     * inicia a sessao com os dados devolvidos pela api
     */
    public static void iniciar(UtilizadorDTO utilizador) {

        if (utilizador == null || utilizador.id() == null) {
            throw new IllegalArgumentException(
                    "Resposta de autenticação inválida.");
        }

        iniciar(
                utilizador.id(),
                utilizador.nomeUtilizador(),
                utilizador.tipoUtilizador());

        localTrabalhoId = utilizador.localTrabalhoId();
        nomeLocalTrabalho = utilizador.nomeLocalTrabalho();
    }

    /**
     * devolve o nome do perfil apresentado na interface
     */
    public static String normalizarPerfil(String perfilApi) {

        String tipo = Perfis.normalizar(perfilApi);

        if (tipo == null) {
            return null;
        }

        return Perfis.nomeApresentado(tipo);
    }

    /**
     * converte o nome apresentado para o tipo usado na api
     */
    public static String tipoParaApi(String perfilInterface) {

        String tipo = Perfis.normalizar(perfilInterface);

        if (tipo != null) {
            return tipo;
        }

        if ("Administrador".equals(perfilInterface)) {
            return Perfis.ADMIN;
        }

        if ("Funcionário".equals(perfilInterface)) {
            return Perfis.FUNCIONARIO;
        }

        throw new IllegalArgumentException(
                "Perfil de utilizador não suportado.");
    }

    /**
     * devolve o identificador do utilizador
     */
    public static Long getUtilizadorId() {
        return utilizadorId;
    }

    /**
     * devolve o nome do utilizador
     */
    public static String getNome() {
        return nome;
    }

    /**
     * devolve o tipo do utilizador na api
     */
    public static String getPerfil() {
        return perfil;
    }

    /**
     * devolve o nome do perfil apresentado na interface
     */
    public static String getPerfilApresentado() {
        return normalizarPerfil(perfil);
    }

    /**
     * devolve o identificador do local de trabalho
     */
    public static Long getLocalTrabalhoId() {
        return localTrabalhoId;
    }

    /**
     * devolve o nome do local de trabalho
     */
    public static String getNomeLocalTrabalho() {
        return nomeLocalTrabalho;
    }

    /**
     * verifica se existe uma sessao ativa
     */
    public static boolean estaAtiva() {
        return utilizadorId != null && perfil != null;
    }

    /**
     * termina a sessao e limpa os dados
     */
    public static void terminar() {

        utilizadorId = null;
        nome = null;
        perfil = null;
        localTrabalhoId = null;
        nomeLocalTrabalho = null;
    }
}