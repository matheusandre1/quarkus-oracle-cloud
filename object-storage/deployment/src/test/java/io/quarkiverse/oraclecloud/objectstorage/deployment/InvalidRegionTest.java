package io.quarkiverse.oraclecloud.objectstorage.deployment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.oracle.bmc.objectstorage.ObjectStorageClient;

import io.quarkus.test.QuarkusExtensionTest;

class InvalidRegionTest {

    @RegisterExtension
    static final QuarkusExtensionTest APPLICATION = new QuarkusExtensionTest()
            .withApplicationRoot(archive -> archive.addClass(ApiKeyFiles.class))
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .overrideConfigKey("quarkus.oracle-cloud.region", "not a region")
            .overrideConfigKey("quarkus.oracle-cloud.auth.type", "config-file")
            .overrideConfigKey("quarkus.oracle-cloud.auth.config-file.path", ApiKeyFiles.CONFIG_FILE.toString())
            .overrideConfigKey("quarkus.oracle-cloud.auth.config-file.profile", "EXAMPLE")
            .assertException(e -> assertThat(e).hasStackTraceContaining(
                    "quarkus.oracle-cloud.region must be a region identifier containing letters, digits and hyphens"));

    @Inject
    ObjectStorageClient client;

    @Test
    void doesNotStart() {
        fail("The application started with an invalid region");
    }
}
