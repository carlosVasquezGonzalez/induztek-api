package com.induztek.api.controller;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.GlobalExceptionHandler;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.model.Cliente;
import com.induztek.api.service.ClienteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ClienteControllerTest {

    @Mock
    private ClienteService service;

    @InjectMocks
    private ClienteController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getAll_responde200ConLaLista() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Cliente(1, "Alfa"), new Cliente(2, "Beta")));

        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Alfa"));
    }

    @Test
    void getById_inexistente_responde404() throws Exception {
        when(service.findById(9)).thenThrow(new ResourceNotFoundException("Cliente no encontrado: 9"));

        mockMvc.perform(get("/api/clientes/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cliente no encontrado: 9"));
    }

    @Test
    void post_valido_responde201() throws Exception {
        when(service.create(any(Cliente.class))).thenReturn(new Cliente(4, "Nuevo"));

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nuevo\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/clientes/4"))
                .andExpect(jsonPath("$.id").value(4));
    }

    @Test
    void post_nombreVacio_responde400() throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nombre").exists());

        verifyNoInteractions(service);
    }

    @Test
    void post_duplicado_responde409() throws Exception {
        when(service.create(any(Cliente.class))).thenThrow(new ConflictException("Ya existe: Alfa"));

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Alfa\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void put_valido_responde200() throws Exception {
        when(service.update(eq(1), any(Cliente.class))).thenReturn(new Cliente(1, "Editado"));

        mockMvc.perform(put("/api/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Editado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Editado"));
    }

    @Test
    void delete_responde204() throws Exception {
        mockMvc.perform(delete("/api/clientes/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1);
    }
}
