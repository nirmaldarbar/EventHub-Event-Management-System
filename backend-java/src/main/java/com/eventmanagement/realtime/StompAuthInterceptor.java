package com.eventmanagement.realtime;

import com.eventmanagement.repository.UserRepository;
import com.eventmanagement.security.JwtService;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

/** Reads the JWT from the STOMP CONNECT frame and sets the user, so /user/queue/** reaches the right person. */
@Component
public class StompAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwt;
    private final UserRepository users;

    public StompAuthInterceptor(JwtService jwt, UserRepository users) {
        this.jwt = jwt;
        this.users = users;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String header = accessor.getFirstNativeHeader("Authorization");
            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);
                if (jwt.valid(token)) {
                    String id = jwt.getUserId(token);
                    users.findById(id).filter(u -> Boolean.TRUE.equals(u.getIsActive())).ifPresent(u ->
                            accessor.setUser(new UsernamePasswordAuthenticationToken(
                                    id, null, List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().toUpperCase())))));
                }
            }
            // Guests can still connect (they only get the public /topic/events feed).
        }
        return message;
    }
}
