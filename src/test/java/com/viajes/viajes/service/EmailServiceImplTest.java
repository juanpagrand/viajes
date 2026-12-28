package com.viajes.viajes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.util.ReflectionTestUtils;

class EmailServiceImplTest {

    private final List<SimpleMailMessage> sentMessages = new ArrayList<>();
    private RuntimeException nextSendException;
    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        sentMessages.clear();
        nextSendException = null;

        JavaMailSenderImpl stubMailSender = new JavaMailSenderImpl() {
            @Override
            public void send(SimpleMailMessage simpleMessage) throws MailException {
                if (nextSendException != null) {
                    throw nextSendException;
                }
                sentMessages.add(simpleMessage);
            }
        };

        emailService = new EmailServiceImpl(stubMailSender);
        ReflectionTestUtils.setField(emailService, "fromEmail", "ellocodavid981@gmail.com");
        ReflectionTestUtils.setField(emailService, "mailPassword", "xsmtpsib-test-key");
    }

    @Test
    void sendRegistrationEmail_sendsExpectedMessageViaSmtp() {
        emailService.sendRegistrationEmail("viajero@example.com", "Juan");

        assertThat(sentMessages).hasSize(1);
        SimpleMailMessage sent = sentMessages.get(0);
        assertThat(sent.getFrom()).isEqualTo("ellocodavid981@gmail.com");
        assertThat(sent.getTo()).containsExactly("viajero@example.com");
        assertThat(sent.getSubject()).isEqualTo("¡Bienvenido a Bordo! - Confirmación de Registro");
        assertThat(sent.getText()).contains("Hola Juan");
    }

    @Test
    void sendPasswordResetEmail_includesCodeAndRecipient() {
        emailService.sendPasswordResetEmail("viajero@example.com", "123456");

        assertThat(sentMessages).hasSize(1);
        SimpleMailMessage sent = sentMessages.get(0);
        assertThat(sent.getFrom()).isEqualTo("ellocodavid981@gmail.com");
        assertThat(sent.getTo()).containsExactly("viajero@example.com");
        assertThat(sent.getSubject()).isEqualTo("Restablecer Contraseña - Código de Confirmación");
        assertThat(sent.getText()).contains("123456");
    }

    @Test
    void sendEmail_skipsSmtpWhenPasswordIsMissing() {
        ReflectionTestUtils.setField(emailService, "mailPassword", "");

        assertThatCode(() -> emailService.sendRegistrationEmail("viajero@example.com", "Juan"))
                .doesNotThrowAnyException();
        assertThat(sentMessages).isEmpty();
    }

    @Test
    void sendEmail_doesNotPropagateSmtpExceptions() {
        nextSendException = new MailSendException("SMTP error");

        assertThatCode(() -> emailService.sendPasswordResetEmail("viajero@example.com", "654321"))
                .doesNotThrowAnyException();
        assertThat(sentMessages).isEmpty();
    }
}
