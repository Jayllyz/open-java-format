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

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.palantir.javaformat.OpsBuilder;
import com.palantir.javaformat.java.JavaFormatterOptions.Style;
import com.palantir.javaformat.java.java21.Java21InputAstVisitor;
import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;

/** Which visitor lays out the code on which JDK: one for JDK 17 to 20, and {@link Java21InputAstVisitor} from 21. */
final class FormatterVisitorTest {
    private static final JavaFormatterOptions OPTIONS =
            JavaFormatterOptions.builder().style(Style.OJF).build();

    @Test
    void jdk21AndLaterGetTheVisitorForJdk21() throws FormatterException {
        assertThat(visitorFor(21)).isExactlyInstanceOf(Java21InputAstVisitor.class);
        assertThat(visitorFor(25)).isExactlyInstanceOf(Java21InputAstVisitor.class);
    }

    @Test
    void jdk17To20GetOneVisitorThatIsNotTheOneForJdk21() throws FormatterException {
        var visitor = visitorFor(17);

        assertThat(visitor).isNotInstanceOf(Java21InputAstVisitor.class);
        assertThat(visitorFor(20)).isExactlyInstanceOf(visitor.getClass());
    }

    /**
     * A guard after a case label is syntax of JDK 21, which the visitor of JDK 17 does not lay out: the service and the
     * command line fail on it with that visitor and format it with the visitor of JDK 21, so they lay out the code with
     * the visitor they are given.
     */
    @Test
    @EnabledForJreRange(min = JRE.JAVA_21)
    void theServiceAndTheCommandLineUseTheVisitorTheyAreGiven() throws Exception {
        String guard = """
            class T {
                int f(Object o) {
                    return switch (o) {
                        case String s when s.isEmpty() -> 0;
                        default -> 1;
                    };
                }
            }
            """;

        assertThat(new FormatterServiceImpl(21).formatSourceReflowStringsAndFixImports(guard))
                .contains("case String s when s.isEmpty() -> 0;");
        assertThatThrownBy(() -> new FormatterServiceImpl(17).formatSourceReflowStringsAndFixImports(guard))
                .isInstanceOf(FormatterException.class);

        assertThat(commandLineExitCode(21, guard)).isZero();
        assertThat(commandLineExitCode(17, guard)).isNotZero();
    }

    private static int commandLineExitCode(int visitorVersion, String source) throws UsageException {
        var main = new Main(
                new PrintWriter(new StringWriter(), true),
                new PrintWriter(new StringWriter(), true),
                new ByteArrayInputStream(source.getBytes(UTF_8)),
                visitorVersion);
        return main.format("-");
    }

    private static JavaInputAstVisitor visitorFor(int javaVersion) throws FormatterException {
        return Formatter.visitorFor(javaVersion, new OpsBuilder(new JavaInput("class T {}")), OPTIONS);
    }
}
