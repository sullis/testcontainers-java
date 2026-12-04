package org.testcontainers.rustfs;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.containers.wait.strategy.WaitAllStrategy;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

/**
 * Testcontainers implementation for RustFS, an S3-compatible object store.
 * <p>
 * Supported image: {@code rustfs/rustfs}
 * <p>
 * Exposed ports:
 * <ul>
 *     <li>S3 API: 9000</li>
 *     <li>Console: 9001</li>
 * </ul>
 */
public class RustFSContainer extends GenericContainer<RustFSContainer> {

    private static final DockerImageName DEFAULT_IMAGE_NAME = DockerImageName.parse("rustfs/rustfs");

    private static final int S3_PORT = 9000;

    private static final int CONSOLE_PORT = 9001;

    private static final String DEFAULT_ACCESS_KEY = "rustfsadmin";

    private static final String DEFAULT_SECRET_KEY = "rustfsadmin";

    private String accessKey = DEFAULT_ACCESS_KEY;

    private String secretKey = DEFAULT_SECRET_KEY;

    /**
     * Constructs a RustFS container from the given image name.
     * @param dockerImageName the full image name to use
     */
    public RustFSContainer(String dockerImageName) {
        this(DockerImageName.parse(dockerImageName));
    }

    /**
     * Constructs a RustFS container from the given image name.
     * @param dockerImageName the full image name to use
     */
    public RustFSContainer(DockerImageName dockerImageName) {
        super(dockerImageName);
        dockerImageName.assertCompatibleWith(DEFAULT_IMAGE_NAME);
        withExposedPorts(S3_PORT, CONSOLE_PORT);
        // the console starts slightly after the S3 API, so wait for both
        waitingFor(
            new WaitAllStrategy()
                .withStrategy(Wait.forHttp("/health").forPort(S3_PORT))
                .withStrategy(Wait.forHttp("/rustfs/console/index.html").forPort(CONSOLE_PORT))
                .withStartupTimeout(Duration.ofSeconds(60))
        );
    }

    @Override
    protected void configure() {
        withEnv("RUSTFS_ACCESS_KEY", accessKey);
        withEnv("RUSTFS_SECRET_KEY", secretKey);
    }

    /**
     * Overrides the default access key.
     * @param accessKey the access key (root user name)
     * @return this
     */
    public RustFSContainer withAccessKey(String accessKey) {
        if (accessKey == null || accessKey.isEmpty()) {
            throw new IllegalArgumentException("accessKey must not be null or empty");
        }
        this.accessKey = accessKey;
        return this;
    }

    /**
     * Overrides the default secret key.
     * @param secretKey the secret key (root password)
     * @return this
     */
    public RustFSContainer withSecretKey(String secretKey) {
        if (secretKey == null || secretKey.isEmpty()) {
            throw new IllegalArgumentException("secretKey must not be null or empty");
        }
        this.secretKey = secretKey;
        return this;
    }

    /**
     * @return the S3 API endpoint URL
     */
    public String getS3URL() {
        return String.format("http://%s:%d", getHost(), getMappedPort(S3_PORT));
    }

    /**
     * @return the web console URL
     */
    public String getConsoleURL() {
        return String.format("http://%s:%d", getHost(), getMappedPort(CONSOLE_PORT));
    }

    /**
     * @return the access key
     */
    public String getAccessKey() {
        return accessKey;
    }

    /**
     * @return the secret key
     */
    public String getSecretKey() {
        return secretKey;
    }
}
