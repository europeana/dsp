package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.impl;

import eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.Dereferencer;
import eu.europeana.dsp.connector.controlplane.catalog.spi.dereference.ResponseCache;
import eu.europeana.dsp.connector.controlplane.catalog.spi.exception.DereferencingException;
import org.apache.commons.io.IOUtils;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.DefaultRedirectStrategy;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.net.URIBuilder;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.Charset;

/**
 * HTTP-based dereferencing service for resolving entity identifiers represented as URIs.
 *
 * @author Srishti Singh
 * @since 2026-12-14
 */
public class HttpDereferencer implements Dereferencer<Resource>, AutoCloseable{

    private static final Logger LOGGER = LoggerFactory.getLogger(HttpDereferencer.class);

    private final CloseableHttpClient httpClient;
    private final ResponseCache<Model> cache = new ResponseCache<>();

    public HttpDereferencer() {
        HttpClientBuilder httpClientBuilder = HttpClients.custom().setRedirectStrategy(new DefaultRedirectStrategy());
        this.httpClient = httpClientBuilder.build();
    }

    @Override
    public Resource dereferenceById(String id) throws Exception {
        System.out.println(cache.getAllPresentKeys());
        Model cachedModel = cache.get(id);
        if (cachedModel == null) {
            URI uri = new URIBuilder(id).build();
            Model response = executeAndGetResponse(httpClient, uri);

            if (response == null) {
                return null;
            }
            cachedModel = ModelFactory.createDefaultModel().add(response);
            cache.put(id, cachedModel);
        }

        Model copy = ModelFactory.createDefaultModel().add(cachedModel);
        return copy.getResource(id);
    }

    /**
     * Executes an HTTP GET request for the supplied URI and returns the response body
     * as a UTF-8 string. The request accepts XML responses. If the response status is
     * not 200, a dereferencing exception is thrown.
     *
     * @param httpClient the HTTP client used to execute the request
     * @param uri the URI to dereference
     * @return the response body as a string, or an empty string if the response has no entity
     * @throws IOException if the request fails, the response cannot be read,
     *                   or the dereferencing service returns a non-200 status code
     */
    private Model executeAndGetResponse(CloseableHttpClient httpClient, URI uri) throws DereferencingException {
        var httpGet = new HttpGet(uri);
        httpGet.setHeader("Accept", "application/rdf+xml");
        try (var response = httpClient.execute(httpGet)) {
            return handleResponse(response, uri.toString());
        } catch (IOException e) {
            throw new DereferencingException("Error executing HTTP request for " + uri, e);
        }
    }

    /**
     * Handles an HTTP response from a dereferencing request and reads a successful
     * response body into a Jena RDF model.
     *
     * @param rsp the HTTP response to handle
     * @param url the URL associated with the response, used as the base URI when reading the RDF model
     * @return a Jena model populated with the RDF content from the response body
     * @throws DereferencingException if the response status is not 200 or the response body cannot be read
     */
    private static Model handleResponse(ClassicHttpResponse rsp, String url) throws DereferencingException {
        Model model = ModelFactory.createDefaultModel();
        try (rsp) {
            int statusCode = rsp.getCode();
            if ( statusCode != 200 ) {
                String body = IOUtils.toString(rsp.getEntity().getContent(), Charset.defaultCharset());
                LOGGER.error("Error downloading the url {} - {}", url, body);
                throw new DereferencingException("Error downloading the url + " + url + ", server returned " + statusCode);
            }
            try (InputStream in = rsp.getEntity().getContent()) {
                model.read(in, url);
            }
        } catch (IOException e) {
            throw new DereferencingException("Error while handling the http response in dereferencing ", e);
        }
        return model;
    }


    @Override
    public void close() throws Exception {
        httpClient.close();
        cache.clear();
    }
}
