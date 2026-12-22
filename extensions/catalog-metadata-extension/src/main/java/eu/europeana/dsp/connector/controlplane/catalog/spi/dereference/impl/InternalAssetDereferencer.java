package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.impl;

import eu.europeana.dsp.connector.controlplane.catalog.spi.definitions.EuropeanaAsset;
import eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.Dereferencer;
import eu.europeana.dsp.controlplane.store.sql.assetindex.EuropeanaSqlAssetIndex;
import org.apache.jena.vocabulary.DCTerms;

import java.util.LinkedHashMap;
import java.util.Map;

/***
 * Internal dereferencer for Europeana assets.
 *
 * @author Srishti Singh
 * @since 2026-12-15
 */
public class InternalAssetDereferencer implements Dereferencer<Map<String, Object>> {

    private final EuropeanaSqlAssetIndex europeanaSqlAssetIndex;

    public InternalAssetDereferencer(EuropeanaSqlAssetIndex europeanaSqlAssetIndex) {
        this.europeanaSqlAssetIndex = europeanaSqlAssetIndex;
    }

    @Override
    public Map<String, Object> dereferenceById(String id) throws Exception {
        EuropeanaAsset asset = europeanaSqlAssetIndex.findEuropeanaAssetById(normalizeSourceDatasetId(id));
        Map<String, Object> filtered = new LinkedHashMap<>();
        Map<String, Object> properties = asset.getAsset().getProperties();
        filtered.put("@id", id);
        filtered.put("@type", "Dataset");
        filtered.put(DCTerms.title.getURI(), properties.get(DCTerms.title.getURI()));
        filtered.put(DCTerms.description.getURI(), properties.get(DCTerms.description.getURI()));
        return filtered;
    }

    /**
     * Normalizes a source dataset identifier by removing the Europeana dataset URI prefix
     * when present. Null, blank, and non-prefixed values are returned unchanged.
     *
     * @param value the source dataset identifier to normalize
     * @return the normalized dataset identifier, or the original value if it is null, blank,
     *         or does not start with the Europeana dataset URI prefix
     */
    public static String normalizeSourceDatasetId(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        String prefix = "http://data.europeana.eu/dataset/";
        if (value.startsWith(prefix)) {
            return value.substring(prefix.length());
        }
        return value;
    }
}
