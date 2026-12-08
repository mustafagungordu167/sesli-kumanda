package com.mug.kumanda;

import android.Manifest;
import android.app.Activity;
import android.app.KeyguardManager;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.speech.SpeechRecognizer;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import static com.mug.kumanda.Arayuz.*;

/** Kurulum kontrol listesi: her madde ✓ / ✗ gösterir, "Düzelt" ilgili ayar ekranını açar. */
public class KurulumEkrani extends Activity {
    private LinearLayout liste;

    /** Uygulamanın çalışması için şart olanlar tamam mı (ana ekrandaki uyarı buna bakar). */
    static boolean tamam(Context c) {
        return izinVar(c, Manifest.permission.RECORD_AUDIO) && izinVar(c, Manifest.permission.POST_NOTIFICATIONS)
                && erisilebilirlikAcik(c) && pilSerbest(c);
    }

    static boolean izinVar(Context c, String izin) {
        return c.checkSelfPermission(izin) == PackageManager.PERMISSION_GRANTED;
    }

    static boolean erisilebilirlikAcik(Context c) {
        String s = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return s != null && s.contains(c.getPackageName() + "/");
    }

    static boolean pilSerbest(Context c) {
        return c.getSystemService(PowerManager.class).isIgnoringBatteryOptimizations(c.getPackageName());
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(this, 28), dp(this, 28), dp(this, 28), dp(this, 28));
        l.addView(yazi(this, "Kurulum ve izinler", 28, KOYU, true));
        l.addView(yazi(this, "Hepsi yeşil ✓ olunca uygulama hazırdır. Kırmızı olanın yanındaki \"Düzelt\"e dokunun.", 15, GRI, false));
        liste = kart(this, false);
        liste.setPadding(dp(this, 20), dp(this, 4), dp(this, 20), dp(this, 4));
        l.addView(liste, bosluk(this, 20));
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(ZEMIN);
        sv.addView(l);
        setContentView(sv);
        ekranHazirla(this, sv);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ciz(); // ayar ekranından dönünce durumlar güncellensin
    }

    private void ciz() {
        liste.removeAllViews();
        boolean erisim = erisilebilirlikAcik(this);
        long son = Ayarlar.sonTanima(this);
        boolean sesTamam = son > 0 && System.currentTimeMillis() - son < 7L * 24 * 3600 * 1000;
        boolean kilitli = getSystemService(KeyguardManager.class).isDeviceSecure();

        madde("Mikrofon izni", "Sesi duyabilmesi için.",
                izinVar(this, Manifest.permission.RECORD_AUDIO), () -> izinIste(Manifest.permission.RECORD_AUDIO));
        madde("Bildirim izni", "Üstteki \"dinliyor\" bildirimi ve Kapat/Aç düğmesi için.",
                izinVar(this, Manifest.permission.POST_NOTIFICATIONS), () -> izinIste(Manifest.permission.POST_NOTIFICATIONS));
        madde("Erişilebilirlik", "Açılan ekranda: Yüklü uygulamalar > Sesli Kumanda > Aç. Anahtar griyse önce alttaki adımı yapın.",
                erisim, () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        if (!erisim) // Android, dışarıdan kurulan uygulamada erişilebilirlik anahtarını kilitler
            madde("Kısıtlı ayarlar", "Erişilebilirlik anahtarı gri ise: açılan ekranda sağ üstteki ⋮ > \"Kısıtlı ayarlara izin ver\".",
                    null, this::uygulamaBilgisi);
        madde("Pil kısıtlaması yok", "Samsung uygulamayı uyutup susturmasın. Açılan pencerede \"İzin ver\" deyin. "
                        + "Gerekirse Uygulama bilgisi > Pil > \"Kısıtlanmamış\" seçin.",
                pilSerbest(this), this::pilIzni);
        madde("Ses tanıma çalışıyor", sesTamam ? "Son 7 günde Türkçe söz duyuldu."
                        : "Uygulama açıkken bir komut söyleyin. Hâlâ ✗ ise ses tanıma hizmetini \"Google\" yapın.",
                sesTamam ? Boolean.TRUE : (SpeechRecognizer.isRecognitionAvailable(this) ? null : Boolean.FALSE),
                this::sesAyari);
        madde("Ekran kilidi yok", "Kilit varsa ekran yansa bile kilit açılamaz. Kilit türünü \"Yok\" yapın.",
                !kilitli, () -> ac(new Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD)));
        madde("Arama izni (isteğe bağlı)", "\"Cevap ver\" ve \"aramayı kapat\" için.",
                izinVar(this, Manifest.permission.ANSWER_PHONE_CALLS), () -> izinIste(Manifest.permission.ANSWER_PHONE_CALLS));
    }

    /** durum: true = ✓, false = ✗, null = elle kontrol edilmeli (gri "!"). */
    private void madde(String baslik, String aciklama, Boolean durum, Runnable duzelt) {
        if (liste.getChildCount() > 0) liste.addView(ayirac(this));
        TextView isaret = yazi(this, durum == null ? "!" : durum ? "✓" : "✕", 18, Color.WHITE, true);
        isaret.setGravity(Gravity.CENTER);
        isaret.setBackground(yuvarlak(this, durum == null ? Color.rgb(150, 150, 158) : durum ? YESIL : KIRMIZI, 16, 0));
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(this, 32), dp(this, 32));
        ip.rightMargin = dp(this, 16);
        LinearLayout s = satir(this, baslik, aciklama,
                Boolean.TRUE.equals(durum) ? null : dugme(this, "Düzelt", v -> duzelt.run()));
        s.addView(isaret, 0, ip);
        liste.addView(s);
    }

    private void izinIste(String izin) {
        // daha önce sorulup reddedildiyse Android bir daha sormaz: o zaman uygulama ayarlarına git
        boolean soruldu = Ayarlar.sp(this).getBoolean("soruldu_" + izin, false);
        if (soruldu && !shouldShowRequestPermissionRationale(izin)) { uygulamaBilgisi(); return; }
        Ayarlar.sp(this).edit().putBoolean("soruldu_" + izin, true).apply();
        requestPermissions(new String[]{izin}, 1);
    }

    @Override
    public void onRequestPermissionsResult(int k, String[] izinler, int[] sonuc) {
        ciz();
    }

    private void uygulamaBilgisi() {
        ac(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
    }

    @SuppressWarnings("BatteryLife") // tek kişilik erişilebilirlik uygulaması; Play'e konmuyor
    private void pilIzni() {
        if (!ac(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName()))))
            uygulamaBilgisi();
    }

    private void sesAyari() {
        if (!ac(new Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))) ac(new Intent(Settings.ACTION_SETTINGS));
    }

    /** Ayar ekranını açar; tablette o ekran yoksa false döner. */
    private boolean ac(Intent i) {
        try {
            startActivity(i);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
