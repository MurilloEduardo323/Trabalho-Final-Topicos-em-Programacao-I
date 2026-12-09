package br.unitins.tp1.model.converterjpa;

import br.unitins.tp1.model.Classificacao;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ClassificacaoConverter implements AttributeConverter <Classificacao, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Classificacao classificacao) {
        if (classificacao == null) {
            return null;
        }
        return classificacao.getId();
    }

    @Override
    public Classificacao convertToEntityAttribute(Integer id) {
        if (id == null) {
            return null;
        }
        return Classificacao.fromId(id);
    }
    
}
