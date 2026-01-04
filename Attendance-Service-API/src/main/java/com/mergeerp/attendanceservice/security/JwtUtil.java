package com.mergeerp.attendanceservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;

@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    public UUID extractUserId(String token) {
        String userIdStr = extractClaim(token, claims -> claims.get("userId", String.class));
        return userIdStr != null ? UUID.fromString(userIdStr) : null;
    }
    
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }
    
    public UUID extractSchoolId(String token) {
        String schoolIdStr = extractClaim(token, claims -> claims.get("schoolId", String.class));
        return schoolIdStr != null ? UUID.fromString(schoolIdStr) : null;
    }
    
    public UUID extractTeacherId(String token) {
        String teacherIdStr = extractClaim(token, claims -> claims.get("teacherId", String.class));
        return teacherIdStr != null ? UUID.fromString(teacherIdStr) : null;
    }
    
    public UUID extractStudentId(String token) {
        String studentIdStr = extractClaim(token, claims -> claims.get("studentId", String.class));
        return studentIdStr != null ? UUID.fromString(studentIdStr) : null;
    }
    
    public UUID extractParentId(String token) {
        String parentIdStr = extractClaim(token, claims -> claims.get("parentId", String.class));
        return parentIdStr != null ? UUID.fromString(parentIdStr) : null;
    }
    
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    public Boolean validateToken(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }
}
