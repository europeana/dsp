package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference;

import org.apache.jena.sparql.vocabulary.FOAF;
import org.apache.jena.vocabulary.DCTerms;
import org.apache.jena.vocabulary.DC_11;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.SKOS;

import java.util.List;
import java.util.Set;

import static eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.DereferencingFields.*;
import static eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.ProcessorUtils.*;

/**
 * Provides the default dereferencing configuration used by the catalog dereferencing process.
 * This class is not instantiable.
 *
 * @author Srishti Singh
 * @since 2026-12-09
 */
public class DereferencingConfiguration {

    public static final List<DereferencingRule<?>> RULES = List.of(

            new DereferencingRule(
                    DereferencingFields.PUBLISHER,
                    List.of(DereferencingStrategy.HTTP),
                    setType(FOAF.Agent)
                            .andThen(copyPrefLabelToName())
                            .andThen(retainProperties(Set.of(RDF.type, FOAF.name)))
                            .andThen(mapper())
            ),
            new DereferencingRule(
                    THEME,
                    List.of(DereferencingStrategy.HTTP),
                    setType(SKOS.Concept)
                            .andThen(retainProperties(Set.of(RDF.type, SKOS.prefLabel)))
                            .andThen(mapper())
            ),
            new DereferencingRule(
                    SPATIAL_COVERAGE,
                    List.of(DereferencingStrategy.HTTP),
                    setType(DCTerms.Location)
                            .andThen(addCentroid())
                            .andThen(retainProperties(Set.of(RDF.type, FOAF.name, centroid)))
                            .andThen(mapper())
            ),
            new DereferencingRule(
                    LANGUAGE,
                    List.of(DereferencingStrategy.HTTP),
                    setType(SKOS.Concept)
                            .andThen(retainProperties(Set.of(DC_11.identifier)))
                            .andThen(mapper())
            ),
            new DereferencingRule(
                    ACCRUAL_PERIODICITY,
                    List.of(DereferencingStrategy.HTTP),
                    setType(SKOS.Concept)
                            .andThen(retainProperties(Set.of(RDF.type, SKOS.prefLabel)))
                            .andThen(mapper())
            ),
            new DereferencingRule(
                    SOURCE_DATASET,
                    List.of(DereferencingStrategy.INTERNAL),
                        null
            ),
            new DereferencingRule(
                    LANDING_PAGE,
                    List.of(DereferencingStrategy.NO_OP),
                    setType(FOAF.Document)
                            .andThen(retainProperties(Set.of(RDF.type)))
                            .andThen(mapper())
            ),
            new DereferencingRule(
                    HOMEPAGE,
                    List.of(DereferencingStrategy.NO_OP),
                    setType(FOAF.Document)
                            .andThen(retainProperties(Set.of(RDF.type)))
                            .andThen(mapper()))
    );
}
