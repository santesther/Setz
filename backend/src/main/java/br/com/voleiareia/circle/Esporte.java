package br.com.voleiareia.circle;

public enum Esporte {
    VOLEI(25), FUTEVOLEI(25), BEACH_TENNIS(99), FUTSAL(25), FUTEBOL(25);

    private final int placarMaximo;

    Esporte(int placarMaximo) { this.placarMaximo = placarMaximo; }
    public int placarMaximo() { return placarMaximo; }
}
