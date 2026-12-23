package br.com.voleiareia.circle;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "circles")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Circle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String nome;
    private String codigoConvite;
    private boolean permiteRegistroPorMembros;
    @Enumerated(EnumType.STRING) private Esporte esporte;
    private boolean ativo;

    public Circle(String nome, Esporte esporte, String codigoConvite, boolean permiteRegistroPorMembros) {
        this.nome = nome; this.esporte = esporte; this.ativo = true; this.codigoConvite = codigoConvite;
        this.permiteRegistroPorMembros = permiteRegistroPorMembros;
    }

    public void renomear(String nome) { this.nome = nome; }
    public void definirAtivo(boolean ativo) { this.ativo = ativo; }
    public void exigirAtivo() {
        if (!ativo) throw br.com.voleiareia.shared.DomainException.conflict("Este círculo está desativado");
    }
}
