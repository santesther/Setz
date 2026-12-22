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

    public Circle(String nome, String codigoConvite, boolean permiteRegistroPorMembros) {
        this.nome = nome; this.codigoConvite = codigoConvite;
        this.permiteRegistroPorMembros = permiteRegistroPorMembros;
    }
}
