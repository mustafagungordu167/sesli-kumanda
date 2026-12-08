package com.mug.kumanda;

import android.content.Context;
import android.content.SharedPreferences;

/** Kalıcı ayarlar: tablet yeniden başlasa da hatırlanır. */
public class Ayarlar {
    static final String ACIK = "acik", TIK = "tik", SERIT = "serit", BIP = "bip", ACILISTA = "acilista", SON_TANIMA = "sonTanima";

    static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("ayarlar", Context.MODE_PRIVATE);
    }

    static boolean al(Context c, String ad) {
        return sp(c).getBoolean(ad, true); // hepsi varsayılan açık
    }

    static void koy(Context c, String ad, boolean v) {
        sp(c).edit().putBoolean(ad, v).apply();
    }

    /** Ses tanıma en son ne zaman bir söz döndürdü: kurulum ekranı "ses tanıma çalışıyor" mu diye buna bakar. */
    static long sonTanima(Context c) {
        return sp(c).getLong(SON_TANIMA, 0);
    }

    static void tanimaOldu(Context c) {
        sp(c).edit().putLong(SON_TANIMA, System.currentTimeMillis()).apply();
    }
}
