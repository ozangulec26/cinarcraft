package cinarmenu;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
/** ÇınarCraft giriş şifresi. Şifrenin kendisi değil, geri çevrilemeyen özeti saklanır; bir kez doğru girilince bu bilgisayarda bir daha sorulmaz. */
public final class Kilit {
    private static final String OZET = "187afe2a27007d6bb101f59690bd158ce85b8f70a5402bde140205dd3cda625b";
    private static final Path DOSYA = Path.of(System.getProperty("user.home", "."), ".cinarcraft", "giris");
    private static volatile boolean acik;
    private Kilit() { }
    private static String isaret() throws Exception { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((OZET + "|" + System.getProperty("user.home", "") + "|" + System.getProperty("user.name", "")).getBytes(StandardCharsets.UTF_8))); }
    public static boolean acik() {
        if (!acik) try { acik = Files.isRegularFile(DOSYA) && Files.readString(DOSYA).strip().equals(isaret()); } catch (Exception e) { acik = false; }
        return acik;
    }
    /** Doğruysa kilidi kalıcı olarak açar. */
    public static boolean dene(String sifre) throws Exception {
        byte[] h = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(sifre.strip().toCharArray(), "cinarcraft-giris-v1".getBytes(StandardCharsets.UTF_8), 210000, 256)).getEncoded();
        if (!MessageDigest.isEqual(h, HexFormat.of().parseHex(OZET))) { Thread.sleep(600); return false; }
        acik = true; try { Files.createDirectories(DOSYA.getParent()); Files.writeString(DOSYA, isaret()); } catch (java.io.IOException e) { /* yazılamazsa yalnız bu açılış için geçerli */ }
        return true;
    }
}
