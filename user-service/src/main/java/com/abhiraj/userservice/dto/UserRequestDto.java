package com.abhiraj.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {
    @NotBlank(message= "Name is required")
    @Size(max=100, message="Name cannot exceed 100 characters")
    private String name;

    @NotBlank(message = "email is required")
    @Email(message = "please provide a valid email")
    private String email;

    @Size(max = 10, message = "phone number cannot exceed 10 characters")
    private String phone;
}
