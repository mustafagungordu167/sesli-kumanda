package com.mug.kumanda;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import static com.mug.kumanda.Arayuz.*;

/** Ana ekran: büyük aç/kapat anahtarı, ayarlar, komut listesi ve kurulum. */
public class AnaEkran extends Activity {
    private Switch anaAnahtar;
    private TextView anaBaslik, anaAciklama, kayitDugme;
    private LinearLayout uyari;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(this, 28), dp(this, 28), dp(this, 28), dp(this, 28));

        // başlık
        LinearLayout ust = new LinearLayout(this);
        ust.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        ust.addView(logo, new LinearLayout.LayoutParams(dp(this, 60), dp(this, 60)));
        LinearLayout ad = new LinearLayout(this);
        ad.setOrientation(LinearLayout.VERTICAL);
        ad.setPadding(dp(this, 16), 0, 0, 0);
        ad.addView(yazi(this, "Sesli Kumanda", 28, KOYU, true));
        ad.addView(yazi(this, "Tableti Türkçe sesle kullanın", 15, GRI, false));
        ust.addView(ad);
        l.addView(ust);

        // kurulum eksikse uyarı
        uyari = kart(this, true);
        uyari.setBackground(yuvarlak(this, Color.rgb(255, 243, 224), 16, Color.rgb(255, 204, 128)));
        uyari.addView(yazi(this, "⚠  Kurulum tamamlanmadı. Düzeltmek için dokunun.", 17, Color.rgb(150, 80, 0), true));
        uyari.setOnClickListener(v -> startActivity(new Intent(this, KurulumEkrani.class)));
        l.addView(uyari, bosluk(this, 20));

        // büyük aç/kapat kartı
        LinearLayout buyuk = kart(this, true);
        buyuk.setPadding(dp(this, 22), dp(this, 22), dp(this, 22), dp(this, 22));
        ImageView mik = new ImageView(this);
        mik.setImageResource(R.drawable.ic_bildirim);
        mik.setBackground(yuvarlak(this, MAVI, 28, 0));
        mik.setPadding(dp(this, 13), dp(this, 13), dp(this, 13), dp(this, 13));
        buyuk.addView(mik, new LinearLayout.LayoutParams(dp(this, 56), dp(this, 56)));
        LinearLayout bm = new LinearLayout(this);
        bm.setOrientation(LinearLayout.VERTICAL);
        bm.setPadding(dp(this, 18), 0, dp(this, 12), 0);
        anaBaslik = yazi(this, "", 24, KOYU, true);
        anaAciklama = yazi(this, "", 15, GRI, false);
        bm.addView(anaBaslik);
        bm.addView(anaAciklama);
        buyuk.addView(bm, new LinearLayout.LayoutParams(0, -2, 1));
        anaAnahtar = anahtar(this, Ayarlar.al(this, Ayarlar.ACIK), 1.4f);
        anaAnahtar.setOnCheckedChangeListener((s, acik) -> {
            if (acik == Ayarlar.al(this, Ayarlar.ACIK)) return; // onResume'daki eşitleme; değişiklik yok
            Ayarlar.koy(this, Ayarlar.ACIK, acik);
            if (KumandaServisi.ornek != null) KumandaServisi.ornek.ayarDegisti();
            anaYazilar();
        });
        buyuk.addView(anaAnahtar);
        l.addView(buyuk, bosluk(this, 20));

        // ayarlar
        TextView baslik = yazi(this, "AYARLAR", 13, GRI, true);
        l.addView(baslik, bosluk(this, 24));
        LinearLayout ayar = kart(this, false);
        ayar.setPadding(dp(this, 20), dp(this, 4), dp(this, 20), dp(this, 4));
        String[][] liste = {
                {Ayarlar.TIK, "Tık sesi", "Komut anlaşılınca kısa bir ses"},
                {Ayarlar.SERIT, "Ne duydum şeridi", "Ekranın altında duyduğu sözü gösterir"},
                {Ayarlar.BIP, "Bip sesini engelle", "Dinlerken bildirim seslerini kısar"},
                {Ayarlar.ACILISTA, "Tablet açılınca başla", "Yeniden başlatınca kendiliğinden dinlesin"}};
        for (int i = 0; i < liste.length; i++) {
            String anahtarAdi = liste[i][0];
            Switch s = anahtar(this, Ayarlar.al(this, anahtarAdi));
            s.setOnCheckedChangeListener((v, acik) -> {
                Ayarlar.koy(this, anahtarAdi, acik);
                if (KumandaServisi.ornek != null) KumandaServisi.ornek.ayarDegisti();
            });
            if (i > 0) ayar.addView(ayirac(this));
            ayar.addView(satir(this, liste[i][1], liste[i][2], s));
        }
        l.addView(ayar, bosluk(this, 8));

        // alt düğmeler
        LinearLayout alt = new LinearLayout(this);
        LinearLayout.LayoutParams yarim = new LinearLayout.LayoutParams(0, -2, 1);
        LinearLayout.LayoutParams yarim2 = new LinearLayout.LayoutParams(0, -2, 1);
        yarim2.leftMargin = dp(this, 14);
        alt.addView(dugme(this, "Komut listesi", v -> komutlar()), yarim);
        alt.addView(dugme(this, "Kurulum ve izinler", v -> startActivity(new Intent(this, KurulumEkrani.class))), yarim2);
        l.addView(alt, bosluk(this, 24));
        kayitDugme = dugme(this, "", v -> startActivity(Kayit.gonder()));
        l.addView(kayitDugme, bosluk(this, 14));

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(ZEMIN);
        sv.addView(l);
        setContentView(sv);
        ekranHazirla(this, sv);
    }

    private void anaYazilar() {
        boolean acik = Ayarlar.al(this, Ayarlar.ACIK);
        anaBaslik.setText(acik ? "Sesli Kumanda AÇIK" : "Sesli Kumanda KAPALI");
        anaAciklama.setText(acik ? "Dinliyor. Kapatınca tablet normal kullanılır, bildirim sesleri geri gelir."
                : "Dinlemiyor. Açmak için anahtara ya da bildirimdeki \"Aç\"a dokunun.");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (KumandaServisi.ornek != null) KumandaServisi.ornek.onPlana();
        anaAnahtar.setChecked(Ayarlar.al(this, Ayarlar.ACIK)); // bildirimden değişmiş olabilir
        anaYazilar();
        kayitDugme.setText("Kayıtları gönder (" + Kayit.satirSayisi(this) + " söz)");
        uyari.setVisibility(KurulumEkrani.tamam(this) ? android.view.View.GONE : android.view.View.VISIBLE);
    }

    private void komutlar() {
        TextView t = yazi(this, KOMUTLAR, 17, KOYU, false);
        t.setPadding(dp(this, 24), dp(this, 16), dp(this, 24), dp(this, 16));
        ScrollView s = new ScrollView(this);
        s.addView(t);
        new AlertDialog.Builder(this).setTitle("Komutlar").setView(s).setPositiveButton("Tamam", null).show();
    }

    static final String KOMUTLAR =
            "SAYFA VE KAYDIRMA\n"
            + "• Sağa / Sola: sonraki / önceki sayfa\n"
            + "• Kaydır / Yukarı: çok kaydırır\n"
            + "• Biraz kaydır / Biraz yukarı: az kaydırır\n"
            + "• Bir daha: son komutu tekrarlar\n"
            + "• Yakınlaştır / Uzaklaştır\n\n"
            + "GEZİNME\n"
            + "• Geri  • Ana ekran  • Son uygulamalar  • Bildirimler\n"
            + "• (Ad) aç: örnek YouTube'u aç  • Kitabı aç\n"
            + "• Ekranı aç / Ekranı kapat\n\n"
            + "NUMARALAR\n"
            + "• Numaraları göster / Numaraları gizle\n"
            + "• Yedi: 7 numaraya dokunur  • Yediyi basılı tut\n"
            + "• Yedi sağa / sola / kaydır / yukarı: mavi alanın içinde kaydırır\n"
            + "• Izgara: ekranı numaralı karelere böler\n\n"
            + "YAZI\n"
            + "• (Sözler) yaz: örnek kutsal kitap yaz\n"
            + "• Ara  • Sil  • Hepsini sil  • Klavyeyi kapat\n\n"
            + "SES, VİDEO, ARAMA\n"
            + "• Sesi aç / Sesi kıs  • Durdur / Oynat\n"
            + "• Cevap ver / Aramayı kapat\n\n"
            + "DİNLEME\n"
            + "• Uyu: ara verir  • Uyan (ya da Dinle): geri döner";
}
