// Recovered from the final 1.2.1 binary with Vineflower 1.10.1.
// Generic type annotations restored for Java 17 compilation; original source unavailable.
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

class Game {
   static final boolean WIN = File.separatorChar == '\\';
   static final String OS = WIN ? "windows" : "osx";
   final Path root;
   final Path versions;
   final Path libs;

   Game(Path var1) {
      this.root = var1.toAbsolutePath();
      this.versions = this.root.resolve("versions");
      this.libs = this.root.resolve("libraries");
   }

   static JsonObject read(Path var0) throws IOException {
      JsonObject var2;
      try (BufferedReader var1 = Files.newBufferedReader(var0)) {
         var2 = JsonParser.parseReader(var1).getAsJsonObject();
      }

      return var2;
   }

   static String str(JsonObject var0, String var1, String var2) {
      return var0.has(var1) ? var0.get(var1).getAsString() : var2;
   }

   static JsonArray arr(JsonObject var0, String var1) {
      return var0.has(var1) ? var0.getAsJsonArray(var1) : new JsonArray();
   }

   static Path required(Path var0) throws IOException {
      if (!Files.isRegularFile(var0)) {
         try {
            String s = var0.toString();
            for (String mark : new String[]{"/libraries/", "/assets/", "/versions/", "\\libraries\\", "\\assets\\", "\\versions\\"}) {
               int idx = s.indexOf(mark);
               if (idx >= 0) {
                  Path cf = Path.of(System.getProperty("user.home"), "Documents", "curseforge", "minecraft", "Install", s.substring(idx + 1).replace('\\', '/'));
                  if (Files.isRegularFile(cf)) {
                     Files.createDirectories(var0.getParent());
                     Files.copy(cf, var0, StandardCopyOption.REPLACE_EXISTING);
                     return var0;
                  }
               }
            }
         } catch (Exception ignored) {}
         throw new IOException("Eksik oyun dosyası: " + var0);
      } else {
         return var0;
      }
   }

   List<JsonObject> chain(String var1) throws IOException {
      ArrayList var2 = new ArrayList();
      HashSet var3 = new HashSet();

      while (!var1.isEmpty()) {
         if (!var1.matches("[^/\\\\:]+") || var1.equals("..") || !var3.add(var1)) {
            throw new IOException("Geçersiz sürüm: " + var1);
         }

         JsonObject var4 = read(required(this.versions.resolve(var1).resolve(var1 + ".json")));
         var2.add(var4);
         var1 = str(var4, "inheritsFrom", "");
      }

      Collections.reverse(var2);
      return var2;
   }

   List<String> installed(boolean var1) throws IOException {
      ArrayList var2 = new ArrayList();
      HashMap var3 = new HashMap();
      if (!Files.isDirectory(this.versions)) {
         return var2;
      } else {
         try (Stream<Path> var4 = Files.list(this.versions)) {
            for (Path var6 : var4.filter(var0 -> Files.isDirectory(var0)).toList()) {
               String var7 = var6.getFileName().toString();

               try {
                  List var8 = this.chain(var7);
                  JsonObject var9 = (JsonObject)var8.get(0);
                  JsonObject var10 = (JsonObject)var8.get(var8.size() - 1);
                  String var11 = str(var10, "jar", str(var9, "id", var7));
                  if (Files.isRegularFile(this.versions.resolve(var11).resolve(var11 + ".jar"))
                     && (
                        !var9.has("assetIndex")
                           || Files.isRegularFile(this.root.resolve("assets/indexes").resolve(str(var9.getAsJsonObject("assetIndex"), "id", "") + ".json"))
                     )) {
                     String var12 = str(var10, "mainClass", str(var9, "mainClass", ""));
                     boolean var13 = !var12.equals("net.minecraft.client.main.Main")
                        || var7.toLowerCase(Locale.ROOT).matches(".*(forge|fabric|quilt|orosbular).*");
                     if (var13 == var1) {
                        var2.add(var7);
                        var3.put(var7, str(var9, "releaseTime", ""));
                     }
                  }
               } catch (Exception var15) {
               }
            }
         }

         var2.sort(
            Comparator.<String>comparingInt(var0 -> var0.toLowerCase(Locale.ROOT).contains("orosbular") ? 0 : 1)
               .thenComparing(var1x -> (String)var3.get(var1x), Comparator.reverseOrder())
               .thenComparing(Comparator.reverseOrder())
         );
         return var2;
      }
   }

   static boolean allowed(JsonObject var0) {
      if (!var0.has("rules")) {
         return true;
      } else {
         boolean var1 = false;

         for (JsonElement var3 : arr(var0, "rules")) {
            JsonObject var4 = var3.getAsJsonObject();
            JsonObject var5 = var4.getAsJsonObject("os");
            if ((
                  var5 == null
                     || str(var5, "name", OS).equals(OS)
                        && System.getProperty("os.arch").matches(str(var5, "arch", ".*"))
                        && System.getProperty("os.version").matches(str(var5, "version", ".*"))
               )
               && (!var4.has("features") || !var4.getAsJsonObject("features").entrySet().stream().anyMatch(var0x -> var0x.getValue().getAsBoolean()))) {
               var1 = "allow".equals(str(var4, "action", ""));
            }
         }

         return var1;
      }
   }

   static String maven(String var0) {
      String[] var1 = var0.split("@", 2);
      String[] var2 = var1[0].split(":");
      return var2[0].replace('.', '/')
         + "/"
         + var2[1]
         + "/"
         + var2[2]
         + "/"
         + var2[1]
         + "-"
         + var2[2]
         + (var2.length > 3 ? "-" + var2[3] : "")
         + "."
         + (var1.length > 1 ? var1[1] : "jar");
   }

   static void args(List<String> var0, JsonArray var1) {
      for (JsonElement var3 : var1) {
         if (var3.isJsonPrimitive()) {
            var0.add(var3.getAsString());
         } else {
            JsonObject var4 = var3.getAsJsonObject();
            if (allowed(var4)) {
               JsonElement var5 = var4.get("value");
               if (var5.isJsonArray()) {
                  for (JsonElement var7 : var5.getAsJsonArray()) {
                     var0.add(var7.getAsString());
                  }
               } else {
                  var0.add(var5.getAsString());
               }
            }
         }
      }
   }

   static void extract(Path var0, Path var1, JsonObject var2) throws IOException {
      ArrayList<String> var3 = new ArrayList<>(List.of("META-INF/"));
      if (var2.has("extract")) {
         for (JsonElement var5 : arr(var2.getAsJsonObject("extract"), "exclude")) {
            var3.add(var5.getAsString());
         }
      }

      try (ZipFile var15 = new ZipFile(required(var0).toFile())) {
         Enumeration var16 = var15.entries();

         while (var16.hasMoreElements()) {
            ZipEntry var6 = (ZipEntry)var16.nextElement();
            if (!var6.isDirectory() && !var3.stream().anyMatch(var6.getName()::startsWith)) {
               Path var7 = var1.resolve(var6.getName()).normalize();
               if (!var7.startsWith(var1)) {
                  throw new IOException("Geçersiz native dosyası");
               }

               Files.createDirectories(var7.getParent());

               try (InputStream var8 = var15.getInputStream(var6)) {
                  Files.copy(var8, var7, StandardCopyOption.REPLACE_EXISTING);
               }
            }
         }
      }
   }

   Path java(String var1, int var2) throws IOException {
      String var3 = WIN ? "javaw.exe" : "java";
      Path var4 = this.root.resolve("runtime").resolve(var1);
      if (Files.isDirectory(var4)) {
         try (Stream<Path> var5 = Files.walk(var4, 12)) {
            Optional var6 = var5.filter(var1x -> var1x.endsWith(Path.of("bin", var3))).filter(var0 -> Files.isRegularFile(var0)).findFirst();
            if (var6.isPresent()) {
               return (Path)var6.get();
            }
         }
      }

      if (Runtime.version().feature() >= var2) {
         return required(Path.of(System.getProperty("java.home"), "bin", var3));
      } else {
         throw new IOException("Bu sürüm Java " + var2 + " gerektiriyor.");
      }
   }

   ProcessBuilder prepare(String var1, String var2, int var3, Path var4) throws Exception {
      if (!var2.matches("[A-Za-z0-9_]{3,16}")) {
         throw new IOException("Ad 3–16 karakter olmalı: harf, rakam veya alt çizgi.");
      } else {
         List<JsonObject> var5 = this.chain(var1);
         JsonObject var6 = (JsonObject)var5.get(0);
         JsonObject var7 = new JsonObject();
         LinkedHashMap<String,JsonObject> var8 = new LinkedHashMap<>();
         ArrayList var9 = new ArrayList();
         ArrayList var10 = new ArrayList();
         String var11 = "";

         for (JsonObject var13 : var5) {
            for (Entry var15 : var13.entrySet()) {
               var7.add((String)var15.getKey(), (JsonElement)var15.getValue());
            }

            for (JsonElement var30 : arr(var13, "libraries")) {
               JsonObject var16 = var30.getAsJsonObject();
               if (allowed(var16)) {
                  String[] var17 = var16.get("name").getAsString().split(":");
                  var8.put(var17[0] + ":" + var17[1] + (var17.length > 3 ? ":" + var17[3] : ""), var16);
               }
            }

            if (var13.has("minecraftArguments")) {
               var11 = str(var13, "minecraftArguments", "");
            }

            if (var13.has("arguments")) {
               JsonObject var28 = var13.getAsJsonObject("arguments");
               args(var9, arr(var28, "jvm"));
               args(var10, arr(var28, "game"));
            }
         }

         if (!var11.isEmpty()) {
            var10.addAll(0, Arrays.asList(var11.split(" +")));
         }

         Path var25 = this.root.resolve("assets");
         String var26 = var7.has("assetIndex") ? var7.getAsJsonObject("assetIndex").get("id").getAsString() : str(var7, "assets", "legacy");
         required(var25.resolve("indexes").resolve(var26 + ".json"));
         ArrayList var29 = new ArrayList();

         for (JsonObject var33 : var8.values()) {
            JsonObject var35 = var33.getAsJsonObject("downloads");
            String var18 = var33.get("name").getAsString();
            if (var35 == null || var35.has("artifact")) {
               String var19 = var35 == null ? maven(var18) : str(var35.getAsJsonObject("artifact"), "path", maven(var18));
               var29.add(required(this.libs.resolve(var19)).toString());
            }

            if (var33.has("natives") && var33.getAsJsonObject("natives").has(OS)) {
               String var38 = str(var33.getAsJsonObject("natives"), OS, "").replace("${arch}", System.getProperty("os.arch").contains("64") ? "64" : "32");
               String var20 = maven(var18 + ":" + var38);
               if (var35 != null && var35.has("classifiers")) {
                  var20 = str(var35.getAsJsonObject("classifiers").getAsJsonObject(var38), "path", var20);
               }

               extract(this.libs.resolve(var20), var4, var33);
            }
         }

         String var32 = str(var7, "jar", str(var6, "id", var1));
         var29.add(required(this.versions.resolve(var32).resolve(var32 + ".jar")).toString());
         JsonObject var34 = var7.getAsJsonObject("javaVersion");
         ArrayList<String> var36 = new ArrayList<>();
         var36.add(
            this.java(var34 == null ? "jre-legacy" : str(var34, "component", "jre-legacy"), var34 == null ? 8 : var34.get("majorVersion").getAsInt())
               .toString()
         );
         var36.add("-Xmx" + var3 + "G");
         if (!var9.contains("-cp") && !var9.contains("-classpath")) {
            var9.add("-Djava.library.path=${natives_directory}");
            var9.add("-cp");
            var9.add("${classpath}");
            if (!WIN) {
               var9.add("-XstartOnFirstThread");
            }
         }

         var36.addAll(var9);
         var36.add(var7.get("mainClass").getAsString());
         var36.addAll(var10);
         HashMap<String,String> var37 = new HashMap<>();
         String var39 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + var2).getBytes(StandardCharsets.UTF_8)).toString().replace("-", "");
         String[][] var40 = new String[][]{
            {"classpath", String.join(File.pathSeparator, var29)},
            {"classpath_separator", File.pathSeparator},
            {"library_directory", this.libs.toString()},
            {"natives_directory", var4.toString()},
            {"auth_player_name", var2},
            {"auth_uuid", var39},
            {"auth_access_token", "0"},
            {"auth_session", "0"},
            {"assets_index_name", var26},
            {"assets_root", var25.toString()},
            {"game_assets", var25.resolve("virtual/legacy").toString()},
            {"game_directory", this.root.toString()},
            {"version_name", var1},
            {"version_type", str(var7, "type", "release")},
            {"launcher_name", "CinarCraft"},
            {"launcher_version", "1"},
            {"user_type", "legacy"},
            {"user_properties", "{}"},
            {"clientid", ""},
            {"auth_xuid", ""},
            {"primary_jar", (String)var29.get(var29.size() - 1)}
         };

         for (String[] var24 : var40) {
            var37.put(var24[0], var24[1]);
         }

         for (int var41 = 0; var41 < var36.size(); var41++) {
            String var43 = (String)var36.get(var41);

            for (Entry var47 : var37.entrySet()) {
               var43 = var43.replace("${" + (String)var47.getKey() + "}", (CharSequence)var47.getValue());
            }

            if (var43.contains("${")) {
               throw new IOException("Desteklenmeyen sürüm parametresi: " + var43);
            }

            var36.set(var41, var43);
         }

         if (WIN && var34 != null && var34.get("majorVersion").getAsInt() >= 9) {
            Path var42 = var4.resolve("game.args");
            ArrayList var44 = new ArrayList();

            for (String var48 : var36.subList(1, var36.size())) {
               var44.add("\"" + var48.replace("\\", "\\\\").replace("\"", "\\\"") + "\"");
            }

            Files.write(var42, var44, Charset.defaultCharset());
            return new ProcessBuilder((String)var36.get(0), "@" + var42).directory(this.root.toFile());
         } else {
            return new ProcessBuilder(var36).directory(this.root.toFile());
         }
      }
   }
}
