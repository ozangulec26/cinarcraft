import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.awt.EventQueue;
import java.awt.FileDialog;
import java.awt.Frame;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipFile;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;

final class Appearance {
    private static final String[][] CAPES = {
        {"turk_bayragi", "Türk Bayrağı"}, {"gokkusagi", "Gökkuşağı"},
        {"galaksi", "Galaksi"}, {"gece", "Gece"}, {"altin", "Altın"},
        {"ates", "Ateş"}, {"buz", "Buz"}, {"ejderha", "Ejderha"},
        {"okyanus", "Okyanus"}, {"satranc", "Satranç"},
        {"kral", "Kral"}, {"orman", "Orman"}
    };

    static Object handle(Path root, String action, JsonObject body) throws IOException {
        return switch (action) {
            case "gorunus" -> read(root);
            case "gorunus-kaydet" -> save(root, body);
            case "gorunus-dosya" -> browse(body);
            default -> throw new IOException("Bilinmeyen görünüş işlemi.");
        };
    }

    private static Object browse(JsonObject body) throws IOException {
        String kind = body.has("kind") ? body.get("kind").getAsString() : "";
        if (!kind.equals("skin") && !kind.equals("cape")) throw new IOException("Geçersiz dosya türü.");
        var selected = new AtomicReference<Path>();
        try {
            EventQueue.invokeAndWait(() -> {
                var dialog = new FileDialog((Frame) null,
                    kind.equals("skin") ? "Skin PNG dosyasını seç" : "Pelerin PNG dosyasını seç",
                    FileDialog.LOAD);
                try {
                    dialog.setDirectory(System.getProperty("user.home") + "/Desktop");
                    dialog.setFilenameFilter((directory, name) -> name.toLowerCase(java.util.Locale.ROOT).endsWith(".png"));
                    dialog.setAlwaysOnTop(true);
                    dialog.setVisible(true);
                    if (dialog.getFile() != null) {
                        selected.set(Path.of(dialog.getDirectory(), dialog.getFile()));
                    }
                } finally {
                    dialog.dispose();
                }
            });
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IOException("Dosya seçimi kesildi.", error);
        } catch (java.lang.reflect.InvocationTargetException error) {
            throw new IOException("Dosya seçimi açılamadı.", error.getCause());
        }
        Path file = selected.get();
        if (file == null) return Map.of("ok", true, "cancelled", true);
        if (Files.size(file) > 1_500_000) throw new IOException("PNG dosyası çok büyük.");
        byte[] image = validatePng(Base64.getEncoder().encodeToString(Files.readAllBytes(file)), kind.equals("cape"));
        return Map.of("ok", true, "cancelled", false, "name", file.getFileName().toString(), "image", imageData(image));
    }

    private static JsonObject object(Path file) throws IOException {
        if (!Files.exists(file)) return new JsonObject();
        try {
            return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        } catch (RuntimeException error) {
            throw new IOException(file.getFileName() + " okunamadı.", error);
        }
    }

    private static byte[] optionalFile(Path file) throws IOException {
        return Files.isRegularFile(file) ? Files.readAllBytes(file) : null;
    }

    private static String imageData(byte[] bytes) {
        return bytes == null ? "" : "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
    }

    private static Map<String, byte[]> capeTextures(Path root) throws IOException {
        var textures = new LinkedHashMap<String, byte[]>();
        Path mod = root.resolve("mods/modsoforosbular-v1.0.jar");
        if (!Files.isRegularFile(mod)) return textures;
        try (var zip = new ZipFile(mod.toFile())) {
            for (String[] cape : CAPES) {
                var entry = zip.getEntry("assets/modsoforosbular/textures/pelerin/" + cape[0] + ".png");
                if (entry == null) continue;
                try (var input = zip.getInputStream(entry)) {
                    textures.put(cape[0], input.readAllBytes());
                }
            }
        }
        return textures;
    }

    private static Object read(Path root) throws IOException {
        Path directory = root.resolve("config/dortlu");
        var config = object(root.resolve("config/dortlu.json"));
        var profile = object(directory.resolve("launcher-appearance.json"));
        byte[] cape = optionalFile(directory.resolve("cape.png"));
        var textures = capeTextures(root);
        String selected = cape == null ? "none" : "custom";
        var catalog = new ArrayList<Map<String, String>>();
        for (String[] item : CAPES) {
            byte[] texture = textures.get(item[0]);
            if (texture == null) continue;
            if (Arrays.equals(cape, texture)) selected = item[0];
            catalog.add(Map.of("id", item[0], "name", item[1], "image", imageData(texture)));
        }
        return Map.of(
            "ok", true,
            "name", profile.has("name") ? profile.get("name").getAsString() : "Görünüşüm",
            "slim", config.has("slimSkin") && config.get("slimSkin").getAsBoolean(),
            "skin", imageData(optionalFile(directory.resolve("skin.png"))),
            "cape", imageData(cape),
            "selectedCape", selected,
            "capes", catalog
        );
    }

    private static byte[] validatePng(String encoded, boolean cape) throws IOException {
        byte[] data;
        try {
            data = Base64.getDecoder().decode(encoded);
        } catch (IllegalArgumentException error) {
            throw new IOException("PNG dosyası okunamadı.", error);
        }
        if (data.length > 1_500_000) throw new IOException("PNG dosyası çok büyük.");
        try (var stream = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IOException("Bir PNG dosyası seç.");
            var reader = readers.next();
            try {
                reader.setInput(stream);
                if (!reader.getFormatName().equalsIgnoreCase("png")) throw new IOException("Bir PNG dosyası seç.");
                int width = reader.getWidth(0), height = reader.getHeight(0);
                boolean valid = cape
                    ? ((width == height * 2 && width <= 1024) || (width == 22 && height == 17))
                    : (width == 64 && (height == 64 || height == 32));
                if (!valid) throw new IOException(cape
                    ? "Pelerin PNG'si 64×32 oranında veya 22×17 olmalı."
                    : "Skin PNG'si 64×64 veya 64×32 olmalı.");
                BufferedImage image = reader.read(0);
                var output = new ByteArrayOutputStream();
                ImageIO.write(image, "png", output);
                byte[] normalized = output.toByteArray();
                if (normalized.length > 30_000) throw new IOException("Oyun için PNG en fazla 30 KB olmalı.");
                return normalized;
            } finally {
                reader.dispose();
            }
        }
    }

    private static Object save(Path root, JsonObject body) throws IOException {
        Path directory = root.resolve("config/dortlu");
        var changes = new LinkedHashMap<Path, byte[]>();
        if (body.has("skin") && !body.get("skin").getAsString().isEmpty()) {
            changes.put(directory.resolve("skin.png"), validatePng(body.get("skin").getAsString(), false));
        }
        String choice = body.get("capeId").getAsString();
        if (choice.equals("none")) {
            changes.put(directory.resolve("cape.png"), null);
        } else if (choice.equals("custom")) {
            if (body.has("cape") && !body.get("cape").getAsString().isEmpty()) {
                changes.put(directory.resolve("cape.png"), validatePng(body.get("cape").getAsString(), true));
            } else if (!Files.isRegularFile(directory.resolve("cape.png"))) {
                throw new IOException("Önce bir pelerin PNG'si seç.");
            }
        } else {
            byte[] cape = capeTextures(root).get(choice);
            if (cape == null) throw new IOException("Bu pelerin bulunamadı.");
            changes.put(directory.resolve("cape.png"), cape);
        }
        String name = body.get("name").getAsString().trim();
        if (name.isEmpty() || name.length() > 48) throw new IOException("Görünüş adı 1–48 karakter olmalı.");
        Path configFile = root.resolve("config/dortlu.json");
        var config = object(configFile);
        config.addProperty("slimSkin", body.get("slim").getAsBoolean());
        changes.put(configFile, config.toString().getBytes(StandardCharsets.UTF_8));
        var metadata = object(directory.resolve("launcher-appearance.json"));
        metadata.addProperty("name", name);
        changes.put(directory.resolve("launcher-appearance.json"), metadata.toString().getBytes(StandardCharsets.UTF_8));
        commit(changes);
        return Map.of("ok", true, "mesaj", "Görünüş kaydedildi. Oyunu yeniden açtığında uygulanacak.");
    }

    private static void atomicWrite(Path file, byte[] bytes) throws IOException {
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), ".appearance-", ".tmp");
        try {
            Files.write(temporary, bytes);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static void commit(Map<Path, byte[]> changes) throws IOException {
        var previous = new LinkedHashMap<Path, byte[]>();
        for (Path file : changes.keySet()) previous.put(file, optionalFile(file));
        var written = new ArrayList<Path>();
        try {
            for (var change : changes.entrySet()) {
                if (change.getValue() == null) Files.deleteIfExists(change.getKey());
                else atomicWrite(change.getKey(), change.getValue());
                written.add(change.getKey());
            }
        } catch (IOException error) {
            for (int index = written.size() - 1; index >= 0; index--) {
                Path file = written.get(index);
                try {
                    byte[] before = previous.get(file);
                    if (before == null) Files.deleteIfExists(file);
                    else atomicWrite(file, before);
                } catch (IOException rollbackError) {
                    error.addSuppressed(rollbackError);
                }
            }
            throw error;
        }
    }
}

