package com.duoc.citasmedicas.controller;

import com.duoc.citasmedicas.entity.Paciente;
import com.duoc.citasmedicas.service.PacienteService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PacienteController.class)         // Carga solo el slice MVC del controller (sin JPA ni servicios reales).
@WithMockUser(roles = "USER")                 // Inyecta principal autenticado con rol USER (evita 401 de Spring Security).
@DisplayName("PacienteController - pruebas de la capa REST y verificación de enlaces HATEOAS")
class PacienteControllerTest {

    @Autowired
    private MockMvc mockMvc;                  // Cliente HTTP simulado para invocar los endpoints.

    @MockBean
    private PacienteService pacienteService;  // Reemplaza el bean real por un mock dentro del contexto de test.

    private Paciente pacienteDePrueba;

    @BeforeEach
    void inicializarDatos() {
        pacienteDePrueba = new Paciente(
                10L,
                "Ana",
                "Pérez",
                "12345678-9",
                "+56912345678",
                "ana.perez@duoc.cl",
                "1990-05-12",
                "Av. Siempre Viva 123");
    }

    @Test
    @DisplayName("GET /api/pacientes/{id} retorna 200 y los datos del paciente")
    void obtenerPorId_retorna200ConDatosDelPaciente() throws Exception {
        when(pacienteService.obtenerPorId(10L)).thenReturn(pacienteDePrueba); // stub del servicio

        mockMvc.perform(get("/api/pacientes/{id}", 10L))
                .andExpect(status().isOk())                            // contrato HTTP
                .andExpect(jsonPath("$.id").value(10))                 // contrato del payload
                .andExpect(jsonPath("$.rut").value("12345678-9"));
    }

    @Test
    @DisplayName("GET /api/pacientes/{id} incluye los enlaces HATEOAS (_links) requeridos")
    void obtenerPorId_incluyeEnlacesHateoas() throws Exception {
        when(pacienteService.obtenerPorId(10L)).thenReturn(pacienteDePrueba);

        mockMvc.perform(get("/api/pacientes/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())                                                       // self existe
                .andExpect(jsonPath("$._links.self.href", Matchers.containsString("/api/pacientes/10")))                  // self apunta al recurso
                .andExpect(jsonPath("$._links.pacientes.href").exists())                                                  // colección
                .andExpect(jsonPath("$._links.actualizar.href").exists())                                                 // PUT
                .andExpect(jsonPath("$._links.eliminar.href").exists())                                                   // DELETE
                .andExpect(jsonPath("$._links.citas.href", Matchers.containsString("/api/citas/paciente/10")));           // recurso relacionado
    }
}
