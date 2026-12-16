package com.upt.lp.perdidosachadosclient.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * converte datas entre o formato da interface e o formato da api
 * na interface usa dia mes ano hora e minuto
 * na api usa o formato iso
 */
public class Datas {

    /** formato usado na interface por exemplo 14 12 2026 09 00 */
    private static final DateTimeFormatter FORMATO_INTERFACE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    /** formato iso enviado para a api */
    private static final DateTimeFormatter FORMATO_API =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss");

    /**
     * converte a data recebida da api para o formato da interface
     *
     * @param dataApi data em formato iso
     * @return data no formato da interface ou texto vazio
     */
    public static String paraInterface(String dataApi) {

        // sem data devolve texto vazio
        if (dataApi == null || dataApi.isBlank()) {
            return "";
        }

        try {
            return LocalDateTime.parse(dataApi).format(FORMATO_INTERFACE);
        } catch (DateTimeParseException e) {
            // se o formato for diferente mostra o texto original
            return dataApi;
        }
    }

    /**
     * le a data escrita pelo utilizador
     * o modo strict rejeita datas que nao existem como 31 de fevereiro
     *
     * @param texto data escrita na interface
     * @return data lida ou null quando o formato e invalido
     */
    public static LocalDateTime lerInterface(String texto) {
        try {
            return LocalDateTime.parse(texto.strip(), FORMATO_INTERFACE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * converte uma data para o formato da api
     *
     * @param data data a converter
     * @return data em formato iso
     */
    public static String paraApi(LocalDateTime data) {
        return data.format(FORMATO_API);
    }

    /**
     * devolve a data e hora atuais no formato da interface
     *
     * @return data e hora atuais
     */
    public static String agoraInterface() {
        return LocalDateTime.now().format(FORMATO_INTERFACE);
    }
}
