package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference;

/**
 * Defines a contract for resolving externally referenced entities by identifier.
 *
 * @author Srishti Singh
 * @since 2026-12-10
 */
public interface Dereferencer<T> {

    /**
     * Resolves and returns the entity identified by the specified identifier.
     *
     * @param id the identifier of the entity to dereference
     * @return the dereferenced entity, or {@code null} if no entity can be resolved
     * @throws Exception if the entity cannot be dereferenced due to an underlying error
     */
    T dereferenceById(String id) throws Exception;
}