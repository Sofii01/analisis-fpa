package com.app.analisisfpa;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
public class UserStoriesRequestDto {
    @NotEmpty(message = "El campo 'user_stories' no puede estar vacío")
    List<String> user_stories;
}
