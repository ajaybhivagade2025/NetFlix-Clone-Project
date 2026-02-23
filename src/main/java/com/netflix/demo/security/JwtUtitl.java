package com.netflix.demo.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtitl {

    private static final long JWT_TOKEN_VALIDITY=30L * 24 * 60 * 1000;

    @Value("${jwt.secret:defaultSecreKeyForNetdflixClone}")
    private String secret;

    public SecretKey getSigningKey(){
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
    public String getUsernameFromToken(String token){
        return getClaimFromToken(token,Claims::getSubject);
    }
    public String getRoleFromToken(String token){
        return getClaimFromToken(token,claims -> claims.get("role",String.class));
    }
    public Date getExpirationToken(String token){
        return getClaimFromToken(token,Claims::getExpiration);
    }
    public  <T> T getClaimFromToken(String token, Function<Claims,T>claimsTFunction){
     final Claims   claims=getAllClaimsFromToken(token);
     return claimsTFunction.apply(claims);
    }
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    public Boolean isTokenExpried(String token){
        final var expirationToken = getExpirationToken(token);
        return expirationToken.before(new Date());
    }
    public String generateToken(String username,String role){
        Map<String,Object> claims=new HashMap<>();
        claims.put("role",role);
        return doGenerateToken(claims,username);
    }
    private String doGenerateToken(Map<String,Object> claims,String subjet){
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subjet)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+JWT_TOKEN_VALIDITY))
                .signWith(getSigningKey())
                .compact();

    }
    public Boolean validateToken(String  token){
        try{
            getAllClaimsFromToken(token);
            return !isTokenExpried(token);
        } catch (Exception e) {
            return false;
        }

    }
}
