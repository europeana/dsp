package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.impl;

import eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.Dereferencer;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;

/**
 * A dereferencer implementation that performs no resolution and returns the supplied identifier unchanged.
 *
 * This implementation is intended for cases where the identifier is already the desired string value
 * or where dereferencing should be disabled while still satisfying the {@link Dereferencer} contract.
 *
 * @author Srishti Singh
 * @since 2026-12-22
 */
public class NoOpDereferencer implements Dereferencer<Resource> {

    @Override
    public Resource dereferenceById(String id) {
        Model model = ModelFactory.createDefaultModel();
        return model.createResource(id);
    }
}