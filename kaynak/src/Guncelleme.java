import com.google.gson.*;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;

/**
 * GitHub'dan otomatik güncelleme (ozangulec26/cinarcraft, "guncelleme" klasörü).
 * guncelleme.json: {surum, modAdi, launcher:{surum,jar,jarSha}, modlar:[{ad,sha256,sil[]}], kaldir:[modId], haberler:[...]}
 */
public class Guncelleme {
    static final String DEPO = "https://raw.githubusercontent.com/ozangulec26/cinarcraft/main/guncelleme/";
    static final String SURUM = "1.3.1"; // bu başlatıcının sürümü

    static final Map<String, Object> DURUM = Collections.synchronizedMap(new HashMap<>(Map.of("asama", "bekliyor")));
    static volatile Thread is;
    static volatile JsonObject sonVeri;
    static volatile Process pencere; // CinarCraft.main pencere sürecini buraya koyar (yeniden başlatmada kapatılır)

    static final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10)).build();

    static void yaz(String k, Object v) { DURUM.put(k, v); }

    static Map<String, Object> durum() {
        synchronized (DURUM) { var m = new HashMap<String, Object>(DURUM); m.put("surum", SURUM); if (sonVeri != null) { m.put("paketSurum", Game.str(sonVeri, "surum", "1.1")); m.put("modAdi", Game.str(sonVeri, "modAdi", "")); if (sonVeri.has("haberler")) m.put("haberler", sonVeri.get("haberler")); } return m; }
    }

    /** Arka planda kontrol et (zaten çalışıyorsa yeniden başlatmaz). */
    static synchronized void denetle(Path root) {
        if (is != null && is.isAlive()) return;
        yaz("asama", "kontrol"); yaz("mesaj", ""); yaz("yuzde", 0);
        is = new Thread(() -> { try { calis(root); } catch (Exception e) { yaz("asama", "hata"); yaz("mesaj", String.valueOf(e.getMessage())); } }, "cinar-guncelleme");
        is.setDaemon(true); is.start();
    }

    static String sha(Path p) {
        try (var in = Files.newInputStream(p)) {
            var md = MessageDigest.getInstance("SHA-256"); byte[] b = new byte[1 << 16]; int n;
            while ((n = in.read(b)) > 0) md.update(b, 0, n);
            return HexFormat.of().formatHex(md.digest());
        } catch (Exception e) { return ""; }
    }

    static void indir(String ad, Path hedef, String beklenen) throws Exception {
        var r = http.send(HttpRequest.newBuilder(URI.create(DEPO + ad.replace("+", "%2B").replace(" ", "%20") + "?t=" + System.currentTimeMillis())).timeout(Duration.ofMinutes(10)).header("Cache-Control", "no-cache").build(), HttpResponse.BodyHandlers.ofInputStream());
        if (r.statusCode() != 200) throw new IOException(ad + ": HTTP " + r.statusCode());
        long toplam = r.headers().firstValueAsLong("content-length").orElse(-1);
        Path tmp = hedef.resolveSibling(hedef.getFileName() + ".indiriliyor");
        var md = MessageDigest.getInstance("SHA-256");
        try (var in = r.body(); var out = Files.newOutputStream(tmp)) {
            byte[] b = new byte[1 << 16]; int n; long say = 0;
            while ((n = in.read(b)) > 0) { out.write(b, 0, n); md.update(b, 0, n); say += n; if (toplam > 0) yaz("yuzde", (int) (say * 100 / toplam)); }
        }
        if (beklenen != null && !beklenen.isEmpty() && !HexFormat.of().formatHex(md.digest()).equalsIgnoreCase(beklenen)) { Files.deleteIfExists(tmp); throw new IOException(ad + " bozuk indi, tekrar dene."); }
        Files.move(tmp, hedef, StandardCopyOption.REPLACE_EXISTING);
    }

    static boolean oyunAcik() { return CinarCraft.running != null && CinarCraft.running.isAlive(); }

    static void calis(Path root) throws Exception {
        HttpResponse<String> r;
        try {
            r = http.send(HttpRequest.newBuilder(URI.create("https://api.github.com/repos/ozangulec26/cinarcraft/contents/guncelleme/guncelleme.json")).timeout(Duration.ofSeconds(20)).header("Accept", "application/vnd.github.raw+json").header("User-Agent", "CinarCraft-Launcher").header("Cache-Control", "no-cache").build(), HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() != 200) {
                r = http.send(HttpRequest.newBuilder(URI.create(DEPO + "guncelleme.json?t=" + System.currentTimeMillis())).timeout(Duration.ofSeconds(20)).header("Cache-Control", "no-cache").build(), HttpResponse.BodyHandlers.ofString());
            }
        } catch (Exception e) { yaz("asama", "cevrimdisi"); yaz("mesaj", "Sunucuya ulaşılamadı."); return; }
        if (r.statusCode() != 200) { yaz("asama", "cevrimdisi"); yaz("mesaj", "Güncelleme bilgisi bulunamadı."); return; }
        var g = JsonParser.parseString(r.body()).getAsJsonObject();
        sonVeri = g;

        // 1) Başlatıcının kendisi
        var l = g.has("launcher") ? g.getAsJsonObject("launcher") : new JsonObject();
        if (buyuk(Game.str(l, "surum", "0"), SURUM) && !Game.str(l, "jar", "").isEmpty()) {
            Path jar = Path.of(Guncelleme.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(jar)) {
                yaz("asama", "launcher");
                Path yeni = jar.resolveSibling("CinarCraft.jar.yeni");
                indir(Game.str(l, "jar", ""), yeni, Game.str(l, "jarSha", ""));
                yaz("asama", "yeniden"); yaz("mesaj", "Başlatıcı güncellendi, yeniden açılıyor...");
                Thread.sleep(1500);
                yenidenBaslat(jar, yeni);
                return;
            }
        }

        // 2) Modlar
        Path mods = root.resolve("mods");
        var gerekli = new ArrayList<JsonObject>();
        if (g.has("modlar")) for (var e : g.getAsJsonArray("modlar")) {
            var m = e.getAsJsonObject();
            if (!sha(mods.resolve(Game.str(m, "ad", ""))).equalsIgnoreCase(Game.str(m, "sha256", ""))) gerekli.add(m);
        }
        var kaldir = new ArrayList<String>();
        if (g.has("kaldir")) for (var e : g.getAsJsonArray("kaldir")) kaldir.add(e.getAsString());
        boolean kaldirilacakVar = false;
        if (!kaldir.isEmpty() && Files.isDirectory(mods)) try (var ds = Files.newDirectoryStream(mods, "*.jar")) {
            for (var p : ds) if (kaldir.contains(PackStart.modId(p))) kaldirilacakVar = true;
        }
        if (gerekli.isEmpty() && !kaldirilacakVar) { yaz("asama", "guncel"); yaz("mesaj", "Her şey güncel."); return; }
        if (oyunAcik()) { yaz("asama", "oyunacik"); yaz("mesaj", "Yeni güncelleme var ama oyun açık. Oyunu kapatıp tekrar dene."); return; }
        Files.createDirectories(mods);
        int i = 0;
        for (var m : gerekli) {
            String ad = Game.str(m, "ad", "");
            yaz("asama", "indiriliyor"); yaz("dosya", ad + " (" + (++i) + "/" + gerekli.size() + ")"); yaz("yuzde", 0);
            Path hedef = mods.resolve(ad), gecici = mods.resolve(ad + ".yeni");
            indir(ad, gecici, Game.str(m, "sha256", ""));
            var onekler = new ArrayList<String>();
            if (m.has("sil")) for (var s : m.getAsJsonArray("sil")) onekler.add(s.getAsString());
            try (var ds = Files.newDirectoryStream(mods, "*.jar")) {
                for (var p : ds) { String n = p.getFileName().toString(); for (String o : onekler) if (n.startsWith(o) && !n.equals(ad)) Files.deleteIfExists(p); }
            }
            Files.move(gecici, hedef, StandardCopyOption.REPLACE_EXISTING);
        }
        if (Files.isDirectory(mods)) try (var ds = Files.newDirectoryStream(mods, "*.jar")) {
            for (var p : ds) if (kaldir.contains(PackStart.modId(p))) Files.deleteIfExists(p);
        }
        yaz("asama", "bitti"); yaz("mesaj", "Güncelleme indirildi ve kuruldu: " + Game.str(g, "modAdi", ""));
    }

    static boolean buyuk(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? parse(x[i]) : 0, q = i < y.length ? parse(y[i]) : 0;
            if (p != q) return p > q;
        }
        return false;
    }
    static int parse(String s) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; } }

    static void yenidenBaslat(Path jar, Path yeni) throws Exception {
        if (pencere != null) pencere.destroy();
        if (Game.WIN) {
            Path exe = jar.resolveSibling("CinarCraft.exe");
            String komut = "ping -n 3 127.0.0.1 >nul & move /y \"" + yeni + "\" \"" + jar + "\" & start \"\" \"" + exe + "\"";
            new ProcessBuilder("cmd", "/c", komut).directory(jar.getParent().toFile()).start();
        } else {
            Files.move(yeni, jar, StandardCopyOption.REPLACE_EXISTING);
            Path app = jar.getParent().getParent().getParent(); // .../CinarCraft.app/Contents/Resources/CinarCraft.jar
            new ProcessBuilder("/bin/sh", "-c", "sleep 1; open -n \"" + app + "\"").start();
        }
        System.exit(0);
    }
}
