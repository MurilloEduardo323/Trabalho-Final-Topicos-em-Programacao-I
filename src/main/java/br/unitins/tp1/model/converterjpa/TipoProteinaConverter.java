package br.unitins.tp1.model.converterjpa;

import br.unitins.tp1.model.TipoProteina;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TipoProteinaConverter implements AttributeConverter <TipoProteina, Integer> {

    @Override
    public Integer convertToDatabaseColumn(TipoProteina tipo) {
        if (tipo == null) {
            return null;
        }
        return tipo.getId();
    }

    @Override
    public TipoProteina convertToEntityAttribute(Integer id) {
        if (id == null) {
            return null;
        }
        return TipoProteina.fromId(id);
    }
    
}
