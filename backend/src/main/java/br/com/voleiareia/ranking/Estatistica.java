package br.com.voleiareia.ranking;

public record Estatistica(Long id, String nome, long jogos, long vitorias, long derrotas, double aproveitamento,
                          long pontosPro, long pontosContra, long saldo,
                          long jogosAcirrados, long acirradosVencidos, double diferencaMedia, long menorDiferenca,
                          String sequenciaTipo, long sequenciaAtual,
                          long maiorSequenciaVitorias, long maiorSequenciaDerrotas) {

    static Estatistica of(RankingRepository.Linha l) {
        return new Estatistica(l.getEntidadeId(), l.getNome(), l.getJogos(), l.getVitorias(), l.getDerrotas(),
                l.getAproveitamento(), l.getPontosPro(), l.getPontosContra(), l.getSaldo(),
                l.getAcirrados(), l.getAcirradosVencidos(), l.getDiferencaMedia(), l.getMenorDiferenca(),
                l.getUltimoVenceu() ? "VITORIA" : "DERROTA", l.getSequenciaAtual(),
                l.getMaiorSequenciaVitorias(), l.getMaiorSequenciaDerrotas());
    }
}
