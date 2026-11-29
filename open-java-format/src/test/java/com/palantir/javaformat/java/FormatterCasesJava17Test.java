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

import java.util.List;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

/**
 * The cases for the syntax of JDK 17, laid out by the visitor of JDK 17 on every surface and every JDK.
 * {@link FormatterCasesJava21Test} and the classes for newer JDKs run the same folder through the visitor of the JDK
 * they run on, the one that lays out the code there.
 */
@Execution(ExecutionMode.CONCURRENT)
final class FormatterCasesJava17Test {
    @TestFactory
    List<DynamicTest> cases() throws Exception {
        return FormatterCasesTest.casesThroughVisitorOf(17, "test-cases-java17");
    }
}
