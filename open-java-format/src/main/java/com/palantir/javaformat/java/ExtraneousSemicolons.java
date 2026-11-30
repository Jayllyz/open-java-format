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

import com.google.common.collect.Iterables;
import com.sun.tools.javac.code.Flags;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.JCTree.JCClassDecl;
import com.sun.tools.javac.tree.JCTree.JCCompilationUnit;
import com.sun.tools.javac.tree.JCTree.Tag;
import com.sun.tools.javac.tree.TreeInfo;
import com.sun.tools.javac.util.DiagnosticSource;
import java.util.ArrayList;
import java.util.List;
import javax.lang.model.SourceVersion;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;

/**
 * The semicolons before the first type declaration that javac 21 rejects and javac 17 takes. JLS 7.3 allows none after
 * the package and the import declarations. From Java 21, {@code JavacParser.parseCompilationUnit} reports a run of
 * them, at its first, when an import comes after it, or a declaration that starts with an identifier once its
 * modifiers are read, as a record or a module does. javac 17 takes them all, as {@code JCSkip}s, so the 17 line looks
 * for those runs in its tree and reports them as javac 21 does: a file that 21.x rejects fails on 17.x with the same
 * error at the same place.
 */
final class ExtraneousSemicolons {

    private static final String JAVAC_21_CODE = "compiler.err.extraneous.semicolon";
    private static final String MESSAGE = "extraneous semicolon";

    /**
     * Throws if {@code unit} has a run of semicolons that javac 21 rejects: with every such run and every one of
     * {@code javacErrors}, in the order javac 21 reports them while it parses. Does nothing where javac reports them
     * itself, from JDK 21 on.
     */
    static void check(
            Iterable<Diagnostic<? extends JavaFileObject>> javacErrors,
            JCCompilationUnit unit,
            String sourceText,
            DiagnosticSource source)
            throws FormatterException {
        if (Iterables.any(javacErrors, error -> JAVAC_21_CODE.equals(error.getCode()))) {
            return;
        }
        var runs = runsJavac21Rejects(unit, sourceText);
        if (runs.isEmpty()) {
            return;
        }
        var errors = new ArrayList<FormatterDiagnostic>();
        var next = 0;
        for (var error : javacErrors) {
            while (next < runs.size() && runs.get(next) < error.getPosition()) {
                errors.add(diagnostic(source, runs.get(next++)));
            }
            errors.add(FormatterExceptions.toFormatterDiagnostic(error));
        }
        while (next < runs.size()) {
            errors.add(diagnostic(source, runs.get(next++)));
        }
        throw new FormatterException(errors);
    }

    /** The position of the first semicolon of every run that javac 21 rejects. */
    private static List<Integer> runsJavac21Rejects(JCCompilationUnit unit, String sourceText) {
        var runs = new ArrayList<Integer>();
        // The position of the first semicolon of the run so far, or -1.
        var run = -1;
        for (JCTree def : unit.defs) {
            if (def.hasTag(Tag.PACKAGEDEF)) {
                continue;
            }
            if (def.hasTag(Tag.SKIP)) {
                if (run < 0) {
                    run = def.pos;
                }
                continue;
            }
            var isImport = def.hasTag(Tag.IMPORT);
            if (run >= 0 && (isImport || startsWithAnIdentifier(def, sourceText))) {
                runs.add(run);
            }
            run = -1;
            if (!isImport) {
                // javac 21 takes semicolons after the first type declaration as it always did.
                break;
            }
        }
        return runs;
    }

    /**
     * Whether javac 21 reads an identifier once the modifiers of {@code def} are read: a record, or what javac 17 does
     * not parse after a semicolon, as a module, which javac 17 reports on its own too.
     */
    private static boolean startsWithAnIdentifier(JCTree def, String sourceText) {
        if (def instanceof JCClassDecl classDecl) {
            return (classDecl.mods.flags & Flags.RECORD) != 0;
        }
        // What javac 17 cannot parse is an erroneous tree with no start of its own, at the token it stopped at.
        var start = TreeInfo.getStartPos(def) >= 0 ? TreeInfo.getStartPos(def) : def.pos;
        var end = start;
        while (end < sourceText.length() && Character.isJavaIdentifierPart(sourceText.charAt(end))) {
            end++;
        }
        return end > start
                && Character.isJavaIdentifierStart(sourceText.charAt(start))
                && !SourceVersion.isKeyword(sourceText.substring(start, end));
    }

    /** The error at {@code position}, with javac's line and column: a tab moves the column to the next multiple of 8. */
    private static FormatterDiagnostic diagnostic(DiagnosticSource source, int position) {
        return FormatterDiagnostic.create(
                source.getLineNumber(position), source.getColumnNumber(position, true), MESSAGE);
    }

    private ExtraneousSemicolons() {}
}
