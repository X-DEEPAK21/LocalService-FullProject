package com.services.com.RealUser.Service;

import com.services.com.RealUser.Entity.Role;
import com.services.com.RealUser.Entity.Users;
import com.services.com.RealUser.Exception.UserAlreadyExistException;
import com.services.com.RealUser.Exception.UserNotExist;
import com.services.com.RealUser.Repository.UsersRepo;
import com.services.com.RealUser.Requestdto.RegistrationRequestDto;
import com.services.com.RealUser.Requestdto.UpdateEmailRequestDto;

import com.services.com.RealUser.ResponseDto.ProfileResponseDto;
import com.services.com.RealUser.ResponseDto.UpdateEmailResponse;
import com.services.com.RealUser.SecurityConfig.UserDetailImpl;
import lombok.extern.slf4j.Slf4j;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
public class UsersService {
    @Autowired
    private UsersRepo usersRepo;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    PasswordEncoder passwordEncoder;


    @Transactional
    public String createUser(RegistrationRequestDto registrationRequestDto){
        log.info("check the user existance");
       Optional<Users> user= usersRepo.findByEmail(registrationRequestDto.getEmail());
       if(user.isPresent()){
           throw new UserAlreadyExistException("Email Already Registered");
       }
        log.info("requestDto map to the real Entity");
      Users users=modelMapper.map(registrationRequestDto,Users.class);
      users.setRole(Role.USER);
      log.info("hashing the password");
      users.setPassword(passwordEncoder.encode(registrationRequestDto.getPassword()));
      log.info("saving the user into the db");
       usersRepo.save(users);
       return "Registration Successful";
    }

    @Cacheable(cacheNames = "User",key = "#email")
    public Users findByEmail(String email){
        log.info("try to find user by email");
       Optional<Users> optional= usersRepo.findByEmail(email);
       if(optional.isEmpty())throw new UserNotExist("user not exist"+email);
       return optional.get();
    }



    @Cacheable(cacheNames = "userProfile",key = "#userid")
    public ProfileResponseDto getYourProfile(Long userid){
      Users user = usersRepo.findById(userid).orElseThrow(()->{
          return new UserNotExist("user Not exist from this id ");
      });
      return modelMapper.map(user,ProfileResponseDto.class);
    }
    @Cacheable(cacheNames = "user",key = "#userId")
    public Users findById(Long userId){
    Users users= usersRepo.findById(userId).orElseThrow(()->{
        return new UserNotExist("user Not exist from this id ");
    });
    return users;
    }

    @Transactional
    public UpdateEmailResponse updateEmail(UpdateEmailRequestDto requestDto){
       log.info("find the user as the authentication user id then able to update");
       UserDetailImpl userDetail=(UserDetailImpl)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
       Long userId=userDetail.getUsers().getId();
      Users user= this.findById(userId);
      log.info("try to update the user details provided by the user ");
     boolean exist= usersRepo.existsByEmail(requestDto.getEmail());
     if (exist==true){
         throw new UserAlreadyExistException("User exist using this Email"+requestDto.getEmail());
     }
     log.info("user not exist using this email the user can be updatable :{}",requestDto.getEmail());
      user.setEmail(requestDto.getEmail());
      Users user1=usersRepo.save(user);
      UpdateEmailResponse updateEmailResponse=new UpdateEmailResponse();
      updateEmailResponse.setEmail(user1.getEmail());
      updateEmailResponse.setResponse("Email updated successfully");
       return  updateEmailResponse;
    }
}
