package com.induztek.api.controller;

import com.induztek.api.exception.GlobalExceptionHandler;
import com.induztek.api.exception.UnauthorizedException;
import com.induztek.api.model.User;
import com.induztek.api.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService service;

    @InjectMocks
    private UserController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void login_correcto_responde200SinExponerLaPassword() throws Exception {
        User u = new User();
        u.setId(1);
        u.setNombre("Andrés");
        u.setUsuario("andres");
        u.setPassword("1234");
        u.setTipoUsuarioId(1);
        when(service.login("andres", "1234")).thenReturn(u);

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"andres\",\"password\":\"1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario").value("andres"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void login_incorrecto_responde401() throws Exception {
        when(service.login("andres", "mala"))
                .thenThrow(new UnauthorizedException("Usuario o contraseña incorrectos"));

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"andres\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_sinDatos_responde400() throws Exception {
        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void post_usuarioInvalido_responde400ConErroresPorCampo() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"usuario\":\"ab\",\"password\":\"1\",\"tipoUsuarioId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.usuario").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }
}
