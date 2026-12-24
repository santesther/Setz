package br.com.voleiareia.team;

import br.com.voleiareia.user.User;
import jakarta.persistence.*;
import lombok.*;

/** Criado apenas pelos inserts do TeamRepository. */
@Entity @Table(name = "teams")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Team {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long circleId;
    private String chave;
    @ManyToMany @JoinTable(name = "team_players",
            joinColumns = @JoinColumn(name = "team_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    private java.util.Set<User> jogadores = new java.util.HashSet<>();

    public String nome() {
        return jogadores.stream().sorted(java.util.Comparator.comparing(User::getId)).map(User::getNome)
                .collect(java.util.stream.Collectors.joining(" / "));
    }
}