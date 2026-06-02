package com.services.com.RealUser.Requestdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class RegistrationRequestDto {
    @NotBlank(message = "full name cannot be blank")
    String fullName;
    @NotBlank(message = "Email Cannot be Blank")
    @Email(message = "This is not a valid Email")
    String email;
    /* @Pattern(
         regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]+$",
         message = "Password must contain at least one letter and one number"
     )*/
    @Size(min = 4)
    String password;
}
