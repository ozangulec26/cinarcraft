import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.HexFormat;
import javax.crypto.*;
import javax.crypto.spec.*;

/** ÇınarCraft giriş şifresi.
 *  Şifrenin kendisi değil, geri çevrilemeyen özeti (OZET) saklanır.
 *  Bir kez doğru girilince bu bilgisayarda bir daha sorulmaz: doğru şifre girilince
 *  rastgele bir yerel "anahtar" üretilir ve giriş işareti bu anahtara bağlanır.
 *  Jar başka yere kopyalansa bile anahtar o makinede olmadığından şifre yeniden sorulur;
 *  jar kurcalanmışsa Koruma devreye girer. */
public final class Kilit {
    private static final String OZET = "187afe2a27007d6bb101f59690bd158ce85b8f70a5402bde140205dd3cda625b";
    private static final Path DIR = Path.of(System.getProperty("user.home", "."), ".cinarcraft");
    private static final Path GIRIS = DIR.resolve("giris"), ANAHTAR = DIR.resolve("anahtar");
    private static volatile boolean acik;
    private Kilit() { }

    private static String makine() { return System.getProperty("user.home", "") + "|" + System.getProperty("user.name", ""); }

    /** Bu makineye özel, şifre doğru girilince üretilen rastgele gizli anahtar. */
    private static byte[] anahtarOku() {
        try { byte[] b = HexFormat.of().parseHex(Files.readString(ANAHTAR).strip()); return b.length == 32 ? b : null; }
        catch (Exception e) { return null; }
    }
    /** Giriş işareti: gizli anahtarla imzalanır; anahtar olmadan üretilemez. */
    private static String token(byte[] gizli) throws Exception {
        Mac m = Mac.getInstance("HmacSHA256"); m.init(new SecretKeySpec(gizli, "HmacSHA256"));
        return HexFormat.of().formatHex(m.doFinal((OZET + "|" + makine()).getBytes(StandardCharsets.UTF_8)));
    }

    public static boolean acik() {
        if (acik) return true;
        if (Koruma.bozuk()) return false;
        try {
            byte[] gizli = anahtarOku(); if (gizli == null) return false;
            byte[] var = Files.readString(GIRIS).strip().getBytes(StandardCharsets.UTF_8);
            acik = MessageDigest.isEqual(var, token(gizli).getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) { acik = false; }
        return acik;
    }

    /** Doğruysa bu bilgisayarda kilidi açar. */
    public static boolean dene(String sifre) throws Exception {
        if (Koruma.bozuk()) { Thread.sleep(600); return false; }
        byte[] h = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(sifre.strip().toCharArray(), "cinarcraft-giris-v1".getBytes(StandardCharsets.UTF_8), 210000, 256)).getEncoded();
        if (!MessageDigest.isEqual(h, HexFormat.of().parseHex(OZET))) { Thread.sleep(600); return false; }
        try {
            byte[] gizli = new byte[32]; new SecureRandom().nextBytes(gizli);
            Files.createDirectories(DIR);
            Files.writeString(ANAHTAR, HexFormat.of().formatHex(gizli));
            Files.writeString(GIRIS, token(gizli));
        } catch (Exception e) { /* yazılamazsa yalnız bu açılış için geçerli */ }
        acik = true; return true;
    }
}
