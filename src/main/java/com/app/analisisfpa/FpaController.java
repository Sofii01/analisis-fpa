package com.app.analisisfpa;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/fpa")
public class FpaController {

    private final WebClient webClient = WebClient.create("https://jairo-untimorous-hyperbrutally.ngrok-free.dev");

    @PostMapping("/calcular")
    public ResponseEntity<?> calcularPuntosFuncion(@RequestBody Map<String, Object> body) {
        try {
            // 1️⃣ Enviamos user stories al Colab
            String response = webClient.post()
                    .uri("/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // 2️⃣ Parseamos el JSON que devolvió el modelo
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(response);
            JsonNode funciones = jsonNode.get("response");
            System.out.println(funciones);
            // 3️⃣ Calcular PF totales
            int totalPF = 0;
            for (JsonNode f : funciones) {
                String tipo = f.get("tipo").asText();
                String complejidad = f.get("complejidad").asText();
                totalPF += calcularPF(tipo, complejidad);
            }

            // 4️⃣ Armar respuesta
            Map<String, Object> resultado = new HashMap<>();
            resultado.put("funciones", funciones);
            resultado.put("calculo_detallado_PF", totalPF);

            return ResponseEntity.ok(resultado);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    private int calcularPF(String tipo, String complejidad) {
        // Valores estándar según IFPUG (puedes ajustar)
        Map<String, Map<String, Integer>> tabla = Map.of(
                "EI", Map.of("baja", 3, "media", 4, "alta", 6),
                "EO", Map.of("baja", 4, "media", 5, "alta", 7),
                "EQ", Map.of("baja", 3, "media", 4, "alta", 6),
                "ILF", Map.of("baja", 7, "media", 10, "alta", 15),
                "EIF", Map.of("baja", 5, "media", 7, "alta", 10)
        );

        return tabla.getOrDefault(tipo, Map.of()).getOrDefault(complejidad, 0);
    }

}
