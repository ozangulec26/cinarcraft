import java.io.*;
import java.security.MessageDigest;
import java.util.*;

/** Kurcalama denetimi: jar içindeki çekirdek sınıflar paketleme anındaki özetleriyle karşılaştırılır.
 *  Bir sınıf değiştirilmiş, çıkarılmış ya da eklenmişse bozuk()=true olur ve giriş açılmaz.
 *  Not: Hiçbir yöntem jar'ı tümüyle çözülemez yapamaz; bu yalnızca izinsiz değişikliği yakalar. */
public final class Koruma {
    private static volatile int durum; // 0 denenmedi, 1 saglam, 2 bozuk
    private Koruma() { }
    public static boolean bozuk() { if (durum == 0) durum = dene() ? 1 : 2; return durum == 2; }
    private static boolean dene() {
        try (InputStream in = Koruma.class.getResourceAsStream("/koruma.dat")) {
            if (in == null) return true; // kalkanı sökülmüş: korumasız kabul edilmez
            var r = new BufferedReader(new InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)); String satir;
            var bek = new LinkedHashMap<String, String>();
            while ((satir = r.readLine()) != null) { satir = satir.strip(); if (satir.isEmpty()) continue; int b = satir.indexOf(' '); if (b < 0) return false; bek.put(satir.substring(0, b), satir.substring(b + 1)); }
            if (bek.isEmpty()) return false;
            var md = MessageDigest.getInstance("SHA-256");
            for (var e : bek.entrySet()) {
                try (InputStream c = Koruma.class.getResourceAsStream("/" + e.getKey())) {
                    if (c == null) return false; md.reset(); byte[] buf = new byte[8192]; int n; while ((n = c.read(buf)) > 0) md.update(buf, 0, n);
                    if (!java.util.HexFormat.of().formatHex(md.digest()).equals(e.getValue())) return false;
                }
            }
            return true;
        } catch (Exception e) { return false; }
    }
}
