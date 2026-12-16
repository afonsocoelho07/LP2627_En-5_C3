package com.upt.lp.perdidosachadosclient.session;

import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.util.Perfis;

/**
 * guarda os dados do utilizador autenticado
 * o perfil fica guardado com o tipo da api admin funcionario ou cliente
 */
public final class Sessao {

    /** identificador do utilizador autenticado */
    private static Long utilizadorId;

    /** nome do utilizador autenticado */
    private static String nome;

    /** tipo do utilizador na api */
    private static String perfil;

    /** identificador do local de trabalho do funcionario */
    private static Long localTrabalhoId;

    /** nome do local de trabalho do funcionario */
    private static String nomeLocalTrabalho;

    /**
     * classe apenas com metodos estaticos
     */
    private Sessao() {
    }

    /**
     * inicia a sessao com os dados do utilizador
     * nao guarda local de trabalho
     *
     * @param id identificador do utilizador
     * @param nomeUtilizador nome do utilizador
     * @param perfilUtilizador tipo do utilizador na api
     * @throws IllegalArgumentException quando falta o id ou o tipo e desconhecido
     */
    public static void iniciar(Long id, String nomeUtilizador,
            String perfilUtilizador) {

        String tipo = Perfis.normalizar(perfilUtilizador);

        if (id == null) {
            throw new IllegalArgumentException(
                    "O utilizador tem de possuir um ID.");
        }

        // so sao aceites os tipos admin funcionario e cliente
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
     * guarda tambem o local de trabalho do funcionario
     *
     * @param utilizador dados do utilizador devolvidos pela api
     * @throws IllegalArgumentException quando os dados sao invalidos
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
     *
     * @param perfilApi tipo do utilizador na api
     * @return administrador funcionario cliente ou null se for desconhecido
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
     *
     * @param perfilInterface nome apresentado na interface
     * @return admin funcionario ou cliente
     * @throws IllegalArgumentException quando o perfil e desconhecido
     */
    public static String tipoParaApi(String perfilInterface) {

        String tipo = Perfis.doNomeApresentado(perfilInterface);

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "Perfil de utilizador não suportado.");
        }

        return tipo;
    }

    /**
     * devolve o identificador do utilizador
     *
     * @return id do utilizador ou null sem sessao
     */
    public static Long getUtilizadorId() {
        return utilizadorId;
    }

    /**
     * devolve o nome do utilizador
     *
     * @return nome do utilizador ou null sem sessao
     */
    public static String getNome() {
        return nome;
    }

    /**
     * devolve o tipo do utilizador na api
     *
     * @return admin funcionario cliente ou null sem sessao
     */
    public static String getPerfil() {
        return perfil;
    }

    /**
     * devolve o nome do perfil apresentado na interface
     *
     * @return administrador funcionario cliente ou null sem sessao
     */
    public static String getPerfilApresentado() {
        return normalizarPerfil(perfil);
    }

    /**
     * devolve o identificador do local de trabalho
     *
     * @return id do local ou null quando nao existe
     */
    public static Long getLocalTrabalhoId() {
        return localTrabalhoId;
    }

    /**
     * devolve o nome do local de trabalho
     *
     * @return nome do local ou null quando nao existe
     */
    public static String getNomeLocalTrabalho() {
        return nomeLocalTrabalho;
    }

    /**
     * verifica se existe uma sessao ativa
     *
     * @return verdadeiro se existir um utilizador autenticado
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
