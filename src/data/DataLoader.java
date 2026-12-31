package data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads and writes the input JSON format. It does not create or schedule sessions. */
public final class DataLoader {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private DataLoader() {
    }

    public static InputData load(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            InputData data = GSON.fromJson(reader, InputData.class);
            return data == null ? new InputData() : data;
        }
    }

    public static void save(InputData data, Path path) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            GSON.toJson(data, writer);
        }
    }
}
