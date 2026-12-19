// Recovered from the final 1.2.1 binary with Vineflower 1.10.1.
// Generic type annotations restored for Java 17 compilation; original source unavailable.
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class Kesfet {
   static final String CF = "https://api.curseforge.com/v1";
   static final int MINECRAFT = 432;
   static final int SINIF_MOD = 6;
   static final int SINIF_PAKET = 4471;
   static final int SINIF_KAYNAK = 12;
   static final int SINIF_SHADER = 6552;
   static final Map<String, Integer> YUKLEYICI = Map.of("forge", 1, "fabric", 4, "quilt", 5, "neoforge", 6);
   static final HttpClient http = HttpClient.newBuilder().followRedirects(Redirect.NORMAL).connectTimeout(Duration.ofSeconds(20L)).build();
   static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   static final ExecutorService arka = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "kesfet");
      var1.setDaemon(true);
      return var1;
   });
   static String key;
   static volatile String gorev = "";
   static volatile String adim = "";
   static volatile String hata = "";
   static volatile String bitti = "";
   static final AtomicInteger yapilan = new AtomicInteger();
   static final AtomicInteger toplam = new AtomicInteger();
   static volatile boolean calisiyor;
   static final List<String> GUVENLI = List.of(
      "forgecdn.net", "curseforge.com", "mojang.com", "minecraft.net", "fabricmc.net", "neoforged.net", "minecraftforge.net", "quiltmc.org"
   );
   static final String CINAR_MC = "26.3";
   static final String CINAR_FABRIC = "0.20.1";

   public static Object api(String var0, JsonObject var1) throws Exception {
      if (var0 != null && var0.startsWith("kesfet")) {
         try {
            switch (var0) {
               case "kesfet-ara":
                  return ara(var1);
               case "kesfet-surumler":
                  return surumler();
               case "kesfet-profiller":
                  return profilListesi();
               case "kesfet-ilerleme":
                  return ilerleme();
               case "kesfet-kur":
                  return baslat("Kuruluyor", () -> kur(var1));
               case "kesfet-olustur":
                  return baslat("Profil oluşturuluyor", () -> olustur(var1));
               case "kesfet-ice-aktar":
                  return iceAktar();
               case "kesfet-oyna":
                  return oyna(var1);
               case "kesfet-sil":
                  return profilSil(var1);
               case "kesfet-klasor":
                  return klasorAc(var1);
               case "kesfet-renk":
                  String var6 = s(var1, "renk").toLowerCase(Locale.ROOT);
                  if (!var6.matches("#[0-9a-f]{6}")) {
                     throw new IOException("Geçersiz renk.");
                  }

                  CinarCraft.save("renk", var6);
                  return tamam("Renk kaydedildi.");
               case "kesfet-hazirla":
                  return hazirla();
               case "kesfet-ayar":
                  Map var4 = tamam("");
                  var4.put("renk", CinarCraft.setting("renk", "#f0c330"));
                  return var4;
               default:
                  throw new IOException("Bilinmeyen işlem.");
            }
         } catch (IOException var5) {
            return hataYanit(var5.getMessage());
         }
      } else {
         return CinarCraft.api(var0, var1);
      }
   }

   static Object baslat(String var0, Kesfet.Is var1) throws IOException {
      if (calisiyor) {
         throw new IOException("Şu an başka bir kurulum sürüyor.");
      } else if (oyunAcik()) {
         throw new IOException("Oyun açıkken kurulum yapılamaz.");
      } else {
         calisiyor = true;
         gorev = var0;
         adim = "Hazırlanıyor";
         hata = "";
         bitti = "";
         yapilan.set(0);
         toplam.set(0);
         arka.submit(() -> {
            try {
               bitti = var1.calis();
            } catch (Throwable var5) {
               hata = var5.getMessage() == null ? var5.toString() : var5.getMessage();
               var5.printStackTrace();
            } finally {
               calisiyor = false;
            }
         });
         return tamam("");
      }
   }

   static Map<String, Object> ilerleme() {
      Map var0 = tamam("");
      var0.put("calisiyor", calisiyor);
      var0.put("gorev", gorev);
      var0.put("adim", adim);
      var0.put("yapilan", yapilan.get());
      var0.put("toplam", toplam.get());
      var0.put("hata", hata);
      var0.put("bitti", bitti);
      return var0;
   }

   static boolean oyunAcik() {
      return CinarCraft.running != null && CinarCraft.running.isAlive();
   }

   static Path root() {
      return CinarCraft.root;
   }

   static Map<String, Object> tamam(String var0) {
      HashMap var1 = new HashMap();
      var1.put("ok", true);
      var1.put("mesaj", var0);
      return var1;
   }

   static Map<String, Object> hataYanit(String var0) {
      HashMap var1 = new HashMap();
      var1.put("ok", false);
      var1.put("mesaj", var0);
      return var1;
   }

   static String enc(String var0) {
      return URLEncoder.encode(var0, StandardCharsets.UTF_8);
   }

   static String s(JsonObject var0, String var1) {
      return var0 != null && var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : "";
   }

   static String key() throws IOException {
      if (key == null) {
         try (InputStream var0 = Kesfet.class.getResourceAsStream("/kesfet.key")) {
            if (var0 == null) {
               throw new IOException("Mod keşfi anahtarı bulunamadı.");
            }

            key = new String(var0.readAllBytes(), StandardCharsets.UTF_8).trim();
         }
      }

      return key;
   }

   static String metin(String var0, boolean var1, String var2) throws IOException {
      Builder var3 = HttpRequest.newBuilder(URI.create(var0))
         .timeout(Duration.ofSeconds(40L))
         .header("Accept", "application/json")
         .header("User-Agent", "CinarCraft/1.1");
      if (var1) {
         var3.header("x-api-key", key());
      }

      if (var2 != null) {
         var3.header("Content-Type", "application/json").POST(BodyPublishers.ofString(var2));
      }

      int var4 = 0;

      while (true) {
         try {
            HttpResponse var5 = http.send(var3.build(), BodyHandlers.ofString());
            if (var5.statusCode() == 200) {
               return (String)var5.body();
            }

            if (var5.statusCode() == 403 && var1) {
               throw new IOException("Mod sunucusu anahtarı reddetti.");
            }

            if (var4 >= 2 || var5.statusCode() == 404) {
               throw new IOException("Sunucu yanıt vermedi (" + var5.statusCode() + "): " + URI.create(var0).getHost());
            }
         } catch (InterruptedException var7) {
            throw new IOException("İstek yarıda kesildi.");
         } catch (IOException var8) {
            String var6 = var8.getMessage() == null ? "" : var8.getMessage();
            if (var6.startsWith("Sunucu") || var6.startsWith("Mod")) {
               throw var8;
            }

            if (var4 >= 2) {
               throw new IOException("İnternete bağlanılamadı (" + URI.create(var0).getHost() + ").");
            }
         }

         var4++;
      }
   }

   static JsonObject json(String var0) throws IOException {
      return JsonParser.parseString(metin(var0, var0.startsWith("https://api.curseforge.com/v1"), null)).getAsJsonObject();
   }

   static JsonObject cfPost(String var0, Object var1) throws IOException {
      return JsonParser.parseString(metin("https://api.curseforge.com/v1" + var0, true, new Gson().toJson(var1))).getAsJsonObject();
   }

   static void indir(String var0, Path var1, String var2) throws IOException {
      if (Files.exists(var1)) {
         if (var2 != null && !var2.isEmpty()) {
            try {
               if (var2.equalsIgnoreCase(sha1(var1))) {
                  return;
               }
            } catch (Exception var15) {
            }
         } else if (Files.size(var1) > 0L) {
            return;
         }
      }

      URI var3 = adres(var0);
      String var4 = var3.getHost() == null ? "" : var3.getHost();
      if ("https".equals(var3.getScheme()) && !GUVENLI.stream().noneMatch(var4::endsWith)) {
         Files.createDirectories(var1.getParent());
         Path var5 = var1.resolveSibling(var1.getFileName() + ".indir");
         IOException var6 = null;

         for (int var7 = 0; var7 < 3; var7++) {
            try {
               HttpResponse var8 = http.send(
                  HttpRequest.newBuilder(var3).timeout(Duration.ofMinutes(10L)).header("User-Agent", "CinarCraft/1.1").GET().build(), BodyHandlers.ofFile(var5)
               );
               if (var8.statusCode() != 200) {
                  throw new IOException("İndirilemedi (" + var8.statusCode() + "): " + var1.getFileName());
               }

               if (var2 != null && !var2.isEmpty() && !var2.equalsIgnoreCase(sha1(var5))) {
                  throw new IOException("Bozuk dosya: " + var1.getFileName());
               }

               Files.move(var5, var1, StandardCopyOption.REPLACE_EXISTING);
               return;
            } catch (InterruptedException var16) {
               throw new IOException("İndirme yarıda kesildi.");
            } catch (IOException var17) {
               var6 = var17;
            } catch (Exception var18) {
               var6 = new IOException("İndirilemedi: " + var1.getFileName());
            } finally {
               Files.deleteIfExists(var5);
            }
         }

         throw var6;
      } else {
         throw new IOException("Güvenilmeyen indirme adresi: " + var4);
      }
   }

   static URI adres(String var0) throws IOException {
      int var1 = var0.indexOf("://");
      if (var1 < 0) {
         throw new IOException("Geçersiz adres.");
      } else {
         int var2 = var0.indexOf(47, var1 + 3);
         if (var2 < 0) {
            return URI.create(var0);
         } else {
            String var3 = var0.substring(0, var2);
            String var4 = var0.substring(var2);
            String var5 = "";
            int var6 = var4.indexOf(63);
            if (var6 >= 0) {
               var5 = var4.substring(var6);
               var4 = var4.substring(0, var6);
            }

            StringBuilder var7 = new StringBuilder();

            for (byte var11 : var4.getBytes(StandardCharsets.UTF_8)) {
               int var12 = var11 & 255;
               boolean var13 = var12 >= 97 && var12 <= 122 || var12 >= 65 && var12 <= 90 || var12 >= 48 && var12 <= 57 || "-._~/%".indexOf(var12) >= 0;
               if (var12 == 37) {
                  var13 = true;
               }

               var7.append(var13 ? String.valueOf((char)var12) : String.format("%%%02X", var12));
            }

            try {
               return URI.create(var3 + var7 + var5);
            } catch (IllegalArgumentException var14) {
               throw new IOException("Geçersiz indirme adresi.");
            }
         }
      }
   }

   static void topluIndir(List<String[]> var0) throws IOException {
      toplam.set(var0.size());
      yapilan.set(0);
      ExecutorService var1 = Executors.newFixedThreadPool(8);

      try {
         ArrayList<Future<?>> var2 = new ArrayList<>();

         for (String[] var4 : var0) {
            var2.add(var1.submit(() -> {
               indir(var4[0], Path.of(var4[1]), var4[2]);
               yapilan.incrementAndGet();
               return null;
            }));
         }

         for (Future var16 : var2) {
            try {
               var16.get();
            } catch (ExecutionException var12) {
               throw var12.getCause() instanceof IOException var6 ? var6 : new IOException(var12.getCause().toString());
            } catch (InterruptedException var13) {
               throw new IOException("İndirme yarıda kesildi.");
            }
         }
      } finally {
         var1.shutdownNow();
      }
   }

   static String sha1(Path var0) throws Exception {
      MessageDigest var1 = MessageDigest.getInstance("SHA-1");

      try (InputStream var2 = Files.newInputStream(var0)) {
         byte[] var3 = new byte[65536];

         int var4;
         while ((var4 = var2.read(var3)) > 0) {
            var1.update(var3, 0, var4);
         }
      }

      StringBuilder var9 = new StringBuilder();

      for (byte var6 : var1.digest()) {
         var9.append(String.format("%02x", var6));
      }

      return var9.toString();
   }

   static String guvenliAd(String var0) throws IOException {
      if (var0 != null && !var0.isEmpty() && !var0.startsWith(".") && var0.matches("[^/\\\\:]+")) {
         return var0;
      } else {
         throw new IOException("Geçersiz dosya adı.");
      }
   }

   static Path profilDosyasi() {
      return root().resolve("cinarcraft-profiller.json");
   }

   static Path profilKlasoru(String var0) {
      return root().resolve("cinarcraft-profiller").resolve(var0);
   }

   static synchronized JsonArray profiller() {
      try {
         return JsonParser.parseString(Files.readString(profilDosyasi())).getAsJsonArray();
      } catch (Exception var1) {
         return new JsonArray();
      }
   }

   static synchronized void profilKaydet(JsonArray var0) throws IOException {
      Path var1 = Files.createTempFile(root(), ".profil-", ".tmp");
      Files.writeString(var1, gson.toJson((JsonElement)var0));
      Files.move(var1, profilDosyasi(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
   }

   static JsonObject profil(String var0) {
      for (JsonElement var2 : profiller()) {
         if (s(var2.getAsJsonObject(), "id").equals(var0)) {
            return var2.getAsJsonObject();
         }
      }

      return null;
   }

   static synchronized void profilEkle(JsonObject var0) throws IOException {
      JsonArray var1 = new JsonArray();

      for (JsonElement var3 : profiller()) {
         if (!s(var3.getAsJsonObject(), "id").equals(s(var0, "id"))) {
            var1.add(var3);
         }
      }

      var1.add(var0);
      profilKaydet(var1);
   }

   static synchronized String yeniId(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
      if (var1.isEmpty()) {
         var1 = "profil";
      }

      if (var1.length() > 40) {
         var1 = var1.substring(0, 40);
      }

      String var2 = var1;
      int var3 = 2;

      while (var2.equals("modlu") || var2.equals("modsuz") || profil(var2) != null || Files.exists(profilKlasoru(var2))) {
         var2 = var1 + "-" + var3++;
      }

      return var2;
   }

   static Object profilListesi() {
      Map var0 = tamam("");
      ArrayList var1 = new ArrayList();
      String var2 = CinarCraft.setting("modlu", "");
      if (!var2.isEmpty()) {
         LinkedHashMap var3 = new LinkedHashMap();
         var3.put("id", "modlu");
         var3.put("ad", "ÇınarCraft");
         var3.put("mc", mcSurumu(var2));
         var3.put("yukleyici", yukleyiciOf(var2));
         var3.put("ana", true);
         var3.put("hazir", true);
         var1.add(var3);
      }

      for (JsonElement var4 : profiller()) {
         JsonObject var5 = var4.getAsJsonObject();
         LinkedHashMap var6 = new LinkedHashMap();

         for (String var8 : List.of("id", "ad", "mc", "yukleyici", "surum", "resim")) {
            var6.put(var8, s(var5, var8));
         }

         var6.put("hazir", s(var5, "durum").equals("hazir"));
         var1.add(var6);
      }

      var0.put("profiller", var1);
      return var0;
   }

   static String yukleyiciOf(String var0) {
      return var0.contains("neoforge")
         ? "neoforge"
         : (var0.contains("fabric") ? "fabric" : (var0.contains("quilt") ? "quilt" : (var0.contains("forge") ? "forge" : "")));
   }

   static String mcSurumu(String var0) {
      int var1 = var0.lastIndexOf(45);
      return var1 >= 0 ? var0.substring(var1 + 1) : var0;
   }

   static Object profilSil(JsonObject var0) throws IOException {
      if (!oyunAcik() && !calisiyor) {
         String var1 = s(var0, "id");
         if (profil(var1) == null) {
            throw new IOException("Profil bulunamadı.");
         } else {
            JsonArray var2 = new JsonArray();

            for (JsonElement var4 : profiller()) {
               if (!s(var4.getAsJsonObject(), "id").equals(var1)) {
                  var2.add(var4);
               }
            }

            profilKaydet(var2);
            Path var5 = profilKlasoru(var1);
            if (Files.exists(var5)) {
               Path var6 = root().resolve("cinarcraft-silinen").resolve(var1 + "-" + System.currentTimeMillis());
               Files.createDirectories(var6.getParent());
               Files.move(var5, var6);
            }

            return tamam("Paket kaldırıldı. Dünyaların 'cinarcraft-silinen' klasöründe duruyor.");
         }
      } else {
         throw new IOException("Şu an silinemez, oyun ya da kurulum açık.");
      }
   }

   static Object klasorAc(JsonObject var0) throws IOException {
      String var1 = s(var0, "id");
      Path var2;
      if (!var1.equals("modlu") && !var1.isEmpty()) {
         if (profil(var1) == null) {
            throw new IOException("Profil bulunamadı.");
         }

         var2 = profilKlasoru(var1);
      } else {
         var2 = root();
      }

      Files.createDirectories(var2);
      new ProcessBuilder(Game.WIN ? "explorer.exe" : "/usr/bin/open", var2.toString()).start();
      return tamam("");
   }

   static Object ara(JsonObject var0) throws IOException {
      String var1 = s(var0, "q").trim();
      String var2 = s(var0, "tur");
      String var3 = s(var0, "surum");
      String var4 = s(var0, "yukleyici");
      int var5 = var2.equals("paket") ? 4471 : 6;
      int var6 = var0.has("sayfa") ? Math.max(0, var0.get("sayfa").getAsInt()) : 0;
      int var7 = var0.has("sira") ? var0.get("sira").getAsInt() : (var1.isEmpty() ? 2 : 1);
      StringBuilder var8 = new StringBuilder(
         "https://api.curseforge.com/v1/mods/search?gameId=432&classId=" + var5 + "&pageSize=20&index=" + var6 * 20 + "&sortOrder=desc&sortField=" + var7
      );
      if (!var3.isEmpty()) {
         var8.append("&gameVersion=").append(enc(var3));
      }

      if (YUKLEYICI.containsKey(var4)) {
         var8.append("&modLoaderType=").append(YUKLEYICI.get(var4));
      }

      if (!var1.isEmpty()) {
         var8.append("&searchFilter=").append(enc(var1));
      }

      JsonObject var9 = json(var8.toString());
      ArrayList var10 = new ArrayList();

      for (JsonElement var12 : var9.getAsJsonArray("data")) {
         JsonObject var13 = var12.getAsJsonObject();
         LinkedHashMap var14 = new LinkedHashMap();
         var14.put("id", var13.get("id").getAsString());
         var14.put("ad", s(var13, "name"));
         var14.put("ozet", s(var13, "summary"));
         var14.put("indirme", var13.has("downloadCount") ? var13.get("downloadCount").getAsLong() : 0L);
         var14.put("tarih", s(var13, "dateReleased"));
         JsonArray var15 = var13.has("authors") ? var13.getAsJsonArray("authors") : new JsonArray();
         var14.put("yazar", var15.size() > 0 ? s(var15.get(0).getAsJsonObject(), "name") : "");
         var14.put("resim", var13.has("logo") && var13.get("logo").isJsonObject() ? s(var13.getAsJsonObject("logo"), "thumbnailUrl") : "");
         String var16 = "";
         String var17 = "";
         long var18 = 0L;
         if (var13.has("latestFilesIndexes")) {
            for (JsonElement var21 : var13.getAsJsonArray("latestFilesIndexes")) {
               JsonObject var22 = var21.getAsJsonObject();
               if (var16.isEmpty() || mcKarsilastir(s(var22, "gameVersion"), var16) > 0) {
                  var16 = s(var22, "gameVersion");
                  int var23 = var22.has("modLoader") && !var22.get("modLoader").isJsonNull() ? var22.get("modLoader").getAsInt() : 0;

                  for (Entry var25 : YUKLEYICI.entrySet()) {
                     if ((Integer)var25.getValue() == var23) {
                        var17 = (String)var25.getKey();
                     }
                  }
               }
            }
         }

         if (var13.has("latestFiles")) {
            for (JsonElement var30 : var13.getAsJsonArray("latestFiles")) {
               var18 = Math.max(var18, var30.getAsJsonObject().has("fileLength") ? var30.getAsJsonObject().get("fileLength").getAsLong() : 0L);
            }
         }

         var14.put("mc", var16);
         var14.put("yukleyici", var17);
         var14.put("boyut", var18);
         JsonArray var29 = var13.has("categories") ? var13.getAsJsonArray("categories") : new JsonArray();
         ArrayList var31 = new ArrayList();

         for (int var32 = 0; var32 < Math.min(2, var29.size()); var32++) {
            var31.add(s(var29.get(var32).getAsJsonObject(), "name"));
         }

         var14.put("kategoriler", var31);
         var10.add(var14);
      }

      Map var26 = tamam("");
      var26.put("sonuclar", var10);
      JsonObject var27 = var9.getAsJsonObject("pagination");
      var26.put("toplam", var27 == null ? 0 : var27.get("totalCount").getAsInt());
      var26.put(
         "devam", var27 != null && var27.get("index").getAsInt() + var27.get("resultCount").getAsInt() < Math.min(10000, var27.get("totalCount").getAsInt())
      );
      return var26;
   }

   static int mcKarsilastir(String var0, String var1) {
      String[] var2 = var0.split("[.\\-]");
      String[] var3 = var1.split("[.\\-]");

      for (int var4 = 0; var4 < Math.max(var2.length, var3.length); var4++) {
         int var5 = var4 < var2.length && var2[var4].matches("\\d+") ? Integer.parseInt(var2[var4]) : -1;
         int var6 = var4 < var3.length && var3[var4].matches("\\d+") ? Integer.parseInt(var3[var4]) : -1;
         if (var5 != var6) {
            return Integer.compare(var5, var6);
         }
      }

      return 0;
   }

   static Object surumler() throws IOException {
      JsonObject var0 = json("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
      ArrayList var1 = new ArrayList();

      for (JsonElement var3 : var0.getAsJsonArray("versions")) {
         if (s(var3.getAsJsonObject(), "type").equals("release")) {
            var1.add(s(var3.getAsJsonObject(), "id"));
         }
      }

      Map var4 = tamam("");
      var4.put("surumler", var1);
      return var4;
   }

   static JsonObject vanillaKur(String var0) throws Exception {
      adim = "Minecraft " + var0 + " indiriliyor";
      Path var1 = root().resolve("versions").resolve(guvenliAd(var0));
      Path var2 = var1.resolve(var0 + ".json");
      JsonObject var3;
      if (Files.exists(var2) && Files.exists(var1.resolve(var0 + ".jar"))) {
         var3 = Game.read(var2);
      } else {
         JsonObject var4 = json("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
         String var5 = null;

         for (JsonElement var7 : var4.getAsJsonArray("versions")) {
            if (s(var7.getAsJsonObject(), "id").equals(var0)) {
               var5 = s(var7.getAsJsonObject(), "url");
            }
         }

         if (var5 == null) {
            throw new IOException("Minecraft " + var0 + " bulunamadı.");
         }

         String var8 = metin(var5, false, null);
         var3 = JsonParser.parseString(var8).getAsJsonObject();
         Files.createDirectories(var1);
         JsonObject var9 = var3.getAsJsonObject("downloads").getAsJsonObject("client");
         indir(s(var9, "url"), var1.resolve(var0 + ".jar"), s(var9, "sha1"));
         Files.writeString(var2, var8);
      }

      kutuphaneler(var3);
      varliklar(var3);
      javaKur(var3);
      return var3;
   }

   static void kutuphaneler(JsonObject var0) throws IOException {
      adim = "Kütüphaneler indiriliyor";
      Path var1 = root().resolve("libraries");
      ArrayList var2 = new ArrayList();
      HashSet var3 = new HashSet();

      for (JsonElement var5 : Game.arr(var0, "libraries")) {
         JsonObject var6 = var5.getAsJsonObject();
         if (Game.allowed(var6)) {
            JsonObject var7 = var6.has("downloads") ? var6.getAsJsonObject("downloads") : null;
            if (var7 != null && var7.has("artifact")) {
               JsonObject var10 = var7.getAsJsonObject("artifact");
               String var12 = s(var10, "path").isEmpty() ? Game.maven(s(var6, "name")) : s(var10, "path");
               if (!s(var10, "url").isEmpty() && var3.add(var12)) {
                  var2.add(new String[]{s(var10, "url"), var1.resolve(var12).toString(), s(var10, "sha1")});
               }
            } else if (var7 == null && var6.has("url")) {
               String var8 = Game.maven(s(var6, "name"));
               String var9 = s(var6, "url");
               if (!var9.endsWith("/")) {
                  var9 = var9 + "/";
               }

               if (var3.add(var8)) {
                  var2.add(new String[]{var9 + var8, var1.resolve(var8).toString(), s(var6, "sha1")});
               }
            }

            if (var7 != null && var7.has("classifiers") && var6.has("natives")) {
               String var11 = s(var6.getAsJsonObject("natives"), Game.WIN ? "windows" : "osx").replace("${arch}", "64");
               if (!var11.isEmpty() && var7.getAsJsonObject("classifiers").has(var11)) {
                  JsonObject var13 = var7.getAsJsonObject("classifiers").getAsJsonObject(var11);
                  if (var3.add(s(var13, "path"))) {
                     var2.add(new String[]{s(var13, "url"), var1.resolve(s(var13, "path")).toString(), s(var13, "sha1")});
                  }
               }
            }
         }
      }

      topluIndir(var2);
   }

   static void varliklar(JsonObject var0) throws IOException {
      adim = "Oyun dosyaları (ses, doku) indiriliyor";
      JsonObject var1 = var0.getAsJsonObject("assetIndex");
      Path var2 = root().resolve("assets/indexes").resolve(s(var1, "id") + ".json");
      indir(s(var1, "url"), var2, s(var1, "sha1"));
      JsonObject var3 = JsonParser.parseString(Files.readString(var2)).getAsJsonObject().getAsJsonObject("objects");
      ArrayList var4 = new ArrayList();
      HashSet var5 = new HashSet();
      Path var6 = root().resolve("assets/objects");

      for (Entry var8 : var3.entrySet()) {
         String var9 = s(((JsonElement)var8.getValue()).getAsJsonObject(), "hash");
         if (var5.add(var9)) {
            Path var10 = var6.resolve(var9.substring(0, 2)).resolve(var9);
            if (!Files.exists(var10)) {
               var4.add(new String[]{"https://resources.download.minecraft.net/" + var9.substring(0, 2) + "/" + var9, var10.toString(), var9});
            }
         }
      }

      topluIndir(var4);
   }

   static Path javaKur(JsonObject var0) throws Exception {
      JsonObject var1 = var0.has("javaVersion") ? var0.getAsJsonObject("javaVersion") : null;
      String var2 = var1 == null ? "jre-legacy" : s(var1, "component");
      int var3 = var1 == null ? 8 : var1.get("majorVersion").getAsInt();

      try {
         return CinarCraft.game.java(var2, var3);
      } catch (Exception var22) {
         adim = "Java " + var3 + " indiriliyor";
         boolean var4 = System.getProperty("os.arch").contains("aarch64");
         String var5 = Game.WIN ? (var4 ? "windows-arm64" : "windows-x64") : (var4 ? "mac-os-arm64" : "mac-os");
         JsonObject var6 = json("https://launchermeta.mojang.com/v1/products/java-runtime/2ec0cc96c44e5a76b9c8b7c39df7210883d12871/all.json");
         JsonArray var7 = var6.getAsJsonObject(var5).has(var2) ? var6.getAsJsonObject(var5).getAsJsonArray(var2) : new JsonArray();
         String var8 = Game.WIN ? "windows-x64" : "mac-os";
         if (var7.isEmpty() && !var5.equals(var8) && var6.getAsJsonObject(var8).has(var2)) {
            var5 = var8;
            var7 = var6.getAsJsonObject(var8).getAsJsonArray(var2);
         }

         if (var7.isEmpty()) {
            throw new IOException("Java " + var3 + " bu Mac için bulunamadı.");
         } else {
            JsonObject var9 = json(s(var7.get(0).getAsJsonObject().getAsJsonObject("manifest"), "url")).getAsJsonObject("files");
            Path var10 = root().resolve("runtime").resolve(var2).resolve(var5).resolve(var2);
            ArrayList var11 = new ArrayList();
            ArrayList<String[]> var12 = new ArrayList<>();
            ArrayList<Path> var13 = new ArrayList<>();

            for (Entry var15 : var9.entrySet()) {
               JsonObject var16 = ((JsonElement)var15.getValue()).getAsJsonObject();
               Path var17 = var10.resolve((String)var15.getKey()).normalize();
               if (var17.startsWith(var10)) {
                  String var18 = s(var16, "type");
                  switch (var18) {
                     case "directory":
                        Files.createDirectories(var17);
                        break;
                     case "link":
                        var12.add(new String[]{var17.toString(), s(var16, "target")});
                        break;
                     case "file":
                        JsonObject var20 = var16.getAsJsonObject("downloads").getAsJsonObject("raw");
                        var11.add(new String[]{s(var20, "url"), var17.toString(), s(var20, "sha1")});
                        if (var16.has("executable") && var16.get("executable").getAsBoolean()) {
                           var13.add(var17);
                        }
                  }
               }
            }

            topluIndir(var11);

            for (String[] var25 : var12) {
               Path var27 = Path.of(var25[0]);
               Files.createDirectories(var27.getParent());
               if (!Game.WIN && !Files.exists(var27, LinkOption.NOFOLLOW_LINKS)) {
                  Files.createSymbolicLink(var27, Path.of(var25[1]));
               }
            }

            if (!Game.WIN) {
               for (Path var26 : var13) {
                  HashSet var28 = new HashSet<>(Files.getPosixFilePermissions(var26));
                  var28.addAll(List.of(PosixFilePermission.OWNER_EXECUTE, PosixFilePermission.GROUP_EXECUTE, PosixFilePermission.OTHERS_EXECUTE));
                  Files.setPosixFilePermissions(var26, var28);
               }
            }

            if (!Game.WIN) {
               try {
                  new ProcessBuilder("/usr/bin/xattr", "-dr", "com.apple.quarantine", var10.toString()).start().waitFor();
               } catch (Exception var21) {
               }
            }

            return CinarCraft.game.java(var2, var3);
         }
      }
   }

   static String surumKur(String var0, String var1, String var2) throws Exception {
      JsonObject var3 = vanillaKur(var0);
      switch (var1) {
         case "":
         case "vanilla":
            return var0;
         case "fabric":
         case "quilt":
            boolean var19 = var1.equals("quilt");
            String var20 = var19 ? "https://meta.quiltmc.org/v3/versions/loader/" : "https://meta.fabricmc.net/v2/versions/loader/";
            if (var2.isEmpty()) {
               JsonArray var21 = JsonParser.parseString(metin(var20 + enc(var0), false, null)).getAsJsonArray();
               if (var21.isEmpty()) {
                  throw new IOException(var1 + " " + var0 + " için yok.");
               }

               var2 = s(var21.get(0).getAsJsonObject().getAsJsonObject("loader"), "version");
            }

            adim = (var19 ? "Quilt " : "Fabric ") + var2 + " kuruluyor";
            String var22 = metin(var20 + enc(var0) + "/" + enc(var2) + "/profile/json", false, null);
            JsonObject var23 = JsonParser.parseString(var22).getAsJsonObject();
            String var24 = guvenliAd(s(var23, "id"));
            Path var25 = root().resolve("versions").resolve(var24);
            Files.createDirectories(var25);
            Files.writeString(var25.resolve(var24 + ".json"), var22);
            kutuphaneler(var23);
            return var24;
         case "neoforge":
         case "forge":
            boolean var6 = var1.equals("neoforge");
            if (var2.isEmpty()) {
               var2 = var6 ? neoforgeSurumu(var0) : forgeSurumu(var0);
            }

            if (!var2.matches("[0-9A-Za-z.\\-+]+")) {
               throw new IOException("Geçersiz yükleyici sürümü.");
            } else {
               String var7 = var6 ? "neoforge-" + var2 : var0 + "-forge-" + var2;
               Path var8 = root().resolve("versions").resolve(var7).resolve(var7 + ".json");
               if (Files.exists(var8)) {
                  kutuphaneler(Game.read(var8));
                  return var7;
               } else {
                  adim = (var6 ? "NeoForge " : "Forge ") + var2 + " kuruluyor (birkaç dakika sürebilir)";
                  String var9 = var6
                     ? "https://maven.neoforged.net/releases/net/neoforged/neoforge/" + var2 + "/neoforge-" + var2 + "-installer.jar"
                     : "https://maven.minecraftforge.net/net/minecraftforge/forge/" + var0 + "-" + var2 + "/forge-" + var0 + "-" + var2 + "-installer.jar";
                  Path var10 = Files.createTempDirectory("cinar-yukleyici");

                  try {
                     Path var11 = var10.resolve("installer.jar");
                     indir(var9, var11, null);
                     Path var12 = root().resolve("launcher_profiles.json");
                     if (!Files.exists(var12)) {
                        Files.writeString(var12, "{\"profiles\":{}}");
                     }

                     Path var13 = javaKur(var3);
                     toplam.set(0);
                     Process var14 = new ProcessBuilder(
                           var13.toString(), "-Djava.awt.headless=true", "-jar", var11.toString(), "--installClient", root().toString()
                        )
                        .directory(var10.toFile())
                        .redirectErrorStream(true)
                        .redirectOutput(var10.resolve("log.txt").toFile())
                        .start();
                     if (!var14.waitFor(20L, TimeUnit.MINUTES)) {
                        var14.destroyForcibly();
                        throw new IOException("Yükleyici zaman aşımına uğradı.");
                     }

                     if (var14.exitValue() != 0 || !Files.exists(var8)) {
                        Path var15 = root().resolve("logs").resolve("cinarcraft-yukleyici.log");
                        Files.createDirectories(var15.getParent());
                        Files.copy(var10.resolve("log.txt"), var15, StandardCopyOption.REPLACE_EXISTING);
                        throw new IOException((var6 ? "NeoForge" : "Forge") + " kurulamadı. Ayrıntı: logs/cinarcraft-yukleyici.log");
                     }
                  } finally {
                     sil(var10);
                  }

                  kutuphaneler(Game.read(var8));
                  return var7;
               }
            }
         default:
            throw new IOException("Desteklenmeyen yükleyici: " + var1);
      }
   }

   static String neoforgeSurumu(String var0) throws IOException {
      String var1 = metin("https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml", false, null);
      String[] var2 = var0.split("\\.");
      String var3 = var0.startsWith("1.") ? var2[1] + "." + (var2.length > 2 ? var2[2] : "0") + "." : var0 + ".";
      String var4 = null;
      String var5 = null;
      Matcher var6 = Pattern.compile("<version>([^<]+)</version>").matcher(var1);

      while (var6.find()) {
         if (var6.group(1).startsWith(var3)) {
            var5 = var6.group(1);
            if (!var6.group(1).contains("beta")) {
               var4 = var6.group(1);
            }
         }
      }

      if (var5 == null) {
         throw new IOException("NeoForge " + var0 + " için yok.");
      } else {
         return var4 != null ? var4 : var5;
      }
   }

   static String forgeSurumu(String var0) throws IOException {
      JsonObject var1 = json("https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json").getAsJsonObject("promos");
      String var2 = s(var1, var0 + "-recommended");
      if (var2.isEmpty()) {
         var2 = s(var1, var0 + "-latest");
      }

      if (var2.isEmpty()) {
         throw new IOException("Forge " + var0 + " için yok.");
      } else {
         return var2;
      }
   }

   static void sil(Path var0) {
      try (Stream<Path> var1 = Files.walk(var0)) {
         var1.sorted(Comparator.reverseOrder()).forEach(var0x -> {
            try {
               Files.delete(var0x);
            } catch (IOException var2) {
            }
         });
      } catch (IOException var6) {
      }
   }

   static String olustur(JsonObject var0) throws Exception {
      String var1 = s(var0, "ad").trim();
      String var2 = s(var0, "mc");
      String var3 = s(var0, "yukleyici");
      if (var1.isEmpty() || var1.length() > 40) {
         throw new IOException("Paket adı 1–40 karakter olmalı.");
      } else if (!var2.matches("[0-9][0-9a-z.\\-]*")) {
         throw new IOException("Geçersiz Minecraft sürümü.");
      } else {
         String var4 = yeniId(var1);
         JsonObject var5 = new JsonObject();
         var5.addProperty("id", var4);
         var5.addProperty("ad", var1);
         var5.addProperty("mc", var2);
         var5.addProperty("yukleyici", var3);
         var5.addProperty("durum", "kuruluyor");
         profilEkle(var5);
         Files.createDirectories(profilKlasoru(var4).resolve("mods"));
         String var6 = surumKur(var2, var3, "");
         var5.addProperty("surum", var6);
         var5.addProperty("durum", "hazir");
         profilEkle(var5);
         return "“" + var1 + "” paketi hazır. Modları Keşfet'ten içine mod ekleyebilirsin.";
      }
   }

   static String kur(JsonObject var0) throws Exception {
      String var1 = s(var0, "id");
      if (!var1.matches("\\d{1,10}")) {
         throw new IOException("Geçersiz proje.");
      } else {
         adim = "Bilgi alınıyor";
         JsonObject var2 = json("https://api.curseforge.com/v1/mods/" + var1).getAsJsonObject("data");
         int var3 = var2.has("classId") ? var2.get("classId").getAsInt() : 6;
         if (var3 == 4471) {
            return paketKur(var2, null);
         } else {
            String var4 = s(var0, "profil");
            return tekKur(var2, var4.isEmpty() ? "modlu" : var4);
         }
      }
   }

   static String[] hedefBilgisi(String var0) throws IOException {
      if (var0.equals("modlu")) {
         String var2 = CinarCraft.setting("modlu", "");
         if (var2.isEmpty()) {
            throw new IOException("ÇınarCraft modlu sürümü kurulu değil.");
         } else {
            return new String[]{root().toString(), mcSurumu(var2), yukleyiciOf(var2)};
         }
      } else {
         JsonObject var1 = profil(var0);
         if (var1 == null) {
            throw new IOException("Paket bulunamadı.");
         } else {
            return new String[]{profilKlasoru(var0).toString(), s(var1, "mc"), s(var1, "yukleyici")};
         }
      }
   }

   static JsonObject uygunDosya(String var0, String var1, String var2, boolean var3) throws IOException {
      String var4 = "https://api.curseforge.com/v1/mods/"
         + enc(var0)
         + "/files?pageSize=50&gameVersion="
         + enc(var1)
         + (var3 && YUKLEYICI.containsKey(var2) ? "&modLoaderType=" + YUKLEYICI.get(var2) : "");
      JsonObject var5 = null;

      for (JsonElement var7 : json(var4).getAsJsonArray("data")) {
         JsonObject var8 = var7.getAsJsonObject();
         if (!var8.has("isAvailable") || var8.get("isAvailable").getAsBoolean()) {
            int var9 = var8.has("releaseType") ? var8.get("releaseType").getAsInt() : 1;
            int var10 = var5 == null ? 99 : (var5.has("releaseType") ? var5.get("releaseType").getAsInt() : 1);
            if (var9 < var10 || var9 == var10 && s(var8, "fileDate").compareTo(s(var5, "fileDate")) > 0) {
               var5 = var8;
            }
         }
      }

      return var5;
   }

   static String dosyaUrl(JsonObject var0) {
      String var1 = s(var0, "downloadUrl");
      if (!var1.isEmpty()) {
         return var1;
      } else {
         long var2 = var0.get("id").getAsLong();
         return "https://mediafilez.forgecdn.net/files/" + var2 / 1000L + "/" + var2 % 1000L + "/" + s(var0, "fileName");
      }
   }

   static String sha1Of(JsonObject var0) {
      if (var0.has("hashes")) {
         for (JsonElement var2 : var0.getAsJsonArray("hashes")) {
            if (var2.getAsJsonObject().get("algo").getAsInt() == 1) {
               return s(var2.getAsJsonObject(), "value");
            }
         }
      }

      return "";
   }

   static String altKlasor(int var0) {
      return var0 == 12 ? "resourcepacks" : (var0 == 6552 ? "shaderpacks" : "mods");
   }

   static String tekKur(JsonObject var0, String var1) throws Exception {
      String[] var2 = hedefBilgisi(var1);
      Path var3 = Path.of(var2[0]);
      String var4 = var2[1];
      String var5 = var2[2];
      ArrayDeque var6 = new ArrayDeque<>(List.of(var0));
      HashSet var7 = new HashSet();
      int var8 = 0;

      while (!var6.isEmpty() && var7.size() < 60) {
         JsonObject var9 = (JsonObject)var6.poll();
         String var10 = var9.get("id").getAsString();
         if (var7.add(var10)) {
            int var11 = var9.has("classId") ? var9.get("classId").getAsInt() : 6;
            adim = s(var9, "name") + " indiriliyor";
            JsonObject var12 = uygunDosya(var10, var4, var5, var11 == 6);
            if (var12 == null) {
               if (var8 == 0) {
                  throw new IOException("“" + s(var9, "name") + "” için " + var4 + " " + var5 + " sürümü yok.");
               }
            } else {
               indir(dosyaUrl(var12), var3.resolve(altKlasor(var11)).resolve(guvenliAd(s(var12, "fileName"))), sha1Of(var12));
               var8++;
               if (var12.has("dependencies")) {
                  for (JsonElement var14 : var12.getAsJsonArray("dependencies")) {
                     JsonObject var15 = var14.getAsJsonObject();
                     if (var15.get("relationType").getAsInt() == 3) {
                        String var16 = var15.get("modId").getAsString();
                        if (!var7.contains(var16)) {
                           var6.add(json("https://api.curseforge.com/v1/mods/" + var16).getAsJsonObject("data"));
                        }
                     }
                  }
               }
            }
         }
      }

      return "“" + s(var0, "name") + "” kuruldu" + (var8 > 1 ? " (+" + (var8 - 1) + " gerekli mod)." : ".");
   }

   static String paketKur(JsonObject var0, Path var1) throws Exception {
      Path var2 = Files.createTempDirectory("cinar-paket");

      String var72;
      try {
         Path var3 = var1;
         String var4 = null;
         String var5 = "";
         if (var1 == null) {
            adim = "Paket indiriliyor";
            JsonObject var6 = null;

            for (JsonElement var8 : json("https://api.curseforge.com/v1/mods/" + var0.get("id").getAsString() + "/files?pageSize=20").getAsJsonArray("data")) {
               JsonObject var9 = var8.getAsJsonObject();
               int var10 = var9.has("releaseType") ? var9.get("releaseType").getAsInt() : 1;
               int var11 = var6 == null ? 99 : var6.get("releaseType").getAsInt();
               if (var10 < var11 || var10 == var11 && s(var9, "fileDate").compareTo(s(var6, "fileDate")) > 0) {
                  var6 = var9;
               }
            }

            if (var6 == null) {
               throw new IOException("Paket dosyası bulunamadı.");
            }

            var3 = var2.resolve("paket.zip");
            indir(dosyaUrl(var6), var3, sha1Of(var6));
            var4 = s(var0, "name");
            if (var0.has("logo") && var0.get("logo").isJsonObject()) {
               var5 = s(var0.getAsJsonObject("logo"), "thumbnailUrl");
            }
         }

         ZipFile var48 = new ZipFile(var3.toFile());

         JsonObject var47;
         try {
            ZipEntry var50 = var48.getEntry("manifest.json");
            if (var50 == null) {
               throw new IOException("Bu dosya bir mod paketi değil (manifest.json yok).");
            }

            try (InputStream var52 = var48.getInputStream(var50)) {
               var47 = JsonParser.parseString(new String(var52.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
            }
         } catch (Throwable var45) {
            try {
               var48.close();
            } catch (Throwable var40) {
               var45.addSuppressed(var40);
            }

            throw var45;
         }

         var48.close();
         if (var4 == null) {
            var4 = s(var47, "name").isEmpty() ? "İçe aktarılan paket" : s(var47, "name");
         }

         if (var4.length() > 40) {
            var4 = var4.substring(0, 40);
         }

         JsonObject var49 = var47.getAsJsonObject("minecraft");
         String var51 = s(var49, "version");
         String var53 = "";
         String var54 = "";

         for (JsonElement var12 : Game.arr(var49, "modLoaders")) {
            JsonObject var13 = var12.getAsJsonObject();
            boolean var14 = var13.has("primary") && var13.get("primary").getAsBoolean();
            if (var53.isEmpty() || var14) {
               String var15 = s(var13, "id");
               int var16 = var15.indexOf(45);
               var53 = var16 > 0 ? var15.substring(0, var16) : var15;
               var54 = var16 > 0 ? var15.substring(var16 + 1) : "";
            }
         }

         if (var53.equals("forge") && var54.startsWith(var51 + "-")) {
            var54 = var54.substring(var51.length() + 1);
         }

         String var56 = null;
         String var57 = var0 == null ? "" : var0.get("id").getAsString();
         if (!var57.isEmpty()) {
            for (JsonElement var60 : profiller()) {
               if (s(var60.getAsJsonObject(), "proje").equals(var57)) {
                  var56 = s(var60.getAsJsonObject(), "id");
               }
            }
         }

         if (var56 == null) {
            var56 = yeniId(var4);
         }

         Path var59 = profilKlasoru(var56);
         Files.createDirectories(var59.resolve("mods"));
         JsonObject var61 = new JsonObject();
         var61.addProperty("id", var56);
         var61.addProperty("ad", var4);
         var61.addProperty("mc", var51);
         var61.addProperty("yukleyici", var53);
         var61.addProperty("resim", var5);
         var61.addProperty("durum", "kuruluyor");
         if (!var57.isEmpty()) {
            var61.addProperty("proje", var57);
         }

         profilEkle(var61);
         String var62 = surumKur(var51, var53, var54);
         adim = "Paketteki modlar indiriliyor";
         ArrayList var63 = new ArrayList();
         ArrayList var17 = new ArrayList();

         for (JsonElement var19 : Game.arr(var47, "files")) {
            JsonObject var20 = var19.getAsJsonObject();
            var63.add(var20.get("fileID").getAsInt());
            var17.add(var20.get("projectID").getAsInt());
         }

         HashMap<Integer,Integer> var64 = new HashMap<>();

         for (short var65 = 0; var65 < var17.size(); var65 += 500) {
            JsonObject var67 = cfPost("/mods", Map.of("modIds", var17.subList(var65, Math.min(var17.size(), var65 + 500))));

            for (JsonElement var22 : var67.getAsJsonArray("data")) {
               JsonObject var23 = var22.getAsJsonObject();
               var64.put(var23.get("id").getAsInt(), var23.has("classId") ? var23.get("classId").getAsInt() : 6);
            }
         }

         ArrayList var66 = new ArrayList();

         for (short var68 = 0; var68 < var63.size(); var68 += 500) {
            JsonObject var70 = cfPost("/mods/files", Map.of("fileIds", var63.subList(var68, Math.min(var63.size(), var68 + 500))));

            for (JsonElement var75 : var70.getAsJsonArray("data")) {
               JsonObject var24 = var75.getAsJsonObject();
               String var25 = altKlasor(var64.getOrDefault(var24.get("modId").getAsInt(), 6));
               var66.add(new String[]{dosyaUrl(var24), var59.resolve(var25).resolve(guvenliAd(s(var24, "fileName"))).toString(), sha1Of(var24)});
            }
         }

         topluIndir(var66);
         adim = "Paket ayarları kopyalanıyor";
         String var69 = s(var47, "overrides").isEmpty() ? "overrides" : s(var47, "overrides");

         try (ZipFile var71 = new ZipFile(var3.toFile())) {
            Enumeration var74 = var71.entries();

            while (var74.hasMoreElements()) {
               ZipEntry var76 = (ZipEntry)var74.nextElement();
               if (var76.getName().startsWith(var69 + "/") && !var76.isDirectory()) {
                  Path var77 = var59.resolve(var76.getName().substring(var69.length() + 1)).normalize();
                  if (var77.startsWith(var59)) {
                     Files.createDirectories(var77.getParent());

                     try (InputStream var78 = var71.getInputStream(var76)) {
                        Files.copy(var78, var77, StandardCopyOption.REPLACE_EXISTING);
                     }
                  }
               }
            }
         }

         var61.addProperty("surum", var62);
         var61.addProperty("durum", "hazir");
         profilEkle(var61);
         var72 = "“" + var4 + "” kuruldu. Sol menüden seçip Oyna'ya basabilirsin.";
      } finally {
         sil(var2);
      }

      return var72;
   }

   static Object iceAktar() throws Exception {
      if (calisiyor) {
         throw new IOException("Şu an başka bir kurulum sürüyor.");
      } else {
         Process var0 = Game.WIN
            ? new ProcessBuilder(
                  "powershell.exe",
                  "-NoProfile",
                  "-STA",
                  "-Command",
                  "Add-Type -AssemblyName System.Windows.Forms; $d=New-Object System.Windows.Forms.OpenFileDialog; $d.Filter='Mod paketi (*.zip)|*.zip'; if($d.ShowDialog() -eq 'OK'){[Console]::OutputEncoding=[Text.Encoding]::UTF8; $d.FileName}"
               )
               .start()
            : new ProcessBuilder(
                  "/usr/bin/osascript",
                  "-e",
                  "POSIX path of (choose file with prompt \"İçe aktarılacak mod paketini (.zip) seç\" of type {\"zip\", \"public.zip-archive\"})"
               )
               .start();
         String var1 = new String(var0.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
         var0.waitFor();
         if (var1.isEmpty()) {
            return hataYanit("");
         } else {
            Path var2 = Files.createTempFile("cinar-ice", ".zip");
            Files.copy(Path.of(var1), var2, StandardCopyOption.REPLACE_EXISTING);
            return baslat("İçe aktarılıyor", () -> {
               String var1x;
               try {
                  var1x = paketKur(null, var2);
               } finally {
                  Files.deleteIfExists(var2);
               }

               return var1x;
            });
         }
      }
   }

   static Object hazirla() throws IOException {
      String var0 = "fabric-loader-0.20.1-26.3";
      boolean var1 = Files.exists(root().resolve("versions").resolve(var0).resolve(var0 + ".json"))
         && Files.exists(root().resolve("versions").resolve("26.3").resolve("26.3.jar"));
      return var1 && !CinarCraft.setting("modlu", "").isEmpty() ? tamam("") : baslat("ÇınarCraft ilk kez kuruluyor", () -> {
         String var0x = surumKur("26.3", "fabric", "0.20.1");
         CinarCraft.save("modlu", var0x);
         if (CinarCraft.setting("modsuz", "").isEmpty()) {
            CinarCraft.save("modsuz", "26.3");
         }

         return "ÇınarCraft hazır! Oyna'ya basabilirsin.";
      });
   }

   static synchronized Object oyna(JsonObject var0) throws Exception {
      if (oyunAcik()) {
         throw new IOException("Oyun zaten çalışıyor.");
      } else if (calisiyor) {
         throw new IOException("Kurulum bitmeden oynanamaz.");
      } else {
         JsonObject var1 = profil(s(var0, "id"));
         if (var1 == null) {
            throw new IOException("Paket bulunamadı.");
         } else if (!s(var1, "durum").equals("hazir")) {
            throw new IOException("Bu paketin kurulumu tamamlanmamış.");
         } else {
            String var2 = CinarCraft.setting("name", "");
            if (var2.isEmpty()) {
               throw new IOException("Önce oyuncu adını gir.");
            } else {
               Path var3 = profilKlasoru(s(var1, "id"));
               Files.createDirectories(var3.resolve("logs"));
               Path var4 = Files.createTempDirectory("cinar-natives-");

               ProcessBuilder var5;
               try {
                  var5 = CinarCraft.game.prepare(s(var1, "surum"), var2, CinarCraft.ram(), var4);
               } catch (Exception var9) {
                  CinarCraft.cleanup(var4);
                  throw new IOException("Oyun hazırlanamadı: " + var9.getMessage());
               }

               List var6 = var5.command();
               boolean var7 = false;

               for (int var8 = 0; var8 < var6.size() - 1; var8++) {
                  if (((String)var6.get(var8)).equals("--gameDir")) {
                     var6.set(var8 + 1, var3.toString());
                     var7 = true;
                  }
               }

               if (!var7) {
                  var6.add("--gameDir");
                  var6.add(var3.toString());
               }

               var5.directory(var3.toFile());
               var5.redirectErrorStream(true).redirectOutput(var3.resolve("logs").resolve("cinarcraft-oyun.log").toFile());
               Process var10 = var5.start();
               CinarCraft.running = var10;
               var10.onExit().thenRun(() -> CinarCraft.cleanup(var4));
               if (var10.waitFor(800L, TimeUnit.MILLISECONDS) && var10.exitValue() != 0) {
                  throw new IOException("Oyun hemen kapandı. Kayıt: " + var3.resolve("logs/cinarcraft-oyun.log"));
               } else {
                  return tamam("Minecraft açılıyor…");
               }
            }
         }
      }
   }

   interface Is {
      String calis() throws Exception;
   }
}

