package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.LoginDTO;
import com.ecommerce.backend.dto.RegistroUsuarioDTO;
import com.ecommerce.backend.dto.UsuarioDTO;
import com.ecommerce.backend.exception.BadRequestException;
import com.ecommerce.backend.model.Usuario;
import com.ecommerce.backend.repository.UsuarioRepository;
import com.ecommerce.backend.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private EmailService emailService;

    @Transactional
    public Map<String, Object> login(LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getEmail(),
                        loginDTO.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtTokenProvider.generarToken(authentication);

        Usuario usuario = usuarioRepository.findByEmail(loginDTO.getEmail())
                .orElseThrow(() -> new BadRequestException("Usuario no encontrado"));

        if (!usuario.getActivo()) {
            throw new BadRequestException("Usuario inactivo");
        }

        // Actualizar último acceso
        usuarioService.actualizarUltimoAcceso(usuario.getId());

        UsuarioDTO usuarioDTO = usuarioService.obtenerPorId(usuario.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("usuario", usuarioDTO);

        return response;
    }

    @Transactional
    public UsuarioDTO registrar(RegistroUsuarioDTO registroDTO) {
        UsuarioDTO usuarioCreado = usuarioService.crear(registroDTO);

        // Enviar email de bienvenida
        Usuario usuario = usuarioRepository.findById(usuarioCreado.getId())
                .orElseThrow(() -> new BadRequestException("Error al crear usuario"));

        emailService.enviarEmailBienvenida(usuario);

        return usuarioCreado;
    }
}