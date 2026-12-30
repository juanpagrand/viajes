package com.viajes.viajes.service;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private final JavaMailSender mailSender;
    private final RestClient restClient;

    @Value("${brevo.api.key:}")
    private String brevoApiKey;

    @Value("${brevo.api.url:https://api.brevo.com/v3/smtp/email}")
    private String brevoApiUrl;

    @Value("${app.mail.from:${MAIL_FROM:ellocodavid981@gmail.com}}")
    private String fromEmail;

    @Value("${app.mail.from-name:${MAIL_FROM_NAME:El Loco David}}")
    private String fromName;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Autowired
    public EmailServiceImpl(JavaMailSender mailSender, RestClient.Builder restClientBuilder) {
        this(mailSender, restClientBuilder.build());
    }

    EmailServiceImpl(JavaMailSender mailSender, RestClient restClient) {
        this.mailSender = mailSender;
        this.restClient = restClient;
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
     * Prioriza la API HTTP v3 de Brevo (puerto 443, compatible con Railway/cloud)
     * y usa SMTP como respaldo cuando no hay BREVO_API_KEY configurada.
     */
    private void sendEmail(String toEmail, String subject, String body, String tipoCorreo) {
        if (brevoApiKey != null && !brevoApiKey.isBlank()) {
            sendViaBrevoApi(toEmail, subject, body, tipoCorreo);
            return;
        }

        if (mailPassword != null && !mailPassword.isBlank()) {
            sendViaSmtp(toEmail, subject, body, tipoCorreo);
            return;
        }

        log.warn("Ni BREVO_API_KEY ni BREVO_SMTP_KEY están configuradas; se omitió el envío del correo de {} a {}", tipoCorreo, toEmail);
    }

    private void sendViaBrevoApi(String toEmail, String subject, String body, String tipoCorreo) {
        try {
            Map<String, Object> payload = Map.of(
                    "sender", Map.of("name", fromName, "email", fromEmail),
                    "to", List.of(Map.of("email", toEmail)),
                    "subject", subject,
                    "textContent", body
            );

            restClient.post()
                    .uri(brevoApiUrl)
                    .header("api-key", brevoApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Correo de {} enviado con éxito vía Brevo API a {}", tipoCorreo, toEmail);
        } catch (Exception e) {
            log.error("No se pudo enviar el correo de {} a {} vía Brevo API (se imprimió en consola): {}", tipoCorreo, toEmail, e.getMessage());
        }
    }

    private void sendViaSmtp(String toEmail, String subject, String body, String tipoCorreo) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            if (fromEmail != null && !fromEmail.isBlank()) {
                message.setFrom(fromEmail);
            }
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Correo de {} enviado con éxito vía SMTP a {}", tipoCorreo, toEmail);
        } catch (Exception e) {
            log.error("No se pudo enviar el correo de {} a {} por SMTP (se imprimió en consola): {}", tipoCorreo, toEmail, e.getMessage());
        }
    }
}
