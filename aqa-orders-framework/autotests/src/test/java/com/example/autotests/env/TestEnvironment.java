package com.example.autotests.env;

import java.io.File;

import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

import com.example.autotests.config.TestConfig;

/**
 * Starts docker-compose.yml once per test JVM (singleton) and gives tests the SUT and DB addresses.
 * No stop() call: Ryuk removes everything when the JVM exits.
 */
public final class TestEnvironment {

    // Compose v2 container name for a service: <service>-<instance>
    private static final String SUT_SERVICE = "sut-1";
    private static final int SUT_PORT = 8080;

    private static final String DB_SERVICE = "postgres-1";
    private static final int DB_PORT = 5432;
    private static final String DB_NAME = "orders";
    private static final String DB_USER = "orders";
    private static final String DB_PASSWORD = "orders";

    private TestEnvironment() {
    }

    // Holder idiom: the JVM loads Holder (and starts compose) on first use only,
    // and class loading is thread-safe, so parallel tests can't start it twice.
    private static final class Holder {
        private static final ComposeContainer COMPOSE = start();
    }

    // kept open for the whole run on purpose; Ryuk cleans up
    private static ComposeContainer start() {
        TestConfig config = TestConfig.get();   // S6: fails fast here if the env config is broken

        File composeFile = new File(System.getProperty("compose.file", "../docker-compose.yml"));
        if (!composeFile.isFile()) {
            throw new IllegalStateException("Compose file not found: " + composeFile.getAbsolutePath());
        }

        // docker:25.0.5 = helper container that runs `docker compose` against your Mac's Docker
        ComposeContainer compose = new ComposeContainer(DockerImageName.parse("docker:25.0.5"), composeFile)
                .withBuild(true)          // rebuild the sut image from the fresh jar
                .withExposedService(SUT_SERVICE, SUT_PORT,
                        Wait.forHttp("/actuator/health")
                                .forStatusCode(200)
                                .withStartupTimeout(config.sutStartupTimeout()))    // S6: per env
                // S9: open a random host port to Postgres; ready = compose healthcheck (pg_isready) passed
                .withExposedService(DB_SERVICE, DB_PORT,
                        Wait.forHealthcheck()
                                .withStartupTimeout(config.sutStartupTimeout()));

        compose.start();
        return compose;
    }

    public static String sutBaseUri() {
        ComposeContainer compose = Holder.COMPOSE;
        return "http://" + compose.getServiceHost(SUT_SERVICE, SUT_PORT)
                + ":" + compose.getServicePort(SUT_SERVICE, SUT_PORT);
    }

    // S9: e.g. jdbc:postgresql://localhost:54817/orders (port is random each run)
    public static String dbJdbcUrl() {
        ComposeContainer compose = Holder.COMPOSE;
        return "jdbc:postgresql://" + compose.getServiceHost(DB_SERVICE, DB_PORT)
                + ":" + compose.getServicePort(DB_SERVICE, DB_PORT)
                + "/" + DB_NAME;
    }

    public static String dbUser() {
        return DB_USER;
    }

    public static String dbPassword() {
        return DB_PASSWORD;
    }
}