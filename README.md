# ÇınarCraft

Launcher’da iki ayrı sürüm vardır, içerikleri birbirine karışmaz. İkisi de Fabric / Minecraft 26.3.

- **ÇınarCraft - RPG**: rol sistemi (Savaşçı, Okçu, Büyücü, Destekçi) ve ortak arayüz. Para, Manhunt ve dünya oluşumu modları yoktur.
- **ÇınarCraft - Manhunt**: Saldıran – Ölü – Kaçan taraf seçimi, market, görevler, şans kasaları, zar, jackpot, klon, kostümler ve dünya oluşumu.

Paketler ayrı oyun klasörlerine kurulur (`cinarcraft-instances/rpg` ve `cinarcraft-instances/manhunt`). Eski `1.3` klasörü ve dünyaları silinmez. Java, oyun dosyaları ve seçilen paket otomatik indirilir; indirmeler SHA-256 ile doğrulanır.


## 1.4.2 — Giriş, koruma ve kontrolcü
- **Giriş şifresi:** Launcher ve oyun, şifre girilmeden açılmaz. Şifre bir kez doğru girilince o bilgisayarda tekrar sorulmaz. Oyuncu adı = oyuncunun kendi adı; şifre tektir.
- **Kurcalama koruması:** Her .jar'da çekirdek sınıfların SHA-256 özetleri saklanır; jar değiştirilirse giriş kapanır. Hata ayıklama bilgisi silinerek kod okunması zorlaştırılmıştır. (Not: Hiçbir yöntem bir .jar'ı tümüyle çözülemez yapamaz; bu koruma izinsiz değişikliği caydırır.)
- **Kontrolcü (gamepad) desteği:** SDL üzerinden; sol çubuk hareket, sağ çubuk kamera. Ayarlar > Kontrolcü ekranından bütün düğmeler yeniden atanabilir (ölü bölge, hassasiyet, ters Y, çubuk seçimi dâhil).
- Spawn base her iki sürümden de kaldırıldı.

[Güncel Mac yükleyicisi](indir/CinarCraft-Guncel-Mac.dmg) · [Güncel Windows yükleyicisi](indir/CinarCraft-Guncel-Windows.exe) · [Launcher JAR](guncelleme/CinarCraft.jar) · [Manhunt JAR](guncelleme/paketler/manhunt/CinarCraft-Manhunt.jar) · [RPG JAR](guncelleme/paketler/rpg/CinarCraft-RPG.jar)

Menü müziği: Two Bards – “Start the Game”. Hakları sahibine aittir.

Yeni JAR dosyalarını `guncelleme/paketler/manhunt/` veya `guncelleme/paketler/rpg/` klasörüne yüklemek manifestin Actions ile otomatik güncellenmesini sağlar.

Launcher kaynakları: `kaynak/src`, arayüz: `kaynak/ui`. Mod kaynakları `kaynak/mod` ve RPG JAR içindeki `src_ek/` klasöründedir; üçüncü taraf lisansları JAR içindeki NOTICE.txt dosyasındadır.
