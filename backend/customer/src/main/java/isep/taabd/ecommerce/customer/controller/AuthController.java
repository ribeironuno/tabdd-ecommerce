package isep.taabd.ecommerce.customer.controller;

import isep.taabd.ecommerce.customer.dtos.LoginDto;
import isep.taabd.ecommerce.customer.dtos.JwtDto;
import isep.taabd.ecommerce.customer.dtos.RegisterCustomerDto;
import isep.taabd.ecommerce.customer.exceptions.AuthException;
import isep.taabd.ecommerce.customer.services.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller()
@RequestMapping(value = "/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(value = "/login")
    public ResponseEntity<JwtDto> login(@RequestBody LoginDto authDto) {
        try {
            String token = this.authService.authenticate(authDto);
            return ResponseEntity.ok(new JwtDto(token));
        } catch (AuthException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping(value = "/register")
    public ResponseEntity<JwtDto> register(@RequestBody RegisterCustomerDto registerCustomerDto) {
        try {
            this.authService.registerCustomer(registerCustomerDto);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            // todo: handle this status
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
}
