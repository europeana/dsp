package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference;

import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;

import org.apache.jena.rdf.model.*;
import org.apache.jena.sparql.vocabulary.FOAF;
import org.apache.jena.vocabulary.DCAT;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.SKOS;

import static org.apache.jena.rdf.model.ResourceFactory.*;

/**
 * Utility methods for processing RDF data.
 */
public class ProcessorUtils {

    public static final Property centroid  = createProperty(DCAT.NAMESPACE + "centroid");
    public static final Property latitude  = createProperty("http://www.w3.org/2003/01/geo/wgs84_pos#lat");
    public static final Property longitude = createProperty("http://www.w3.org/2003/01/geo/wgs84_pos#long");

    private static final EntityObjectMapper mapper = new EntityObjectMapper();

    public static EntityObjectMapper mapper() { return mapper; }

    // Helper factory returning a UnaryOperator<Resource>
    public static UnaryOperator<Resource> retainProperties(Set<Property> allowed) {
        return resource -> {
            Model target = ModelFactory.createDefaultModel();
            resource.listProperties()
                    .filterKeep(stmt -> allowed.contains(stmt.getPredicate()))
                    .forEachRemaining(target::add);
            // Return the same resource URI/AnonId bound to the new filtered model
            return resource.inModel(target);
        };
    }

    /**
     * Creates an operator that copies all SKOS preferred label values from a resource
     * to FOAF name properties on the same resource.
     *
     * The returned operator mutates the supplied resource by adding one FOAF.name
     * statement for each existing SKOS.prefLabel statement, then returns that same
     * resource.
     *
     * @return unary operator that copies SKOS.prefLabel values to FOAF.name properties
     */
    public static UnaryOperator<Resource> copyPrefLabelToName() {
        return resource -> {
            List<RDFNode> labels = resource.listProperties(SKOS.prefLabel)
                    .mapWith(Statement::getObject)
                    .toList();

            labels.forEach(label -> resource.addProperty(FOAF.name, label));

            return resource;
        };
    }

    public static UnaryOperator<Resource> setType(Resource type) {
        return resource -> {
            resource.removeAll(RDF.type);
            resource.addProperty(RDF.type, type);
            return resource;
        };
    }

    public static UnaryOperator<Resource> addCentroid() {
        return resource -> {
            Statement latStmt = resource.getProperty(latitude);
            Statement lonStmt = resource.getProperty(longitude);

            if (latStmt == null || lonStmt == null) { return resource; }

            double lat = latStmt.getDouble();
            double lon = lonStmt.getDouble();

            // WKT format uses POINT(lon lat)
            String wkt = String.format("POINT(%s %s)", lon, lat);
            resource.addProperty(centroid, wkt);

            return resource;
        };
    }

    /**
     * Extracts the local name from a property URI.
     *
     * @param propertyUri property URI
     * @return local name
     */
    public static String getLocalName(String propertyUri) {
        int separator = Math.max(
                propertyUri.lastIndexOf('/'),
                propertyUri.lastIndexOf('#')
        );
        return propertyUri.substring(separator + 1);
    }
}
