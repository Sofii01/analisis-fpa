package com.app.analisisfpa;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FpaService {
    @Value("${fast-api-url}")
    private String url;

    private WebClient webClient;
    @PostConstruct
    public void init() {
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("La propiedad fast-api-url no está configurada.");
        }
        System.out.println("Inicializando WebClient con baseUrl={}" + url);
        this.webClient = WebClient.builder()
                .baseUrl(url)
                .build();
    }
    public JsonNode sendUserStories(List<String> userStories){
        try{
            System.out.println(url);
            Map<String, Object> body = Map.of("user_stories", userStories);
            // Enviamos user stories al Colab
            String response = webClient.post()
                    .uri("/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            //  Parseamos el JSON que devolvió el modelo
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(response);
            JsonNode funciones = jsonNode.get("response");
            System.out.println(funciones);
            return funciones;
        }catch (JsonProcessingException e) {
            throw new RuntimeException("Error procesando la respuesta JSON del modelo: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error al comunicarse con el modelo: " + e.getMessage(), e);
        }

    }

    public Map<String, Object> calculatePF(JsonNode funciones){
        //  acumulacion
        int totalPF = 0;
        int cant_ILF = 0;
        int cant_EIF = 0;



        for (JsonNode f : funciones) {
            String tipo = f.get("tipo").asText();
            String complejidad = f.get("complejidad").asText();

            // sumando los contadores para el indicativo
            if(tipo.equalsIgnoreCase("ILF")) cant_ILF++;
            if(tipo.equalsIgnoreCase("EIF")) cant_EIF++;

            // sumar puntos del detallado
            totalPF += asignarPF(tipo, complejidad);
        }
        // calculo indicativo
        int indicativo = cant_ILF * 35 + cant_EIF*15;

        // Armar respuesta
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("funciones", funciones);
        resultado.put("calculo_detallado_PF", totalPF);

        resultado.put("cant_ILF", cant_ILF);
        resultado.put("cant_EIF", cant_EIF);
        resultado.put("calculo_indicativo",  indicativo);
        return resultado;
    }

    private int asignarPF(String tipo, String complejidad) {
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
