package com.viajes.viajes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.viajes.viajes.config.SecurityConfig;
import com.viajes.viajes.controller.AdminController;
import com.viajes.viajes.model.Bitacora;
import com.viajes.viajes.model.Role;
import com.viajes.viajes.model.User;
import com.viajes.viajes.repository.BitacoraRepository;
import com.viajes.viajes.repository.DestinoRepository;
import com.viajes.viajes.repository.SponsorRepository;
import com.viajes.viajes.security.CustomAuthenticationSuccessHandler;
import com.viajes.viajes.service.CustomDescriptionService;
import com.viajes.viajes.service.FileStorageService;
import com.viajes.viajes.service.RutaService;
import com.viajes.viajes.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.support.MultipartFilter;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminController.class)
@Import({SecurityConfig.class, CustomAuthenticationSuccessHandler.class, AdminBitacoraSecurityTest.TestConfig.class})
class AdminBitacoraSecurityTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FilterRegistrationBean<MultipartFilter> multipartFilterRegistration;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private BitacoraRepository bitacoraRepository;
    @MockitoBean
    private FileStorageService fileStorageService;
    @MockitoBean
    private SponsorRepository sponsorRepository;
    @MockitoBean
    private DestinoRepository destinoRepository;
    @MockitoBean
    private RutaService rutaService;
    @MockitoBean
    private CustomDescriptionService customDescriptionService;

    @BeforeEach
    void setUp() {
        User admin = new User();
        admin.setId(1L);
        admin.setNombre("David (Capitán)");
        admin.setEmail("admin@gmail.com");
        admin.setRole(Role.ROLE_ADMIN);

        when(userService.findUserByEmail(any())).thenReturn(admin);
        when(customDescriptionService.getAllTranslationsMap()).thenReturn(Collections.emptyMap());
    }

    @Test
    void multipartFilterIsRegisteredWithHighestPrecedenceBeforeSecurityFilterChain() {
        assertInstanceOf(MultipartFilter.class, multipartFilterRegistration.getFilter());
        assertEquals(Ordered.HIGHEST_PRECEDENCE, multipartFilterRegistration.getOrder());
    }

    @Test
    @WithMockUser(username = "admin@gmail.com", authorities = "ROLE_ADMIN")
    void adminCanViewBitacoraListAndForm() throws Exception {
        when(bitacoraRepository.findAll(any(org.springframework.data.domain.Sort.class)))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/admin/bitacora"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-bitacora"));

        mockMvc.perform(get("/admin/bitacora/nueva"))
                .andExpect(status().isOk())
                .andExpect(view().name("bitacora-form"));
    }

    @Test
    @WithMockUser(username = "admin@gmail.com", authorities = "ROLE_ADMIN")
    void adminCanSaveBitacoraWithMultipartAndCsrf() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "fotoArchivo", "foto.jpg", "image/jpeg", "fake-image".getBytes());
        when(fileStorageService.storeFile(any())).thenReturn("/uploads/foto.jpg");

        mockMvc.perform(multipart("/admin/bitacora/guardar")
                        .file(file)
                        .param("titulo", "Cabo de Hornos")
                        .param("fecha", "2026-12-27")
                        .param("icono", "anchor")
                        .param("descripcion", "Navegando hacia el norte")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?successBitacora"));

        verify(bitacoraRepository).save(any(Bitacora.class));
    }

    @Test
    @WithMockUser(username = "admin@gmail.com", authorities = "ROLE_ADMIN")
    void saveBitacoraWithoutCsrfStillReturns403Forbidden() throws Exception {
        mockMvc.perform(multipart("/admin/bitacora/guardar")
                        .param("titulo", "Sin CSRF")
                        .param("fecha", "2026-12-27")
                        .param("icono", "anchor")
                        .param("descripcion", "Debe ser rechazado"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@gmail.com", authorities = "ROLE_ADMIN")
    void adminCanToggleBitacoraStatus() throws Exception {
        Bitacora bitacora = new Bitacora();
        bitacora.setId(5L);
        bitacora.setActivo(true);
        when(bitacoraRepository.findById(5L)).thenReturn(Optional.of(bitacora));

        mockMvc.perform(post("/admin/bitacora/toggle/5").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/bitacora?successStatus"));

        verify(bitacoraRepository).save(bitacora);
    }

    @Test
    @WithMockUser(username = "admin@gmail.com", authorities = "ROLE_ADMIN")
    void adminCanSubmitOtherMultipartFormsWithCsrf() throws Exception {
        mockMvc.perform(multipart("/admin/profile/update")
                        .param("nombre", "David")
                        .param("email", "admin@gmail.com")
                        .param("descripcion", "Capitán")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?success"));

        mockMvc.perform(multipart("/admin/destinos/guardar")
                        .param("nombre", "Groenlandia")
                        .param("descripcion", "Destino ártico")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/destinos?successAdd"));

        mockMvc.perform(multipart("/admin/sponsors/guardar")
                        .param("descripcion", "Sponsor oficial")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/sponsors?successAdd"));
    }

    @Test
    @WithMockUser(username = "user@gmail.com", authorities = "ROLE_USER")
    void regularUserIsForbiddenFromAdminBitacora() throws Exception {
        mockMvc.perform(get("/admin/bitacora"))
                .andExpect(status().isForbidden());

        mockMvc.perform(multipart("/admin/bitacora/guardar")
                        .param("titulo", "Intento no autorizado")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}
