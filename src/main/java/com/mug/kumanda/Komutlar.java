package com.mug.kumanda;

import java.util.List;
import java.util.Locale;

/** Konuşmayı komuta çevirir. Android'e bağlı değil, bilgisayarda da sınanır (kontrol/KomutKontrol.java). */
public class Komutlar {
    static final Locale TR = Locale.forLanguageTag("tr-TR");

    /** Ses tanımanın verdiği seçeneklerden ilk anlaşılanı döner: "SONRAKI", "AC:youtube" ... ya da null. */
    public static String bul(List<String> secenekler) {
        if (secenekler == null) return null;
        for (String s : secenekler) {
            String k = cevir(s);
            if (k != null) return k;
        }
        for (String s : secenekler) { // tam eşleşme yoksa yanlış duyulmuş olabilir: "aydır" -> kaydır
            String k = benzer(s);
            if (k != null) return k;
        }
        return null;
    }

    /** Sık yanlış duyulan sabit sözler; ses tanımaya da "bunları bekle" diye verilir. */
    static final String[][] SOZLER = {
            {"sağa", "SONRAKI"}, {"sola", "ONCEKI"}, {"kaydır", "ASAGI"}, {"aşağı", "ASAGI"}, {"yukarı", "YUKARI"},
            {"geri", "GERI"}, {"geri dön", "GERI"}, {"ana ekran", "EV"}, {"ana sayfa", "EV"},
            {"durdur", "MEDYA_DUR"}, {"oynat", "MEDYA_OYNAT"}, {"ızgara", "IZGARA"},
            {"numaraları göster", "NUM_AC"}, {"numaraları gizle", "NUM_KAPAT"},
            {"yakınlaştır", "YAKIN"}, {"uzaklaştır", "UZAK"}, {"sesi aç", "SES_AC"}, {"sesi kıs", "SES_KIS"}};

    public static java.util.ArrayList<String> ipuclari() {
        java.util.ArrayList<String> l = new java.util.ArrayList<>();
        for (String[] s : SOZLER) l.add(s[0]);
        return l;
    }

    /** Söz bir sabit söze 1-2 harf farkla benziyorsa onu döner. Kısa sözlerde yalnız 1 harf fark kabul. */
    static String benzer(String ham) {
        String m = ham.toLowerCase(TR).replaceAll("[.,!?]", " ").replaceAll("\\s+", " ").trim();
        if (m.isEmpty() || m.split(" ").length > 3) return null;
        String kod = null;
        int enIyi = Integer.MAX_VALUE;
        for (String[] s : SOZLER) {
            int d = fark(m, s[0]);
            if (d <= Math.min(2, s[0].length() / 3) && d < enIyi) { enIyi = d; kod = s[1]; }
        }
        return kod;
    }

    /** İki söz arasındaki harf farkı (eklenen, silinen, değişen harf sayısı). */
    static int fark(String a, String b) {
        int[] once = new int[b.length() + 1], simdi = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) once[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            simdi[0] = i;
            for (int j = 1; j <= b.length(); j++)
                simdi[j] = Math.min(Math.min(simdi[j - 1], once[j]) + 1, once[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
            int[] t = once; once = simdi; simdi = t;
        }
        return once[b.length()];
    }

    /** "yedi sağa", "yediyi kaydır" -> KAY:7:SONRAKI; yön sözü yoksa ya da sayı yoksa null. */
    static String sayiliKaydir(String m) {
        String yon = null;
        StringBuilder kalan = new StringBuilder();
        for (String t : m.split(" ")) {
            String y = t.equals("sağa") || t.equals("sağ") ? "SONRAKI" : t.equals("sola") || t.equals("sol") ? "ONCEKI"
                    : t.equals("yukarı") ? "YUKARI" : t.equals("aşağı") || t.equals("aşırı") || t.equals("kaydır") ? "ASAGI" : null;
            if (y == null) kalan.append(t).append(' ');
            else if (yon == null || yon.equals("ASAGI")) yon = y; // "yediyi sağa kaydır": sağa baskın
        }
        int n = yon == null ? 0 : sayi(kalan.toString());
        return n > 0 ? "KAY:" + n + ":" + yon : null;
    }

    static final List<String> UYU = java.util.Arrays.asList("uyu", "kumanda uyu", "uyku", "uyku modu",
            "dinlemeyi bırak", "dinlemeyi durdur", "ara ver");
    static final List<String> UYAN = java.util.Arrays.asList("uyan", "kumanda uyan", "uyanık", "uyan artık", "uyansana",
            "dinle", "beni dinle", "dinlemeye başla", "ayhan", "uyandın mı");

    static String cevir(String ham) {
        String m = ham.toLowerCase(TR).replaceAll("[.,!?]", " ").replaceAll("\\s+", " ").trim();
        if (m.isEmpty()) return null;
        // uyutmak sıkı (yanlışlıkla uyumasın), uyandırmak cömert (uykudan çıkamazsa arkadaş takılı kalır)
        if (UYU.contains(m)) return "UYU";
        if (UYAN.contains(m) || (m.length() <= 6 && fark(m, "uyan") <= 1)) return "UYAN";
        // "yaz ..." en önde: yazılacak metin başka komut sanılmasın; büyük/küçük harf korunur
        String duz = ham.trim().replaceAll("\\s+", " ");
        if (m.startsWith("yaz ")) return "YAZ:" + duz.substring(4);
        // sözün başı bazen kesiliyor ("yaz" kayboluyor); sonda "yaz" daha güvenli: "kutsal kitap yaz"
        if (m.endsWith(" yaz") && duz.length() > 4) return "YAZ:" + duz.substring(0, duz.length() - 4);
        // "... aç" uygulama açma kuralından önce gelmeli
        if (m.equals("ekranı aç") || m.equals("ekran aç") || m.equals("ekranı yak")) return "EKRAN_AC";
        if (m.equals("ekranı kapat") || m.equals("ekran kapat") || m.equals("ekranı kilitle")) return "EKRAN_KAPAT";
        if (m.equals("cevap ver") || m.equals("aramayı aç") || m.equals("aramayı cevapla") || m.equals("telefonu aç")) return "CEVAP";
        if (m.equals("aramayı kapat") || m.equals("telefonu kapat") || m.equals("aramayı bitir")) return "ARAMA_KAPAT";
        if (m.equals("bir daha") || m.equals("tekrar") || m.equals("yine") || m.equals("tekrarla")) return "TEKRAR";
        if (m.startsWith("biraz ") || m.startsWith("az ") || m.startsWith("azıcık ")) {
            if (m.contains("kaydır") || m.contains("aşağı")) return "ASAGI_AZ";
            if (m.contains("yukarı")) return "YUKARI_AZ";
        }
        if (m.contains("ızgara")) return m.contains("kapat") || m.contains("gizle") ? "NUM_KAPAT" : "IZGARA";
        if (m.contains("durdur") || m.equals("dur") || m.equals("duraklat")) return "MEDYA_DUR";
        if (m.equals("oynat") || m.equals("devam et") || m.equals("başlat")) return "MEDYA_OYNAT";
        if (m.contains("numara")) {
            if (m.contains("gizle") || m.contains("kapat") || m.contains("kaldır")) return "NUM_KAPAT";
            if (m.contains("göster") || m.contains("aç")) return "NUM_AC";
        }
        boolean basili = m.contains("basılı");
        int n = sayi(m.replace("basılı", " ").replace("tut", " "));
        if (n > 0) return (basili ? "BASILI:" : "TIK:") + n;
        String kay = sayiliKaydir(m);
        if (kay != null) return kay;
        if (m.contains("klavye")) return "KLAVYE_KAPAT";
        if (m.contains("yakınlaştır") || m.equals("büyüt")) return "YAKIN";
        if (m.contains("uzaklaştır") || m.equals("küçült")) return "UZAK";
        if (m.equals("ara") || m.equals("gönder") || m.equals("arama yap")) return "ENTER";
        if (m.equals("hepsini sil") || m.equals("tümünü sil")) return "SIL_HEPSI";
        if (m.equals("sil") || m.contains("kelimeyi sil")) return "SIL_KELIME";
        if (m.startsWith("ses")) {
            if (m.contains("kıs") || m.contains("azalt") || m.contains("düşür")) return "SES_KIS";
            if (m.contains("aç") || m.contains("artır") || m.contains("yükselt")) return "SES_AC";
        }
        // kısa, kolay söylenen sözler: sağa = sonraki (sayfa sağdan gelir), sola = önceki; kaydır = aşağı
        // ("in" tek hece olduğu için ses tanıma hiç yakalamadı, "aşağı" bazen "Ayşe" duyuldu)
        if (m.equals("sağa") || m.equals("sağ") || m.startsWith("sağa ")) return "SONRAKI";
        if (m.equals("sola") || m.equals("sol") || m.startsWith("sola ")) return "ONCEKI";
        if (m.equals("kaydır") || m.equals("aşağı kaydır")) return "ASAGI";
        // kayıtlarda "kaydır" yerine duyulanlar: baştaki "k" p/g'ye dönüyor, ses tanıma yaygın kelimeyi seçiyor
        if (java.util.Arrays.asList("paylaş", "paydos", "paydaş", "gayler", "gaylar", "payit", "kayder").contains(m)) return "ASAGI";
        if (m.contains("önceki") || m.contains("geri sayfa") || m.contains("sayfa geri")) return "ONCEKI";
        if (m.contains("sonraki") || m.contains("ileri") || m.contains("çevir") || m.equals("devam")) return "SONRAKI";
        if (m.contains("ana ekran") || m.contains("ana sayfa")) return "EV";
        if (m.contains("son uygulama")) return "SON";
        if (m.contains("bildirim")) return "BILDIRIM";
        if (m.equals("geri") || m.equals("geri git") || m.equals("geri dön")) return "GERI";
        if (m.contains("aşağı")) return "ASAGI";
        if (m.contains("yukarı")) return "YUKARI";
        if (m.equals("kitap") || m.startsWith("kitab") || m.startsWith("kitap ")) return "KITAP";
        if (m.endsWith(" aç") || m.endsWith(" açar mısın") || m.endsWith(" açın")) {
            String ad = m.substring(0, m.lastIndexOf(" aç"));
            ad = ad.replaceAll(" uygulama\\p{L}*$", "");  // "fotoğraflar uygulamasını" -> "fotoğraflar"
            ad = ad.replaceAll("['’].*$", "");   // "youtube'u" -> "youtube"
            ad = sadele(ad);
            if (!ad.isEmpty()) return "AC:" + ad;
        }
        return null;
    }

    static final String[] BIRLER = {"bir", "iki", "üç", "dört", "beş", "altı", "yedi", "sekiz", "dokuz"};
    static final String[] ONLAR = {"on", "yirmi", "otuz", "kırk", "elli", "altmış", "yetmiş", "seksen", "doksan"};
    static final List<String> EKLER = java.util.Arrays.asList("", "e", "a", "ye", "ya", "i", "ı", "u", "ü", "yi", "yı", "yu", "yü");
    static final List<String> DOLGU = java.util.Arrays.asList("numara", "numaraya", "numarayı", "numaralı", "tıkla", "bas", "dokun");

    /** "yedi", "7", "on iki", "yediye bas", "7 numara" -> sayı; söz yalnız sayıdan oluşmuyorsa 0. */
    static int sayi(String m) {
        int top = 0;
        boolean bulundu = false;
        for (String t : m.trim().split(" ")) {
            if (t.isEmpty() || DOLGU.contains(t)) continue;
            t = t.replaceAll("['’].*$", "");
            int d = kelimeSayi(t);
            if (d <= 0) return 0;
            top += d;
            bulundu = true;
        }
        return bulundu && top < 1000 ? top : 0;
    }

    static int kelimeSayi(String t) {
        if (t.matches("\\d+")) return Integer.parseInt(t);
        for (int i = 0; i < 9; i++) {
            if (t.startsWith(ONLAR[i]) && EKLER.contains(t.substring(ONLAR[i].length()))) return (i + 1) * 10;
            if (t.startsWith(BIRLER[i]) && EKLER.contains(t.substring(BIRLER[i].length()))) return i + 1;
        }
        return 0;
    }

    /** Uygulama adlarını karşılaştırmak için: küçük harf, yalnız harf ve rakam. */
    public static String sadele(String s) {
        return s.toLowerCase(TR).replaceAll("[^\\p{L}\\p{N}]", "");
    }

    /** "youtubeu" ile "youtube" eşleşsin diye iki yönlü başlangıç kontrolü. */
    public static boolean ayniUygulama(String soylenen, String etiket) {
        String e = sadele(etiket);
        if (e.isEmpty() || soylenen.length() < 3) return false;
        // "googlechrome" içinde "chrome" geçer; çok kısa adlar yanlış eşleşmesin diye en az 4 harf
        return soylenen.startsWith(e) || e.startsWith(soylenen) || (e.length() >= 4 && soylenen.contains(e));
    }
}
