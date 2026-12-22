package br.com.voleiareia.ranking;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class DestaquesTest {
    static Estatistica e(String nome, long v, long d, long acirrados, double media) {
        return new Estatistica(1L, nome, v + d, v, d, 100.0 * v / (v + d), 0, 0, 0,
                acirrados, 0, media, 0, "VITORIA", 1, 0, 0);
    }

    @Test void escolheDestaquesComDesempate() {
        var r = Destaques.de(List.of(e("A", 5, 1, 2, 4.0), e("B", 2, 4, 2, 2.0)));
        assertEquals("A", r.duplaMaisVencedora().nome());
        assertEquals("B", r.duplaComMaisDerrotas().nome());
        assertEquals("B", r.reisDaEmocao().nome());
    }
}
