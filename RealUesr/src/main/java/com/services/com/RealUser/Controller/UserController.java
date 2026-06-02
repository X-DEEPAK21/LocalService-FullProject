package com.services.com.RealUser.Controller;

import com.services.com.RealUser.Requestdto.UpdateEmailRequestDto;
import com.services.com.RealUser.ResponseDto.ProfileResponseDto;
import com.services.com.RealUser.ResponseDto.UpdateEmailResponse;
import com.services.com.RealUser.SecurityConfig.UserDetailImpl;
import com.services.com.RealUser.Service.UsersService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    UsersService usersService;


    @GetMapping("/profile")
    @PreAuthorize("hasRole('User')")
    public ResponseEntity<ProfileResponseDto> getProfile(){
        UserDetailImpl userDetailimpl=(UserDetailImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId=userDetailimpl.getUsers().getId();
     ProfileResponseDto profileResponseDto= usersService.getYourProfile(userId);
     return ResponseEntity.status(HttpStatus.FOUND).body(profileResponseDto);
    }

    @PatchMapping("/update")
    public ResponseEntity<UpdateEmailResponse> updateProfile(@Valid @RequestBody UpdateEmailRequestDto requestDto){
       UpdateEmailResponse updateEmailResponse= usersService.updateEmail(requestDto);
       return ResponseEntity.status(HttpStatus.OK).body(updateEmailResponse);
    }


}
