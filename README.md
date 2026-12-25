# SiteMesh

[![Java CI](https://github.com/hazendaz/sitemesh2/actions/workflows/ci.yaml/badge.svg)](https://github.com/hazendaz/sitemesh2/actions/workflows/ci.yaml)
[![Coverage Status](https://coveralls.io/repos/hazendaz/sitemesh2/badge.svg?branch=master&service=github)](https://coveralls.io/github/hazendaz/sitemesh2?branch=master)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.hazendaz/sitemesh.svg)](https://central.sonatype.com/artifact/com.github.hazendaz/sitemesh)
[![License](https://img.shields.io/github/license/hazendaz/sitemesh2)](https://www.apache.org/licenses/LICENSE-2.0)

![hazendaz](src/site/resources/images/hazendaz-banner.jpg)

SiteMesh 2 applies a shared layout to HTML pages in a Java web application. A servlet filter captures the HTML response and passes its title, head content, and body to a template called a *decorator*. You can change the navigation or footer in one place while each page continues to produce ordinary HTML.

## Why maintain this fork?

[PSI Probe](https://github.com/psi-probe/psi-probe) relies heavily on SiteMesh 2. When PSI Probe needed to move to Jakarta EE, upstream development on the 2.x line had stopped and there was no clear migration path to SiteMesh 3. I revived the 2.x code here to bring Jakarta support to PSI Probe.

Upstream later resumed development and switched to Gradle. By then, the cleanup, modernization, and performance improvements in this Maven-based fork made merging the two codebases impractical. I maintain this fork independently, and PSI Probe continues to use it.

I can run the HTTP acceptance suite here on both Tomcat 10 and 11. In my experience, the upstream suite does not run. If you're choosing between the two projects, check the [open issues](https://github.com/hazendaz/sitemesh2/issues) for known differences.

# Tomcat 9

Tomcat 9 is supported through support-javax branch.  All other documentation is valid tomcat usage.

## Choose a version

Match the SiteMesh release to the Servlet API your application uses.

| Servlet namespace | SiteMesh release |
| --- | --- |
| `javax.servlet` | 2.5.x |
| `jakarta.servlet` | 2.6.x and later in the 2.x line |

The current library targets Java 11. Your servlet container may require a newer JDK. The example below uses Jakarta Servlet and requires JSP support.

## Apply a layout to a JSP

### 1. Add SiteMesh

Add this dependency to your application's `pom.xml`.

```xml
<dependency>
    <groupId>com.github.hazendaz</groupId>
    <artifactId>sitemesh</artifactId>
    <version>2.7.0</version>
</dependency>
```

If you package the application manually, copy the [SiteMesh JAR](https://central.sonatype.com/artifact/com.github.hazendaz/sitemesh) into `WEB-INF/lib/`.

### 2. Register the filter

Add these elements inside `<web-app>` in `WEB-INF/web.xml`. All paths below are relative to the web application root.

```xml
<filter>
    <filter-name>sitemesh</filter-name>
    <filter-class>com.opensymphony.sitemesh.webapp.SiteMeshFilter</filter-class>
</filter>
<filter-mapping>
    <filter-name>sitemesh</filter-name>
    <url-pattern>/*</url-pattern>
</filter-mapping>
```

### 3. Create a content page

Save this as `hello.jsp`, or use an existing page that returns `text/html`.

```jsp
<!DOCTYPE html>
<html>
<head>
    <title>Welcome</title>
    <meta name="description" content="Our home page">
</head>
<body>
    <p>Hello from the home page.</p>
</body>
</html>
```

### 4. Create the shared layout

Save this as `decorators/main.jsp`. The SiteMesh JAR includes the decorator tag library.

```jsp
<%@ taglib uri="http://www.opensymphony.com/sitemesh/decorator" prefix="decorator" %>
<!DOCTYPE html>
<html>
<head>
    <title>My Site - <decorator:title default="Home" /></title>
    <decorator:head />
</head>
<body>
    <header>My Site</header>
    <main><decorator:body /></main>
</body>
</html>
```

### 5. Map URLs to the layout

Create `WEB-INF/decorators.xml`. This mapping applies the layout across the application and skips direct requests for the decorator templates.

```xml
<decorators>
    <excludes>
        <pattern>/decorators/*</pattern>
    </excludes>
    <decorator name="main" page="/decorators/main.jsp">
        <pattern>/*</pattern>
    </decorator>
</decorators>
```

Deploy the application and open `/hello.jsp` under its context path. The browser tab should read **My Site - Welcome**. The page should show **My Site** above the greeting, with the original description preserved in the HTML head.

To limit the layout to one section, change the decorator's pattern to something like `/reports/*`. For multiple layouts and exclusions, see the [acceptance application's mappings](src/test/webapp/WEB-INF/decorators.xml).

SiteMesh reads `WEB-INF/decorators.xml` through its [default configuration](src/main/resources/com/opensymphony/module/sitemesh/factory/sitemesh-default.xml). You only need a separate `WEB-INF/sitemesh.xml` to customize settings such as page parsers or the order of decorator mappers.

### Troubleshooting forwards on Tomcat 11

If a servlet forwards to a JSP and the result appears without its layout, Tomcat 11 may have finished the response before SiteMesh could decorate it. The [test application's context](src/test/webapp/META-INF/context.xml) sets `suspendWrappedResponseAfterForward="false"` on `<Context>` to keep the response available after a forward. This matches Tomcat 10's default.

## Build and test

Use JDK 17 or later for the build. From the repository root, run the Maven wrapper.

| Platform | Full build and tests |
| --- | --- |
| Windows | `.\mvnw.cmd verify` |
| Linux or macOS | `./mvnw verify` |

Maven packages the [test web application](src/test/webapp) as a separate `testsuite` WAR. Cargo starts and stops both embedded Tomcat versions. Maven Failsafe runs the [HTTP acceptance tests](src/test/java/testsuite/sitemesh) against each one using the Hazendaz fork of HttpUnit.

| Container | Default HTTP port | Test reports |
| --- | --- | --- |
| Tomcat 11 | 9102 | `target/failsafe-reports/tomcat11/` |
| Tomcat 10 | 9103 | `target/failsafe-reports/tomcat10/` |

If either port is in use, override it on the command line.

```powershell
.\mvnw.cmd verify "-Dtestsuite.port.tomcat11=9202" "-Dtestsuite.port.tomcat10=9203"
```

## Credits and license

Thanks to the original OpenSymphony SiteMesh contributors, including Mathias Bogaert, Mike Cannon-Brookes, Victor Salaman, Joseph Ottinger, Hani Suleiman, Scott Farquhar, James Roper, Matt Quail, Charles Miller, and Joe Walnes.

SiteMesh is licensed under the [Apache License 2.0](LICENSE).
