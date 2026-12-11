// Recovered from the final 1.2.1 binary with Vineflower 1.10.1.
// Generic type annotations restored for Java 17 compilation; original source unavailable.
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.swing.JOptionPane;

public class PackStart {
   static String hash(Path var0) throws Exception {
      MessageDigest var1 = MessageDigest.getInstance("SHA-256");

      try (DigestInputStream var2 = new DigestInputStream(Files.newInputStream(var0), var1)) {
         var2.transferTo(OutputStream.nullOutputStream());
      }

      return HexFormat.of().formatHex(var1.digest());
   }

   static String modId(Path var0) {
      try {
         String var4;
         try (ZipFile var1 = new ZipFile(var0.toFile())) {
            ZipEntry var2 = var1.getEntry("fabric.mod.json");
            if (var2 == null) {
               return "";
            }

            try (InputStreamReader var3 = new InputStreamReader(var1.getInputStream(var2), StandardCharsets.UTF_8)) {
               var4 = JsonParser.parseReader(var3).getAsJsonObject().get("id").getAsString();
            }
         }

         return var4;
      } catch (Exception var10) {
         return "";
      }
   }

   static void install(Path var0) throws Exception {
      Path var1 = var0.resolve("cinarcraft-paket");
      Files.createDirectories(var1);

      try (
         FileChannel var2 = FileChannel.open(var1.resolve("install.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
         FileLock var3 = var2.lock();
      ) {
         InputStreamReader var5 = new InputStreamReader(PackStart.class.getResourceAsStream("/content.json"));

         PackStart.Entry[] var4;
         try {
            var4 = new Gson().fromJson(var5, PackStart.Entry[].class);
         } catch (Throwable var38) {
            try {
               var5.close();
            } catch (Throwable var37) {
               var38.addSuppressed(var37);
            }

            throw var38;
         }

         var5.close();
         Path var45 = var1.resolve(var4[0].sha + "-" + Arrays.hashCode((Object[])var4) + ".ok");
         if (Files.exists(var45)) {
            return;
         }

         Path var6 = Files.createTempDirectory(var1, "stage-");
         Path var7 = var1.resolve("yedek-" + UUID.randomUUID());
         ArrayList<Path> var8 = new ArrayList<>();
         LinkedHashMap<Path,Path> var9 = new LinkedHashMap<>();

         try {
            HashMap var10 = new HashMap();

            for (PackStart.Entry var14 : var4) {
               Path var15 = var0.resolve(var14.path);
               if (!var14.id.isEmpty()) {
                  var10.put(var14.id, var15);
               }

               if (!Files.isRegularFile(var15) || !hash(var15).equals(var14.sha)) {
                  Path var16 = var6.resolve(var14.path);
                  Files.createDirectories(var16.getParent());

                  try (InputStream var17 = PackStart.class.getResourceAsStream("/payload/" + var14.path)) {
                     Files.copy(var17, var16);
                  }

                  if (!hash(var16).equals(var14.sha)) {
                     throw new IOException("Paket doğrulanamadı: " + var14.path);
                  }
               }
            }

            Files.createDirectories(var0.resolve("mods"));

            try (DirectoryStream<Path> var48 = Files.newDirectoryStream(var0.resolve("mods"), "*.jar")) {
               for (Path var54 : var48) {
                  Path var56 = (Path)var10.get(modId(var54));
                  if (var56 != null && !var56.equals(var54)) {
                     backup(var54, var0, var7, var9);
                  }
               }
            }

            for (PackStart.Entry var57 : var4) {
               Path var58 = var6.resolve(var57.path);
               if (Files.exists(var58)) {
                  Path var59 = var0.resolve(var57.path);
                  Files.createDirectories(var59.getParent());
                  if (Files.exists(var59)) {
                     backup(var59, var0, var7, var9);
                  }

                  Files.move(var58, var59);
                  var8.add(var59);
               }
            }

            Files.createFile(var45);
         } catch (Exception var41) {
            for (Path var12 : var8) {
               Files.deleteIfExists(var12);
            }

            for (Map.Entry var50 : var9.entrySet()) {
               Files.move((Path)var50.getValue(), (Path)var50.getKey());
            }

            throw var41;
         } finally {
            CinarCraft.cleanup(var6);
         }
      }
   }

   static void backup(Path var0, Path var1, Path var2, Map<Path, Path> var3) throws IOException {
      Path var4 = var2.resolve(var1.relativize(var0));
      Files.createDirectories(var4.getParent());
      Files.move(var0, var4);
      var3.put(var0, var4);
   }

   public static void main(String[] var0) throws Exception {
      try {
         install(CinarCraft.root);
      } catch (Exception var2) {
         if (!GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(null, "Paket kurulamadı: " + var2.getMessage());
         }

         throw var2;
      }

      if (var0.length <= 0 || !var0[0].equals("--install-only")) {
         CinarCraft.main(var0);
      }
   }

   static record Entry(String path, String sha, String id) {
   }
}
