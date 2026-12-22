package br.com.voleiareia.match;

import br.com.voleiareia.season.Season;
import br.com.voleiareia.shared.DomainException;
import br.com.voleiareia.team.Team;
import jakarta.persistence.*;
import java.time.*;
import lombok.*;

@Entity @Table(name = "matches")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Match {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long circleId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "season_id") private Season season;
    private LocalDate gameDate;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "team_a_id") private Team duplaA;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "team_b_id") private Team duplaB;
    @Column(name = "score_a") private int placarA;
    @Column(name = "score_b") private int placarB;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "winner_team_id") private Team vencedora;
    private int tipoPlacar;
    private String observacoes;
    private Long createdBy;
    private Instant createdAt;
    @Version private long version;

    public Match(Season season, Long createdBy, Instant createdAt) {
        this.season = season; this.circleId = season.getCircle().getId();
        this.createdBy = createdBy; this.createdAt = createdAt;
    }

    public void definirResultado(LocalDate data, Team a, Team b, int tipoPlacar, int placarA, int placarB, String obs) {
        validarPlacar(tipoPlacar, placarA, placarB);
        if (placarA < 0 || placarB < 0 || placarA > 99 || placarB > 99) throw DomainException.invalid("Placar inválido");
        this.gameDate = data; this.duplaA = a; this.duplaB = b;
        this.tipoPlacar = tipoPlacar;
        this.placarA = placarA; this.placarB = placarB;
        this.vencedora = placarA > placarB ? a : b;
        this.observacoes = obs;
    }

    /** O vencedor faz exatamente o número de pontos do jogo. */
    static void validarPlacar(int tipo, int a, int b) {
        if (tipo != 10 && tipo != 15 && tipo != 21)
            throw DomainException.invalid("Tipo de placar deve ser 10, 15 ou 21");
        if (a < 0 || b < 0 || a == b || Math.max(a, b) != tipo)
            throw DomainException.invalid("Placar %d x %d inválido para jogo de %d pontos".formatted(a, b, tipo));
    }
}
