package br.com.voleiareia.match;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.com.voleiareia.circle.*;
import br.com.voleiareia.match.MatchDtos.*;
import br.com.voleiareia.season.*;
import br.com.voleiareia.shared.DomainException;
import br.com.voleiareia.team.TeamRepository;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.http.HttpStatus;

class MatchServiceTest {
    final MatchRepository matches = mock(MatchRepository.class);
    final SeasonRepository seasons = mock(SeasonRepository.class);
    final TeamRepository teams = mock(TeamRepository.class);
    final CircleMemberRepository members = mock(CircleMemberRepository.class);
    final AccessGuard guard = mock(AccessGuard.class);
    final LocalDate hoje = LocalDate.of(2026, 12, 20);
    final Clock clock = Clock.fixed(Instant.parse("2026-12-20T15:00:00Z"), ZoneOffset.UTC);
    final MatchService service = new MatchService(matches, seasons, teams, members, guard, clock);
    final CircleMember actor = mock(CircleMember.class, RETURNS_DEEP_STUBS);

    @BeforeEach void setup() {
        when(guard.member(1L, 10L)).thenReturn(actor);
        when(actor.getPapel()).thenReturn(Role.ADMIN);
    }

    Season ativa(LocalDate fim) {
        var circulo = mock(Circle.class);
        when(circulo.getEsporte()).thenReturn(Esporte.VOLEI);
        var s = new Season(circulo, "Verão", LocalDate.of(2026, 12, 1), fim);
        s.ativar(LocalDate.of(2026, 12, 1));
        when(seasons.lockShared(2L, 1L)).thenReturn(Optional.of(s));
        return s;
    }

    static Request request(long a, long b, long c, long d) {
        return new Request(LocalDate.of(2026, 12, 20), List.of(a, b), List.of(c, d), 21, 19, null);
    }

    DomainException falha(Request r) {
        var e = assertThrows(DomainException.class, () -> service.registrar(1L, 2L, 10L, r));
        verify(matches, never()).save(any());
        return e;
    }

    @Test void rejeitaPeriodoVencidoMesmoAntesDoJob() {
        ativa(hoje.minusDays(1));
        assertEquals(HttpStatus.CONFLICT, falha(request(10, 11, 12, 13)).status());
    }

    @Test void rejeitaJogadorRepetido() {
        ativa(hoje);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, falha(request(10, 11, 10, 13)).status());
    }

    @Test void rejeitaJogadorDeForaDoCirculo() {
        ativa(hoje);
        when(members.findAtivos(any(), any())).thenReturn(List.of(actor, actor, actor));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, falha(request(10, 11, 12, 99)).status());
    }

    @Test void membroNaoRegistraPartidaAlheia() {
        ativa(hoje);
        when(actor.getPapel()).thenReturn(Role.MEMBRO);
        when(actor.getCircle().isPermiteRegistroPorMembros()).thenReturn(true);
        assertEquals(HttpStatus.FORBIDDEN, falha(request(11, 12, 13, 14)).status());
    }
}