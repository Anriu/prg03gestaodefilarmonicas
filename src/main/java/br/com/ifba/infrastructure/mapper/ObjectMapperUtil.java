package br.com.ifba.infrastructure.mapper;

import java.util.List;
import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.stereotype.Component;

/**
 * Utilitário de conversão entre objetos (entidade &lt;-&gt; DTO) baseado no ModelMapper.
 *
 * <p>A estratégia {@code STRICT} só copia atributos com o mesmo nome nos dois lados.
 * Por isso campos como {@code instrumentoId} ou {@code pecaIds} dos DTOs de entrada
 * não são copiados automaticamente: os relacionamentos são resolvidos pelos Services.</p>
 *
 * @author anriu
 */
@Component
public class ObjectMapperUtil {

    /** Instância única do ModelMapper, configurada uma vez no bloco estático abaixo. */
    private static final ModelMapper MODEL_MAPPER;

    static {
        MODEL_MAPPER = new ModelMapper();
        MODEL_MAPPER.getConfiguration()
                .setAmbiguityIgnored(true)
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE)
                // Campos nulos no DTO não sobrescrevem o destino (ex.: Boolean null -> boolean false).
                .setSkipNullEnabled(true);
    }

    /**
     * Converte um objeto para outra classe.
     *
     * @param object objeto de origem.
     * @param clazz  classe de destino.
     * @param <Input>  tipo de origem.
     * @param <Output> tipo de destino.
     * @return nova instância de {@code clazz} preenchida com os dados de {@code object}.
     */
    public <Input, Output> Output map(final Input object, final Class<Output> clazz) {
        return MODEL_MAPPER.map(object, clazz);
    }

    /**
     * Converte uma lista de objetos para uma lista de outra classe.
     *
     * @param objectList lista de origem.
     * @param clazz      classe de destino de cada elemento.
     * @param <Input>  tipo de origem.
     * @param <Output> tipo de destino.
     * @return nova lista com os elementos convertidos.
     */
    public <Input, Output> List<Output> mapAll(final List<Input> objectList, final Class<Output> clazz) {
        return objectList.stream()
                .map(object -> map(object, clazz))
                .toList();
    }
}
