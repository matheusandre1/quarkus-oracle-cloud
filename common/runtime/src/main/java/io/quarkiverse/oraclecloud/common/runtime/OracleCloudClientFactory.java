package io.quarkiverse.oraclecloud.common.runtime;

import java.net.URI;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

import jakarta.inject.Singleton;

import com.oracle.bmc.auth.BasicAuthenticationDetailsProvider;
import com.oracle.bmc.common.RegionalClientBuilder;
import com.oracle.bmc.http.client.HttpProvider;
import com.oracle.bmc.http.internal.BaseSyncClient;

import io.quarkus.runtime.configuration.ConfigurationException;

/**
 * Builds the client of a service with the settings that all of them share.
 */
@Singleton
public class OracleCloudClientFactory {

    private static final String REGION = "quarkus.oracle-cloud.region";
    private static final Pattern REGION_ID = Pattern.compile("[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?");

    private final OracleCloudConfig config;
    private final BasicAuthenticationDetailsProvider authentication;
    private final HttpProvider httpProvider;

    public OracleCloudClientFactory(OracleCloudConfig config, BasicAuthenticationDetailsProvider authentication,
            HttpProvider httpProvider) {
        this.config = config;
        this.authentication = authentication;
        this.httpProvider = httpProvider;
    }

    /**
     * @param service the name of the service for the message when its address is not known
     * @param endpoint the address to use instead of the one of the region
     * @param endpointProperty the property that the endpoint comes from
     * @param setRegion the method of the client, because the clients have no type in common that declares it
     */
    public <C extends BaseSyncClient> C create(RegionalClientBuilder<?, C> builder, String service, Optional<URI> endpoint,
            String endpointProperty, BiConsumer<C, String> setRegion) {
        Optional<String> region = config.region();
        if (region.isPresent() && !REGION_ID.matcher(region.get()).matches()) {
            throw new ConfigurationException(
                    REGION + " must be a region identifier containing letters, digits and hyphens,"
                            + " starting and ending with a letter or digit",
                    Set.of(REGION));
        }
        if (endpoint.isPresent()) {
            return create(builder, endpoint.get());
        }
        builder.httpProvider(httpProvider);
        C client = builder.build(authentication);
        region.ifPresent(id -> setRegion.accept(client, id));
        if (client.getEndpoint() == null) {
            client.close();
            throw new ConfigurationException(
                    "The region of " + service + " is not known. Set " + REGION + " or " + endpointProperty,
                    Set.of(REGION, endpointProperty));
        }
        return client;
    }

    /**
     * For a client that cannot use the address of the region.
     */
    public <C extends BaseSyncClient> C create(RegionalClientBuilder<?, C> builder, URI endpoint) {
        builder.httpProvider(httpProvider);
        C client = builder.build(authentication);
        client.setEndpoint(endpoint.toString());
        return client;
    }
}
