package com.viajes.viajes;

import com.viajes.viajes.config.DataInitializer;
import com.viajes.viajes.config.SecurityConfig;
import com.viajes.viajes.controller.DonacionController;
import com.viajes.viajes.controller.ViajeController;
import com.viajes.viajes.model.CustomDescription;
import com.viajes.viajes.model.User;
import com.viajes.viajes.repository.BitacoraRepository;
import com.viajes.viajes.repository.CustomDescriptionRepository;
import com.viajes.viajes.repository.DestinoRepository;
import com.viajes.viajes.repository.DonacionRepository;
import com.viajes.viajes.repository.SponsorRepository;
import com.viajes.viajes.repository.UserRepository;
import com.viajes.viajes.security.CustomAuthenticationSuccessHandler;
import com.viajes.viajes.service.CustomDescriptionService;
import com.viajes.viajes.service.PayPalService;
import com.viajes.viajes.service.RutaService;
import com.viajes.viajes.service.VippsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {ViajeController.class, DonacionController.class})
@Import({SecurityConfig.class, CustomAuthenticationSuccessHandler.class, CorrectionsVerificationTest.TestConfig.class})
class CorrectionsVerificationTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BitacoraRepository bitacoraRepository;
    @MockitoBean
    private SponsorRepository sponsorRepository;
    @MockitoBean
    private DestinoRepository destinoRepository;
    @MockitoBean
    private RutaService rutaService;
    @MockitoBean
    private CustomDescriptionService customDescriptionService;
    @MockitoBean
    private VippsService vippsService;
    @MockitoBean
    private PayPalService paypalService;
    @MockitoBean
    private DonacionRepository donacionRepository;

    @Test
    void publicLegalRoutesLoadWithoutLogin() throws Exception {
        when(customDescriptionService.getAllTranslationsMap()).thenReturn(Collections.emptyMap());

        mockMvc.perform(get("/condiciones-donacion"))
                .andExpect(status().isOk())
                .andExpect(view().name("condiciones-donacion"));

        mockMvc.perform(get("/politicas"))
                .andExpect(status().isOk())
                .andExpect(view().name("politicas"));
    }

    @Test
    void homePageContainsUpdatedMotiva49StoryAndCaptain1977_1978() throws Exception {
        when(customDescriptionService.getAllTranslationsMap()).thenReturn(Collections.emptyMap());
        when(bitacoraRepository.findTop10ByActivoTrueOrderByFechaDescIdDesc()).thenReturn(Collections.emptyList());
        when(sponsorRepository.findByActivoTrue()).thenReturn(Collections.emptyList());
        when(destinoRepository.findByActivoTrue()).thenReturn(Collections.emptyList());
        when(rutaService.getRutaActiva()).thenReturn(Optional.empty());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        "El Loco David es un Motiva 49 de diseño danés y casco de acero. Estamos preparando el velero para navegar en alta mar. Nuestro objetivo es llegar a Groenlandia e intentar cruzar el Paso del Noroeste de este a oeste antes de seguir hacia Alaska.")))
                .andExpect(content().string(containsString("1977–1978")))
                .andExpect(content().string(containsString("href=\"/donar?method=qr\"")))
                .andExpect(content().string(containsString("/images/Nordover_Myk_Start_1080p.mp4")))
                .andExpect(content().string(not(containsString("nuevo-barco.mp4"))))
                .andExpect(content().string(containsString("id=\"hero-audio-toggle\"")))
                .andExpect(content().string(containsString("id=\"hero-volume-slider\"")))
                .andExpect(content().string(containsString("/js/hero-audio.js")));
    }

    @Test
    void userDashboardAndStaticAssetsUseNordoverVideoWithAudioControls() throws Exception {
        String userDashboardHtml = Files.readString(Path.of("src/main/resources/templates/user-dashboard.html"));
        assertTrue(userDashboardHtml.contains("/images/Nordover_Myk_Start_1080p.mp4"));
        assertFalse(userDashboardHtml.contains("nuevo-barco.mp4"));
        assertTrue(userDashboardHtml.contains("id=\"hero-audio-toggle\""));
        assertTrue(userDashboardHtml.contains("id=\"hero-volume-slider\""));
        assertTrue(userDashboardHtml.contains("/js/hero-audio.js"));
        assertTrue(Files.exists(Path.of("src/main/resources/static/images/Nordover_Myk_Start_1080p.mp4")));
        assertTrue(Files.exists(Path.of("src/main/resources/static/js/hero-audio.js")));
    }

    @Test
    void donarPageShowsVippsQrByDefaultAndHidesVippsNok() throws Exception {
        when(customDescriptionService.getAllTranslationsMap()).thenReturn(Collections.emptyMap());

        mockMvc.perform(get("/donar"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vipps (QR)")))
                .andExpect(content().string(containsString("PayPal (USD)")))
                .andExpect(content().string(containsString("value=\"qr\"")))
                .andExpect(content().string(not(containsString("Vipps (NOK)"))));
    }

    @Test
    void sobreNosotrosVideoHasLoopEnabled() throws Exception {
        when(customDescriptionService.getAllTranslationsMap()).thenReturn(Collections.emptyMap());

        mockMvc.perform(get("/sobre-nosotros"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<video controls loop preload=\"metadata\"")));
    }

    @Test
    void paypalProcessUsesPaypalCancelUrlAndPreservesPaypalTabOnError() throws Exception {
        when(customDescriptionService.getAllTranslationsMap()).thenReturn(Collections.emptyMap());
        when(paypalService.generateOrderId()).thenReturn("ORD-123");
        when(paypalService.createPaymentSession(eq(50.0), eq("ORD-123"), anyString(), anyString()))
                .thenReturn(Map.of("redirectUrl", "/paypal/checkout/simulado", "paypalOrderId", "PP-123"));

        // 1. Valid PayPal submission must set cancelUrl to /donar?method=paypal
        mockMvc.perform(post("/donar/procesar")
                        .with(csrf())
                        .param("amount", "50")
                        .param("paymentMethod", "paypal"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/paypal/checkout/simulado"));

        ArgumentCaptor<String> cancelUrlCaptor = ArgumentCaptor.forClass(String.class);
        verify(paypalService).createPaymentSession(eq(50.0), eq("ORD-123"), anyString(), cancelUrlCaptor.capture());
        assertTrue(cancelUrlCaptor.getValue().endsWith("/donar?method=paypal"),
                "cancelUrl must redirect back to PayPal tab");

        // 2. Invalid amount with PayPal must return donar view with selectedMethod=paypal
        mockMvc.perform(post("/donar/procesar")
                        .with(csrf())
                        .param("amount", "0")
                        .param("paymentMethod", "paypal"))
                .andExpect(status().isOk())
                .andExpect(view().name("donar"))
                .andExpect(model().attribute("selectedMethod", "paypal"))
                .andExpect(content().string(containsString("value=\"paypal\"")));

        // 3. PayPal service error must return donar view with selectedMethod=paypal and display the error banner
        when(paypalService.createPaymentSession(eq(25.0), eq("ORD-123"), anyString(), anyString()))
                .thenThrow(new RuntimeException("Simulated error"));

        mockMvc.perform(post("/donar/procesar")
                        .with(csrf())
                        .param("amount", "25")
                        .param("paymentMethod", "paypal"))
                .andExpect(status().isOk())
                .andExpect(view().name("donar"))
                .andExpect(model().attribute("selectedMethod", "paypal"))
                .andExpect(model().attribute("errorKey", "donar-paypal-error"))
                .andExpect(content().string(containsString("value=\"paypal\"")))
                .andExpect(content().string(containsString("data-i18n=\"donar-paypal-error\"")))
                .andExpect(content().string(containsString("Error al iniciar el pago con PayPal")))
                .andExpect(content().string(not(containsString("Simulated error"))));

        // 4. Forwarded HTTPS host headers are used when app.base-url is localhost
        mockMvc.perform(post("/donar/procesar")
                        .with(csrf())
                        .header("X-Forwarded-Proto", "https")
                        .header("X-Forwarded-Host", "ellocodavid.com")
                        .param("amount", "50")
                        .param("paymentMethod", "paypal"))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<String> returnUrlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> forwardedCancelCaptor = ArgumentCaptor.forClass(String.class);
        verify(paypalService, times(2)).createPaymentSession(eq(50.0), eq("ORD-123"), returnUrlCaptor.capture(), forwardedCancelCaptor.capture());
        assertEquals("https://ellocodavid.com/donar/paypal/exito?orderId=ORD-123", returnUrlCaptor.getAllValues().get(1));
        assertEquals("https://ellocodavid.com/donar?method=paypal", forwardedCancelCaptor.getAllValues().get(1));
    }

    @Test
    void dataInitializerUpdatesLegacyStoryP1InExistingDatabase() throws Exception {
        UserRepository userRepo = mock(UserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        CustomDescriptionRepository descRepo = mock(CustomDescriptionRepository.class);

        when(userRepo.findByEmail(anyString())).thenReturn(Optional.of(new User()));
        when(descRepo.count()).thenReturn(1L);

        CustomDescription legacy = new CustomDescription();
        legacy.setId("story-p1");
        legacy.setDescripcionEs("El corazón del proyecto es un Motiva 49 construido en Dinamarca en 1996. No fue elegido por lujo. Fue elegido por resistencia.");
        when(descRepo.findById("story-p1")).thenReturn(Optional.of(legacy));

        DataInitializer initializer = new DataInitializer(userRepo, encoder, descRepo);
        initializer.run();

        verify(descRepo).save(legacy);
        assertEquals("El Loco David es un Motiva 49 de diseño danés y casco de acero. Estamos preparando el velero para navegar en alta mar. Nuestro objetivo es llegar a Groenlandia e intentar cruzar el Paso del Noroeste de este a oeste antes de seguir hacia Alaska.",
                legacy.getDescripcionEs());
        assertEquals("El Loco David is a Danish-designed, steel-hulled Motiva 49. We are preparing the boat for ocean sailing. Our goal is to sail to Greenland and attempt an east-to-west transit of the Northwest Passage before continuing to Alaska",
                legacy.getDescripcionEn());
        assertEquals("El Loco David er en danskdesignet Motiva 49 med stålskrog. Vi gjør båten klar for havseilas. Målet er å seile via Grønland og forsøke å krysse Nordvestpassasjen fra øst til vest før vi fortsetter mot Alaska.",
                legacy.getDescripcionNo());
    }

    @Test
    void translationsAndRoutesTemplatesContainRequiredFixes() throws Exception {
        String translationsJs = Files.readString(Path.of("src/main/resources/static/js/translations.js"));
        String userRutasHtml = Files.readString(Path.of("src/main/resources/templates/user-rutas.html"));
        String adminRutasHtml = Files.readString(Path.of("src/main/resources/templates/admin-rutas.html"));

        // 1. Story p1 in ES, EN, NO
        assertTrue(translationsJs.contains("El Loco David es un Motiva 49 de diseño danés y casco de acero."));
        assertTrue(translationsJs.contains("El Loco David is a Danish-designed, steel-hulled Motiva 49."));
        assertTrue(translationsJs.contains("El Loco David er en danskdesignet Motiva 49 med stålskrog."));

        // 3. Routes history translation keys & templates
        assertTrue(userRutasHtml.contains("data-i18n=\"routes-history-title\""));
        assertTrue(adminRutasHtml.contains("data-i18n=\"admin-routes-history-title\""));
        assertTrue(translationsJs.contains("'routes-history-title': 'Historial de Travesías Finalizadas'"));
        assertTrue(translationsJs.contains("'routes-history-title': 'Completed Voyages History'"));
        assertTrue(translationsJs.contains("'routes-history-title': 'Historikk over fullførte seilaser'"));
        assertTrue(translationsJs.contains("'admin-routes-history-title': 'Historial de Travesías'"));
        assertTrue(translationsJs.contains("'admin-routes-history-title': 'Voyages History'"));
        assertTrue(translationsJs.contains("'admin-routes-history-title': 'Seilashistorikk'"));

        // 4. Captain 1977-1978 in all 3 languages
        assertTrue(translationsJs.contains("Infantería de Marina (1977–1978)"));
        assertTrue(translationsJs.contains("Marine Infantry (1977–1978)"));
        assertTrue(translationsJs.contains("marineinfanteriet (1977–1978)"));

        // 5. Floating Vipps button points to QR tab
        assertTrue(translationsJs.contains("vippsBtn.href = '/donar?method=qr';"));

        // 6. Bitacora brand protection & anti-loop Google Translate logic
        String userBitacoraHtml = Files.readString(Path.of("src/main/resources/templates/user-bitacora.html"));
        assertTrue(userBitacoraHtml.contains("class=\"font-bold text-xl tracking-wide text-white notranslate\" translate=\"no\">EL LOCO"));
        assertTrue(userBitacoraHtml.contains("class=\"text-white text-2xl font-bold tracking-wider mb-2 notranslate\" translate=\"no\">EL LOCO"));
        assertFalse(userBitacoraHtml.contains("changeLanguage(savedLang)"),
                "user-bitacora.html should not call changeLanguage twice on load");
        assertTrue(translationsJs.contains("applyCustomTranslations(lang, true)"));
        assertTrue(translationsJs.contains("googtrans_reload_"));

        // 7. Floating donate container stops before footer, hides over Hero on /, and PayPal error is in ES/EN/NO
        assertTrue(translationsJs.contains("floating-donate-container"));
        assertTrue(translationsJs.contains("document.getElementById('hero-vipps-btn')"));
        assertTrue(translationsJs.contains("footer.getBoundingClientRect().top"));
        assertTrue(translationsJs.contains("py-2.5 px-4 text-xs sm:py-3.5 sm:px-6 sm:text-base"));
        assertTrue(translationsJs.contains("'donar-paypal-error': 'Error al iniciar el pago con PayPal'"));
        assertTrue(translationsJs.contains("'donar-paypal-error': 'Error starting PayPal payment'"));
        assertTrue(translationsJs.contains("'donar-paypal-error': 'Feil ved oppstart av PayPal-betaling'"));
    }
}
