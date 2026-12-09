package br.unitins.tp1.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;

import jakarta.ws.rs.BadRequestException;

@JsonFormat (shape = Shape.OBJECT)
public enum TipoProteina {
    WHEY_CONCENTRADO(1, "Whey Protein Concentrado"),
    WHEY_ISOLADO(2, "Whey Protein Isolado"),
    WHEY_HIDROLISADO(3, "Whey Protein Hidrolisado"),
    CASEINA(4, "Caseina"),
    ALBUMINA(5, "Albumina"),
    PROTEINA_VEGETAL(6, "Proteina Vegetal"),
    BLEND(7, "Blend de Proteinas");

    private final int id;
    private final String nome;

    TipoProteina(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public static TipoProteina fromId(int id) {
        for (TipoProteina tipo : TipoProteina.values()) {
            if (tipo.getId() == id) {
                return tipo;
            }
        }
        throw new BadRequestException("Tipo de proteina invalido: " + id);
    }
}
