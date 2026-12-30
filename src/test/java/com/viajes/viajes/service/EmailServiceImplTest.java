package com.viajes.viajes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class EmailServiceImplTest {

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    private final List<SimpleMailMessage> sentMessages = new ArrayList<>();
    private RuntimeException nextSendException;
    private MockRestServiceServer mockServer;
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

        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();

        emailService = new EmailServiceImpl(stubMailSender, builder.build());
        ReflectionTestUtils.setField(emailService, "brevoApiKey", "");
        ReflectionTestUtils.setField(emailService, "brevoApiUrl", BREVO_API_URL);
        ReflectionTestUtils.setField(emailService, "fromEmail", "ellocodavid981@gmail.com");
        ReflectionTestUtils.setField(emailService, "fromName", "El Loco David");
        ReflectionTestUtils.setField(emailService, "mailPassword", "xsmtpsib-test-key");
    }

    @Test
    void sendRegistrationEmail_usesBrevoHttpApiWhenApiKeyIsConfigured() {
        ReflectionTestUtils.setField(emailService, "brevoApiKey", "xkeysib-test-key");

        mockServer.expect(requestTo(BREVO_API_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("api-key", "xkeysib-test-key"))
                .andExpect(jsonPath("$.sender.email").value("ellocodavid981@gmail.com"))
                .andExpect(jsonPath("$.sender.name").value("El Loco David"))
                .andExpect(jsonPath("$.to[0].email").value("viajero@example.com"))
                .andExpect(jsonPath("$.subject").value("¡Bienvenido a Bordo! - Confirmación de Registro"))
                .andRespond(withSuccess());

        emailService.sendRegistrationEmail("viajero@example.com", "Juan");

        mockServer.verify();
        assertThat(sentMessages).isEmpty();
    }

    @Test
    void sendPasswordResetEmail_handlesBrevoApiErrorWithoutThrowing() {
        ReflectionTestUtils.setField(emailService, "brevoApiKey", "xkeysib-test-key");

        mockServer.expect(requestTo(BREVO_API_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.textContent").value(org.hamcrest.Matchers.containsString("998877")))
                .andRespond(withServerError());

        assertThatCode(() -> emailService.sendPasswordResetEmail("viajero@example.com", "998877"))
                .doesNotThrowAnyException();

        mockServer.verify();
    }

    @Test
    void sendRegistrationEmail_fallsBackToSmtpWhenApiKeyIsMissing() {
        emailService.sendRegistrationEmail("viajero@example.com", "Juan");

        assertThat(sentMessages).hasSize(1);
        SimpleMailMessage sent = sentMessages.get(0);
        assertThat(sent.getFrom()).isEqualTo("ellocodavid981@gmail.com");
        assertThat(sent.getTo()).containsExactly("viajero@example.com");
        assertThat(sent.getSubject()).isEqualTo("¡Bienvenido a Bordo! - Confirmación de Registro");
        assertThat(sent.getText()).contains("Hola Juan");
    }

    @Test
    void sendEmail_skipsBothTransportsWhenNoKeysAreConfigured() {
        ReflectionTestUtils.setField(emailService, "brevoApiKey", "");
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
