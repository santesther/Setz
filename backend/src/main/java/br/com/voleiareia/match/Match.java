package br.com.voleiareia.match;

import br.com.voleiareia.circle.Esporte;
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
    private String observacoes;
    private Long createdBy;
    private Instant createdAt;
    @Version private long version;

    public Match(Season season, Long createdBy, Instant createdAt) {
        this.season = season; this.circleId = season.getCircle().getId();
        this.createdBy = createdBy; this.createdAt = createdAt;
    }

    public void definirResultado(LocalDate data, Team a, Team b, int placarA, int placarB, String obs) {
        validarPlacar(season.getCircle().getEsporte(), placarA, placarB);
        this.gameDate = data; this.duplaA = a; this.duplaB = b;
        this.placarA = placarA; this.placarB = placarB;
        this.vencedora = placarA > placarB ? a : b;
        this.observacoes = obs;
    }

    static void validarPlacar(Esporte esporte, int a, int b) {
        int max = esporte.placarMaximo();
        if (a < 0 || b < 0 || a > max || b > max) throw DomainException.invalid("O placar vai de 0 a " + max);
        var passos = java.util.List.of(0, 15, 30, 40, 50);
        if (esporte == Esporte.BEACH_TENNIS && !(passos.contains(a) && passos.contains(b)))
            throw DomainException.invalid("No beach tennis, os pontos são 0, 15, 30, 40 ou 50.");
        if (a == b) throw DomainException.invalid("A partida não pode terminar empatada. Ajuste o placar.");
    }
}