package com.escuela.ticketApi.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.escuela.ticketApi.model.ticketEntity;
import com.escuela.ticketApi.service.ticketService;

@WebMvcTest(ticketController.class)
class ticketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ticketService service;

    @Test
    void listarTickets_retorna200YListaJson() throws Exception {
        ticketEntity ticket = new ticketEntity();
        ticket.setId(1L);
        ticket.setTitulo("Falla de red");

        when(service.listarTickets(null, null, null, null)).thenReturn(List.of(ticket));

        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Falla de red"));
    }

    @Test
    void obtenerPorId_noEncontrado_retorna404() throws Exception {
        when(service.obtenerPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tickets/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearTicket_retorna201Created() throws Exception {
        ticketEntity creado = new ticketEntity();
        creado.setId(1L);
        creado.setTitulo("Nuevo ticket");
        creado.setEstado("Pendiente");

        when(service.crearTicket(any(ticketEntity.class))).thenReturn(creado);

        String json = """
                {
                    "titulo": "Nuevo ticket",
                    "descripcion": "Detalle del problema"
                }
                """;

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.estado").value("Pendiente"));
    }

    @Test
    void actualizarTicket_existente_retorna200() throws Exception {
        ticketEntity actualizado = new ticketEntity();
        actualizado.setId(1L);
        actualizado.setEstado("Resuelto");

        when(service.actualizarTicket(eq(1L), any(ticketEntity.class)))
                .thenReturn(Optional.of(actualizado));

        String json = """
                {
                    "estado": "Resuelto"
                }
                """;

        mockMvc.perform(put("/api/tickets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Resuelto"));
    }

    @Test
    void eliminarTicket_existente_retorna204NoContent() throws Exception {
        when(service.eliminarTicket(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/tickets/1"))
                .andExpect(status().isNoContent());
    }
}