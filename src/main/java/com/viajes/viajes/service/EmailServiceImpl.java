package com.viajes.viajes.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private final JavaMailSender mailSender;

    @Value("${app.mail.from:${MAIL_FROM:ellocodavid981@gmail.com}}")
    private String fromEmail;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendRegistrationEmail(String toEmail, String name) {
        System.out.println("=================================================");
        System.out.println("ENVIANDO CORREO DE REGISTRO:");
        System.out.println("Para: " + toEmail);
        System.out.println("Nombre: " + name);
        System.out.println("Mensaje: ¡Bienvenido a bordo de la expedición El Loco David!");
        System.out.println("=================================================");

        String subject = "¡Bienvenido a Bordo! - Confirmación de Registro";
        String body = "Hola " + name + ",\n\nTe damos la bienvenida oficial a la expedición El Loco David. Tu registro ha sido completado con éxito.\n\n¡Buen viaje!";
        sendEmail(toEmail, subject, body, "registro");
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String code) {
        System.out.println("=================================================");
        System.out.println("ENVIANDO CORREO DE RESTABLECIMIENTO:");
        System.out.println("Para: " + toEmail);
        System.out.println("Código de Confirmación: " + code);
        System.out.println("=================================================");

        String subject = "Restablecer Contraseña - Código de Confirmación";
        String body = "Hola,\n\nHas solicitado restablecer tu contraseña. Tu código de confirmación es:\n\n" + code + "\n\nEste código es válido por 15 minutos.\n\nSi no solicitaste este cambio, puedes ignorar este correo.";
        sendEmail(toEmail, subject, body, "restablecimiento");
    }

    /**
     * Envía un correo en texto plano mediante el servidor SMTP configurado (Brevo)
     * sin propagar excepciones para no interrumpir los flujos de usuario.
     */
    private void sendEmail(String toEmail, String subject, String body, String tipoCorreo) {
        if (mailPassword == null || mailPassword.isBlank()) {
            log.warn("BREVO_SMTP_KEY no configurada; se omitió el envío SMTP del correo de {} a {}", tipoCorreo, toEmail);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            if (fromEmail != null && !fromEmail.isBlank()) {
                message.setFrom(fromEmail);
            }
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Correo de {} enviado con éxito a {}", tipoCorreo, toEmail);
        } catch (Exception e) {
            log.error("No se pudo enviar el correo de {} a {} por SMTP (se imprimió en consola): {}", tipoCorreo, toEmail, e.getMessage());
        }
    }
}
