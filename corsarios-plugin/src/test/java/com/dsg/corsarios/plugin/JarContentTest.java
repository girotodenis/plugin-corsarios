package com.dsg.corsarios.plugin;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Inspeciona o JAR sombreado do plugin DEPOIS do package/shade (roda na fase verify).
 * Garante relocations, ausencia de classes do host/bibliotecas fornecidas e recursos obrigatorios.
 */
class JarContentTest {

    private static final List<String> FORBIDDEN_PREFIXES = List.of(
            "com/dsg/nexusmod/",
            "org/pf4j/",
            "org/slf4j/",
            "com/formdev/flatlaf/",
            "com/google/gson/",
            "com/badlogicgames/",
            "org/lwjgl/",
            "org/apache/commons/"
    );

    private static Path shadedJar() throws IOException {
        Path target = Path.of("target");
        try (var stream = Files.list(target)) {
            List<Path> jars = stream
                    .filter(p -> p.getFileName().toString().startsWith("plugin-corsarios-"))
                    .filter(p -> p.getFileName().toString().endsWith(".jar"))
                    .filter(p -> !p.getFileName().toString().startsWith("original-"))
                    .toList();
            assertFalse(jars.isEmpty(), "JAR sombreado plugin-corsarios-*.jar nao encontrado em target/");
            return jars.get(0);
        }
    }

    @Test
    void jarSombreadoContemRecursosObrigatoriosERelocacaoDeGson() throws IOException {
        Path jar = shadedJar();
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            List<String> names = new ArrayList<>();
            zip.stream().map(ZipEntry::getName).forEach(names::add);

            for (String required : List.of(
                    "plugin.properties",
                    "META-INF/extensions.idx",
                    "game_config.json",
                    "maps/layout_01.json",
                    "com/dsg/corsarios/plugin/CorsariosPlugin.class",
                    "com/dsg/corsarios/plugin/CorsariosScreenProvider.class",
                    "com/dsg/corsarios/plugin/PluginRuntime.class",
                    "com/dsg/corsarios/app/GameSession.class",
                    "com/dsg/corsarios/java2d/CorsariosScreenController.class",
                    "com/dsg/corsarios/core/config/ConfigLoader.class",
                    "com/dsg/corsarios/core/config/ConfigValidator.class",
                    "com/dsg/corsarios/core/config/LayoutLoader.class")) {
                assertTrue(names.contains(required), "entrada obrigatoria ausente no JAR: " + required);
            }

            // Gson relocado (nenhuma classe em com/google/gson no JAR).
            assertTrue(names.stream().anyMatch(n -> n.startsWith("com/dsg/corsarios/shaded/gson/")),
                    "Gson relocado (com/dsg/corsarios/shaded/gson/) ausente");
            assertTrue(names.stream().noneMatch(n -> n.startsWith("com/google/gson/")),
                    "Gson sem relocacao encontrado no JAR");
        }
    }

    @Test
    void jarSombreadoNaoContemClassesDoHostOuFornecidas() throws IOException {
        Path jar = shadedJar();
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            for (ZipEntry entry : zip.stream().toList()) {
                String name = entry.getName();
                for (String forbidden : FORBIDDEN_PREFIXES) {
                    assertFalse(name.startsWith(forbidden),
                            "entrada proibida no JAR do plugin (classe do host/biblioteca fornecida sem shade): "
                                    + name);
                }
            }
        }
    }

    @Test
    void jarSombreadoMantemPluginPropertiesFiltradoEExtensionIndex() throws IOException {
        Path jar = shadedJar();
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            String props = read(zip, "plugin.properties");
            assertFalse(props.contains("${"), "placeholder nao filtrado em plugin.properties");
            assertTrue(props.contains("plugin.id=corsarios"), props);
            assertTrue(props.contains("plugin.class=com.dsg.corsarios.plugin.CorsariosPlugin"), props);

            String idx = read(zip, "META-INF/extensions.idx");
            assertTrue(idx.contains("com.dsg.corsarios.plugin.CorsariosScreenProvider"), idx);

            String config = read(zip, "game_config.json");
            assertTrue(config.contains("\"gddVersion\": \"1.2\""), "gddVersion 1.2 ausente no JAR");
            assertTrue(config.contains("\"posto_de_vigia\""), "missao canonica ausente no JAR");
            assertFalse(config.contains("posto_de_vigia_farol"), "id antigo de missao no JAR");
        }
    }

    @Test
    void metaInfServicesNaoVazaServicosDeDependencias() throws IOException {
        Path jar = shadedJar();
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            List<String> services = zip.stream()
                    .map(ZipEntry::getName)
                    .filter(name -> name.startsWith("META-INF/services/"))
                    .toList();
            for (String serviceName : services) {
                String content = read(zip, serviceName);
                for (String line : content.split("\\R")) {
                    String cls = line.trim();
                    if (cls.isEmpty() || cls.startsWith("#")) {
                        continue;
                    }
                    assertFalse(cls.startsWith("com.google.gson.") || cls.startsWith("com.dsg.nexusmod.")
                                    || cls.startsWith("org.pf4j.") || cls.startsWith("org.slf4j.")
                                    || cls.startsWith("com.formdev."),
                            "META-INF/services aponta para classe do host/dependencia nao relocada: "
                                    + serviceName + " -> " + cls);
                }
            }
        }
    }

    private static String read(ZipFile zip, String name) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        assertNotNull(entry, "entrada ausente no JAR: " + name);
        try (InputStream in = zip.getInputStream(entry)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
