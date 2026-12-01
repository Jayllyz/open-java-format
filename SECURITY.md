# Security policy

## Supported versions

| Line | Supported |
|---|---|
| 21.x, the newest release | Yes |
| 17.x, the newest release of the line for JDK 17 to 20 | Yes |
| Anything older, 2.98.0.x included | No |

A fix comes as a new build of the newest minor version of each line, as [Versions](README.md#versions) describes:
the 21 line first, and the 17 line as a backport.

## Reporting a vulnerability

Report it privately through GitHub: on the **Security** tab of the repository, **Report a vulnerability**, or
[this form](https://github.com/openjavaformat/open-java-format/security/advisories/new). Do not open a public issue
or pull request for it.

The report reaches the [maintainers](MAINTAINERS.md) alone. Say which version you use and how it runs, through
Gradle, Maven, Spotless, the command line, the native binary or an IDE, and give the input or the steps that show the
problem. Once a fix is out, the advisory is published with the reporter's name, unless the reporter asks otherwise.

This covers what this repository builds: the formatter and its jars, the native binary and its packages, the Gradle,
IntelliJ IDEA and Eclipse plugins, and the WebAssembly module. The Maven plugin and the documentation site have their
own repositories, [fmt-maven-plugin](https://github.com/openjavaformat/fmt-maven-plugin) and
[docs](https://github.com/openjavaformat/docs), and the same maintainers.
