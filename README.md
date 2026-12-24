# SiteMesh

[![Java CI](https://github.com/hazendaz/sitemesh2/actions/workflows/ci.yaml/badge.svg)](https://github.com/hazendaz/sitemesh2/actions/workflows/ci.yaml)
[![Coverage Status](https://coveralls.io/repos/hazendaz/sitemesh2/badge.svg?branch=master&service=github)](https://coveralls.io/github/hazendaz/sitemesh2?branch=master)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.hazendaz/sitemesh.svg)](https://central.sonatype.com/artifact/com.github.hazendaz/sitemesh)
[![License](https://img.shields.io/github/license/hazendaz/base-parent)](https://www.apache.org/licenses/LICENSE-2.0)

![hazendaz](src/site/resources/images/hazendaz-banner.jpg)

## NOTICE

The original sitemesh 2.x line was entirely dormant and dead as replaced by version 3.  This project is heavily used in psi-probe project and it was not understood how to even upgrade to sitemesh 3.  Due to need to get to jakarta, an effort to bring this back to life was performed.  Shortly after the original sitemesh team started work again.  There was hope to bring this together but they moved to gradle.  Further, the changes done here were significant on cleanup.  So merging between is no longer possible.  Most everything is the same but there are some differences as noted on our open issues here.  Its fine I think to use either original or this fork.  Psi probe will continue using this fork as no reason to migrate back given some key performance improvements and modernization here.

## Version Selection

* Sitemesh 2.5.x supports javax namespace.
* Sitemesh 2.6.x and onwards supports jakarta namespace.

*************************************
** OpenSymphony SiteMesh 2.x
*************************************

SiteMesh is a web-page layout system that can be used to abstract common look
and feel from the functionality of a web-application and to assemble large
webpages from smaller components. Pages and components can have meta-data
extracted from them (such as body, title and meta-tags) which can be used by
decorators (skins) that are applied.

SiteMesh won't tread on your toes or force you to work in a certain way (except
for cleaner) - you install and carry on working as before. It seamlessly fits in
with existing frameworks.

Forget the hype - just try it! You'll be impressed with how it can simplify
things.

--------------------------
-- Requirements         --
--------------------------

SiteMesh requires a Jakarta Servlet container. The acceptance suite currently
uses Tomcat 11 through the Cargo Maven plugin. Additional compatible containers
can be exercised through Cargo profiles.

--------------------------
-- Installation         --
--------------------------

* Copy sitemesh-<VERSION>.jar to the WEB-INF/lib/ directory of your web-app.

* OPTIONAL: Copy sitemesh.xml to the WEB-INF/ directory if you need to specify a custom
  decorator mapper configuration then the default configuration.

* Add the following to WEB-INF/web.xml:

    <filter>
        <filter-name>sitemesh</filter-name>
        <filter-class>com.opensymphony.sitemesh.webapp.SiteMeshFilter</filter-class>
    </filter>

    <filter-mapping>
        <filter-name>sitemesh</filter-name>
        <url-pattern>/*</url-pattern>
    </filter-mapping>

--------------------------
-- Getting started      --
--------------------------

Ok, let's assume you have some basic JSPs already on the site.
These should contain vanilla HTML.

If you don't, here's a JSP to get you started (test.jsp).

    <html>
        <head>
            <title>Hello world</title>
        </head>
        <body>
            <p>Today is <%= new java.util.Date() %>.</p>
        </body>
    </html>

Once you have some content (preferably more imaginative than the example above),
a decorator should be created (decorator.jsp).

    <%@ taglib uri="http://www.opensymphony.com/sitemesh/decorator" prefix="decorator" %>
    <html>
        <head>
            <title>My Site - <decorator:title default="Welcome!" /></title>
            <decorator:head />
        </head>
        <body>
            <decorator:body />
        </body>
    </html>

Now you need tell SiteMesh about that decorator and when to use it. Create the
file WEB-INF/decorators.xml:

    <decorators>

        <decorator name="mydecorator" page="/decorator.jsp">
            <pattern>/*</pattern>
        </decorator>

    </decorators>

Access your original JSP (test.jsp) though your web-browser and it should look
pretty normal. Now if you add some styling to your decorator it shall
automatically be applied to all the other pages in your web-app.

You can define as many decorators as you want in decorators.xml. Example:

    <decorators defaultdir="/decorators">

        <decorator name="default" page="default.jsp">
            <pattern>/*</pattern>
        </decorator>

        <decorator name="anotherdecorator" page="decorator2.jsp">
            <pattern>/subdir/*</pattern>
        </decorator>

        <decorator name="htmldecorator" page="html.jsp">
            <pattern>*.html</pattern>
            <pattern>*.htm</pattern>
        </decorator>

        <decorator name="none">
            <!-- These files will not get decorated. -->
            <pattern>/anotherdir/*</pattern>
        </decorator>

    </decorators>

--------------------------
-- Further support      --
--------------------------

You get the idea. Play around. See the SiteMesh website for
full documentation.

    http://www.opensymphony.com/sitemesh/

--------------------------
-- Credits              --
--------------------------

Thank these guys:
* Mathias Bogaert         <NOSPAMm.bogaert@memenco.com>
* Mike Cannon-Brookes     <mikeNOSPAM@atlassian.com>
* Victor Salaman          <salamanNOSPAM@teknos.com>
* Joseph Ottinger         <joeoNOSPAM@adjacency.org>
* Hani Suleiman           <NOSPAMfate@users.sourceforge.net>
* Scott Farquhar          <scottNOSPAM@atlassian.com>
* James Roper             <jamesNOSPAM@jazzy.id.au>
* Matt Quail              <mquailNOSPAM@atlasian.com>
* Charles Miller          <cmillerNOSPAM@atlassian.com>
* Joe Walnes              <joe@NOSPAMtruemesh.com>

## SiteMesh acceptance tests

The SiteMesh HTTP acceptance suite is included in the root Maven build. It runs against embedded Tomcat 11 and Tomcat 10 using the Cargo Maven plugin.

Run the full build from the repository root:

```text
.\mvnw.cmd verify
```

On Unix-like systems, use `./mvnw` instead.

The build requires JDK 17 or later. The SiteMesh library itself retains its Java 11 baseline; the acceptance tests use Java 17 and JUnit Jupiter 6.1.3. The tests use the Hazendaz HttpUnit fork.

The build packages the test web application as an attached `testsuite` WAR. Its application classes and runtime dependencies are kept separate from the normal SiteMesh library JAR.

Cargo starts and stops the embedded Tomcat instances as part of the integration-test lifecycle. The acceptance suite runs against both versions, using ports 9102 for Tomcat 11 and 9103 for Tomcat 10.

Override either port if necessary:

```text
.\mvnw.cmd verify -Dtestsuite.port.tomcat11=9202 -Dtestsuite.port.tomcat10=9203
```

The test web application sets Tomcat's `suspendWrappedResponseAfterForward` context option to `false`. Tomcat 11 defaults this option to `true`,
which finishes the underlying response after a forward before SiteMesh can decorate the buffered content. Tomcat 10 defaults it to `false`;
the explicit setting keeps forward behavior consistent across both versions.
