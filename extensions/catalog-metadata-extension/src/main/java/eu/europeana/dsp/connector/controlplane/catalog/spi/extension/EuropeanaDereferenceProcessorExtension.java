package eu.europeana.dsp.connector.controlplane.catalog.spi.extension;

import eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.*;
import eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.impl.HttpDereferencer;
import eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.impl.InternalAssetDereferencer;
import eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.impl.NoOpDereferencer;
import eu.europeana.dsp.controlplane.store.sql.assetindex.EuropeanaSqlAssetIndex;
import org.eclipse.edc.runtime.metamodel.annotation.Extension;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.runtime.metamodel.annotation.Provider;
import org.eclipse.edc.runtime.metamodel.annotation.Provides;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;

import java.util.Map;

@Extension(EuropeanaDereferenceProcessorExtension.NAME)
@Provides(DereferencingProcessor.class)
public class EuropeanaDereferenceProcessorExtension implements ServiceExtension {

    public static final String NAME = "Europeana Dereference Processor Extension";

    private  Map<DereferencingStrategy, Dereferencer> dereferencers;

    @Inject
    EuropeanaSqlAssetIndex europeanaSqlAssetIndex;

    @Inject
    Monitor monitor;

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public void initialize(ServiceExtensionContext context) {
        context.getMonitor().info("Initializing " + NAME);
        // initialise dereferencers for the dereferencing types
        dereferencers = Map.of(
                DereferencingStrategy.HTTP,
                new HttpDereferencer(monitor),
                DereferencingStrategy.INTERNAL,
                new InternalAssetDereferencer(europeanaSqlAssetIndex),
                DereferencingStrategy.NO_OP,
                new NoOpDereferencer());
    }


    @Provider
    public DereferencingProcessor dereferencingProcessor() {
        DereferencingProcessor processor = new DereferencingProcessor(dereferencers, monitor);
        return processor;
    }
}
