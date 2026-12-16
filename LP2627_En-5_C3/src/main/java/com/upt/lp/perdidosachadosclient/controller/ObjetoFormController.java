package com.upt.lp.perdidosachadosclient.controller;

import java.time.LocalDateTime;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.dto.ObjetoRequest;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Datas;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * controller do formulario de objetos
 * o mesmo formulario serve para registar e editar
 * funcionario regista encontrados e edita objetos
 * cliente regista e edita objetos perdidos
 */
public class ObjetoFormController {

    /** modos de funcionamento do formulario */
    private enum Modo { /** modo de registo de um objeto encontrado */ REGISTAR_ENCONTRADO, /** modo de registo de um objeto perdido */ REGISTAR_PERDIDO, /** modo de edicao de um objeto */ EDITAR }

    /** titulo da pagina */
    @FXML private Label titulo;

    /** subtitulo da pagina */
    @FXML private Label subtitulo;

    /** titulo do cartao do formulario */
    @FXML private Label tituloCartao;

    /** campo da data e hora */
    @FXML private TextField campoData;

    /** campo da marca */
    @FXML private TextField campoMarca;

    /** campo do tipo */
    @FXML private TextField campoTipo;

    /** campo da cor */
    @FXML private TextField campoCor;

    /** etiqueta do campo extra que muda conforme o modo */
    @FXML private Label etiquetaExtra;

    /** campo so de leitura com o utilizador ou o estado */
    @FXML private TextField campoExtra;

    /** caixa de informacao */
    @FXML private Label info;

    /** botao guardar */
    @FXML private Button botaoGuardar;

    /** botao cancelar */
    @FXML private Button botaoCancelar;

    /** servico dos pedidos de objetos */
    private final ObjetoService objetoService = new ObjetoService();

    /** modo atual do formulario */
    private Modo modo;

    /** id do objeto em edicao */
    private Long objetoId;

    /** pagina aberta depois de guardar ou cancelar */
    private String paginaRetorno;

    /**
     * prepara o formulario para o funcionario registar um encontrado
     *
     * @param paginaRetorno pagina a abrir no fim
     */
    public void prepararRegistoEncontrado(String paginaRetorno) {

        this.modo = Modo.REGISTAR_ENCONTRADO;
        this.paginaRetorno = paginaRetorno;

        // textos do modo registar encontrado
        titulo.setText("Registar objeto encontrado");
        subtitulo.setText("Registe os dados do objeto encontrado.");
        tituloCartao.setText("Dados do objeto");
        etiquetaExtra.setText("Funcionário");
        campoExtra.setText(Sessao.getUtilizadorId() + " — " + Sessao.getNome());
        botaoGuardar.setText("Registar objeto");
        info.setText("A confirmar o local de trabalho do funcionário...");

        // sugere a data e hora atuais
        campoData.setText(Datas.agoraInterface());

        // a api so regista encontrados de funcionarios com local de trabalho
        // o botao fica desativado ate o local ser confirmado
        botaoGuardar.setDisable(true);

        Long funcionarioId = Sessao.getUtilizadorId();

        TarefaApi.executar("confirmar-local-trabalho",
                () -> objetoService.obterLocalTrabalho(funcionarioId),
                local -> {
                    if (local.localTrabalhoId() == null) {
                        // sem local de trabalho o registo nao e permitido
                        info.setText("O funcionário não tem local de trabalho "
                                + "atribuído. Contacte o administrador.");
                        return;
                    }

                    info.setText("A localização de armazenamento e o estado "
                            + "são atribuídos automaticamente pela API.");
                    botaoGuardar.setDisable(false);
                },
                erro -> {
                    // a api volta a validar o local ao registar
                    botaoGuardar.setDisable(false);
                    Alertas.erro("Não foi possível confirmar o local de trabalho", erro);
                });
    }

    /**
     * prepara o formulario para o cliente registar um perdido
     *
     * @param paginaRetorno pagina a abrir no fim
     */
    public void prepararRegistoPerdido(String paginaRetorno) {

        this.modo = Modo.REGISTAR_PERDIDO;
        this.paginaRetorno = paginaRetorno;

        // textos do modo registar perdido
        titulo.setText("Registar objeto perdido");
        subtitulo.setText("Indique as características do objeto que perdeu.");
        tituloCartao.setText("Dados do objeto");
        etiquetaExtra.setText("Utilizador");
        campoExtra.setText(Sessao.getUtilizadorId() + " — " + Sessao.getNome());
        esconderInfo();
        botaoGuardar.setText("Registar objeto perdido");

        // sugere a data e hora atuais
        campoData.setText(Datas.agoraInterface());
    }

    /**
     * prepara o formulario para editar um objeto
     *
     * @param objeto objeto selecionado na tabela
     * @param tituloPagina titulo a mostrar
     * @param subtituloPagina subtitulo a mostrar
     * @param paginaRetorno pagina a abrir no fim
     */
    public void prepararEdicao(ObjetoDTO objeto, String tituloPagina,
            String subtituloPagina, String paginaRetorno) {

        this.modo = Modo.EDITAR;
        this.objetoId = objeto.id();
        this.paginaRetorno = paginaRetorno;

        // preenche os campos com os dados atuais
        titulo.setText(tituloPagina);
        subtitulo.setText(subtituloPagina);
        tituloCartao.setText("Objeto " + objeto.id());
        campoData.setText(Datas.paraInterface(objeto.dataHoraPerda()));
        campoMarca.setText(objeto.marca());
        campoTipo.setText(objeto.tipo());
        campoCor.setText(objeto.cor());
        etiquetaExtra.setText("Estado");
        campoExtra.setText(objeto.estado());
        esconderInfo();
        botaoGuardar.setText("Guardar alterações");
    }

    /**
     * chamado ao carregar em guardar
     * valida os dados e envia o pedido a api numa task
     */
    @FXML
    private void onGuardar() {

        // valida o formato da data
        LocalDateTime data = Datas.lerInterface(campoData.getText());

        if (data == null) {
            Alertas.erro("Data inválida",
                    "Indique a data e a hora no formato dd/MM/aaaa HH:mm.");
            campoData.requestFocus();
            return;
        }

        // a data nao pode ser futura tal como na api
        if (data.isAfter(LocalDateTime.now())) {
            Alertas.erro("Data inválida",
                    "A data não pode ser superior à atual.");
            campoData.requestFocus();
            return;
        }

        String marca = campoMarca.getText().strip();
        String tipo = campoTipo.getText().strip();
        String cor = campoCor.getText().strip();

        // marca tipo e cor sao obrigatorios
        if (marca.isEmpty() || tipo.isEmpty() || cor.isEmpty()) {
            Alertas.erro("Dados em falta",
                    "Preencha a marca, o tipo e a cor.");
            return;
        }

        // no registo envia o utilizador da sessao
        // na edicao a api so altera data marca tipo e cor
        Long utilizadorId = (modo == Modo.EDITAR)
                ? null : Sessao.getUtilizadorId();

        ObjetoRequest pedido = new ObjetoRequest(
                Datas.paraApi(data), marca, tipo, cor, utilizadorId, null);

        // copias usadas dentro da task
        Long id = objetoId;
        Modo modoAtual = modo;

        // evita cliques repetidos enquanto espera
        botaoGuardar.setDisable(true);
        botaoCancelar.setDisable(true);

        TarefaApi.executar("guardar-objeto",
                () -> switch (modoAtual) {
                    case REGISTAR_ENCONTRADO -> objetoService.registarEncontrado(pedido);
                    case REGISTAR_PERDIDO -> objetoService.registarPerdido(pedido);
                    case EDITAR -> objetoService.atualizar(id, pedido);
                },
                guardado -> {
                    // mostra o id e o estado devolvidos pela api
                    Alertas.info("Operação concluída",
                            "Objeto " + guardado.id() + " guardado com o estado: "
                            + guardado.estado());
                    voltar();
                },
                erro -> {
                    // o formulario fica aberto para corrigir os dados
                    botaoGuardar.setDisable(false);
                    botaoCancelar.setDisable(false);
                    Alertas.erro("Não foi possível guardar o objeto", erro);
                });
    }

    /**
     * chamado ao carregar em cancelar
     */
    @FXML
    private void onCancelar() {
        voltar();
    }

    /**
     * volta a pagina anterior que recarrega a tabela
     */
    private void voltar() {
        try {
            Navegacao.carregarConteudo(paginaRetorno);
        } catch (Exception e) {
            Alertas.erro("Não foi possível voltar à página anterior", e);
        }
    }

    /**
     * esconde a caixa de informacao
     */
    private void esconderInfo() {
        info.setVisible(false);
        info.setManaged(false);
    }
}
