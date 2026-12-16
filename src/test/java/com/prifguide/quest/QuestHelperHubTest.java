package com.prifguide.quest;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class QuestHelperHubTest {
    @Test
    @EnabledIfSystemProperty(named = "quest.helper.jar", matches = ".+")
    void readsInstalledHelper(@TempDir Path classes) throws Exception {
        Path jar = Path.of(System.getProperty("quest.helper.jar"));
        String dependencies = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null,
            "--release", "11", "-proc:none", "-cp", jar + File.pathSeparator + dependencies,
            "-d", classes.toString(), "tools/QuestHelperScenario.java"));

        URL[] urls = {classes.toUri().toURL(), jar.toUri().toURL()};
        try (URLClassLoader loader = new URLClassLoader(urls, getClass().getClassLoader())) {
            Class<?> scenario = loader.loadClass("QuestHelperScenario");
            ((Callable<?>) scenario.getConstructor().newInstance()).call();
        }
    }
}
