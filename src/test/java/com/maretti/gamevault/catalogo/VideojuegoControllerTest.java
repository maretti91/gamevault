 videojuego (200)
    @Test
    void update_DebeDevolver200() throws Exception {
        var dto = new VideojuegoResponseDTO(
                1L,
                "Hades",
                new BigDecimal("24.99"),
                LocalDate.of(2020, 9, 17),
                "Supergiant Games"
        );

        when(videojuegoService.update(eq(1L), any()))
                .thenReturn(dto);

        String json = """
                {
                    "titulo": "Hades",
                    "precio": 24.99,
                    "fechaLanzamiento": "2020-09-17",
                    "estudioId": 1
                }
                """;

        mockMvc.perform(put("/api/v1/videojuegos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    // TEST 5: DELETE - Eliminar videojuego (204)
    @Test
    void delete_DebeDevolver204() throws Exception {
        mockMvc.perform(delete("/api/v1/videojuegos/1"))
                .andExpect(status().isNoContent());
    }
}