# ADR-002: Tests that need a newer JDK live in classes and folders of their own

## Status
Proposed

## Date
2026-11-14; amended 2026-11-29 with the cases of JDK 17 and the visitor that lays out the code on JDK 17 to 20 (#293)

## Context

The formatter parses with the javac of the JVM it runs on, so some of its tests can only pass on a newer JDK than the one the build compiles for (Java 21). CI runs the tests on JDK 21 in its build job and on 25, 26, 27 and 28-ea in its `jdk` jobs.

Today such tests skip themselves from inside, in three ways:

- `Assumptions.assumeTrue(Formatter.getRuntimeVersion() >= 23)`: the 7 tests of `ModuleImportTest`, in a `@BeforeAll`, and `moduleImportStaysAmongOrdinaryImports` in `RemoveUnusedImportsTest`.
- `FileBasedTests.VERSIONED_TESTS`, a map from a minimum version to test names, read by `assumeJavaVersionForTest`: the `ModuleImport` pair of `FormatterIntegrationTest`, 4 runs.
- `Assumptions.assumeTrue` on `Modifier.VALUE` existing: `valueClassAndRecord` in `FormatterTest` and `valueClass` in `ModifierOrdererTest`, for the value classes of JEP 401, a preview of JDK 28, whose early-access builds have the `value` modifier.

On JDK 21, where a local build runs, these 14 tests count as skipped among 1,422, and nothing says a change broke them. That is how the first push of #220 passed locally and failed CI's JDK 25 to 28 builds on `ModuleImportTest`. The case files of `FormatterCasesTest`, in `test-cases/`, have no way to say which JDK they need, so a case of newer syntax cannot be written at all.

The amendment of 2026-11-29 prepares a release line for Java 17 (#293). The formatter picks its visitor by the JDK it runs on: `Java21InputAstVisitor` from JDK 21, another one below. Every test ran on JDK 21 or later, so the visitor for older JDKs formatted nothing in any test, and of the 918 case files in `test-cases-java21/` all but 27 hold no syntax newer than Java 17.

## Decision

A test that needs a newer JDK says so on its class, and its case files live in a folder of that JDK:

- **Case files by JDK, side by side.** A case goes to the folder of the oldest JDK whose javac parses it: `test-cases-java17/` for the syntax of Java 17, which every JDK the formatter runs on parses; `test-cases-java21/` for the syntax of JDK 21; `test-cases-java25/` for JDK 25, `test-cases-java28/` for JDK 28, and so on, one level deep.
- **Classes by JDK.** A test class that needs a newer Java carries `@EnabledForJreRange` with that version, as `min = JRE.JAVA_25` (JUnit 6.1.3 has constants up to `JRE.JAVA_28`). On an older JDK it reports as disabled; on that JDK and later it runs with the JDK 21 tests.
- **One class per JDK for the case folders, JDK 21 too.** Each names the folders its JDK parses, newest first, as `FormatterCasesJava25Test` runs `test-cases-java25`, `test-cases-java21` and `test-cases-java17`; each is enabled from its JDK on, `min = JRE.JAVA_21`, `JAVA_25` or `JAVA_28`, with no upper bound, so on a newer JDK the older folders run again in the newer classes. The code they share takes the folders as arguments.
- **The cases of JDK 17 through the visitor of JDK 17, on every JDK.** `FormatterCasesJava17Test` carries no condition, as 17 is JUnit 6's floor and `min = JRE.JAVA_17` is an error there. It runs `test-cases-java17` on every surface the other classes check, laid out by the visitor of JDK 17 whatever JDK runs the test; on a JDK from 21 the classes above run the same folder through the visitor of that JDK, the one production uses there.
- **Visitors by JDK.** `JavaInputAstVisitor` lays out the code up to JDK 20; `Java21InputAstVisitor` extends it for the syntax of JDK 21 and is loaded by name, from JDK 21 on, so that its class, built on the syntax trees of JDK 21, is only loaded where they exist. `Formatter.visitorFor` makes the choice. A test names the visitor's JDK through package-private constructors of `Formatter`, `FormatterServiceImpl` and `Main`, which hands it to `FormatFileCallable`.
- **Module imports from JDK 25.** They parse from JDK 23 as a preview, and are final in 25; CI runs no 23 or 24.
- **Preview features by the version that previews them.** Value classes are a preview of JDK 28: their formatting case goes to `test-cases-java28/`, and the `ModifierOrderer` test to a class with `@EnabledForJreRange(min = JRE.JAVA_28)`. CI's JDK 28 job runs early-access builds, which have the `value` modifier.
- **No assumption on the runtime inside a test.** `assumeTrue` on the runtime and `VERSIONED_TESTS` go.

## Alternatives Considered

### Keep the assumptions inside the tests
- Pros: no change.
- Cons: three mechanisms; a skipped test inside a class that runs looks like a pass; case files cannot say what they need.
- Rejected: a test that cannot run here should not run here, and say so.

### Folders inside `test-cases/`, as `test-cases/java25/`
- Pros: one root for the cases.
- Cons: a second level of nesting under folders that already have subfolders (`imports`, `jbang`, `stringwrapper`, `testdata`); the JDK 21 cases would have to be told apart from the JDK subfolders.
- Rejected: one folder per JDK, side by side.

### Module imports from JDK 23
- Pros: the tests start where the syntax first parses.
- Cons: a preview there, and no CI job runs 23 or 24.
- Rejected: JDK 25, where they are final and CI runs.

### A condition on the `value` modifier for value classes
- Pros: the tests would run on any JDK build that has the modifier, whatever its version.
- Cons: a second kind of condition, and a case file cannot carry it; the early-access builds of JDK 28, where the feature is previewed, have the modifier.
- Rejected: preview features go by the version, as the rest.

### The cases of JDK 17 through the visitor of the running JDK only
- Pros: no seam in `Formatter`; every case runs through the visitor production uses on that JDK.
- Cons: CI runs on JDK 21 and later only, so the visitor of JDK 17 to 20 would still format nothing in a test; a change that breaks it would pass.
- Rejected: the visitor of each JDK is tested on every JDK, as its cases are.

### One visitor for JDK 17 and 21, as google-java-format did in 7e7242231
- Pros: one class, the shape of google-java-format today.
- Cons: javac 17 cannot compile it, and every call to an API of javac 21, as `CaseTree.getGuard()`, has to check the JDK by hand, or it fails on JDK 17 with `NoSuchMethodError`. google-java-format merged its visitor for JDK 21 only when it raised its floor to 21.
- Rejected: two classes while a line runs on JDK 17; one when it no longer does.

## Consequences

- `FormatterCasesTest` keeps the code that runs the cases; `FormatterCasesJava17Test`, `FormatterCasesJava21Test`, `FormatterCasesJava25Test` and `FormatterCasesJava28Test` run them. A new JDK folder means a new class that names it and the older ones. The comments that name the folders, in `Level.java` and `RemoveUnusedImportsTest`, change with them, and so does the folder list of the WebAssembly module's differential test.
- On JDK 21 and later the cases of `test-cases-java17/` run twice on every surface: through the visitor of JDK 17 and through the visitor of the running JDK. On JDK 17 to 20 they run once, through the visitor of JDK 17, which is the one of the running JDK there.
- `FormatterVisitorTest` pins which JDK gets which visitor. `Java14InputAstVisitor`, the visitor of JDK 14 to 20 in palantir-java-format, is merged into `JavaInputAstVisitor`, as google-java-format did in 3356bd342, and the visitor for JDKs older than 14 is gone.
- The `ModuleImport` pair of `FormatterIntegrationTest` becomes a case in `test-cases-java25/`; `ModuleImportTest` and the module-import test of `RemoveUnusedImportsTest` carry `@EnabledForJreRange(min = JRE.JAVA_25)`.
- The value-class test of `FormatterTest` becomes a case in `test-cases-java28/`; the one of `ModifierOrdererTest` moves to a class with `@EnabledForJreRange(min = JRE.JAVA_28)`.
- On JDK 23 and 24 the module-import tests no longer run.
- Before a push, the tests run on JDK 21 and 25 locally: `./gradlew test -PjavaRuntime=25 -PtestkitGradleVersion=9.3.1`; a change to the JDK 28 tests also on an early-access build of 28, with `-PjavaRuntime=28 -Porg.gradle.java.installations.paths=<its home>`.
- Comparing the native binary, which parses JDK 25 code whatever the test JVM, with an in-process surface on `test-cases-java25/` needs a test JVM of 25 or later.
- On the 17 line, `17.X.X`, there is no `Java21InputAstVisitor`: javac 17 cannot compile it, and `Formatter.visitorFor` takes `JavaInputAstVisitor` on every JDK (#298). The classes and folders for JDK 21 and later stay there as they are and skip themselves on JDK 17, so that backports apply to them as they are.
