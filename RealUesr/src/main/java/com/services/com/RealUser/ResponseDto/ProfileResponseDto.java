package com.services.com.RealUser.ResponseDto;

import com.services.com.RealUser.Entity.Role;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProfileResponseDto {

    String fullName;
    String email;
   Boolean isVerified=true;

}
