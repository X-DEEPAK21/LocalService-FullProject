package com.services.com.RealUser.Controller;
import com.services.com.RealUser.Entity.Users;
import com.services.com.RealUser.Requestdto.LoginRequestDto;
import com.services.com.RealUser.Requestdto.RegistrationRequestDto;
import com.services.com.RealUser.ResponseDto.LoginResponseDto;
import com.services.com.RealUser.SecurityConfig.UserDetailImpl;
import com.services.com.RealUser.Service.AuthService;
import com.services.com.RealUser.Service.JwtToken;
import com.services.com.RealUser.Service.UsersService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;


@RestController
@RequestMapping("/auth")
@Slf4j
public class AuthController {
    @Autowired
    AuthService authService;
    @Autowired
    UsersService usersService;
    @Autowired
    AuthenticationManager authenticationManager;


    @PostMapping("/register")
    public ResponseEntity<String> create(@Valid @RequestBody RegistrationRequestDto registrationRequestDto) {
        log.info("user request reach at controller forward to service ");
        String response = usersService.createUser(registrationRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody LoginRequestDto loginRequestDto, HttpServletRequest request,
                                                      HttpServletResponse response) {
        log.info("user request is reach at login controller move forward to service ");
        LoginResponseDto loginResponseDto = authService.loginUser(loginRequestDto);

        Cookie cookie = new Cookie("refreshToken", loginResponseDto.getRefreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        response.addCookie(cookie);
        return ResponseEntity.status(HttpStatus.CREATED).body(loginResponseDto);
    }
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(HttpServletRequest request) {
        String refreshToken = Arrays.stream(request.getCookies()).//// get Cookies return the arrays of element
                filter(cookie -> "refreshToken".equals(cookie.getName()))
                .findFirst()
                .map(cookie->{
                    return cookie.getValue();
                })
                .orElseThrow(() -> new AuthenticationServiceException("Refresh token not found inside the Cookies"));//handle that
        LoginResponseDto loginResponseDto = authService.refreshToken(refreshToken);

        return ResponseEntity.ok(loginResponseDto);
    }

}