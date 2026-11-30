/*
 * (c) Copyright 2025 Palantir Technologies Inc. All rights reserved.
 *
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

package com.palantir.javaformat.gradle;

import static com.google.common.base.Preconditions.checkState;

import java.util.List;
import javax.inject.Inject;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.logging.Logger;
import org.gradle.api.logging.Logging;
import org.gradle.api.provider.Provider;
import org.gradle.api.provider.ProviderFactory;
import org.gradle.api.tasks.Nested;

public abstract class NativeImageFormatProviderPlugin implements Plugin<Project> {
    private final Logger log = Logging.getLogger(NativeImageFormatProviderPlugin.class);

    @Inject
    protected abstract ProviderFactory getProviderFactory();

    @Nested
    protected abstract NativeImageSupport getNativeImageSupport();

    static final String NATIVE_CONFIGURATION_NAME = "palantirJavaFormatNative";

    /** The version of open-java-format-native that formats with {@code openjavaformat.native.formatter}. */
    static final String NATIVE_VERSION_PROPERTY = "openjavaformat.native.formatter.version";

    @Override
    public void apply(Project rootProject) {
        checkState(
                rootProject.equals(rootProject.getRootProject()),
                "May only apply dev.openjavaformat.java-format-provider to the root project");

        Provider<String> pluginVersion = getProviderFactory()
                .provider(() -> JavaFormatExtension.class.getPackage().getImplementationVersion());

        // The plugin's own version, unless the build names another: a release line that publishes no native image
        // of its own, as the one for Java 17, formats with a native image of another line.
        var version =
                getProviderFactory().gradleProperty(NATIVE_VERSION_PROPERTY).orElse(pluginVersion);

        var platform = NativePlatform.current(getProviderFactory());

        var nativeImage = rootProject.getConfigurations().register(NATIVE_CONFIGURATION_NAME, conf -> {
            conf.setDescription("Internal configuration for resolving the open-java-format native image");
            conf.setCanBeConsumed(false);
            conf.setCanBeResolved(true);
            // Only the default image needs a version: a build that declares its own formats with it without one.
            // Gradle runs this even when it only looks at the variants of the root project, as it does for the
            // formatter's classpath, so it warns only when formatDiff is to run the image.
            conf.defaultDependencies(deps -> {
                if (!version.isPresent()) {
                    if (getNativeImageSupport().isNativeImageConfigured()) {
                        log.warn("Not able to determine the " + NATIVE_VERSION_PROPERTY + " value");
                    }

                    return;
                }

                deps.addAllLater(platform.zip(
                        version,
                        (p, v) -> List.of(rootProject
                                .getDependencies()
                                .create("dev.openjavaformat:open-java-format-native:%s:%s@%s"
                                        .formatted(v, p.classifier(), p.extension())))));
            });
        });

        // Resolved in each project that formats, through its own repositories; formatDiff copies the image it gets
        // into open-java-format-caches, executable, and runs it from there.
        FormatterClasspath.offerNativeImage(rootProject, nativeImage);
    }
}
