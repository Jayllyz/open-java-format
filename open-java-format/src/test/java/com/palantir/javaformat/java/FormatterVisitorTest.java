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

import com.palantir.javaformat.OpsBuilder;
import com.palantir.javaformat.java.JavaFormatterOptions.Style;
import com.palantir.javaformat.java.java21.Java21InputAstVisitor;
import org.junit.jupiter.api.Test;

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

    private static JavaInputAstVisitor visitorFor(int javaVersion) throws FormatterException {
        return Formatter.visitorFor(javaVersion, new OpsBuilder(new JavaInput("class T {}")), OPTIONS);
    }
}
