package br.com.voleiareia.user;

import br.com.voleiareia.security.CurrentUser;
import br.com.voleiareia.shared.DomainException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
    public record Register(@NotBlank @Size(max = 120) String nome,
                           @NotBlank @Email @Size(max = 180) String email,
                           @NotBlank @Size(min = 8, max = 72) String senha,
                           @NotNull @Past LocalDate dataNascimento,
                           @NotNull @Min(0) @Max(2) Integer alturaMetros,
                           @NotNull @Min(0) @Max(99) Integer alturaCentimetros) {}
    public record Login(@NotBlank String email, @NotBlank String senha) {}
    public record Token(String accessToken, String tipo, long expiraEmSegundos) {}
    public record Perfil(Long id, String nome, String email, int idade, int alturaCm, LocalDate dataNascimento) {}
    public record Editar(@NotBlank @Size(max = 120) String nome, @NotBlank @Email @Size(max = 180) String email,
                         @NotNull @Past LocalDate dataNascimento, @NotNull @Min(50) @Max(260) Integer alturaCm) {}
    public record Senha(@NotBlank String senhaAtual, @NotBlank @Size(min = 8, max = 72) String novaSenha) {}

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final Duration expiration;

    AuthController(UserRepository users, PasswordEncoder encoder, JwtEncoder jwtEncoder, Clock clock,
                   @Value("${app.jwt.expiration}") Duration expiration) {
        this.users = users; this.encoder = encoder; this.jwtEncoder = jwtEncoder;
        this.clock = clock; this.expiration = expiration;
    }

    @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED)
    Perfil register(@Valid @RequestBody Register r) {
        String email = r.email().toLowerCase(Locale.ROOT);
        int altura = r.alturaMetros() * 100 + r.alturaCentimetros();
        if (altura < 50 || altura > 260) throw DomainException.invalid("Confira a altura. Ela deve estar entre 0,50 m e 2,60 m.");
        if (r.senha().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw DomainException.invalid("Essa senha é longa demais. Use uma mais curta.");
        if (users.existsByEmail(email)) throw DomainException.conflict("Já existe uma conta com esse e-mail. Tente entrar.");
        return perfil(users.save(new User(r.nome().trim(), email, encoder.encode(r.senha()), r.dataNascimento(), altura)));
    }

    @PostMapping("/auth/login")
    Token login(@Valid @RequestBody Login r) {
        User user = users.findByEmail(r.email().toLowerCase(Locale.ROOT))
                .filter(u -> encoder.matches(r.senha(), u.getSenhaHash()))
                .orElseThrow(() -> DomainException.unauthorized("E-mail ou senha incorretos."));
        Instant now = clock.instant();
        var claims = JwtClaimsSet.builder().subject(user.getId().toString())
                .issuedAt(now).expiresAt(now.plus(expiration)).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new Token(token, "Bearer", expiration.toSeconds());
    }

    @GetMapping("/users/me")
    Perfil me(@AuthenticationPrincipal Jwt jwt) {
        return perfil(users.findById(CurrentUser.id(jwt))
                .orElseThrow(() -> DomainException.notFound("Usuário não encontrado")));
    }

    @PutMapping("/users/me") @Transactional
    public Perfil editar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Editar r) {
        User user = users.findById(CurrentUser.id(jwt)).orElseThrow(() -> DomainException.notFound("Usuário não encontrado"));
        String email = r.email().toLowerCase(Locale.ROOT);
        if (!email.equals(user.getEmail()) && users.existsByEmail(email)) throw DomainException.conflict("Já existe uma conta com esse e-mail. Tente entrar.");
        user.atualizar(r.nome().trim(), email, r.dataNascimento(), r.alturaCm());
        return perfil(user);
    }

    @PutMapping("/users/me/password") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    public void trocarSenha(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Senha r) {
        User user = users.findById(CurrentUser.id(jwt)).orElseThrow(() -> DomainException.notFound("Usuário não encontrado"));
        if (!encoder.matches(r.senhaAtual(), user.getSenhaHash())) throw DomainException.invalid("A senha atual não confere.");
        if (r.novaSenha().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw DomainException.invalid("Essa senha é longa demais. Use uma mais curta.");
        user.trocarSenha(encoder.encode(r.novaSenha()));
    }

    private Perfil perfil(User u) {
        return new Perfil(u.getId(), u.getNome(), u.getEmail(), u.idade(LocalDate.now(clock)), u.getAlturaCm(), u.getDataNascimento());
    }
}
