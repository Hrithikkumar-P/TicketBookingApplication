package com.hk.ticketbooking.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {

    @NotBlank
    @Size(min = 3, max = 100, message = "Name length should be within 3 to 100 characters")
    private String name;

    @NotBlank
    @Email(message = "Email must be a valid one")
    private String email;

    @NotBlank
    @Size(min = 8, max = 64, message = "Password should be within 8 to 64 characters")
    private String password;
}
