package com.services.com.RealUser.Repository;

import com.services.com.RealUser.Entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepo extends JpaRepository<Users,Long> {
   public Optional<Users>findByEmail(String email);
   public boolean existsByEmail(String email);
}
