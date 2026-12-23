package com.acomprar.auth;

import com.acomprar.auth.AuthDtos.AuthResponse;
import com.acomprar.auth.AuthDtos.LoginRequest;
import com.acomprar.auth.AuthDtos.MeResponse;
import com.acomprar.auth.AuthDtos.RegisterRequest;
import com.acomprar.common.ConflictException;
import com.acomprar.common.NotFoundException;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final CurrentUser currentUser;

    AuthService(
            AppUserRepository users, PasswordEncoder passwordEncoder, TokenService tokens, CurrentUser currentUser) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.currentUser = currentUser;
    }

    AuthResponse register(RegisterRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Ya existe una cuenta con ese email");
        }
        AppUser user = users.save(new AppUser(email, passwordEncoder.encode(request.password())));
        return tokens.issue(user);
    }

    @Transactional(readOnly = true)
    AuthResponse login(LoginRequest request) {
        AppUser user = users.findByEmailIgnoreCase(request.email().strip())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                // Mismo mensaje tanto si el email no existe como si la contraseña falla: no damos pistas.
                .orElseThrow(InvalidCredentialsException::new);
        return tokens.issue(user);
    }

    @Transactional(readOnly = true)
    MeResponse me() {
        AppUser user = users.findById(currentUser.id()).orElseThrow(() -> new NotFoundException("Usuario", "actual"));
        return new MeResponse(user.getId(), user.getEmail());
    }
}
