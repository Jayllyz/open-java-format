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

package com.palantir.javaformat.java;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.list;

import com.palantir.javaformat.java.JavaFormatterOptions.Style;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Semicolons before the first type declaration, which JLS 7.3 does not allow after the package and import
 * declarations. From Java 21 javac rejects a run of them that an import or a declaration starting with an identifier
 * comes after, and javac 17 takes them all. The 17 line rejects the same files as 21.1.2 does on JDK 21, with the same
 * errors at the same places, and formats the rest as it does: every expectation here is what 21.1.2 answers.
 */
final class ExtraneousSemicolonsTest {

    private static final Formatter FORMATTER = Formatter.createFormatter(
            JavaFormatterOptions.builder().style(Style.OJF).build());

    static Stream<Arguments> rejected() {
        return Stream.of(
                Arguments.of("between imports", "import b.B;\n;\nimport a.A;\n\nclass T {}\n", "2:1", "2:1"),
                Arguments.of("after the package", "package p;\n;\nimport a.A;\n\nclass T {}\n", "2:1", "2:1"),
                Arguments.of("first in the file", ";\nimport a.A;\n\nclass T {}\n", "1:1", "1:1"),
                Arguments.of("a run, at its first", "import a.A;\n;;\n;\nimport b.B;\n\nclass T {}\n", "2:1", "2:1"),
                Arguments.of("after a tab", "import a.A;\n\t;\nimport b.B;\n\nclass T {}\n", "2:9", "2:9"),
                Arguments.of("on the line of an import", "import a.A; ;\nimport b.B;\n\nclass T {}\n", "1:13", "1:13"),
                Arguments.of(
                        "between lines of Windows",
                        "import b.B;\r\n;\r\nimport a.A;\r\n\r\nclass T {}\r\n",
                        "2:1",
                        "2:1"),
                Arguments.of("before a record", "import a.A;\n;\n\nrecord R(A a) {}\n", "2:1", "3:1"),
                Arguments.of(
                        "before an annotated record",
                        "import a.A;\n;\n\n@Deprecated\nrecord R(A a) {}\n",
                        "2:1",
                        "3:1"),
                Arguments.of("before a public record", "import a.A;\n;\n\npublic record R(A a) {}\n", "2:1", "3:1"),
                Arguments.of("before a module", "import a.A;\n;\nmodule m {}\n", "2:1", "3:1"));
    }

    /**
     * Fixing the imports first sets a blank line after them, before a record or a module, so that the semicolon is a
     * line further down there, on 21.1.2 as here.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("rejected")
    void rejectsTheSemicolonsThatJavac21Rejects(
            String description, String source, String position, String positionAfterFixingImports) {
        assertThatThrownBy(() -> FORMATTER.formatSource(source))
                .isInstanceOf(FormatterException.class)
                .hasMessage(position + ": error: extraneous semicolon");
        assertThatThrownBy(() -> FORMATTER.formatSourceAndFixImports(source))
                .isInstanceOf(FormatterException.class)
                .hasMessage(positionAfterFixingImports + ": error: extraneous semicolon");
    }

    @Test
    void reportsEveryRun() {
        String source = "import a.A;\n;\nimport b.B;\n;\nimport c.C;\n\nclass T {}\n";

        assertThatThrownBy(() -> FORMATTER.formatSource(source))
                .isInstanceOf(FormatterException.class)
                .extracting(e -> ((FormatterException) e).diagnostics(), list(FormatterDiagnostic.class))
                .extracting(FormatterDiagnostic::toString)
                .containsExactly("2:1: error: extraneous semicolon", "4:1: error: extraneous semicolon");
    }

    @Test
    void reportsTheRunAmongTheOtherErrorsInTheOrderOfTheFile() {
        String source = "import a.A;\n;\nimport b.B;\n\nclass T {\n    int x = ;\n}\n";

        assertThatThrownBy(() -> FORMATTER.formatSource(source))
                .isInstanceOf(FormatterException.class)
                .hasMessage("2:1: error: extraneous semicolon")
                .extracting(e -> ((FormatterException) e).diagnostics(), list(FormatterDiagnostic.class))
                .extracting(FormatterDiagnostic::toString)
                .containsExactly("2:1: error: extraneous semicolon", "6:13: error: illegal start of expression");
    }

    static Stream<Arguments> accepted() {
        return Stream.of(
                Arguments.of(
                        "before a class",
                        "import a.A;\n;\n\nclass T {\n    A a;\n}\n",
                        "import a.A;\n;\n\nclass T {\n    A a;\n}\n"),
                Arguments.of(
                        "before a public final class",
                        "import a.A;\n;\n\npublic final class T {\n    A a;\n}\n",
                        "import a.A;\n;\n\npublic final class T {\n    A a;\n}\n"),
                Arguments.of(
                        "before a sealed interface",
                        "import a.A;\n"
                                + ";\n\n"
                                + "sealed interface I permits J {}\n\n"
                                + "final class J implements I {\n"
                                + "    A a;\n"
                                + "}\n",
                        "import a.A;\n"
                                + ";\n\n"
                                + "sealed interface I permits J {}\n\n"
                                + "final class J implements I {\n"
                                + "    A a;\n"
                                + "}\n"),
                Arguments.of(
                        "before an enum",
                        "import a.A;\n;\n\nenum E {\n    X;\n    A a;\n}\n",
                        "import a.A;\n;\n\nenum E {\n    X;\n    A a;\n}\n"),
                Arguments.of(
                        "before an interface",
                        "import a.A;\n;\n\ninterface I {\n    A a();\n}\n",
                        "import a.A;\n;\n\ninterface I {\n    A a();\n}\n"),
                Arguments.of(
                        "before an annotation type",
                        "import a.A;\n;\n\n@interface N {\n    Class<A> a();\n}\n",
                        "import a.A;\n;\n\n@interface N {\n    Class<A> a();\n}\n"),
                Arguments.of("at the end of the file", "import a.A;\n;\n", ";\n"),
                Arguments.of(
                        "after the first type declaration",
                        "import a.A;\n\nclass T {\n    A a;\n}\n;\n",
                        "import a.A;\n\nclass T {\n    A a;\n}\n;\n"),
                Arguments.of(
                        "before a record after the first type declaration",
                        "import a.A;\n\nclass T {\n    A a;\n}\n;\nrecord R() {}\n",
                        "import a.A;\n\nclass T {\n    A a;\n}\n;\n\nrecord R() {}\n"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("accepted")
    void formatsTheSemicolonsThatJavac21Takes(String description, String source, String formatted)
            throws FormatterException {
        assertThat(FORMATTER.formatSourceAndFixImports(source)).isEqualTo(formatted);
    }
}
