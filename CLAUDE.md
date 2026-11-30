# Working in this repository

Building and testing: the README's "Building and testing locally" section. This is the 17 line: Gradle, the toolchain
and the tests run on the Temurin 17 that `mise install` provides, and `./gradlew check` is what CI runs. Until 17.1.0
is out nothing in the build formats the code: format the files you changed with the 21 line's runnable jar on JDK 21,
`java -jar open-java-format-21.1.2-all.jar --replace <files>`. Error Prone, NullAway and Checkstyle do not run here;
the code is checked on 21.X.X and comes here as backports.

## Conventions for new code

- **Java 17.** No syntax or API newer than Java 17: javac 17 rejects them. A `switch` over the types of a sealed
  interface is an `instanceof` chain that throws in its last branch. A backport that needs such a change says so in
  a paragraph of its commit message, under the original one (`git cherry-pick -x`).
- **Collections.** Plain `java.util` types. `List.of`, `List.copyOf`, `Map.of` and `Stream.toList()` give
  unmodifiable collections; unlike Guava's, `Set.of` and `Map.of` do not keep insertion order, and `contains(null)`
  on them throws. Guava's `ImmutableList`, `ImmutableMap` and `ImmutableSet` are banned by forbidden-apis
  (`config/forbidden-apis`), which fails the build, in every module but the SPI: `FormatterService` keeps returning
  `ImmutableList` for compatibility, and the methods that implement it carry their module's `@SuppressForbidden`.
- **Nullability.** One annotation, JSpecify's `org.jspecify.annotations.Nullable`; do not add another `Nullable`,
  nor a `NotNull` or `NonNull`: what is not `@Nullable` is non-null, and NullAway checks it on the 21 line. It is a
  type-use annotation, so on a nested type it goes before the simple name (`Input.@Nullable Token`), and on an array
  before the brackets (`String @Nullable []`).
- **Local variables.** `var` wherever the initializer gives the type unchanged, in `for` loops too. Not where it
  would box a primitive (`for (var n : List<Integer>)`), and not without an initializer that has a type of its own
  (a lambda, `null`).
- **Immutability annotations.** Do not add Error Prone's `@Immutable` or `@SuppressWarnings("Immutable")`.
- **License header.** A new file starts with the Apache 2.0 header alone, without a copyright line:

  ```java
  /*
   * Licensed under the Apache License, Version 2.0 (the "License");
   * you may not use this file except in compliance with the License.
   * You may obtain a copy of the License at
   *
   *     http://www.apache.org/licenses/LICENSE-2.0
   *
   * Unless required by applicable law or agreed to in writing, software
   * distributed under the License is distributed on an "AS IS" BASIS,
   * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   * See the License for the specific language governing permissions and
   * limitations under the License.
   */
  ```

  Files inherited from google-java-format and palantir-java-format keep their original headers.
