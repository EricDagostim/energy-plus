package br.com.energyplus.controller;

import br.com.energyplus.dto.AutenticacaoResponseDto;
import br.com.energyplus.dto.LoginRequestDto;
import br.com.energyplus.dto.RegistroRequestDto;
import br.com.energyplus.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AutenticacaoResponseDto registrar(@RequestBody @Valid RegistroRequestDto dto) {
        return authService.registrar(dto);
    }

    @PostMapping("/login")
    public AutenticacaoResponseDto login(@RequestBody @Valid LoginRequestDto dto) {
        return authService.login(dto);
    }
}
