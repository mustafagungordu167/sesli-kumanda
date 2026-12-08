import com.mug.kumanda.Komutlar;
import java.util.Arrays;

/** Bilgisayarda komut çözücüyü sınar. Çalıştırma: javac -d out src/main/java/com/mug/kumanda/Komutlar.java kontrol/KomutKontrol.java && java -cp out KomutKontrol */
public class KomutKontrol {
    static int hata = 0;

    static void bekle(String soz, String beklenen) {
        String c = Komutlar.bul(Arrays.asList(soz));
        boolean ok = beklenen == null ? c == null : beklenen.equals(c);
        if (!ok) { hata++; System.out.println("HATA: \"" + soz + "\" -> " + c + " (beklenen " + beklenen + ")"); }
    }

    public static void main(String[] a) {
        bekle("Sonraki sayfa", "SONRAKI");
        bekle("sayfayı çevir", "SONRAKI");
        bekle("Önceki sayfa", "ONCEKI");
        bekle("geri", "GERI");
        bekle("Ana ekran", "EV");
        bekle("YouTube'u aç", "AC:youtube");
        bekle("WhatsApp aç", "AC:whatsapp");
        bekle("sesi aç", "SES_AC");
        bekle("sesi kıs", "SES_KIS");
        bekle("kitabı aç", "KITAP");
        bekle("uyu", "UYU");
        bekle("Uyan", "UYAN");
        bekle("numaraları göster", "NUM_AC");
        bekle("numaraları gizle", "NUM_KAPAT");
        bekle("yedi", "TIK:7");
        bekle("7", "TIK:7");
        bekle("on iki", "TIK:12");
        bekle("yediye bas", "TIK:7");
        bekle("7'ye dokun", "TIK:7");
        bekle("yedi numara", "TIK:7");
        bekle("yirmi üç", "TIK:23");
        bekle("yediyi basılı tut", "BASILI:7");
        bekle("biraz", null);
        bekle("onu aç", "AC:onu"); // sayı sanılmasın; uygulama bulunamazsa sesli söyler
        bekle("Yaz Barış Manço", "YAZ:Barış Manço");
        bekle("yaz YouTube aç", "YAZ:YouTube aç");
        bekle("ara", "ENTER");
        bekle("sil", "SIL_KELIME");
        bekle("hepsini sil", "SIL_HEPSI");
        bekle("yakınlaştır", "YAKIN");
        bekle("uzaklaştır", "UZAK");
        bekle("klavyeyi kapat", "KLAVYE_KAPAT");
        bekle("sağa", "SONRAKI");
        bekle("Sola kaydır", "ONCEKI");
        bekle("Kaydır", "ASAGI");
        bekle("yukarı kaydır", "YUKARI");
        bekle("aşağıya", "ASAGI");
        // kayıtlarda gerçekten duyulan yanlışlar
        bekle("aydır", "ASAGI");
        bekle("Haydar", "ASAGI");
        bekle("dayıdır", "ASAGI");
        bekle("Greyder", null);
        bekle("beri", "GERI");
        bekle("sağ ol", null);
        bekle("durdur", "MEDYA_DUR");
        bekle("dur dur", "MEDYA_DUR");
        bekle("oynat", "MEDYA_OYNAT");
        bekle("ızgara", "IZGARA");
        bekle("Izgara", "IZGARA");
        bekle("ızgarayı kapat", "NUM_KAPAT");
        bekle("yedi sağa", "KAY:7:SONRAKI");
        bekle("yediyi sağa kaydır", "KAY:7:SONRAKI");
        bekle("on iki kaydır", "KAY:12:ASAGI");
        bekle("3 yukarı", "KAY:3:YUKARI");
        bekle("kutsal kitap yaz", "YAZ:kutsal kitap");
        bekle("Kutsal Kitap yaz", "YAZ:Kutsal Kitap");
        bekle("30 aşırı kaydır", "KAY:30:ASAGI");
        bekle("fotoğraflar uygulamasını aç", "AC:fotoğraflar");
        if (!Komutlar.ayniUygulama("googlechrome", "Chrome")) { hata++; System.out.println("HATA: googlechrome eşleşmedi"); }
        bekle("Paydaş", "ASAGI");
        bekle("paylaş", "ASAGI");
        bekle("ekranı aç", "EKRAN_AC");
        bekle("ekranı kapat", "EKRAN_KAPAT");
        bekle("ana ekran", "EV");
        bekle("cevap ver", "CEVAP");
        bekle("aramayı aç", "CEVAP");
        bekle("aramayı kapat", "ARAMA_KAPAT");
        bekle("bir daha", "TEKRAR");
        bekle("tekrar", "TEKRAR");
        bekle("biraz kaydır", "ASAGI_AZ");
        bekle("az aşağı", "ASAGI_AZ");
        bekle("biraz yukarı", "YUKARI_AZ");
        bekle("uyku modu", "UYU");
        bekle("dinlemeyi durdur", "UYU");
        bekle("Ayhan", "UYAN");
        bekle("oyan", "UYAN");
        bekle("dinle", "UYAN");
        bekle("uyar", "UYAN");
        bekle("bugün hava çok güzel", null);
        bekle("YouTube açılıyor", null); // kendi sesli cevabını komut sanmasın
        if (!Komutlar.ayniUygulama("youtubeu", "YouTube")) { hata++; System.out.println("HATA: youtubeu eşleşmedi"); }
        if (Komutlar.ayniUygulama("ma", "Mail")) { hata++; System.out.println("HATA: çok kısa ad eşleşti"); }
        System.out.println(hata == 0 ? "TAMAM: tüm kontroller geçti" : hata + " hata");
        System.exit(hata == 0 ? 0 : 1);
    }
}
