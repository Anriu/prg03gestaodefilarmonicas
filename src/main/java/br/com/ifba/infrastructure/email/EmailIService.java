package br.com.ifba.infrastructure.email;

/**
 * Interface de contrato para o envio de e-mails do sistema.
 *
 * @author anriu
 */
public interface EmailIService {

    /**
     * Envia um e-mail sem travar a requisição (o envio acontece em segundo plano).
     * Se o envio não estiver configurado, só registra um aviso no log.
     *
     * @param para endereço de destino.
     * @param assunto assunto do e-mail.
     * @param texto corpo em texto simples.
     */
    void enviar(String para, String assunto, String texto);
}
