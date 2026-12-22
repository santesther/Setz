package br.com.voleiareia.ranking;

import java.util.*;

public record Destaques(Estatistica duplaMaisVencedora, Estatistica duplaComMaisDerrotas,
                        Estatistica reisDaEmocao) {

    static Destaques de(List<Estatistica> duplas) {
        var porNome = Comparator.comparing(Estatistica::nome);
        return new Destaques(
                duplas.stream().filter(e -> e.vitorias() > 0).min(
                        Comparator.comparingLong(Estatistica::vitorias).reversed()
                                .thenComparing(Comparator.comparingDouble(Estatistica::aproveitamento).reversed())
                                .thenComparing(porNome)).orElse(null),
                duplas.stream().filter(e -> e.derrotas() > 0).min(
                        Comparator.comparingLong(Estatistica::derrotas).reversed()
                                .thenComparingDouble(Estatistica::aproveitamento)
                                .thenComparing(porNome)).orElse(null),
                duplas.stream().filter(e -> e.jogosAcirrados() > 0).min(
                        Comparator.comparingLong(Estatistica::jogosAcirrados).reversed()
                                .thenComparingDouble(Estatistica::diferencaMedia)
                                .thenComparing(porNome)).orElse(null));
    }
}
