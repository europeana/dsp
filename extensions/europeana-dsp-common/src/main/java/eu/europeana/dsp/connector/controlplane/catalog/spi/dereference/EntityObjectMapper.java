package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference;

import java.io.*;
import java.util.Map;
import java.util.function.Function;

import com.apicatalog.jsonld.JsonLd;
import com.apicatalog.jsonld.JsonLdError;
import com.apicatalog.jsonld.document.JsonDocument;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonWriter;
import jakarta.json.stream.JsonGenerator;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.riot.RDFDataMgr;
import org.apache.jena.riot.RDFFormat;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Maps a Jena {@link Resource} to a JSON-LD-derived
 * {@link Map} representation.
 *
 * The mapper serializes the resource model as flattened JSON-LD, compacts it
 * with a predefined JSON-LD context, converts the compacted JSON object to a
 * map, and removes the top-level {@code @context} entry from the returned
 * result.
 *
 * @see Function
 * @see Resource
 */
public class EntityObjectMapper implements Function<Resource, Map<String, Object>> {

    private static String contextJson = """
        {
          "@context": {
            "dcat": "http://www.w3.org/ns/dcat#",
            "dct": "http://purl.org/dc/terms/",
            "skos": "http://www.w3.org/2004/02/skos/core#",
            "foaf": "http://xmlns.com/foaf/0.1/",
            "Location": "dct:Location",
            "prefLabel": {
                "@id": "skos:prefLabel",
                "@container": "@language"
            },
            "name" : {
                 "@id": "foaf:name",
                 "@container": "@language"
            },
            "centroid": "dcat:centroid"
          }
        }
    """;

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};


    @Override
    public Map<String, Object> apply(Resource r) {
        try {
        // 1. Write Jena model to raw JSON-LD (no prefix compaction needed yet)
        ByteArrayOutputStream rawOut = new ByteArrayOutputStream();
        RDFDataMgr.write(rawOut, r.getModel(), RDFFormat.JSONLD_FLAT);

        // 2. Compact using Titanium with your custom @context
        JsonDocument doc = JsonDocument.of(new ByteArrayInputStream(rawOut.toByteArray()));
        JsonDocument contextDoc = JsonDocument.of(new StringReader(contextJson));

        JsonObject compacted = JsonLd.compact(doc, contextDoc).get();

        // 3. Convert to Map (and remove @context)
        StringWriter sw = new StringWriter();
        try (JsonWriter jw = Json.createWriterFactory(Map.of(JsonGenerator.PRETTY_PRINTING, true)).createWriter(sw)) {
            jw.writeObject(compacted);
        }

        Map<String, Object> map = MAPPER.readValue(sw.toString(), MAP_TYPE);
        map.remove("@context");
        return map;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to serialize or parse JSON-LD", e);
        } catch (JsonLdError e) {
            throw new RuntimeException("Failed to compact JSON-LD", e);
        }
    }

}
