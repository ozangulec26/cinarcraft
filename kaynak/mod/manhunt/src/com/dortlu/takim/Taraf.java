package com.dortlu.takim;
import net.minecraft.world.item.*;
import java.util.List;
public enum Taraf {
    SALDIRAN("saldiran", "Saldıran", "Kaçanı bul, yolunu kes", 0xFFD0453A, "Dünyaya kaçanlardan sonra adım atarsın. İlk dakika gözlerin kapalı, ayakların bağlı; tek duyduğun uzaklaşan ayak sesleri. Sonra pusulan titrer ve av başlar. Ejderha ölürse kaybedersin.",
        new int[]{7, 10, 7, 6, 8, 5}, new String[]{"Takım sınırsız kişi", "Her kaçan için ayrı pusula", "Ölünce yeniden doğarsın", "İlk 1 dakika kör ve hareketsiz"}, "Kazanma: bütün kaçanları ejderha ölmeden indir.",
        List.of(new Guc("Kaçan pusulası", "Seçtiğin kaçanı gösterir. M menüsündeki pusuladan alınır.", Items.COMPASS), new Guc("Hedef değiştir", "Pusula elindeyken sağ tıkla, sıradaki kaçana geç.", Items.SPYGLASS), new Guc("Saldıran kasası", "Silah ve takip ağırlıklı ödüller.", Items.CHEST), new Guc("Market", "Altınla silah, tuzak ve etki al.", Items.GOLD_INGOT))),
    OLU("olu", "Ölü", "Görünmez el, son söz", 0xFF7FB8D8, "Oyundan düştün ama gitmedin. Duvarlardan geçer, herkesi izlersin. Biriktirdiğin altınla kaçana yol gösterir, saldıranın yüreğine korku salarsın. Bazen maçı bir ölü kazandırır.",
        new int[]{0, 5, 10, 9, 10, 10}, new String[]{"İzleyici olarak uçarsın", "Dakikada 5 altın kazanırsın", "Kimse sana vuramaz", "Yetenekler altınla çalışır"}, "Geri dönüş: ölen kaçan, maç başına bir kez parasını ödeyip dönebilir.",
        List.of(new Guc("Korkut", "Saldıranı 5 saniye korkutur.", Items.CARVED_PUMPKIN), new Guc("Saldıranı öldür", "Seçtiğin saldıranı öldürür.", Items.WITHER_SKELETON_SKULL), new Guc("Portal göster", "Kaçana yakın Nether ve End portalını arar.", Items.ENDER_EYE), new Guc("Yaratıklardan koru", "Kaçanı 20 saniye yaratık hasarından korur.", Items.SHIELD), new Guc("Görünmezlik", "Kaçana 20 saniye görünmezlik verir.", Items.GLASS), new Guc("Hız", "Kaçana 30 saniye Hız II verir.", Items.SUGAR), new Guc("Geri dön", "Kaçan olarak maça döner.", Items.TOTEM_OF_UNDYING))),
    KACAN("kacan", "Kaçan", "Ejderhaya kadar durma", 0xFF55B04A, "Bir dakikan var. O dakikada ne toplarsan onunla yaşayacaksın. Arkandan gelenler hiç yorulmayacak, pusulaları hiç yanılmayacak. Nether'i geç, kaleyi bul, ejderhayı indir. Ölmek yok.",
        new int[]{5, 6, 5, 10, 6, 6}, new String[]{"Takım en fazla 3 kişi", "1 dakika avantajla başlar", "Ölürsen Ölü tarafına geçersin", "Marketten klon ve tuzak alabilirsin"}, "Kazanma: Ender Ejderhası'nı öldür.",
        List.of(new Guc("Avantaj", "Saldıranlar 1 dakika kıpırdayamaz.", Items.CLOCK), new Guc("Klon", "Sahte bir sen bırakır, sen 8 saniye görünmez olursun.", Items.ARMOR_STAND), new Guc("Kaçan kasası", "Hareket ve saklanma ağırlıklı ödüller.", Items.ENDER_CHEST), new Guc("Market", "Altınla iksir, tuzak ve kaçış eşyası al.", Items.GOLD_INGOT)));
    public record Guc(String ad, String aciklama, Item simge) { }
    public final String id, ad, slogan, hikaye, ozel; public final int renk; public final int[] puan; public final String[] ozellik; public final List<Guc> guc;
    public static final String[] PUAN_AD = {"Can", "Saldırı", "Savunma", "Hız", "Takip", "Destek"};
    Taraf(String id, String ad, String slogan, int renk, String hikaye, int[] puan, String[] ozellik, String ozel, List<Guc> guc) { this.id = id; this.ad = ad; this.slogan = slogan; this.renk = renk; this.hikaye = hikaye; this.puan = puan; this.ozellik = ozellik; this.ozel = ozel; this.guc = guc; }
    static Taraf bul(String s) { for (Taraf t : values()) if (t.id.equals(s)) return t; return null; }
}
