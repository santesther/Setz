package br.com.voleiareia.match;

import static org.junit.jupiter.api.Assertions.*;

import br.com.voleiareia.circle.Esporte;
import br.com.voleiareia.shared.DomainException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlacarTest {
    @ParameterizedTest
    @CsvSource({"VOLEI,25,23", "FUTEVOLEI,3,1", "FUTSAL,1,0", "BEACH_TENNIS,50,40"})
    void aceita(Esporte esporte, int a, int b) {
        assertDoesNotThrow(() -> Match.validarPlacar(esporte, a, b));
    }

    @ParameterizedTest
    @CsvSource({"VOLEI,26,24", "FUTEBOL,2,2", "FUTSAL,-1,0", "BEACH_TENNIS,30,28"})
    void rejeita(Esporte esporte, int a, int b) {
        assertThrows(DomainException.class, () -> Match.validarPlacar(esporte, a, b));
    }
}