package com.dortlu.rol;

import java.util.*;

/** Dört rol: hikâyeleri, özellikleri ve yetenek ağaçları. */
public enum Rol {
    SAVASCI("savasci", "Savaşçı", "Ön safın çelik duvarı", 0xFFD0453A, "netherite_sword",
        "Kuzey Kapısı'nın son nöbetçisiydi. Karanlık ordular geldiğinde kırk silah arkadaşı geri çekildi, o kaldı. Şafak söktüğünde kapı hâlâ ayaktaydı ama yanında kimse yoktu. O geceden beri düşen dostlarının yeminini taşır: onu çağırdıklarında ruhları yeniden kılıç kuşanır.",
        new int[]{9, 8, 9, 4, 2, 4}, new String[]{"+8 can (4 kalp)", "+2 zırh, geri savrulmaya direnç", "Yakın dövüşte +%10 hasar", "Biraz daha ağır yürür"},
        "Düşen Silahdaşlar: her 8 öldürmede bir Ruh Muhafız belirip senin için savaşır."),
    OKCU("okcu", "Okçu", "Görülmeden vuran gölge", 0xFF55B04A, "bow",
        "Yağmur Ormanı'nda bir kurt sürüsü tarafından büyütüldü. İlk okunu, sürüsünü avlayanlara attı ve ıskalamadı. Şehirlere ancak avlanacak bir şey olduğunda iner; arkasından gelen ayak sesleri onun değil, hiç ayrılmadığı kurdunundur.",
        new int[]{5, 9, 4, 9, 9, 3}, new String[]{"+%8 yürüme hızı", "Ok hasarı +%15", "Düşme hasarı yarıya iner", "-2 can (1 kalp)"},
        "Kurt Yoldaş: her 6 öldürmede bir Ruh Kurdu yanına gelir ve hedefine saldırır."),
    BUYUCU("buyucu", "Büyücü", "Ölülerin ve ateşin efendisi", 0xFF9A55E0, "blaze_powder",
        "Akademinin yasak rafında bulduğu kitabı okumaması gerekiyordu. Son sayfada kendi adı yazılıydı. O günden beri öldürdüğü her canlının kemikleri ona cevap veriyor. Hocaları buna lanet dedi, o ise 'ordum' diyor.",
        new int[]{3, 10, 2, 5, 8, 5}, new String[]{"Asa sağ tık: büyü oku", "Büyü hasarı seviyeyle artar", "-4 can (2 kalp)", "Ağır zırha ihtiyaç duymaz"},
        "Kemik Ordusu: öldürdüğün her yaratıktan, kendi canı olan bir iskelet doğar ve senin için savaşır."),
    DESTEKCI("destekci", "Destekçi", "Takımı ayakta tutan ışık", 0xFFF0C24A, "golden_apple",
        "Veba yıllarında köy köy dolaşan bir şifacıydı. Kurtaramadığı son çocuk, avucuna küçük bir ışık bırakıp gözlerini kapadı. O ışık hiç sönmedi; kanat takıp omzuna kondu. Şimdi kimsenin yalnız düşmesine izin vermiyor.",
        new int[]{6, 4, 5, 6, 6, 10}, new String[]{"Asa sağ tık: dostu iyileştirir, düşmanı yakar", "+2 can (1 kalp)", "Yakındaki dostlar yavaşça iyileşir", "Dostların kazandığı deneyimden pay alır"},
        "Işık Perisi: iyileştirdikçe dolan ışık bir Peri çağırır; seni iyileştirir, düşmana ışık atar.");

    public final String id, ad, slogan, simge, hikaye, ozel;
    public final int renk;
    public final int[] puan;
    public final String[] ozellik;
    public static final String[] PUAN_AD = {"Can", "Saldırı", "Savunma", "Hız", "Menzil", "Destek"};
    Rol(String id, String ad, String slogan, int renk, String simge, String hikaye, int[] puan, String[] ozellik, String ozel) {
        this.id = id; this.ad = ad; this.slogan = slogan; this.renk = renk; this.simge = simge; this.hikaye = hikaye; this.puan = puan; this.ozellik = ozellik; this.ozel = ozel;
    }
    public static Rol bul(String s) { for (Rol r : values()) if (r.id.equals(s)) return r; return null; }

    /** dal: 0-2 dallar, 3 başlangıç, 4 nihai. slot: -1 pasif, 0-4 tuş sırası. bekleme: saniye. */
    public record Dugum(String id, String ad, String aciklama, int dal, int sira, int kademe, int slot, int bekleme, String simge) { }
    private static Dugum d(String id, String ad, int dal, int sira, int kad, String simge, String a) { return new Dugum(id, ad, a, dal, sira, kad, -1, 0, simge); }
    private static Dugum a(String id, String ad, int dal, int sira, int slot, int bek, String simge, String a) { return new Dugum(id, ad, a, dal, sira, 1, slot, bek, simge); }
    public static final int NIHAI_PUAN = 10;
    public static final Map<Rol, String[]> DAL = Map.of(
        SAVASCI, new String[]{"Öfke", "Siper", "Komuta"}, OKCU, new String[]{"Nişancı", "Element", "Rüzgâr"},
        BUYUCU, new String[]{"Ölüm", "Ateş ve Şimşek", "Buz ve Zaman"}, DESTEKCI, new String[]{"Işık", "Totem", "Ezgi"});
    public static final Map<Rol, List<Dugum>> AGAC = new EnumMap<>(Rol.class);
    static {
        AGAC.put(SAVASCI, List.of(
            a("s_kasirga", "Kasırga", 3, 0, 0, 8, "iron_sword", "Silahını etrafında savurur, çevredeki bütün düşmanlara vurur ve onları iter."),
            d("s_celik", "Keskin Çelik", 0, 0, 3, "iron_axe", "Yakın dövüş hasarı kademe başına +%7."),
            d("s_kan", "Kana Susamış", 0, 1, 3, "redstone", "Öldürdüğünde kademe başına 2 can kazanırsın."),
            a("s_atilis", "Öfke Atılışı", 0, 2, 1, 7, "blaze_powder", "İleri atılır, yoluna çıkan her şeyi biçer."),
            d("s_cellat", "Cellat", 0, 3, 3, "netherite_axe", "Canı %35'in altındaki düşmanlara kademe başına +%15 hasar."),
            d("s_cilgin", "Çılgınlık", 0, 4, 1, "fire_charge", "Canın %35'in altına inince güç ve saldırı hızı patlar."),
            d("s_deri", "Kalın Deri", 1, 0, 3, "leather", "Kademe başına +2 can."),
            d("s_diken", "Dikenli Zırh", 1, 1, 3, "cactus", "Aldığın yakın hasarın kademe başına %12'si saldırana döner."),
            a("s_meydan", "Meydan Okuma", 1, 2, 2, 18, "shield", "Çevredeki düşmanların hepsi sana döner; sen kalkan ve direnç kazanırsın."),
            d("s_sarsilmaz", "Sarsılmaz", 1, 3, 3, "obsidian", "Kademe başına %5 daha az hasar, %20 daha az savrulma."),
            d("s_nefes", "Son Nefes", 1, 4, 1, "totem_of_undying", "Ölümcül darbede ayakta kalırsın. 3 dakikada bir."),
            d("s_sefer", "Sefer Yürüyüşü", 2, 0, 3, "iron_boots", "Kademe başına +%4 yürüme hızı."),
            d("s_nara", "Savaş Narası", 2, 1, 3, "goat_horn", "Öldürdüğünde yakındaki dostlar kademe başına 4 saniye güçlenir."),
            a("s_sancak", "Savaş Sancağı", 2, 2, 3, 30, "red_banner", "Yere sancak diker: 15 saniye boyunca yakınındaki dostlar güç, hız ve direnç kazanır."),
            d("s_ganimet", "Ganimet", 2, 3, 3, "gold_ingot", "Rol deneyimi kademe başına +%15, arada altın ve zümrüt düşer."),
            d("s_yemin", "Yeminli Muhafızlar", 2, 4, 1, "echo_shard", "Ruh Muhafız 5 öldürmede bir gelir; aynı anda iki muhafız olabilir."),
            a("s_titan", "Titan'ın Gazabı", 4, 0, 4, 75, "magma_block", "Göğe sıçrar, yere çakılır: dev bir şok dalgası. 10 saniye boyunca devleşir ve çok daha sert vurursun.")));
        AGAC.put(OKCU, List.of(
            a("o_uclu", "Yelpaze Atışı", 3, 0, 0, 5, "arrow", "Tek hamlede yelpaze gibi beş ok atar. Ok harcamaz."),
            d("o_goz", "Keskin Göz", 0, 0, 3, "ender_eye", "Ok hasarı kademe başına +%8."),
            d("o_menzil", "Uzak Menzil", 0, 1, 3, "spyglass", "Hedef 12 bloktan uzaktaysa kademe başına +%10 hasar."),
            a("o_delici", "Delici Işın", 0, 2, 1, 10, "spectral_arrow", "Çizgi üstündeki her düşmanı delip geçen ışıktan bir ok."),
            d("o_zayif", "Zayıf Nokta", 0, 3, 3, "target", "Kademe başına %8 ihtimalle iki kat hasar."),
            d("o_isaret", "Avcı İşareti", 0, 4, 1, "glow_ink_sac", "Vurduğun düşman işaretlenir: herkes ona %20 fazla hasar verir."),
            d("o_zehir", "Zehirli Uç", 1, 0, 3, "spider_eye", "Oklar kademe başına 2 saniye zehirler."),
            d("o_buz", "Buzlu Uç", 1, 1, 3, "blue_ice", "Oklar kademe başına 1.5 saniye yavaşlatır ve dondurur."),
            a("o_yagmur", "Ok Yağmuru", 1, 2, 2, 16, "tipped_arrow", "Baktığın yere 3 saniye boyunca ok yağdırır."),
            d("o_patlar", "Patlayıcı Uç", 1, 3, 3, "gunpowder", "Kademe başına %8 ihtimalle ok patlar (blok kırmaz)."),
            d("o_zincir", "Seken Oklar", 1, 4, 1, "firework_star", "Okla öldürdüğünde üç ruh oku yakındaki düşmanlara seker."),
            d("o_adim", "Hafif Adım", 2, 0, 3, "feather", "Kademe başına +%4 yürüme hızı."),
            d("o_kedi", "Kedi Düşüşü", 2, 1, 3, "string", "Düşme hasarı kademe başına %17 azalır; 3. kademede hiç yok."),
            a("o_takla", "Rüzgâr Taklası", 2, 2, 3, 8, "wind_charge", "Geriye sıçrar, 3 saniye görünmez olur ve hızlanırsın."),
            d("o_kacis", "Rüzgârın Nefesi", 2, 3, 3, "phantom_membrane", "Kademe başına %7 ihtimalle saldırıdan tamamen kaçarsın."),
            d("o_suru", "Sürü Lideri", 2, 4, 1, "bone", "Kurt 4 öldürmede bir gelir; aynı anda üç kurt olabilir."),
            a("o_firtina", "Fırtına Avı", 4, 0, 4, 75, "trident", "10 saniye boyunca çevrendeki bütün düşmanlara gökten şimşekli oklar iner.")));
        AGAC.put(BUYUCU, List.of(
            a("b_ates", "Ateş Küresi", 3, 0, 0, 4, "fire_charge", "Baktığın yere patlayan bir ateş küresi fırlatır."),
            d("b_ordu", "Mezar Ordusu", 0, 0, 3, "bone", "Aynı anda sahip olabileceğin iskelet sayısı kademe başına +1 (başlangıç 4)."),
            d("b_kemik", "Kemik Zırhı", 0, 1, 3, "bone_block", "İskeletlerinin canı kademe başına +8."),
            a("b_dirilis", "Diriliş", 0, 2, 1, 20, "skeleton_skull", "Topraktan iki iskelet çağırır, bütün ordunu iyileştirir."),
            d("b_celik", "Kara Çelik", 0, 3, 3, "netherite_scrap", "İskeletlerin hasarı kademe başına +2."),
            d("b_dev", "Kemik Dev", 0, 4, 1, "wither_skeleton_skull", "Her 8 öldürmede bir, baltalı dev bir kemik savaşçı doğar."),
            d("b_guc", "Yakıcı Güç", 1, 0, 3, "blaze_rod", "Büyü hasarı kademe başına +%12."),
            d("b_kor", "Kor", 1, 1, 3, "magma_cream", "Büyülerin kademe başına 3 saniye yakar."),
            a("b_simsek", "Zincir Şimşek", 1, 2, 2, 9, "lightning_rod", "Düşmandan düşmana seken şimşek; altı hedefe kadar."),
            d("b_akis", "Büyü Akışı", 1, 3, 3, "lapis_lazuli", "Bekleme süreleri kademe başına %8 kısalır."),
            d("b_patlama", "Zincirleme Patlama", 1, 4, 1, "tnt", "Büyüyle ölen düşman patlayıp çevresini de yakar."),
            d("b_buzderi", "Buz Derisi", 2, 0, 3, "packed_ice", "Kademe başına +2 zırh; sana vuranlar yavaşlar."),
            d("b_ruh", "Ruh Emici", 2, 1, 3, "soul_lantern", "Öldürdüğünde kademe başına 1.5 can kazanırsın."),
            a("b_buz", "Buz Halkası", 2, 2, 3, 14, "snowball", "Çevrendeki düşmanları 4 saniye buza hapseder."),
            d("b_kalkan", "Büyü Kalkanı", 2, 3, 3, "amethyst_shard", "Aldığın hasar kademe başına %6 azalır."),
            d("b_adim", "Boyut Adımı", 2, 4, 1, "ender_pearl", "Canın %30'un altına inince güvenli bir yere ışınlanırsın. Dakikada bir."),
            a("b_meteor", "Kara Meteor", 4, 0, 4, 80, "crying_obsidian", "Gökten dev bir meteor çağırır. Düştüğü yerde ne varsa savrulur ve yanar.")));
        AGAC.put(DESTEKCI, List.of(
            a("d_dalga", "Şifa Dalgası", 3, 0, 0, 10, "glistering_melon_slice", "Kendini ve çevrendeki dostları iyileştirir."),
            d("d_el", "Şifalı Eller", 0, 0, 3, "golden_carrot", "Bütün iyileştirmelerin kademe başına +%15."),
            d("d_aura", "Yenilenme Halesi", 0, 1, 3, "ghast_tear", "Yakındaki dostlar 4 saniyede bir kademe kadar can kazanır."),
            a("d_kalkan", "Işık Kalkanı", 0, 2, 1, 18, "golden_apple", "Dostlara 8 kalplik altın kalkan ve direnç verir."),
            d("d_arinma", "Arınma", 0, 3, 3, "milk_bucket", "İyileştirmelerin kademe başına bir kötü etkiyi siler."),
            d("d_melek", "Melek Dokunuşu", 0, 4, 1, "totem_of_undying", "Yanında ölmek üzere olan dostu 3 dakikada bir kurtarır."),
            d("d_saglam", "Sağlam Totem", 1, 0, 3, "oak_log", "Totemin kademe başına 4 saniye daha uzun durur."),
            d("d_bereket", "Bereket", 1, 1, 3, "bread", "Yakındaki dostlar daha yavaş acıkır, zamanla doyar."),
            a("d_totem", "Şifa Totemi", 1, 2, 2, 25, "campfire", "Yere totem diker: çevresindeki dostları iyileştirir, düşmanları yavaşlatır."),
            d("d_kutsal", "Kutsal Öfke", 1, 3, 3, "glowstone_dust", "Işık hasarın kademe başına +%15; ölümsüzlere iki kat."),
            d("d_peri", "Peri Halkası", 1, 4, 1, "torchflower", "İki periye kadar çağırabilirsin ve periler daha çok iyileştirir."),
            d("d_tempo", "Tempo", 2, 0, 3, "sugar", "Sen ve yakındaki dostlar kademe başına +%3 hızlanır."),
            d("d_cesaret", "Cesaret", 2, 1, 3, "red_dye", "Yakındaki dostların verdiği hasar kademe başına +%5."),
            a("d_mars", "Zafer Marşı", 2, 2, 3, 28, "note_block", "12 saniye boyunca dostlara güç, hız ve yüksek zıplama."),
            d("d_kader", "Ortak Kader", 2, 3, 3, "lead", "Yakındaki dostların aldığı hasar kademe başına %5 azalır."),
            d("d_zincir", "Işık Zinciri", 2, 4, 1, "iron_chain", "Işık okların vurduğu düşmanı yere bağlar."),
            a("d_lutuf", "Göksel Lütuf", 4, 0, 4, 80, "beacon", "Gökten 10 saniye ışık yağar: dostlar durmadan iyileşir, düşmanlar yanar.")));
    }
    public List<Dugum> agac() { return AGAC.get(this); }
    public static Dugum dugum(String id) { for (var l : AGAC.values()) for (Dugum d : l) if (d.id.equals(id)) return d; return null; }
    public Dugum slot(int s) { for (Dugum d : agac()) if (d.slot == s) return d; return null; }
    public static final String[] SET_AD = {"Nöbetçi", "Boynuzlu Fatih", "Kor Titan", "Orman İzcisi", "Gece Şahini", "Fırtına Avcısı", "Çırak", "Ruh Çağıran", "Boyut Efendisi", "Köy Şifacısı", "Güneş Rahibi", "Yıldız Meleği"};
    public static final String[] SILAH_AD = {"Nöbetçi Kılıcı", "Fatih Baltası", "Titan Kılıcı", "İzci Yayı", "Şahin Yayı", "Fırtına Yayı", "Çırak Asası", "Kafatası Asası", "Boyut Asası", "Şifacı Değneği", "Güneş Asası", "Yıldız Asası"};
    public String setAd(int t) { return SET_AD[ordinal() * 3 + t - 1]; }
    public String silahAd(int t) { return SILAH_AD[ordinal() * 3 + t - 1]; }
    public static final int[] SET_SEVIYE = {0, 1, 8, 20};
    public static final String[] SET_BEDEL = {"", "8 deri, 4 demir", "16 demir, 8 altın, 4 elmas", "8 elmas, 2 netherit külçesi, 4 zümrüt"};
}
