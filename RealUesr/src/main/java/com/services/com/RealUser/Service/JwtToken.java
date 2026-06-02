package com.services.com.RealUser.Service;

import com.services.com.RealUser.Entity.Users;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;

@Component
public class JwtToken {

    @Value("${Secret-Key}")
    private String secretKey;

   public SecretKey getSecretKey(){
      return Keys.hmacShaKeyFor(this.secretKey.getBytes(StandardCharsets.UTF_8));
   }

   public String generateAccessToken(Users users){
       return Jwts.builder()
               .subject(users.getId().toString())
               .claim("Email",users.getEmail())
               .claim("Role",users.getRole().toString())
               .issuedAt(new Date())
               .expiration(new Date(System.currentTimeMillis() + 1000*60*10))
               .signWith(this.getSecretKey())
               .compact();
   }

   public String generateRefreshToken(Users users){
      return Jwts.builder()
              .subject(users.getId().toString())
              .issuedAt(new Date())
              .expiration(new Date(System.currentTimeMillis()+1000L*60*60*24*30*6))
              .signWith(this.getSecretKey())
              .compact();
   }

   public Long getUserIdFromToken(String token){
       Claims claims=Jwts.parser()
               .verifyWith(getSecretKey())
               .build()
               .parseSignedClaims(token)
               .getPayload();
       return Long.valueOf(claims.getSubject());
   }


}
