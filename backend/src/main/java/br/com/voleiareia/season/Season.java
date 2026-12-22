package br.com.voleiareia.season;

import br.com.voleiareia.circle.Circle;
import br.com.voleiareia.shared.DomainException;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;

@Entity @Table(name = "seasons")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Season {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "circle_id") private Circle circle;
    private String nome;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    @Enumerated(EnumType.STRING) private SeasonStatus status;
    private String relatorioFinal;

    public Season(Circle circle, String nome, LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) throw DomainException.invalid("dataFim anterior a dataInicio");
        this.circle = circle; this.nome = nome; this.dataInicio = inicio; this.dataFim = fim;
        this.status = SeasonStatus.PLANEJADA;
    }

    public void ativar(LocalDate hoje) {
        if (status != SeasonStatus.PLANEJADA) throw DomainException.conflict("Só períodos planejados podem ser ativados");
        if (hoje.isBefore(dataInicio) || hoje.isAfter(dataFim))
            throw DomainException.invalid("Hoje está fora do intervalo do período");
        status = SeasonStatus.ATIVA;
    }

    /** O prazo vale mesmo que o job ainda não tenha rodado. dataFim é inclusiva. */
    public void exigirAberta(LocalDate hoje) {
        if (status != SeasonStatus.ATIVA || hoje.isAfter(dataFim))
            throw DomainException.conflict("O período não está ativo");
    }

    public void encerrar(String relatorio) {
        if (status != SeasonStatus.ATIVA) throw DomainException.conflict("Só períodos ativos podem ser encerrados");
        status = SeasonStatus.ENCERRADA;
        relatorioFinal = relatorio;
    }
}
