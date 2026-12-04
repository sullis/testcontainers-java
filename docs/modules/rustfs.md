# RustFS

Testcontainers module for [RustFS](https://hub.docker.com/r/rustfs/rustfs), an S3-compatible object store.

!!! note
    This module is INCUBATING. While it is ready for use and operational in the current version of Testcontainers, it is possible that it may receive breaking changes in the future. See [our contributing guidelines](/contributing/#incubating-modules) for more information on our incubating modules policy.

## RustFSContainer's usage examples

You can start a RustFS container instance from any Java application by using:

<!--codeinclude-->
[RustFS container](../../modules/rustfs/src/test/java/org/testcontainers/rustfs/RustFSContainerTest.java) inside_block:container
<!--/codeinclude-->

Use `getS3URL()`, `getAccessKey()` and `getSecretKey()` to configure any S3 client, for example the AWS SDK v2 (here `accessKey` and `secretKey` are the values returned by `getAccessKey()` and `getSecretKey()`):

<!--codeinclude-->
[Configuring an S3 client](../../modules/rustfs/src/test/java/org/testcontainers/rustfs/RustFSContainerTest.java) inside_block:configuringClient
<!--/codeinclude-->

## Adding this module to your project dependencies

Add the following dependency to your `pom.xml`/`build.gradle` file:

=== "Gradle"
    ```groovy
    testImplementation "org.testcontainers:testcontainers-rustfs:{{latest_version}}"
    ```

=== "Maven"
    ```xml
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers-rustfs</artifactId>
        <version>{{latest_version}}</version>
        <scope>test</scope>
    </dependency>
    ```
