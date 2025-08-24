package com.javatechie.controller;

import com.javatechie.dto.AuthRequest;
import com.javatechie.entity.MyUser;
import com.javatechie.service.AuthService;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthService service;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<MyUser> addNewUser(@RequestBody MyUser user) {
        if(service.saveUser(user)) {
            return new ResponseEntity(user, HttpStatus.CREATED);
        }
        return new ResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PostMapping("/generateToken")
    public String getToken(@RequestBody AuthRequest authRequest) {
        System.out.println("heere");
        Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getName(), authRequest.getPassword()));
        if (authenticate.isAuthenticated()) {
            return service.generateToken(authRequest.getName());
        } else {
            throw new RuntimeException("invalid access");
        }
    }

    @GetMapping("/validate/{token}")
    public ResponseEntity<?> validateToken(@PathVariable String token) {
        System.out.println("validation");
        if(service.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.OK).body("Jwt token is valid");
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Your Jwt Token is not valid");
    }
}
