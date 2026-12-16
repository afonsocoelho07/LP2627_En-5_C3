package com.upt.lp.perdidosachadosclient.util;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

import javafx.concurrent.Task;

/**
 * executa pedidos a api numa task em segundo plano
 * assim a janela nao fica bloqueada enquanto espera pela resposta
 * segue o exemplo do guiao da professora
 */
public class TarefaApi {

    /**
     * cria uma task e executa o pedido numa thread separada
     * os metodos de sucesso e de erro correm na thread do javafx
     * por isso podem alterar a interface
     *
     * @param <T> tipo do resultado do pedido
     * @param nome nome da thread
     * @param pedido codigo que faz o pedido a api
     * @param aoTerminar codigo executado quando o pedido corre bem
     * @param aoFalhar codigo executado quando o pedido falha
     */
    public static <T> void executar(String nome,
            Callable<T> pedido,
            Consumer<T> aoTerminar,
            Consumer<Throwable> aoFalhar) {

        // cria a task que vai fazer o pedido
        Task<T> task = new Task<>() {

            /**
             * codigo executado em segundo plano
             *
             * @return resultado do pedido
             * @throws Exception quando o pedido falha
             */
            @Override
            protected T call() throws Exception {
                return pedido.call();
            }
        };

        // quando termina bem entrega o resultado
        task.setOnSucceeded(event -> aoTerminar.accept(task.getValue()));

        // quando falha entrega o erro
        task.setOnFailed(event -> aoFalhar.accept(task.getException()));

        // cria a thread e marca como daemon para fechar com a aplicacao
        Thread thread = new Thread(task, nome);
        thread.setDaemon(true);
        thread.start();
    }
}
