package com.duoc.citasmedicas.service;

import com.duoc.citasmedicas.entity.Paciente;
import com.duoc.citasmedicas.exception.RecursoNoEncontradoException;
import com.duoc.citasmedicas.repository.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Activa el procesamiento de @Mock e @InjectMocks sin levantar contexto Spring.
@DisplayName("PacienteService - pruebas unitarias con Mockito")
class PacienteServiceTest {

    @Mock // Repositorio simulado: aísla el servicio de la base de datos real.
    private PacienteRepository pacienteRepository;

    @InjectMocks // Instancia del SUT con el mock inyectado por constructor.
    private PacienteService pacienteService;

    private Paciente pacienteDePrueba;

    @BeforeEach // Reconstruye el dato de prueba antes de cada test para garantizar aislamiento.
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
    @DisplayName("obtenerPorId devuelve el paciente cuando el id existe")
    void obtenerPorId_devuelveElPaciente_cuandoElIdExiste() {
        when(pacienteRepository.findById(10L)).thenReturn(Optional.of(pacienteDePrueba)); // arrange: stub del repo

        Paciente resultado = pacienteService.obtenerPorId(10L); // act: invoca el método bajo prueba

        assertThat(resultado).isNotNull();                       // assert: contrato del método (no null)
        assertThat(resultado.getId()).isEqualTo(10L);            // assert: identidad
        assertThat(resultado.getRut()).isEqualTo("12345678-9");  // assert: campo de negocio
        verify(pacienteRepository, times(1)).findById(10L);      // assert: interacción esperada con el mock
    }

    @Test
    @DisplayName("obtenerPorId lanza RecursoNoEncontradoException cuando el id no existe")
    void obtenerPorId_lanzaExcepcion_cuandoElIdNoExiste() {
        when(pacienteRepository.findById(999L)).thenReturn(Optional.empty()); // arrange: simula "no existe"

        assertThatThrownBy(() -> pacienteService.obtenerPorId(999L))
                .isInstanceOf(RecursoNoEncontradoException.class) // assert: tipo exacto de excepción
                .hasMessageContaining("999");                     // assert: el mensaje incluye el id consultado

        verify(pacienteRepository, times(1)).findById(999L);
    }
}
