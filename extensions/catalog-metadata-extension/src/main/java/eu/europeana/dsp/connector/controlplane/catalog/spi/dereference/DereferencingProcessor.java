package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.function.Function;

import static eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.ProcessorUtils.getLocalName;

/**
 * Processes catalog property maps by replacing configured string references with
 * selected fields from dereferenced external entities.
 *
 * The processor evaluates the rules defined by DereferencingConfiguration.RULES.
 *
 * @author Srishti Singh
 * @since 2026-12-10
 */
public class DereferencingProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(DereferencingProcessor.class);
    private final Map<DereferencingStrategy, Dereferencer> dereferencers;

    public DereferencingProcessor(Map<DereferencingStrategy, Dereferencer> dereferencers) {
        this.dereferencers = dereferencers;
    }

    public void process(Map<String, Object> properties) {
        for (DereferencingRule<?> rule : DereferencingConfiguration.RULES) {
            String propertyKey = properties.keySet().stream()
                    .filter(key -> getLocalName(key).equals(rule.sourceField()))
                    .findFirst()
                    .orElse(null);

            if (propertyKey == null) {
                continue;
            }

            Object value = properties.get(propertyKey);
            if (!(value instanceof String entityId) || entityId.isBlank()) {
                continue;
            }

            for (DereferencingStrategy strategy : rule.strategies()) {
                Dereferencer dereferencer = dereferencers.get(strategy);
                if (dereferencer == null) {
                    continue;
                }
                try {
                    LOGGER.info("Dereferencing using strategy {} for {}", strategy, entityId);
                    Object response = dereferencer.dereferenceById(entityId);
                    if (response == null) {
                        continue;
                    }

                    Object entity = applyPipeline(rule, response);
                    if (entity != null) {
                        properties.put(propertyKey, entity);
                        break;
                    }

                } catch (Exception e) {
                    LOGGER.warn("Dereferencing failed using strategy {} for {}", strategy, entityId, e);
                }
            }
        }
    }


    /**
     * Applies the processing pipeline configured on the dereferencing rule to the
     * dereferenced response.
     *
     * @param <T> expected input type of the rule pipeline
     * @param rule dereferencing rule that provides the pipeline to apply
     * @param response dereferenced response to process
     * @return result produced by the rule pipeline
     */
    @SuppressWarnings("unchecked")
    private <T> Object applyPipeline(DereferencingRule<?> rule, Object response) {
        if (rule.pipeline() == null) {
            return response;
        }
        Function<T, Object> pipeline = (Function<T, Object>) rule.pipeline();
        return pipeline.apply((T) response);
    }


}