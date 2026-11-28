package com.escuela.ticketApi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.escuela.ticketApi.model.ticketEntity;
import com.escuela.ticketApi.repository.ticketRepository;

@ExtendWith(MockitoExtension.class)
class ticketServiceTest {

    @Mock
    private ticketRepository repository;

    @InjectMocks
    private ticketService service;

    private ticketEntity ticketEjemplo;

    @BeforeEach
    void setUp() {
        ticketEjemplo = new ticketEntity();
        ticketEjemplo.setId(1L);
        ticketEjemplo.setTitulo("Proyector dañado");
        ticketEjemplo.setDescripcion("No enciende en el aula 101");
        ticketEjemplo.setCategoria("Hardware");
        ticketEjemplo.setEstado("Pendiente");
        ticketEjemplo.setPrioridad("Media");
        ticketEjemplo.setSolicitante("Juan");
    }

    @Test
    void listarTickets_sinFiltros_retornaTodos() {
        when(repository.findAll()).thenReturn(List.of(ticketEjemplo));

        List<ticketEntity> resultado = service.listarTickets(null, null, null, null);

        assertEquals(1, resultado.size());
        verify(repository).findAll();
    }

    @Test
    void listarTickets_conEstado_filtraPorEstado() {
        when(repository.findByEstadoIgnoreCase("Pendiente")).thenReturn(List.of(ticketEjemplo));

        List<ticketEntity> resultado = service.listarTickets("Pendiente", null, null, null);

        assertEquals(1, resultado.size());
        verify(repository).findByEstadoIgnoreCase("Pendiente");
        verify(repository, never()).findAll();
    }

    @Test
    void crearTicket_sinEstadoNiPrioridad_asignaValoresPorDefecto() {
        ticketEntity nuevo = new ticketEntity();
        nuevo.setTitulo("Sin internet");

        when(repository.save(any(ticketEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        ticketEntity guardado = service.crearTicket(nuevo);

        assertEquals("Pendiente", guardado.getEstado());
        assertEquals("Media", guardado.getPrioridad());
        verify(repository).save(nuevo);
    }

    @Test
    void actualizarTicket_existente_actualizaCamposYAgregaComentarioConFecha() {
        ticketEntity cambios = new ticketEntity();
        cambios.setEstado("En Proceso");
        cambios.setComentarios("Revisando cableado");

        when(repository.findById(1L)).thenReturn(Optional.of(ticketEjemplo));
        when(repository.save(any(ticketEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ticketEntity> resultado = service.actualizarTicket(1L, cambios);

        assertTrue(resultado.isPresent());
        assertEquals("En Proceso", resultado.get().getEstado());
        assertNotNull(resultado.get().getComentarios());
        assertTrue(resultado.get().getComentarios().contains("Revisando cableado"));
    }

    @Test
    void eliminarTicket_cuandoNoExiste_retornaFalse() {
        when(repository.existsById(99L)).thenReturn(false);

        boolean eliminado = service.eliminarTicket(99L);

        assertFalse(eliminado);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void eliminarTicket_cuandoExiste_eliminaYRetornaTrue() {
        when(repository.existsById(1L)).thenReturn(true);

        boolean eliminado = service.eliminarTicket(1L);

        assertTrue(eliminado);
        verify(repository).deleteById(1L);
    }
}
