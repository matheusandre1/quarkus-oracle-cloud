package io.quarkiverse.oraclecloud.objectstorage.deployment;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.oracle.bmc.objectstorage.ObjectStorageClient;

import io.quarkus.test.QuarkusExtensionTest;

class UnknownRegionTest {

    @RegisterExtension
    static final QuarkusExtensionTest APPLICATION = new QuarkusExtensionTest()
            .withApplicationRoot(archive -> archive.addClass(ApiKeyFiles.class))
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .overrideConfigKey("quarkus.oracle-cloud.region", "test-future-999")
            .overrideConfigKey("quarkus.oracle-cloud.auth.type", "config-file")
            .overrideConfigKey("quarkus.oracle-cloud.auth.config-file.path", ApiKeyFiles.CONFIG_FILE.toString())
            .overrideConfigKey("quarkus.oracle-cloud.auth.config-file.profile", "EXAMPLE");

    @Inject
    ObjectStorageClient client;

    @Test
    void acceptsARegionThatTheSDKDoesNotKnow() {
        assertThat(client.getEndpoint()).contains("test-future-999");
    }
}
