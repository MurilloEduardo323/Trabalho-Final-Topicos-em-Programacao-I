package br.unitins.tp1.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;

import jakarta.ws.rs.BadRequestException;

@JsonFormat (shape = Shape.OBJECT)
public enum Classificacao {
    CASA(1, "Casa"),
    TRABALHO(2, "Trabalho"),
    OUTRO(3, "Outro");

    private final int id;
    private final String nome;

    Classificacao(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public static Classificacao fromId(int id) {
        for (Classificacao classificacao : Classificacao.values()) {
            if (classificacao.getId() == id) {
                return classificacao;
            }
        }
        throw new BadRequestException("Classificacao invalida: " + id);
    }
}
