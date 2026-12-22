package br.com.voleiareia.match;

import static org.junit.jupiter.api.Assertions.*;

import br.com.voleiareia.shared.DomainException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlacarTest {
    @ParameterizedTest
    @CsvSource({"10,10,9", "15,15,13", "21,21,0", "21,19,21"})
    void aceita(int tipo, int a, int b) {
        assertDoesNotThrow(() -> Match.validarPlacar(tipo, a, b));
    }

    @ParameterizedTest
    @CsvSource({"21,24,22", "15,17,15", "10,9,7", "12,12,5", "10,10,10"})
    void rejeita(int tipo, int a, int b) {
        assertThrows(DomainException.class, () -> Match.validarPlacar(tipo, a, b));
    }
}
