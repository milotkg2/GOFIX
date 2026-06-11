package com.gofix.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public MailService(
            JavaMailSender mailSender,
            @Value("${gofix.mail.from:noreply@gofix.cl}") String fromAddress
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendPasswordResetEmail(String to, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject("GOFIX - Recuperación de contraseña");
        message.setText(
                "Hola,\n\n" +
                "Recibimos una solicitud para restablecer tu contraseña en GOFIX.\n" +
                "Usa el siguiente enlace (válido por 1 hora):\n\n" +
                resetLink + "\n\n" +
                "Si no solicitaste este cambio, ignora este correo.\n\n" +
                "GOFIX - Reparamos, conectamos y solucionamos."
        );

        try {
            mailSender.send(message);
        } catch (Exception ex) {
            log.warn("No se pudo enviar el correo a {}. Enlace: {}", to, resetLink);
        }
    }
}
