package eu.europeana.dsp.connector.controlplane.catalog.spi.exception;

public class DereferencingException extends Exception {

    public DereferencingException(String msg)   {
        super(msg);
    }

    public DereferencingException(String msg, Throwable cause)   {
        super(msg, cause);
    }

}
