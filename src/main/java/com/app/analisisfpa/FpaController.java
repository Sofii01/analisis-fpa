package com.app.analisisfpa;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/fpa")
public class FpaController {

    private final FpaService fpaService;

    public FpaController(FpaService fpaService) {
        this.fpaService = fpaService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<?> calcularPuntosFuncion(@Validated  @RequestBody UserStoriesRequestDto requestDto) {
        try {
            List<String> userStories = requestDto.getUser_stories();
            JsonNode response = fpaService.sendUserStories(userStories);
            Map<String, Object> resultado = fpaService.calculatePF(response);


            return ResponseEntity.ok(resultado);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }



}
