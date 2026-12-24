# SiteMesh acceptance tests

This is a standalone Maven project for the SiteMesh HTTP acceptance suite. It is intentionally not part of the root Maven reactor.

From the repository root, install the SiteMesh snapshot first and then run the suite:

```text
.\mvnw.cmd -DskipTests install
.\mvnw.cmd -f testsuite\pom.xml verify
```

On Unix-like systems, replace `mvnw.cmd` with `./mvnw` and use forward slashes in the `-f` path. The suite requires JDK 17 or later, matching the Java baseline for JUnit 6 and Tomcat 9.

The default `embedded` profile uses the Cargo Maven plugin to start and stop Tomcat 9 on port 9102. Override the port with `-Dtestsuite.port=NNNN` if needed. The acceptance tests use the Hazendaz HttpUnit fork and JUnit Jupiter 6.1.3.

The test web application sets Tomcat's `suspendWrappedResponseAfterForward` context option to `false`. Tomcat 9 defaults it to `false`; the explicit setting keeps forward behavior consistent across all versions.

Run one Tomcat profile per Maven invocation. Cargo documents the `tomcat9x` embedded container.

To run against an already deployed server, activate `external` and provide its base URL:

```text
.\mvnw.cmd -f testsuite\pom.xml -Pexternal -Dtestsuite.baseUrl=http://localhost:9102/sitemesh-testsuite verify
```

The external profile skips Cargo startup; the server must already be running with the test web application deployed.
