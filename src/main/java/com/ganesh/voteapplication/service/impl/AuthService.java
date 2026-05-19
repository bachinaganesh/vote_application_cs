package com.ganesh.voteapplication.service.impl;

import com.ganesh.voteapplication.auth.JWTAuth;
import com.ganesh.voteapplication.dto.LoginResponseDTO;
import com.ganesh.voteapplication.exceptions.ResourceNotFoundException;
import com.ganesh.voteapplication.models.Session;
import com.ganesh.voteapplication.models.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JWTAuth jwtAuth;
    private final UserDetailsServiceImpl userDetailsService;
    private final SessionService sessionService;

    public LoginResponseDTO login(User user) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
        User authUser = (User) authentication.getPrincipal();
        log.info("user: {}", authUser);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        assert authUser != null;
        String accessToken = jwtAuth.generateAccessToken(authUser);
        String refreshToken = jwtAuth.generateRefreshToken(authUser);
        /**
         * 1. check the session limit
         * 2. If session limit exceeded then remove the least used session
         * 3. If not then create a new session in database
         */
        sessionService.generateNewSession(authUser, refreshToken);
        return new LoginResponseDTO(authUser.getId(), accessToken, refreshToken);
    }

    public LoginResponseDTO refreshToken(String refreshToken) {
        /**
         * 1. Check the corresponding session is existed or not with the refresh token
         * 2. If session existed and validate the refresh token and generate a new access token
         * 3. If session existed and refresh token is not valid then throw an exception and remove the session from database
         * 4. If session is not existed then throw an exception try to login again
         */
        Optional<Session> optionalSession = this.sessionService.findSessionByRefreshToken(refreshToken);

        if(optionalSession.isPresent()) {
            Session session = optionalSession.get();
            Long id = null;

            try {
                id = this.jwtAuth.getIdFromToken(refreshToken);
            }
            catch (Exception e) {
                this.sessionService.deleteSession(session);
                throw e;
            }
            User user = this.userDetailsService.getUserById(id);

            String accessToken = jwtAuth.generateAccessToken(user);
            session.setLastUsedAt(LocalDateTime.now());
            this.sessionService.saveSession(session);
            return new LoginResponseDTO(user.getId(), accessToken, refreshToken);
        }
        throw new ResourceNotFoundException("Session not found with the provided refresh token");
    }
}
