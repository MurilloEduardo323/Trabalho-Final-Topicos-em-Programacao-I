package br.unitins.tp1.resource;

/**
 * Prepara valores digitados pelo usuario antes de ir para o log.
 * Remove quebras de linha (evita que alguem "forje" linhas falsas no log)
 * e limita o tamanho do texto.
 */
final class LogUtil {

    private static final int TAMANHO_MAXIMO = 80;

    private LogUtil() {
    }

    static String limpar(Object valor) {
        if (valor == null) {
            return null;
        }
        String texto = valor.toString().replaceAll("[\\r\\n\\t]", "_");
        return texto.length() > TAMANHO_MAXIMO ? texto.substring(0, TAMANHO_MAXIMO) + "..." : texto;
    }
}
