package com.eventmanagement.security;
import com.eventmanagement.entity.User; import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey; import java.nio.charset.StandardCharsets; import java.util.Date;
import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service;
@Service public class JwtService {
 @Value("${app.jwt.secret}") private String secret;
 @Value("${app.jwt.expiration-ms:604800000}") private long expiration;
 private SecretKey key(){if(secret==null||secret.length()<32)throw new IllegalStateException("Set JWT_SECRET to a strong secret of at least 32 characters");return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));}
 public String generateToken(User user){Date now=new Date();return Jwts.builder().subject(user.getId()).claim("id",user.getId()).issuedAt(now).expiration(new Date(now.getTime()+expiration)).signWith(key()).compact();}
 public String getUserId(String token){return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload().getSubject();}
 public boolean valid(String token){try{getUserId(token);return true;}catch(Exception e){return false;}}
}
