package com.services.com.RealUser.Service;

import com.services.com.RealUser.Entity.Users;
import com.services.com.RealUser.SecurityConfig.UserDetailImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
public class JwtVerify extends OncePerRequestFilter {
    @Autowired
    JwtToken jwtToken;
    @Autowired
    UsersService usersService;
    @Autowired
    @Qualifier("handlerExceptionResolver")
    HandlerExceptionResolver handlerExceptionResolver;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
      try{
           String header=request.getHeader("Authorization");
          if (header == null || !(header.startsWith("Bearer"))) {
              filterChain.doFilter(request, response);
              return;
          }
          String token=header.split("Bearer ")[1];
          Long userid=jwtToken.getUserIdFromToken(token);
          if(token!=null && SecurityContextHolder.getContext().getAuthentication()==null){
          Users user= usersService.findById(userid);
              UserDetailImpl userDetail=new UserDetailImpl(user);
              UsernamePasswordAuthenticationToken token1=
                      new UsernamePasswordAuthenticationToken(userDetail,null,userDetail.getAuthorities());
              SecurityContextHolder.getContext().setAuthentication(token1);

          }
          filterChain.doFilter(request,response);

      }catch (Exception ex){
        handlerExceptionResolver.resolveException(request,response,null,ex);
      }
    }
}
