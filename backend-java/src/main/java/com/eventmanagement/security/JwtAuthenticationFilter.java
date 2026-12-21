package com.eventmanagement.security;
import jakarta.servlet.*; import jakarta.servlet.http.*; import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority; import org.springframework.stereotype.Component; import org.springframework.web.filter.OncePerRequestFilter;
import com.eventmanagement.repository.UserRepository;
@Component public class JwtAuthenticationFilter extends OncePerRequestFilter {
 private final JwtService jwt; private final UserRepository users;
 public JwtAuthenticationFilter(JwtService jwt,UserRepository users){this.jwt=jwt;this.users=users;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  String h=req.getHeader("Authorization"); if(h!=null&&h.startsWith("Bearer ")){String token=h.substring(7);if(jwt.valid(token)){String id=jwt.getUserId(token);users.findById(id).filter(u->Boolean.TRUE.equals(u.getIsActive())).ifPresent(u->{var a=new UsernamePasswordAuthenticationToken(id,null,java.util.List.of(new SimpleGrantedAuthority("ROLE_"+u.getRole().toUpperCase())));a.setDetails(u);SecurityContextHolder.getContext().setAuthentication(a);});}}
  chain.doFilter(req,res);
 }
}
