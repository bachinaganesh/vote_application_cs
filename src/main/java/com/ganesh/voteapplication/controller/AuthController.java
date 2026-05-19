package com.ganesh.voteapplication.controller;

import com.ganesh.voteapplication.auth.JWTAuth;
import com.ganesh.voteapplication.dto.LoginResponseDTO;
import com.ganesh.voteapplication.dto.UserDTO;
import com.ganesh.voteapplication.models.User;
import com.ganesh.voteapplication.service.impl.AuthService;
import com.ganesh.voteapplication.service.impl.UserDetailsServiceImpl;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserDetailsServiceImpl userDetailsService;

    @PostMapping("/signup")
    public ResponseEntity<UserDTO> signUp(@RequestBody User user) {
        UserDTO userDTO = this.userDetailsService.signUp(user);
        return new ResponseEntity<>(userDTO, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody User user, HttpServletRequest request, HttpServletResponse response) {
        LoginResponseDTO loginResponseDTO = this.authService.login(user);
        Cookie cookie = new Cookie("refreshToken", loginResponseDTO.getRefreshToken());
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        return new ResponseEntity<>(loginResponseDTO, HttpStatus.OK);
    }

    @PostMapping("/refreshtoken")
    public ResponseEntity<LoginResponseDTO> refreshToken(HttpServletRequest request) {
        String refreshToken = Arrays.stream(request.getCookies()).filter(cookie -> cookie.getName().equals("refreshToken")).findFirst()
                .map(Cookie::getValue)
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Refresh token not found in cookies"));
        LoginResponseDTO loginResponseDTO = authService.refreshToken(refreshToken);
        return new ResponseEntity<>(loginResponseDTO, HttpStatus.OK);
    }

}
