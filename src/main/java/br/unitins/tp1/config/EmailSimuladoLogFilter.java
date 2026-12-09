package br.unitins.tp1.config;

import java.util.logging.Filter;
import java.util.logging.LogRecord;

import io.quarkus.logging.LoggingFilter;

/**
 * Em dev o "mock mailer" escreve o e-mail inteiro no log, inclusive o codigo de
 * recuperacao de senha. O console mostra o e-mail (faz o papel da caixa de entrada),
 * mas este filtro impede que ele seja gravado no arquivo de log.
 */
@LoggingFilter(name = "sem-email-simulado")
public final class EmailSimuladoLogFilter implements Filter {

    @Override
    public boolean isLoggable(LogRecord record) {
        return !"quarkus-mailer".equals(record.getLoggerName());
    }
}
