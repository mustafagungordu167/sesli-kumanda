package com.mug.kumanda;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.List;

/** Erişilebilirlik servisi: sürekli Türkçe dinler, komutu bulur, parmak hareketini yapar. */
public class KumandaServisi extends AccessibilityService implements RecognitionListener {
    private final Handler h = new Handler(Looper.getMainLooper());
    private SpeechRecognizer sr;
    private Intent niyet;
    private boolean acik = false, uyku = false;

    static KumandaServisi ornek;

    @Override
    protected void onServiceConnected() {
        ornek = this;
        // Android arka plandan mikrofonu sessize alıyor; izin ancak ekranda bir sayfamız varken verilir.
        startActivity(new Intent(this, Baslatici.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        sr = SpeechRecognizer.createSpeechRecognizer(this);
        sr.setRecognitionListener(this);
        niyet = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        niyet.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        niyet.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR");
        niyet.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        if (android.os.Build.VERSION.SDK_INT >= 33) // ses tanımaya komut sözlerimizi öncelikli bekle de
            niyet.putStringArrayListExtra(RecognizerIntent.EXTRA_BIASING_STRINGS, Komutlar.ipuclari());
        acik = true;
        katmanKur();
        if (!Ayarlar.al(this, Ayarlar.ACILISTA)) Ayarlar.koy(this, Ayarlar.ACIK, false); // "tablet açılınca başla" kapalıysa kapalı başla
        ayarDegisti();
    }

    /** Dinleme açık mı: ana ekrandaki büyük anahtar ya da bildirimdeki Kapat/Aç düğmesi. */
    private boolean dinlemeAcik() {
        return acik && Ayarlar.al(this, Ayarlar.ACIK);
    }

    /** Ana ekrandan ya da bildirimden bir ayar değişince çağrılır. */
    void ayarDegisti() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("kumanda", "Sesli Kumanda", NotificationManager.IMPORTANCE_LOW));
        try { nm.notify(1, bildirim()); } catch (Exception e) { /* bildirim izni yoksa da çalışsın */ }
        h.removeCallbacks(durumSil);
        if (dinlemeAcik()) {
            uyku = false;
            bipKapat(true);
            goster("Sesli Kumanda açık · dinliyorum", NumaraKatmani.DINLIYOR, 4000); // açılış göstergesi (ses yok)
            dinle();
        } else { // kapalı: tablet normal kullanılsın
            if (sr != null) sr.cancel();
            bipKapat(false);
            uyku = false;
            numaraAcik = false;
            izgara = false;
            hedefler = new ArrayList<>();
            katman.ayarla(hedefler, new HashSet<>());
            katman.durum(null, NumaraKatmani.ANLAMADIM);
        }
    }

    private Notification bildirim() {
        boolean on = Ayarlar.al(this, Ayarlar.ACIK);
        android.app.PendingIntent degistir = android.app.PendingIntent.getBroadcast(this, 0,
                new Intent(this, DegistirAlici.class), android.app.PendingIntent.FLAG_IMMUTABLE);
        android.app.PendingIntent ac = android.app.PendingIntent.getActivity(this, 1,
                new Intent(this, AnaEkran.class), android.app.PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, "kumanda")
                .setContentTitle(on ? "Sesli Kumanda dinliyor" : "Sesli Kumanda kapalı")
                .setContentText(on ? "Kapatmak için \"Kapat\"a dokunun" : "Açmak için \"Aç\"a dokunun")
                .setSmallIcon(R.drawable.ic_bildirim)
                .setContentIntent(ac)
                .addAction(new Notification.Action.Builder(null, on ? "Kapat" : "Aç", degistir).build())
                .setOngoing(true).build();
    }

    /** Google ses tanıması her dinleme turunda bildirim kanalından "ding" çalıyor; dinlerken o kanalı kıs.
     *  shortcut: dinlerken bildirim sesleri de (örn. WhatsApp) duyulmaz; sorun olursa yalnız tur başlarında kısmaya geç. */
    private void bipKapat(boolean kapat) {
        if (kapat && !Ayarlar.al(this, Ayarlar.BIP)) kapat = false; // ayarlardan "bip sesini engelle" kapatılmış
        try {
            getSystemService(AudioManager.class).adjustStreamVolume(AudioManager.STREAM_NOTIFICATION,
                    kapat ? AudioManager.ADJUST_MUTE : AudioManager.ADJUST_UNMUTE, 0);
        } catch (Exception e) {
            // bazı tabletlerde bildirim sesi zil sesine bağlı ve "rahatsız etme" izni ister; o zaman bip kalır
        }
    }

    /** Arka planda mikrofonun kesilmemesi için kalıcı bildirimle "ön planda" çalışır. Sayfamız ekrandayken çağrılmalı. */
    void onPlana() {
        try {
            stopForeground(STOP_FOREGROUND_REMOVE); // yeniden başlasın ki mikrofon izni şimdiki (ekranda) duruma göre verilsin
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel("kumanda", "Sesli Kumanda", NotificationManager.IMPORTANCE_LOW));
            // kapalıyken de ön planda kalır: tekrar açılınca mikrofon izni yeniden gerekmesin
            startForeground(1, bildirim(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
        } catch (Exception e) {
            // shortcut: ön plan reddedilirse servis yine çalışır; tablette mikrofon arka planda kesiliyorsa burası ele alınmalı
        }
    }

    private void dinle() {
        if (!dinlemeAcik()) return;
        try {
            sr.cancel();
            sr.startListening(niyet);
        } catch (Exception e) {
            h.postDelayed(this::dinle, 1000);
        }
    }

    @Override
    public void onResults(Bundle b) {
        ArrayList<String> l = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        String k = Komutlar.bul(l);
        android.util.Log.i("Kumanda", "duydu " + l + " -> " + k); // adb logcat -s Kumanda ile ne duyduğu görülür
        String soz = l == null || l.isEmpty() ? "" : l.get(0);
        if (!soz.isEmpty()) Ayarlar.tanimaOldu(this); // kurulum ekranı "ses tanıma çalışıyor" görsün
        if (!dinlemeAcik()) return; // tam bu sırada kapatıldıysa komutu yapma
        if (!uyku || "UYAN".equals(k)) Kayit.ekle(this, l, k);
        if (k != null && (!uyku || k.equals("UYAN"))) {
            goster(soz, NumaraKatmani.ANLASILDI);
            tik();
            uygula(k);
        } else if (!uyku && !soz.isEmpty() && soz.split(" ").length <= 3) {
            goster(soz, NumaraKatmani.ANLAMADIM); // uzun cümleler (odadaki konuşma, video) gösterilmez
        }
        dinle(); // hemen yeniden dinle: aradaki boşlukta söylenen sözün başı kesiliyordu
    }

    @Override
    public void onError(int hata) {
        long bekle = hata == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ? 5000
                : (hata == SpeechRecognizer.ERROR_RECOGNIZER_BUSY || hata == SpeechRecognizer.ERROR_CLIENT) ? 500 : 0;
        h.postDelayed(this::dinle, bekle);
    }

    // ---- Geri bildirim: ekranın altında kısa şerit + "tık" ----
    private static final String UYKU_YAZI = "Uyku modu · \"uyan\" de";
    private final Runnable durumSil = () -> this.katman.durum(uyku ? UYKU_YAZI : null, NumaraKatmani.UYKU);
    private android.media.ToneGenerator ton;

    private void goster(String s, int tip) { goster(s, tip, 2500); }

    private void goster(String s, int tip, long ms) {
        if (!Ayarlar.al(this, Ayarlar.SERIT) && (tip == NumaraKatmani.ANLASILDI || tip == NumaraKatmani.ANLAMADIM)) return;
        h.removeCallbacks(durumSil);
        katman.durum(s, tip);
        h.postDelayed(durumSil, ms);
    }

    private void tik() {
        if (!Ayarlar.al(this, Ayarlar.TIK)) return;
        try {
            if (ton == null) ton = new android.media.ToneGenerator(AudioManager.STREAM_MUSIC, 35);
            ton.startTone(android.media.ToneGenerator.TONE_PROP_ACK, 80);
        } catch (Exception e) { /* ses çıkmazsa da komut çalışsın */ }
    }

    private String sonKomut = null;

    private void uygula(String k) {
        if (uyku && !k.equals("UYAN")) return;
        if (k.equals("TEKRAR")) { if (sonKomut != null) uygula(sonKomut); return; }
        sonKomut = k;
        DisplayMetrics d = getResources().getDisplayMetrics();
        float w = d.widthPixels, y = d.heightPixels;
        switch (k) {
            case "UYU": uyku = true; bipKapat(false); h.removeCallbacks(durumSil); katman.durum(UYKU_YAZI, NumaraKatmani.UYKU); break; // kalıcı
            case "UYAN": uyku = false; bipKapat(true); ekranAc(); goster("Dinliyorum", NumaraKatmani.DINLIYOR); break;
            case "EKRAN_AC": ekranAc(); break;
            case "EKRAN_KAPAT": performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN); break;
            case "CEVAP": arama(true); break;
            case "ARAMA_KAPAT": arama(false); break;
            case "SONRAKI": kaydir(w * .85f, y * .5f, w * .15f, y * .5f); break;
            case "ONCEKI": kaydir(w * .15f, y * .5f, w * .85f, y * .5f); break;
            // normal kaydırma hızlı fırlatır (çok kayar, kullanıcı böyle istedi); "biraz" sürükleyip durur (az ve kesin)
            case "ASAGI": klavyeKapatSonra(() -> kaydir(w * .5f, y * .75f, w * .5f, y * .25f)); break;
            case "YUKARI": klavyeKapatSonra(() -> kaydir(w * .5f, y * .25f, w * .5f, y * .75f)); break;
            case "ASAGI_AZ": klavyeKapatSonra(() -> surukle(w * .5f, y * .6f, w * .5f, y * .4f)); break;
            case "YUKARI_AZ": klavyeKapatSonra(() -> surukle(w * .5f, y * .4f, w * .5f, y * .6f)); break;
            case "KLAVYE_KAPAT": klavyeKapatSonra(() -> { }); break;
            case "YAKIN": kistir(w / 2, y / 2, false); break;
            case "UZAK": kistir(w / 2, y / 2, true); break;
            case "NUM_AC": numaraAcik = true; izgara = false; numaraYenile(); break;
            case "IZGARA": numaraAcik = true; izgara = true; numaraYenile(); break;
            case "NUM_KAPAT": numaraAcik = false; izgara = false; hedefler = new ArrayList<>(); katman.ayarla(hedefler, new HashSet<>()); break;
            case "MEDYA_DUR": medya(android.view.KeyEvent.KEYCODE_MEDIA_PAUSE); break;
            case "MEDYA_OYNAT": medya(android.view.KeyEvent.KEYCODE_MEDIA_PLAY); break;
            case "ENTER": yaziIsle(null, AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.getId()); break;
            case "SIL_HEPSI": yaziIsle("", 0); break;
            case "SIL_KELIME": yaziIsle("\b", 0); break;
            case "GERI": performGlobalAction(GLOBAL_ACTION_BACK); break;
            case "EV": performGlobalAction(GLOBAL_ACTION_HOME); break;
            case "SON": performGlobalAction(GLOBAL_ACTION_RECENTS); break;
            case "BILDIRIM": performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS); break;
            case "SES_AC": ses(AudioManager.ADJUST_RAISE); break;
            case "SES_KIS": ses(AudioManager.ADJUST_LOWER); break;
            case "KITAP": uygulamaAc("moon"); break;
            default:
                if (k.startsWith("AC:")) uygulamaAc(k.substring(3));
                else if (k.startsWith("TIK:")) dokun(Integer.parseInt(k.substring(4)), 60);
                else if (k.startsWith("BASILI:")) dokun(Integer.parseInt(k.substring(7)), 900);
                else if (k.startsWith("YAZ:")) yaziIsle(k.substring(4), 0);
                else if (k.startsWith("KAY:")) { String[] p = k.split(":"); alanKaydir(Integer.parseInt(p[1]), p[2]); }
        }
    }

    /** Kararmış ekranı yakar; sonra tabletin normal kararma süresi işler. */
    @SuppressWarnings("deprecation")
    private void ekranAc() {
        android.os.PowerManager pm = getSystemService(android.os.PowerManager.class);
        if (pm.isInteractive()) return;
        pm.newWakeLock(android.os.PowerManager.SCREEN_BRIGHT_WAKE_LOCK | android.os.PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "kumanda:ekran").acquire(3000);
    }

    /** Çalan telefon aramasını açar ya da süren aramayı kapatır (izin yoksa söyler). */
    @SuppressWarnings({"deprecation", "MissingPermission"})
    private void arama(boolean ac) {
        if (checkSelfPermission(android.Manifest.permission.ANSWER_PHONE_CALLS) != PackageManager.PERMISSION_GRANTED) {
            soyle("Arama izni verilmemiş."); return;
        }
        android.telecom.TelecomManager tm = getSystemService(android.telecom.TelecomManager.class);
        try {
            if (ac) tm.acceptRingingCall(); else tm.endCall();
        } catch (Exception e) {
            soyle("Arama bulunamadı.");
        }
    }

    private void medya(int tus) {
        AudioManager am = getSystemService(AudioManager.class);
        am.dispatchMediaKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, tus));
        am.dispatchMediaKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, tus));
    }

    /** Numaralı alanın (kayan pencere ya da ızgara karesi) içinde kaydırır; parmak alanın %70'i kadar gider. */
    private void alanKaydir(int no, String yon) {
        if (hedefler.isEmpty()) { soyle("Önce numaraları göster de."); return; }
        if (no < 1 || no > hedefler.size()) { soyle(no + " numara yok."); return; }
        Rect r = hedefler.get(no - 1);
        float cx = r.exactCenterX(), cy = r.exactCenterY();
        // ızgara karesi küçük: kaydırma o kareden başlar ama ekranın dörtte biri kadar gider
        float dx = izgara ? getResources().getDisplayMetrics().widthPixels / 4f : r.width() * .35f;
        float dy = izgara ? getResources().getDisplayMetrics().heightPixels / 4f : r.height() * .35f;
        switch (yon) {
            case "SONRAKI": kaydir(cx + (izgara ? 0 : dx), cy, cx - dx, cy); break;
            case "ONCEKI": kaydir(cx - (izgara ? 0 : dx), cy, cx + dx, cy); break;
            case "ASAGI": kaydir(cx, cy + (izgara ? 0 : dy), cx, cy - dy); break;
            case "YUKARI": kaydir(cx, cy - (izgara ? 0 : dy), cx, cy + dy); break;
        }
    }

    private void kaydir(float x1, float y1, float x2, float y2) {
        Path p = new Path();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        dispatchGesture(new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, 250)).build(), null, null);
    }

    /** Yavaş sürükle, sonunda parmağı 200 ms sabit tut: hızla bırakılmadığı için sayfa savrulmaz. */
    private void surukle(float x1, float y1, float x2, float y2) {
        Path p = new Path();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        GestureDescription.StrokeDescription s = new GestureDescription.StrokeDescription(p, 0, 500, true);
        Path dur = new Path();
        dur.moveTo(x2, y2);
        dur.lineTo(x2, y2 + 1); // sıfır uzunlukta yol kabul edilmiyor; 1 piksel fark etmez
        GestureDescription.StrokeDescription bitis = s.continueStroke(dur, 0, 200, false);
        dispatchGesture(new GestureDescription.Builder().addStroke(s).build(), new GestureResultCallback() {
            @Override
            public void onCompleted(GestureDescription g) {
                dispatchGesture(new GestureDescription.Builder().addStroke(bitis).build(), null, null);
            }
        }, null);
    }

    /** İki parmakla kıstırma: dışa doğru yakınlaştırır, içe doğru uzaklaştırır. */
    private void kistir(float cx, float cy, boolean ice) {
        float a = 60, b = Math.min(cx, cy) * 0.8f;
        Path p1 = new Path(), p2 = new Path();
        p1.moveTo(cx - (ice ? b : a), cy); p1.lineTo(cx - (ice ? a : b), cy);
        p2.moveTo(cx + (ice ? b : a), cy); p2.lineTo(cx + (ice ? a : b), cy);
        dispatchGesture(new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p1, 0, 400))
                .addStroke(new GestureDescription.StrokeDescription(p2, 0, 400)).build(), null, null);
    }

    // ---- Numaralı dokunma ----
    private boolean numaraAcik = false, izgara = false, yenilemePlanli = false;
    private List<Rect> hedefler = new ArrayList<>();
    private NumaraKatmani katman;

    private void katmanKur() {
        katman = new NumaraKatmani(this);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        getSystemService(WindowManager.class).addView(katman, lp);
    }

    private void numaraYenile() {
        if (!numaraAcik) return;
        DisplayMetrics d = getResources().getDisplayMetrics();
        Rect ekran = new Rect(0, 0, d.widthPixels, d.heightPixels);
        List<Rect> l = new ArrayList<>();
        if (izgara) { // ekranı 8x5 kareye böl (dikey tutuşta 5x8)
            int sut = d.widthPixels > d.heightPixels ? 8 : 5, sat = sut == 8 ? 5 : 8;
            for (int i = 0; i < sat; i++)
                for (int j = 0; j < sut; j++)
                    l.add(new Rect(j * d.widthPixels / sut, i * d.heightPixels / sat,
                            (j + 1) * d.widthPixels / sut, (i + 1) * d.heightPixels / sat));
            hedefler = l;
            katman.ayarla(l, new HashSet<>());
            return;
        }
        Set<Rect> kayan = new HashSet<>();
        for (AccessibilityWindowInfo w : getWindows()) {
            int t = w.getType();
            if (t == AccessibilityWindowInfo.TYPE_INPUT_METHOD || t == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) continue;
            if (t == AccessibilityWindowInfo.TYPE_SYSTEM && !w.isActive() && !w.isFocused()) continue; // durum çubuğu vb. kalabalık etmesin
            AccessibilityNodeInfo kok = w.getRoot();
            if (kok != null) topla(kok, l, kayan, ekran);
            if (l.size() > 150) break;
        }
        // yukarıdan aşağı, satır içinde soldan sağa: numaralar okuma sırasıyla artsın
        l.sort((p, q) -> p.top / 40 != q.top / 40 ? Integer.compare(p.top, q.top) : Integer.compare(p.left, q.left));
        hedefler = l;
        katman.ayarla(l, kayan);
    }

    private void topla(AccessibilityNodeInfo n, List<Rect> l, Set<Rect> kayan, Rect ekran) {
        if (!n.isVisibleToUser()) return;
        boolean tiklanir = n.isClickable() || n.isLongClickable() || n.isEditable() || n.isCheckable();
        if (tiklanir || n.isScrollable()) {
            Rect r = new Rect();
            n.getBoundsInScreen(r);
            if (r.intersect(ekran) && r.width() > 8 && r.height() > 8
                    && (long) r.width() * r.height() < (long) ekran.width() * ekran.height() * 0.8
                    && !l.contains(r)) {
                l.add(r);
                if (!tiklanir) kayan.add(r); // yalnız kayan alan: mavi numara
            }
        }
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo c = n.getChild(i);
            if (c != null) topla(c, l, kayan, ekran);
        }
    }

    private void dokun(int no, long sure) {
        if (hedefler.isEmpty()) { soyle("Önce numaraları göster de."); return; }
        if (no < 1 || no > hedefler.size()) { soyle(no + " numara yok."); return; }
        Rect r = hedefler.get(no - 1);
        Path p = new Path();
        p.moveTo(r.exactCenterX(), r.exactCenterY());
        dispatchGesture(new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, sure)).build(), null, null);
    }

    /** Yazı kutusu işleri. metin: eklenecek yazı, "" = hepsini sil, "\b" = son kelimeyi sil; eylem verilirse onu yapar (örn. Enter). */
    private void yaziIsle(String metin, int eylem) {
        AccessibilityNodeInfo k = findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (k == null || !k.isEditable()) { soyle("Önce yazı kutusuna dokun."); return; }
        if (eylem != 0) { k.performAction(eylem); return; }
        String eski = k.isShowingHintText() || k.getText() == null ? "" : k.getText().toString();
        String yeni;
        if (metin.isEmpty()) yeni = "";
        else if (metin.equals("\b")) yeni = eski.trim().contains(" ") ? eski.trim().substring(0, eski.trim().lastIndexOf(' ') + 1) : "";
        else yeni = eski.isEmpty() || eski.endsWith(" ") ? eski + metin : eski + " " + metin;
        Bundle b = new Bundle();
        b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, yeni);
        k.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b);
    }

    private boolean klavyeAcik() {
        for (AccessibilityWindowInfo w : getWindows())
            if (w.getType() == AccessibilityWindowInfo.TYPE_INPUT_METHOD) return true;
        return false;
    }

    /** Klavye ekranın altını kapatıyorsa kaydırma klavyeye gider; önce klavyeyi kapat. */
    private void klavyeKapatSonra(Runnable is) {
        if (klavyeAcik()) { performGlobalAction(GLOBAL_ACTION_BACK); h.postDelayed(is, 400); }
        else is.run();
    }

    private void ses(int yon) {
        getSystemService(AudioManager.class).adjustStreamVolume(AudioManager.STREAM_MUSIC, yon, AudioManager.FLAG_SHOW_UI);
    }

    private void uygulamaAc(String ad) {
        PackageManager pm = getPackageManager();
        Intent ana = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> hepsi = pm.queryIntentActivities(ana, 0);
        for (ResolveInfo r : hepsi) {
            String etiket = String.valueOf(r.loadLabel(pm));
            if (Komutlar.ayniUygulama(ad, etiket)) {
                Intent ac = pm.getLaunchIntentForPackage(r.activityInfo.packageName);
                if (ac != null) {
                    ac.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(ac);
                    return;
                }
            }
        }
        soyle(ad + " bulunamadı");
    }

    private void soyle(String s) {
        goster(s, NumaraKatmani.ANLAMADIM); // sesli konuşma kaldırıldı; mesaj alttaki şeritte
    }

    /** Ekran değiştikçe numaraları yenile; video gibi sürekli değişen ekranda en fazla 400 ms'de bir. */
    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (!numaraAcik || yenilemePlanli || getPackageName().contentEquals(String.valueOf(e.getPackageName()))) return;
        yenilemePlanli = true;
        h.postDelayed(() -> { yenilemePlanli = false; numaraYenile(); }, 400);
    }
    @Override public void onInterrupt() { }

    @Override
    public void onDestroy() {
        acik = false;
        ornek = null;
        bipKapat(false);
        h.removeCallbacksAndMessages(null);
        if (sr != null) sr.destroy();
        super.onDestroy();
    }

    @Override public void onReadyForSpeech(Bundle b) { }
    @Override public void onBeginningOfSpeech() { }
    @Override public void onRmsChanged(float r) { }
    @Override public void onBufferReceived(byte[] b) { }
    @Override public void onEndOfSpeech() { }
    @Override public void onPartialResults(Bundle b) { }
    @Override public void onEvent(int t, Bundle b) { }
}
