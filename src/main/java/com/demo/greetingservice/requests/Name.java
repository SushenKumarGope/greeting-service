package com.demo.greetingservice.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Name {

    @JsonProperty("Name")
    @NotBlank(message = "Name cannot be blank")
    String name;

    @JsonProperty("Surname")
    @NotBlank(message = "Surname cannot be blank")
    String surname;

}
