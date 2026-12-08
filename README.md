# Sesli Kumanda

**Android tableti ve telefonu yalnızca Türkçe sesle kullanmak için ücretsiz, açık kaynak bir uygulama.**

Elini kullanamayan, ama konuşabilen insanlar için yapıldı: felç, ALS, omurilik yaralanması, ileri yaş ya da titreme nedeniyle ekrana dokunmakta zorlananlar. Hazır sesli asistanlar çoğunlukla İngilizce komut bekliyor ya da "uygulama aç" gibi tek bir işten öteye geçmiyor. Sesli Kumanda ise ekrandaki her şeyi Türkçe sözle yönetmeye çalışır: kitap sayfası çevirmek, video durdurmak, bir düğmeye basmak, arama kutusuna yazı yazmak.

> *English: Sesli Kumanda ("voice remote") lets people who cannot use their hands control an Android tablet or phone entirely with Turkish voice commands. It uses Android's accessibility service and on-device speech recognition. Free, open source, MIT licensed.*

<p>
  <img src="docs/ana.png" width="49%" alt="Ana ekran: aç/kapat anahtarı ve ayarlar">
  <img src="docs/kurulum.png" width="49%" alt="Kurulum ve izinler: her izin yeşil onaylı">
</p>
<p>
  <img src="docs/numaralar.png" width="49%" alt="Numaraları göster: her düğmede sarı numara">
  <img src="docs/izgara.png" width="49%" alt="Izgara: ekran 40 numaralı kareye bölünür">
</p>

## Neden?

Bu uygulama, yalnızca başını oynatabilen ve konuşabilen bir arkadaşımız için başladı. Kitap okumayı seviyor ama sayfa çevirmek için her seferinde birinin yanına gelmesi gerekiyordu. Denediğimiz hazır çözümler ya Türkçe anlamıyordu, ya da her sözü sohbet sanıp cevap vermeye çalışıyordu.

Teknoloji, bağımsız yaşamanın en güçlü araçlarından biri olabilir; ama ancak herkes kullanabildiğinde. Sesli Kumanda, Türkçe konuşan engelli bireylerin bir tableti başkasına ihtiyaç duymadan kullanabilmesi için atılmış küçük bir adım.

## Neler yapabilir?

| Söyleyin | Ne olur |
|---|---|
| **Sağa / Sola** | Sonraki / önceki sayfa (kitap okuyucular, galeri) |
| **Kaydır / Yukarı** | Sayfayı aşağı / yukarı kaydırır |
| **Biraz kaydır / Biraz yukarı** | Az kaydırır |
| **YouTube'u aç**, **Kitabı aç** | Uygulamayı açar |
| **Geri**, **Ana ekran**, **Bildirimler** | Tabletin düğmeleri |
| **Numaraları göster** → **Yedi** | Ekrandaki her düğmeye numara verir, söylenen numaraya dokunur |
| **Yedi kaydır** | 7 numaralı alanın içini kaydırır |
| **Izgara** | Düğme olmayan yerler için ekranı numaralı karelere böler |
| **Kutsal kitap yaz** → **Ara** | Seçili kutuya yazar, arar |
| **Sil / Hepsini sil** | Yazılanı siler |
| **Durdur / Oynat** | Videoyu, müziği durdurur, başlatır |
| **Sesi aç / Sesi kıs** | Ses düzeyi |
| **Yakınlaştır / Uzaklaştır** | İki parmakla büyütme gibi |
| **Ekranı aç / Ekranı kapat** | Ekranı uyandırır, kilitler |
| **Cevap ver / Aramayı kapat** | Gelen aramalar |
| **Bir daha** | Son komutu tekrarlar |
| **Uyu / Uyan** | Dinlemeye ara verir, geri döner |

Ekranın altındaki küçük şerit, uygulamanın ne duyduğunu gösterir: yeşil ✓ anladı, gri ? anlamadı. Yanlış duyulan sözler (ör. "kaydır" yerine "Haydar") için benzer sözler de kabul edilir.

Tableti engelli olmayan biri de kullanıyorsa, ana ekrandaki büyük anahtarla ya da bildirimdeki **Kapat** düğmesiyle uygulama tek dokunuşla kapatılır; tablet normal hâline döner.

## Kurulum

1. [Sürümler (Releases)](../../releases) sayfasından `SesliKumanda.apk` dosyasını indirip tablete atın.
2. Dosyaya dokunup kurun. "Play Protect" uyarısı çıkarsa **Ayrıntılar > Yine de yükle**. Tamamen engellerse: Play Store > profil > Play Protect > ⚙ > taramayı geçici olarak kapatın (Samsung'da ayrıca Ayarlar > Güvenlik ve gizlilik > Otomatik Engelleyici).
3. Sesli Kumanda'yı açın, **Kurulum ve izinler**e girin. Her satır yeşil ✓ olana kadar **Düzelt**e dokunun.
4. Erişilebilirlik anahtarı gri ve açılmıyorsa: bir kez açmayı deneyin, sonra Ayarlar > Uygulamalar > Sesli Kumanda > sağ üst **⋮** > **Kısıtlı ayarlara izin ver**.

Gereken: Android 11 ve üstü, Türkçe ses tanıma (Google uygulaması).

## Gizlilik

- Uygulama ekranı **yalnızca komutu yerine getirmek için** okur; hiçbir şeyi bir yere göndermez, internet izni yoktur.
- Ses tanımayı tabletin kendi ses tanıma hizmeti (genellikle Google) yapar; bu hizmetin kendi gizlilik kuralları geçerlidir.
- Komutları kişiye göre iyileştirmek için duyulan kısa sözler tabletin içinde bir dosyaya yazılır. Anlaşılmayan uzun cümleler (odadaki konuşmalar) yazılmaz. Dosya yalnızca siz **Kayıtları gönder**e basarsanız paylaşılır.

## Bilinen sorunlar

- Video sesli oynarken mikrofon videonun sesini de duyar; komutlar zor anlaşılabilir.
- Bazı tabletlerde ses tanıma her başladığında video kısa süre durabilir.

Fikirleriniz ve hata bildirimleriniz için [Issues](../../issues) sayfasını kullanabilirsiniz.

## Geliştirenler için

Saf Java, dış kütüphane yok. Komut çözücü (`Komutlar.java`) Android'den bağımsızdır ve sınanabilir:

```sh
./gradlew assembleDebug        # APK: build/outputs/apk/debug/
javac -encoding UTF-8 -d out src/main/java/com/mug/kumanda/Komutlar.java kontrol/KomutKontrol.java
java -cp out KomutKontrol      # "TAMAM: tüm kontroller geçti"
```

| Dosya | Görevi |
|---|---|
| `KumandaServisi.java` | Erişilebilirlik servisi: dinler, komutu uygular (kaydırma, dokunma, yazma) |
| `Komutlar.java` | Türkçe sözü komuta çevirir; sayılar, benzer sözler |
| `NumaraKatmani.java` | Ekrandaki numaralar, ızgara ve "ne duydum" şeridi |
| `AnaEkran.java`, `KurulumEkrani.java` | Ayarlar ve izin kontrol listesi |
| `Kayit.java` | Duyulan sözlerin kaydı ve paylaşımı |

Yeni bir komut ya da eş anlamlı söz eklemek için `Komutlar.java`'ya ekleyip `kontrol/KomutKontrol.java`'ya bir sınama satırı yazmanız yeterli.

## Lisans

[MIT](LICENSE): dilediğiniz gibi kullanabilir, değiştirebilir, dağıtabilirsiniz.
