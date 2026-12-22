package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference;

import org.eclipse.edc.spi.monitor.Monitor;

import java.util.List;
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

    private final Map<DereferencingStrategy, Dereferencer> dereferencers;
    private final Monitor monitor;

    public DereferencingProcessor(Map<DereferencingStrategy, Dereferencer> dereferencers, Monitor monitor) {
        this.dereferencers = dereferencers;
        this.monitor = monitor;
    }

    /**
     * Processes the supplied metadata properties by applying the configured dereferencing rules.
     *
     * @param properties metadata properties to inspect and update with dereferenced values
     */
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
            List<String> entityIds = extractEntityIds(value);

            if (entityIds.isEmpty()) {
                continue;
            }

            monitor.debug("Dereferencing property %s : %s".formatted(propertyKey, entityIds));
            Object dereferencedValue = dereferenceValue(rule, value);
            properties.put(propertyKey, dereferencedValue);
        }
    }

    /**
     * Resolves the supplied value according to the given dereferencing rule.
     *
     * String values are treated as entity identifiers and replaced with the dereferenced
     * entity when resolution succeeds. Lists are processed recursively and returned as a
     * list of dereferenced values. Maps containing a non-blank string value under the
     * "@id" key are resolved using that identifier. Values that cannot be dereferenced are
     * returned unchanged.
     *
     * @param rule dereferencing rule that defines the strategies and pipeline to use
     * @param value value to inspect and dereference
     * @return dereferenced value when resolution succeeds, recursively processed list, or
     *         the original value when no dereferenced entity is available
     */
    private Object dereferenceValue(DereferencingRule<?> rule, Object value) {
        if (value instanceof String entityId) {
            Object entity = dereferenceId(rule, entityId);
            return entity != null ? entity : value;
        }

        if (value instanceof List<?> values) {
            return values.stream()
                    .map(item -> dereferenceValue(rule, item))
                    .toList();
        }

        if (value instanceof Map<?, ?> map) {
            Object id = map.get("@id");

            if (id instanceof String entityId && !entityId.isBlank()) {
                Object entity = dereferenceId(rule, entityId);
                return entity != null ? entity : value;
            }
        }
        return value;
    }

    /**
     * Attempts to resolve the specified entity identifier using the ordered strategies
     * configured by the dereferencing rule.
     *
     * @param rule dereferencing rule that defines the strategies and pipeline to use
     * @param entityId identifier of the entity to dereference
     * @return the first successfully dereferenced and processed entity, or {@code null} if
     *         the identifier is blank, no strategy can resolve it, or processing yields no entity
     */
    private Object dereferenceId(DereferencingRule<?> rule, String entityId) {
        if (entityId == null || entityId.isBlank()) {
            return null;
        }

        for (DereferencingStrategy strategy : rule.strategies()) {
            Dereferencer<?> dereferencer = dereferencers.get(strategy);

            if (dereferencer == null) {
                continue;
            }

            try {
                monitor.debug("Dereferencing %s using strategy %s".formatted(entityId, strategy));
                Object response = dereferencer.dereferenceById(entityId);

                if (response == null) {
                    continue;
                }

                Object entity = applyPipeline(rule, response);
                if (entity != null) {
                    return entity;
                }
            } catch (Exception e) {
                monitor.warning("Dereferencing failed using strategy %s for %s".formatted(strategy, entityId), e);
            }
        }
        return null;
    }


    /**
     * Extracts entity identifiers from the supplied value.
     *
     * String values are returned as a single identifier when non-blank. Lists are
     * processed recursively and flattened. Maps contribute the value associated with
     * the {@code @id} key when it is a non-blank string. Blank, unsupported, or
     * missing values produce no identifiers.
     *
     * @param value value to inspect for entity identifiers
     * @return list of extracted non-blank entity identifiers, or an empty list when none are found
     */
    private List<String> extractEntityIds(Object value) {
        if (value instanceof String id) {
            return id.isBlank() ? List.of() : List.of(id);
        }

        if (value instanceof List<?> values) {
            return values.stream()
                    .flatMap(item -> extractEntityIds(item).stream())
                    .toList();
        }

        if (value instanceof Map<?, ?> map) {
            Object id = map.get("@id");
            return id instanceof String entityId && !entityId.isBlank()
                    ? List.of(entityId)
                    : List.of();
        }

        return List.of();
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