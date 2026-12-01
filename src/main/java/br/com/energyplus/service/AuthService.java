package br.com.energyplus.service;

import br.com.energyplus.dto.AutenticacaoResponseDto;
import br.com.energyplus.dto.LoginRequestDto;
import br.com.energyplus.dto.RegistroRequestDto;
import br.com.energyplus.exception.ConflitoException;
import br.com.energyplus.exception.CredenciaisInvalidasException;
import br.com.energyplus.mapper.ClienteMapper;
import br.com.energyplus.model.Cliente;
import br.com.energyplus.repository.ClienteRepository;
import br.com.energyplus.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(ClienteRepository clienteRepository, ClienteMapper clienteMapper,
                       PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public AutenticacaoResponseDto registrar(RegistroRequestDto dto) {
        if (clienteRepository.existsByEmail(dto.email())) {
            throw new ConflitoException("Já existe um cliente com este e-mail");
        }
        if (clienteRepository.existsByDocumento(dto.documento())) {
            throw new ConflitoException("Já existe um cliente com este documento");
        }
        Cliente cliente = clienteMapper.toEntity(dto);
        cliente.setSenhaHash(passwordEncoder.encode(dto.senha()));
        return autenticar(clienteRepository.save(cliente));
    }

    @Transactional(readOnly = true)
    public AutenticacaoResponseDto login(LoginRequestDto dto) {
        Cliente cliente = clienteRepository.findByEmail(dto.email())
                .filter(encontrado -> passwordEncoder.matches(dto.senha(), encontrado.getSenhaHash()))
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail ou senha inválidos"));
        return autenticar(cliente);
    }

    private AutenticacaoResponseDto autenticar(Cliente cliente) {
        return new AutenticacaoResponseDto(
                tokenService.gerar(cliente),
                "Bearer",
                tokenService.getExpiracaoSegundos(),
                clienteMapper.toResponse(cliente)
        );
    }
}
