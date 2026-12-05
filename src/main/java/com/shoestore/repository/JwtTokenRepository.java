package com.shoestore.repository;

import com.shoestore.entity.JwtToken;
import com.shoestore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JwtTokenRepository extends JpaRepository<JwtToken, Long> {
    Optional<JwtToken> findByToken(String token);

    @Query("SELECT j FROM JwtToken j JOIN FETCH j.user WHERE j.token = :token")
    Optional<JwtToken> findByTokenWithUser(@Param("token") String token);

    void deleteByToken(String token);
    void deleteByUser(User user);
}
