package br.com.voleiareia.circle;

public enum Esporte {
    VOLEI(25, 2), FUTEVOLEI(25, 2), BEACH_TENNIS(50, 2), FUTSAL(25, 5),
    FUTEBOL(25, 2); // fora de uso: mantido só para círculos antigos

    private final int placarMaximo;
    private final int jogadoresPorTime;

    Esporte(int placarMaximo, int jogadoresPorTime) {
        this.placarMaximo = placarMaximo;
        this.jogadoresPorTime = jogadoresPorTime;
    }

    public int placarMaximo() { return placarMaximo; }
    public int jogadoresPorTime() { return jogadoresPorTime; }
}