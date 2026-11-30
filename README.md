<p align="center">
<a href="https://github.com/openjavaformat/open-java-format/actions/workflows/ci.yml"><img src="https://github.com/openjavaformat/open-java-format/actions/workflows/ci.yml/badge.svg" alt="CI"/></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-blue" alt="License"/></a>
<a href="https://central.sonatype.com/artifact/dev.openjavaformat/open-java-format"><img src="https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Frepo1.maven.org%2Fmaven2%2Fdev%2Fopenjavaformat%2Fopen-java-format%2Fmaven-metadata.xml&label=Maven%20Central" alt="Maven Central"/></a>
<a href="https://plugins.gradle.org/plugin/dev.openjavaformat.java-format"><img src="https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fplugins.gradle.org%2Fm2%2Fdev%2Fopenjavaformat%2Fjava-format%2Fdev.openjavaformat.java-format.gradle.plugin%2Fmaven-metadata.xml&label=Gradle%20Plugin%20Portal" alt="Gradle Plugin Portal"/></a>
<a href="https://plugins.jetbrains.com/plugin/34359-open-java-format"><img src="https://img.shields.io/jetbrains/plugin/v/34359?label=JetBrains%20Marketplace" alt="JetBrains Marketplace"/></a>
<a href="https://openjavaformat.dev/manifesto/"><img src="https://img.shields.io/badge/read-the%20manifesto-informational" alt="Manifesto"/></a>
</p>

# open-java-format

_A modern, lambda-friendly, 120-character Java formatter — built in the open._

**Documentation: [openjavaformat.dev](https://openjavaformat.dev)**

open-java-format is released and developed independently. It began as a community fork of
[palantir-java-format](https://github.com/palantir/palantir-java-format), which is itself a fork of
[google-java-format](https://github.com/google/google-java-format), and every artifact is now built
and published from this repository.

| Where | What |
|---|---|
| [Maven Central](https://central.sonatype.com/namespace/dev.openjavaformat) | `dev.openjavaformat:open-java-format`, with `-spi`, `-native` and `-jdk-bootstrap`, and the Maven plugin `dev.openjavaformat:fmt-maven-plugin` from [its own repository](https://github.com/openjavaformat/fmt-maven-plugin) |
| [Gradle Plugin Portal](https://plugins.gradle.org/plugin/dev.openjavaformat.java-format) | `dev.openjavaformat.java-format` |
| [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/34359-open-java-format) | the IntelliJ IDEA plugin |
| [GitHub Releases](https://github.com/openjavaformat/open-java-format/releases/latest) | native binaries, a runnable jar, the Gradle, IntelliJ and Eclipse plugins, the WebAssembly module of [the playground](https://openjavaformat.dev/playground/), every file signed |

Why the project exists is in the [manifesto](https://openjavaformat.dev/manifesto/).

## The 17 line

This branch, `17.X.X`, is the formatter and the Gradle plugin built for Java 17, for builds that run on JDK 17 to
20: Maven builds such as those of apache/maven-parent and the Plexus and MojoHaus parents, and Gradle builds whose
daemon runs on JDK 17. On every file that javac 17 parses, a 17.x formats exactly as the 21.x of the same minor
version: 17.1.x as 21.1.x. On JDK 21 and later, use 21.x, from the `21.X.X` branch.

- **What it publishes.** `open-java-format`, `-spi` and `-jdk-bootstrap` on Maven Central, the Gradle plugin on the
  Gradle Plugin Portal, and the runnable jar on the GitHub release. The native image, the IDE plugins, the .deb
  packages and the WebAssembly module do not depend on the JDK a build runs on, and come with the 21 line.
- **The Gradle plugin's native formatter.** Set `openjavaformat.native.formatter.version` to the 21 release of the
  same minor version, `21.1.2` for 17.1.x, and the plugin runs that native image. Without it the plugin asks for a
  native image of its own version, which the 17 line does not publish.
- **What reaches it.** Backports from 21.X.X: changes to the output, and fixes for crashes and security issues.
  Syntax newer than Java 17 stays on the 21 line.
- **How long it lives.** As long as large projects build on JDK 17. This README announces its last release.

## Get started

Each page is short and every command on it was run against the published artifacts.

- [Gradle plugin](https://openjavaformat.dev/get-started/gradle/)
- [Maven plugin](https://openjavaformat.dev/get-started/maven/)
- [Command line](https://openjavaformat.dev/get-started/command-line/): a native binary, or a runnable jar
- [IntelliJ IDEA](https://openjavaformat.dev/get-started/intellij-idea/)
- [Eclipse](https://openjavaformat.dev/get-started/eclipse/)
- [GitHub Action and pre-commit hook](https://openjavaformat.dev/get-started/github-actions/)

## What the output looks like

Lines are up to 120 characters wide. A lambda stays on the line where it starts, and a long call
chain breaks into one call per line.

google-java-format:

```java
private static void configureResolvedVersionsWithVersionMapping(Project project) {
    project.getPluginManager()
            .withPlugin(
                    "maven-publish",
                    plugin -> {
                        project.getExtensions()
                                .getByType(PublishingExtension.class)
                                .getPublications()
                                .withType(MavenPublication.class)
                                .configureEach(
                                        publication ->
                                                publication.versionMapping(
                                                        mapping -> {
                                                            mapping.allVariants(
                                                                    VariantVersionMappingStrategy
                                                                            ::fromResolutionResult);
                                                        }));
                    });
}
```

open-java-format:

```java
private static void configureResolvedVersionsWithVersionMapping(Project project) {
    project.getPluginManager().withPlugin("maven-publish", plugin -> {
        project.getExtensions()
                .getByType(PublishingExtension.class)
                .getPublications()
                .withType(MavenPublication.class)
                .configureEach(publication -> publication.versionMapping(mapping -> {
                    mapping.allVariants(VariantVersionMappingStrategy::fromResolutionResult);
                }));
    });
}
```

## Coming from palantir-java-format

- **Same output, except for bug fixes.** The formatter is the code of palantir-java-format 2.98.0,
  renamed and rebuilt in the open. Its output is the same except where it fixes a bug, and
  [Migrate](https://openjavaformat.dev/migrate/) lists those fixes. Any later change to the output
  comes with a new minor version, see [Versions](#versions).
- **Identical Java packages.** `com.palantir.javaformat.*` stays, so your code and the SPI keep
  working.
- **One-line migration.** Change the coordinates below. Nothing else.

| | palantir-java-format | open-java-format |
|---|---|---|
| Maven group | `com.palantir.javaformat` | `dev.openjavaformat` |
| Core | `palantir-java-format` | `open-java-format` |
| SPI | `palantir-java-format-spi` | `open-java-format-spi` |
| Native image | `palantir-java-format-native` | `open-java-format-native` |
| JDK bootstrap | `palantir-java-format-jdk-bootstrap` | `open-java-format-jdk-bootstrap` |
| Gradle plugin artifact | `gradle-palantir-java-format` | `gradle-open-java-format` |
| Gradle plugin IDs | `com.palantir.java-format`, `-idea`, `-spotless`, `-provider` | `dev.openjavaformat.java-format`, `-idea`, `-spotless`, `-provider` |
| IntelliJ plugin ID | `palantir-java-format` | `open-java-format` |
| Eclipse plugin bundle | `palantir-java-format-eclipse-plugin` | `open-java-format-eclipse-plugin` |
| CLI style flag | `--palantir`, `-palantir` | none: there is one style |
| Formatter style | `PALANTIR` | `OJF` (`PALANTIR` kept as a `@Deprecated` alias) |
| Native formatter Gradle property | `palantir.native.formatter` | `openjavaformat.native.formatter` |
| Java packages | `com.palantir.javaformat.*` | **unchanged** |
| Version numbers | `2.98.0` | `21.<minor>.<build>`, see [Versions](#versions) |

## Versions

A version is three numbers, `<java>.<minor>.<build>`, and each one answers a question of its own.

- **The first is the Java version the formatter is built for**: 17 on this line, 21 on the main one.
  It moves when the minimum Java version moves. The 17 line follows the minor versions of the 21
  line, 17.1.x formats as 21.1.x does, and its third number counts its own releases.
- **The second moves with every change to the output**: a fix in wrapping or alignment, a new rule,
  a new feature. A newer minor version can reformat code that the previous one left alone.
- **The third moves with fixes that leave the output alone**: a crash, a regression, an internal
  bug, a dependency update. A newer build formats every file exactly as the previous one did.

The line between the last two numbers is the output, not the kind of change: a fix that changes
the output raises the second number, a fix that does not raises the third.

Up to 2.98.0.6 the version was palantir-java-format's with a build number appended. Once the bug
fixes made the output differ from upstream, that numbering lost its meaning.

## Building and testing locally

This is the 17 line: everything builds and runs on JDK 17. [mise](https://mise.jdx.dev/) pins the
tooling: `mise.toml` installs Temurin 17 and [act](https://github.com/nektos/act).

```bash
mise trust && mise install
./gradlew check     # what the CI build job runs: the tests and forbidden-apis
```

Error Prone, NullAway and Checkstyle do not run on this line: their releases are built for Java 21,
and the code they would check is checked on the 21 line, from which it comes here as backports.

The Gradle plugins' tests build their projects with Gradle 9.3.1, the oldest the plugins support.

Nothing inside the build downloads a JDK. `gradle.properties` turns toolchain auto-download off and
reads the installation from `JDK17_HOME`, so a missing JDK is an error you can read rather than a
silent download.

The released Gradle plugin that formats this repository is built for Java 21, so the 17 line applies
none until 17.1.0 is out. Until then, format the files you change with the 21 line's runnable jar on
JDK 21:

```bash
java -jar open-java-format-21.1.2-all.jar --replace <files>
```

The native image, the IntelliJ and Eclipse plugins, the WebAssembly module and the benchmarks are
built on the 21 line. Here they stay in the tree, commented out in `settings.gradle`, so that a
backport that touches them applies as it is.

### Running CI locally

The workflows run under act in Docker, so a change to `.github/workflows` can be checked before it
is pushed:

```bash
mise run ci:list     # what jobs exist
mise run ci:lint     # dry-run every job: resolves images, actions and steps, executes nothing
mise run ci:build    # actually run the build job
```

## License and attribution

This project is a fork of [palantir-java-format](https://github.com/palantir/palantir-java-format),
which is itself a fork of [google-java-format](https://github.com/google/google-java-format). It is
distributed under the same [Apache 2.0 License](./LICENSE), and it keeps every upstream copyright
notice — from both projects — permanently.

Neither Palantir Technologies Inc. nor Google LLC endorses, sponsors or is affiliated with this
fork. "Palantir" and "Google" are trademarks of their respective owners, and Apache 2.0 §6 grants no
rights to them; the rename described in this README exists in part for that reason.

```text
(c) Copyright 2019 Palantir Technologies Inc. All rights reserved.

Licensed under the Apache License, Version 2.0 (the "License"); you may not
use this file except in compliance with the License. You may obtain a copy of
the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
License for the specific language governing permissions and limitations under
the License.
```

Original work copyrighted by Google under the same license:

```text
Copyright 2015 Google Inc.

Licensed under the Apache License, Version 2.0 (the "License"); you may not
use this file except in compliance with the License. You may obtain a copy of
the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
License for the specific language governing permissions and limitations under
the License.
```
