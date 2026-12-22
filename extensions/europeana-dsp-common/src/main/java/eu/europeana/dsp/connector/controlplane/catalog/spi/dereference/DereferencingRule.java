package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference;

import java.util.List;
import java.util.function.Function;

import org.apache.jena.rdf.model.Resource;


/**
 * Defines a dereferencing rule for resolving references contained in catalog metadata.
 *
 * A rule identifies a source field that may contain an external reference, the fields to
 * retain from the dereferenced result, and the ordered strategies that may be used to
 * resolve the referenced entity.
 *
 * @param sourceField field that may contain an external reference
 * @param strategies ordered strategies that may be used to resolve the referenced entity
 * @param pipeline function that processes the dereferenced result
 */
public record DereferencingRule<T>(
        String sourceField,
        List<DereferencingStrategy> strategies,
        Function<T, Object> pipeline
) {
}