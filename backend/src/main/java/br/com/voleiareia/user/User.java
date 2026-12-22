package br.com.voleiareia.user;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Period;
import lombok.*;

@Entity @Table(name = "users")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String nome;
    private String email;
    private String senhaHash;
    private LocalDate dataNascimento;
    private int alturaCm;

    public User(String nome, String email, String senhaHash, LocalDate dataNascimento, int alturaCm) {
        this.nome = nome; this.email = email; this.senhaHash = senhaHash;
        this.dataNascimento = dataNascimento; this.alturaCm = alturaCm;
    }
    public void atualizar(String nome, String email, LocalDate dataNascimento, int alturaCm) {
        this.nome = nome; this.email = email; this.dataNascimento = dataNascimento; this.alturaCm = alturaCm;
    }
    public void trocarSenha(String hash) { this.senhaHash = hash; }
    public int idade(LocalDate hoje) { return Period.between(dataNascimento, hoje).getYears(); }
}
