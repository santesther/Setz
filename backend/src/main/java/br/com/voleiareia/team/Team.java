package br.com.voleiareia.team;

import br.com.voleiareia.user.User;
import jakarta.persistence.*;
import lombok.*;

/** Criada apenas via TeamRepository.insertIfAbsent, sempre com player1 < player2. */
@Entity @Table(name = "teams")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Team {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long circleId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "player1_id") private User player1;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "player2_id") private User player2;

    public boolean tem(Long userId) { return player1.getId().equals(userId) || player2.getId().equals(userId); }
    public String nome() { return player1.getNome() + " / " + player2.getNome(); }
}
