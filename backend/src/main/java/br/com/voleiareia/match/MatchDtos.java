package br.com.voleiareia.match;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class MatchDtos {
    private MatchDtos() {}

    public record Request(@NotNull LocalDate dataJogo,
                          @NotNull java.util.List<@NotNull Long> timeA,
                          @NotNull java.util.List<@NotNull Long> timeB,
                          @NotNull @Min(0) @Max(99) Integer placarA,
                          @NotNull @Min(0) @Max(99) Integer placarB,
                          @Size(max = 500) String observacoes) {}

    public record Response(Long id, LocalDate dataJogo, Long duplaAId, String duplaA, Long duplaBId, String duplaB,
                           int placarA, int placarB, Long vencedoraId, String observacoes) {
        static Response of(Match m) {
            return new Response(m.getId(), m.getGameDate(), m.getDuplaA().getId(), m.getDuplaA().nome(),
                    m.getDuplaB().getId(), m.getDuplaB().nome(), m.getPlacarA(), m.getPlacarB(),
                    m.getVencedora().getId(), m.getObservacoes());
        }
    }
}