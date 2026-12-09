package org.scan2tex.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads and writes {@code config.yaml} / {@code patches.yaml|json}.
 *
 * <p>All JSON/YAML I/O of the application goes through mappers configured
 * here, guaranteeing that hand-edited IR files keep a stable, readable
 * formatting (2-space indent, unicode preserved).
 */
public final class ConfigIO {

    private final ObjectMapper yamlMapper;
    private final ObjectMapper jsonMapper;

    public ConfigIO() {
        YAMLFactory yamlFactory = YAMLFactory.builder()
                .disable(YAMLGenerator.Feature.WRITE_DOC_START_MARKER)
                .enable(YAMLGenerator.Feature.MINIMIZE_QUOTES)
                .build();
        yamlMapper = new ObjectMapper(yamlFactory);
        yamlMapper.enable(SerializationFeature.INDENT_OUTPUT);
        yamlMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        jsonMapper = new ObjectMapper();
        jsonMapper.enable(SerializationFeature.INDENT_OUTPUT);
        jsonMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    public ObjectMapper yamlMapper() { return yamlMapper; }

    public ObjectMapper jsonMapper() { return jsonMapper; }

    public <T> T readYaml(Path file, Class<T> type) throws IOException {
        return yamlMapper.readValue(Files.readString(file), type);
    }

    public <T> T readJson(Path file, Class<T> type) throws IOException {
        return jsonMapper.readValue(Files.readString(file), type);
    }

    public void writeYaml(Path file, Object value) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(tmp, yamlMapper.writeValueAsString(value) + "\n");
        Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    public void writeJson(Path file, Object value) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(tmp, jsonMapper.writeValueAsString(value) + "\n");
        Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }
}