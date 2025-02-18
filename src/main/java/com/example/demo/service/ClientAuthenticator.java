package com.example.demo.service;

import com.example.demo.dto.ClientLoginDTO;
import com.example.demo.service.implementation.JWTService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class ClientAuthenticator {

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JWTService jwtService;

    public String authenticate(ClientLoginDTO dto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(),dto.getPassword()));
        if (authentication.isAuthenticated()) {
            return jwtService.generateToken(dto.getEmail());
        }
        return "fail";
    }


}
