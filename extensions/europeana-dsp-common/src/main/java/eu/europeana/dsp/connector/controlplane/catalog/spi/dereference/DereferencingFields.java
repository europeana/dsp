package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference;

/**
 * Defines shared field-name constants used by the catalog dereferencing configuration.
 *
 * The constants represent supported dereferenceable entity types, JSON-LD metadata fields,
 * retained output fields, and source fields that may contain references to dereference.
 *
 * This class is not instantiable.
 */
public final class DereferencingFields {

    private DereferencingFields() {
    }

    public static final String PUBLISHER           = "publisher";
    public static final String THEME               = "theme";
    public static final String SPATIAL_COVERAGE    = "spatialCoverage";
    public static final String LANGUAGE            = "language";
    public static final String ACCRUAL_PERIODICITY = "accrualPeriodicity";
    public static final String  SOURCE_DATASET     = "sourceDataset";
    public static final String  LANDING_PAGE       = "landingPage";
    public static final String  HOMEPAGE           = "homepage";


}