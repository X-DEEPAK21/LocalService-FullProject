package com.services.com.RealUser.SecurityConfig;

import com.services.com.RealUser.Entity.Users;
import com.services.com.RealUser.Service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class LoginDetails implements UserDetailsService {
     @Autowired
    UsersService usersService;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
      Users users= usersService.findByEmail(username);
      if(users.getIsVerified()==false){
          throw new LockedException("user Blocked by Admin");
      }
      return  new UserDetailImpl(users);
    }
}
