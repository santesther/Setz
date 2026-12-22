package br.com.voleiareia.circle;

import br.com.voleiareia.user.User;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "circle_members")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CircleMember {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "circle_id") private Circle circle;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id") private User user;
    @Enumerated(EnumType.STRING) private Role papel;
    private boolean ativo;

    public CircleMember(Circle circle, User user, Role papel) {
        this.circle = circle; this.user = user; this.papel = papel; this.ativo = true;
    }
    public void reativar() { this.ativo = true; }
}
