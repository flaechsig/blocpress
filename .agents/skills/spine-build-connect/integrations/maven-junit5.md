---
name: maven-junit5
title: Maven with JUnit 5
detect: pom.xml
language: Java
build_tool: Maven
test_framework: JUnit 5
test_command: mvn verify
test_reports: [target/surefire-reports, target/failsafe-reports]   # optional, the checker finds reports itself
requires: [JDK, Maven 3.8 or later, Python 3.9 or later]
tested_with: [Maven 3.8.7, Surefire 3.2.5 and 3.5.4, Failsafe 3.5.4, exec-maven-plugin 3.5.0, JUnit 5.11 and 5.13, multi-module reactor]
---

# Integration: Maven with JUnit 5

Fulfils the integration contract in `.spine/STANDARD.md` section 11: test results as
JUnit XML reports with the requirement ID in the test name, and `check` in the build
after the tests. `render` stays outside the build.

The file is arranged by its three axes: what the test framework does, what the
build tool does, and what is particular to the language. Another integration that shares an
axis, for example Gradle with JUnit 5, reuses the matching section.

## Test framework: JUnit 5

**The requirement ID in the display name:**

```java
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HelloWorldTest {

    @Test
    @DisplayName("REQ-0001: prints \"Hello World!\" followed by a line break to standard output")
    void printsGreeting() {
        // …
    }
}
```

A display name on the class applies to every test in it. A test may name several
requirements: `@DisplayName("REQ-0001 REQ-0002 …")`. `@Tag("REQ-0001")` does not work:
Surefire does not write tags into the report.

**Parameterized tests:** the report contains the name of each invocation, not the
display name of the method. Put `{displayName}` into the name pattern, for example
`@ParameterizedTest(name = "{displayName} [{index}] {argumentsWithNames}")`.

## Build tool: Maven

### Test results in the report

**Surefire writes display names into the report.** In `pom.xml`, under `<build>` →
`<plugins>`:

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-surefire-plugin</artifactId>
  <version>3.5.4</version>
  <configuration>
    <statelessTestsetReporter implementation="org.apache.maven.plugin.surefire.extensions.junit5.JUnit5Xml30StatelessReporter">
      <usePhrasedTestCaseClassName>true</usePhrasedTestCaseClassName>
      <usePhrasedTestCaseMethodName>true</usePhrasedTestCaseMethodName>
    </statelessTestsetReporter>
  </configuration>
</plugin>
```

Both settings are needed. Once the reporter is configured, every option not set falls
back to `false`: without `usePhrasedTestCaseClassName`, a requirement ID in the display
name of a class is lost; without `usePhrasedTestCaseMethodName`, the report contains the
method name instead of the display name.

**Which version.** The reporter exists from Surefire and Failsafe 3.0.0-M4 on; older
versions, such as the 2.22 line, write only the method name into the report, whatever the
display name says. The report is the file the check reads: an ID that is not in it does not
count. Check the name of a test case in `target/surefire-reports/TEST-*.xml` once after
changing the configuration.

**With Surefire or Failsafe before 3.0.0-M4.** Where the plugin cannot be updated, write the
ID into the method name, with underscores instead of hyphens, since a Java method name cannot
hold a hyphen: `US_0012_AC3_rejectsEmptyCart()` proves criterion AC-3 of US-0012,
`REQ_0012_rejectsEmptyCart()` counts for REQ-0012 (STANDARD 8.1). The check warns about a name
that looks like an ID but is neither form, such as `US0012` or `US_12_AC3`.

**Integration tests (Failsafe):** Failsafe writes its own reports
(`target/failsafe-reports`) and has its own configuration. Without the same reporter
setting, requirements proven by integration tests count as not proven. If the project
uses Failsafe, configure it the same way, best once for all modules in the parent
`pom.xml` under `<pluginManagement>`:

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-failsafe-plugin</artifactId>
  <configuration>
    <statelessTestsetReporter implementation="org.apache.maven.plugin.surefire.extensions.junit5.JUnit5Xml30StatelessReporter">
      <usePhrasedTestCaseClassName>true</usePhrasedTestCaseClassName>
      <usePhrasedTestCaseMethodName>true</usePhrasedTestCaseMethodName>
    </statelessTestsetReporter>
  </configuration>
</plugin>
```

**Finding the reports.** The check finds the reports under `target/surefire-reports` and
`target/failsafe-reports` itself. Only to limit the search, name them in `.spine/PROFILE.md`:

```yaml
test_reports: [target/surefire-reports]
```

### Check in the build

`check` runs in the phase `verify`, after the tests. An error fails the build.

```xml
<plugin>
  <groupId>org.codehaus.mojo</groupId>
  <artifactId>exec-maven-plugin</artifactId>
  <version>3.5.0</version>
  <executions>
    <execution>
      <id>spine-check</id>
      <phase>verify</phase>
      <goals><goal>exec</goal></goals>
      <configuration>
        <executable>python3</executable>
        <workingDirectory>${project.basedir}</workingDirectory>
        <arguments>
          <argument>.spine/spine.pyz</argument>
          <argument>check</argument>
        </arguments>
      </configuration>
    </execution>
  </executions>
</plugin>
```

**Multi-module projects.** In a reactor with several modules, the check needs the
reports of all modules, but Maven 3 has no step "after all modules". Do not put the
`exec-maven-plugin` into the parent POM. Run the check as a separate step right after
the build instead; it finds the reports of every module itself:

```
mvn verify
python3 .spine/spine.pyz check
```

In the continuous integration, add the check as a step after the build, for example in
GitHub Actions:

```yaml
- name: Build and test
  run: mvn -B clean verify
- name: spine check
  run: python3 .spine/spine.pyz check
```

Verified in a reactor with five modules and 278 tests: the check finds the reports of
all modules and reports `OK`.

Workflow:

```
python3 .spine/spine.pyz render
mvn verify
python3 .spine/spine.pyz render --complete
```

`render --complete` after the complete build brings the columns Gate and Acceptance up to its
results. After `mvn test -Dtest=…`, plain `render` leaves proven cells of the stories whose tests
did not run as they are; `check` reports a proven cell the results do not prove (error 40).

Verified: with correct documentation the build succeeds and `check` reports `OK`; an
unknown epic (error 3) and a hand-edited generated region (error 11) each fail the build.

Optional, for the console: the line "Running …" shows the class's display name with

```xml
<statelessTestsetInfoReporter implementation="org.apache.maven.plugin.surefire.extensions.junit5.JUnit5StatelessTestsetInfoReporter">
  <usePhrasedClassNameInRunning>true</usePhrasedClassNameInRunning>
</statelessTestsetInfoReporter>
```

### New build

For a project without a build yet: a minimal `pom.xml` that already contains the
settings above. Replace `GROUP_ID`, `ARTIFACT_ID` and `JAVA_VERSION` (for example `21`).
Code goes under `src/main/java/`, tests under `src/test/java/`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>GROUP_ID</groupId>
  <artifactId>ARTIFACT_ID</artifactId>
  <version>1.0.0-SNAPSHOT</version>

  <properties>
    <maven.compiler.release>JAVA_VERSION</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  </properties>

  <dependencies>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>5.13.4</version>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-compiler-plugin</artifactId>
        <version>3.13.0</version>
      </plugin>
      <!-- spine: display names with the requirement ID go into the test reports -->
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-surefire-plugin</artifactId>
        <version>3.5.4</version>
        <configuration>
          <statelessTestsetReporter implementation="org.apache.maven.plugin.surefire.extensions.junit5.JUnit5Xml30StatelessReporter">
            <usePhrasedTestCaseClassName>true</usePhrasedTestCaseClassName>
            <usePhrasedTestCaseMethodName>true</usePhrasedTestCaseMethodName>
          </statelessTestsetReporter>
        </configuration>
      </plugin>
      <!-- spine: check the documentation after the tests; an error fails the build -->
      <plugin>
        <groupId>org.codehaus.mojo</groupId>
        <artifactId>exec-maven-plugin</artifactId>
        <version>3.5.0</version>
        <executions>
          <execution>
            <id>spine-check</id>
            <phase>verify</phase>
            <goals><goal>exec</goal></goals>
            <configuration>
              <executable>python3</executable>
              <workingDirectory>${project.basedir}</workingDirectory>
              <arguments>
                <argument>.spine/spine.pyz</argument>
                <argument>check</argument>
              </arguments>
            </configuration>
          </execution>
        </executions>
      </plugin>
    </plugins>
  </build>
</project>
```

Verified: with a test named `REQ-0001: …` the report contains the ID, the check in
`verify` reports `OK`, and the build succeeds.

## Language: Java

The examples are Java; sources lie in `src/main/java`, tests in `src/test/java`, as Maven
expects. Other JVM languages with Maven and JUnit 5 (Kotlin, for example) need their own
examples and are a different integration until they are tried.

## Prerequisites

- JDK and Maven 3.8 or later
- Python 3.9 or later for the checker; the build calls `python3`

## Measuring a slow or flaky test

Measure before you change anything (`spine-build-code`: measure, do not guess). The flight
recorder of the JVM records a test run with little overhead:

```
mvn test -Dtest=OrderStoreTest \
  -DargLine="-XX:StartFlightRecording=filename=target/jfr/test.jfr,settings=profile"
```

Read the recording with the `jfr` tool of the JDK:

```
jfr summary target/jfr/test.jfr                          # what was recorded, how many events
jfr view hot-methods target/jfr/test.jfr                 # where the time goes
jfr print --events jdk.ThreadSleep,jdk.JavaMonitorWait target/jfr/test.jfr   # waiting
```

If the project already sets `argLine` (for example for a coverage agent), append the option to it
(`-DargLine="@{argLine} -XX:StartFlightRecording=…"`). Recordings are not committed: write them
below `target/` or to a folder in `.gitignore`.
