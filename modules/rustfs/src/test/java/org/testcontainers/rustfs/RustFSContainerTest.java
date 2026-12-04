package org.testcontainers.rustfs;

import org.junit.jupiter.api.Test;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RustFSContainerTest {

    private static final String IMAGE = "rustfs/rustfs:1.0.7";

    @Test
    void shouldStoreAndReadObject() {
        try (
            // container {
            RustFSContainer rustfs = new RustFSContainer("rustfs/rustfs:1.0.7");
            // }
        ) {
            rustfs.start();

            try (S3Client s3 = client(rustfs, rustfs.getAccessKey(), rustfs.getSecretKey())) {
                s3.createBucket(b -> b.bucket("test-bucket"));
                s3.putObject(b -> b.bucket("test-bucket").key("hello.txt"), RequestBody.fromString("hello"));

                String content = s3.getObjectAsBytes(b -> b.bucket("test-bucket").key("hello.txt")).asUtf8String();
                assertThat(content).isEqualTo("hello");
            }
        }
    }

    @Test
    void shouldUseCustomCredentials() {
        try (
            RustFSContainer rustfs = new RustFSContainer(IMAGE)
                .withAccessKey("custom-access")
                .withSecretKey("custom-secret-key")
        ) {
            rustfs.start();

            try (S3Client s3 = client(rustfs, rustfs.getAccessKey(), rustfs.getSecretKey())) {
                s3.createBucket(b -> b.bucket("custom-bucket"));
                assertThat(s3.listBuckets().buckets()).extracting(Bucket::name).contains("custom-bucket");
            }

            // the default credentials must no longer be accepted
            try (S3Client defaults = client(rustfs, "rustfsadmin", "rustfsadmin")) {
                assertThatThrownBy(() -> defaults.listBuckets())
                    .isInstanceOfSatisfying(S3Exception.class, e -> assertThat(e.statusCode()).isEqualTo(403));
            }
        }
    }

    @Test
    void shouldExposeConsole() throws IOException {
        try (RustFSContainer rustfs = new RustFSContainer(IMAGE)) {
            rustfs.start();

            HttpURLConnection connection = (HttpURLConnection) URI
                .create(rustfs.getConsoleURL() + "/rustfs/console/index.html")
                .toURL()
                .openConnection();
            try {
                assertThat(connection.getResponseCode()).isEqualTo(200);
            } finally {
                connection.disconnect();
            }
        }
    }

    @Test
    void shouldRejectEmptyCredentials() {
        RustFSContainer rustfs = new RustFSContainer(IMAGE);
        assertThatThrownBy(() -> rustfs.withAccessKey("")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> rustfs.withAccessKey(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> rustfs.withSecretKey("")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> rustfs.withSecretKey(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAcceptCompatibleSubstituteImage() {
        DockerImageName custom = DockerImageName.parse("registry.example.com/mirror/rustfs:1.0.7");

        assertThatCode(() -> new RustFSContainer(custom.asCompatibleSubstituteFor("rustfs/rustfs")))
            .doesNotThrowAnyException();
        assertThatThrownBy(() -> new RustFSContainer(custom)).isInstanceOf(IllegalStateException.class);
    }

    private static S3Client client(RustFSContainer rustfs, String accessKey, String secretKey) {
        // configuringClient {
        S3Client s3 = S3Client
            .builder()
            .endpointOverride(URI.create(rustfs.getS3URL()))
            .region(Region.US_EAST_1)
            .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
            .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
            .build();
        // }
        return s3;
    }
}
