package com.services.com.RealUser.Service;

import com.services.com.RealUser.Entity.Users;
import com.services.com.RealUser.Exception.UserAlreadyExistException;
import com.services.com.RealUser.Exception.UserNotFoundException;
import com.services.com.RealUser.Repository.UsersRepo;
import com.services.com.RealUser.Requestdto.LoginRequestDto;
import com.services.com.RealUser.ResponseDto.LoginResponseDto;
import com.services.com.RealUser.SecurityConfig.UserDetailImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class AuthService {
    @Autowired
    UsersRepo usersRepo;
    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    JwtToken jwtToken;
    @Autowired
    UsersService usersService;

    public LoginResponseDto loginUser(LoginRequestDto loginRequestDto){
        log.info("find the user exist or not ");
        Optional<Users> optional= usersRepo.findByEmail(loginRequestDto.getEmail());
        if(optional.isEmpty())throw new UserNotFoundException("User Not Found from this :"+loginRequestDto.getEmail());
        log.info("set the User for authentication UsernamePasswordAuthentication token");
        UsernamePasswordAuthenticationToken token=
                new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(),loginRequestDto.getPassword());
        Authentication authentication= authenticationManager.authenticate(token);
        Users user=((UserDetailImpl)authentication.getPrincipal()).getUsers();
        LoginResponseDto loginResponseDto=new LoginResponseDto();
        log.info("Generating the access as well as refresh Token");
        String accessToken= jwtToken.generateAccessToken(user);
        String refreshToken=jwtToken.generateRefreshToken(user);
        log.info("mapping  the LoginResponse Dto ");
        loginResponseDto.setUserId(user.getId());
        loginResponseDto.setAccessToken(accessToken);
        loginResponseDto.setRefreshToken(refreshToken);
        return loginResponseDto;
    }

    public LoginResponseDto refreshToken(String refreshToken) {
        Long userId = jwtToken.getUserIdFromToken(refreshToken);
        Users user=usersService.findById(userId);
        String accessToken = jwtToken.generateAccessToken(user);
        return LoginResponseDto.builder().userId(user.getId())
                .accessToken(accessToken)
                .refreshToken(refreshToken).build();
    }
}
