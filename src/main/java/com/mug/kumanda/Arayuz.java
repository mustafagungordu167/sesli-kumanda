package com.mug.kumanda;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/** Ana ekran ve kurulum ekranının ortak parçaları (kart, yazı, anahtar). */
class Arayuz {
    static final int MAVI = Color.rgb(30, 136, 229), KOYU = Color.rgb(24, 24, 28), GRI = Color.rgb(110, 110, 118),
            ZEMIN = Color.rgb(244, 245, 248), CIZGI = Color.rgb(225, 225, 232),
            YESIL = Color.rgb(46, 160, 90), KIRMIZI = Color.rgb(211, 47, 47);

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable yuvarlak(Context c, int renk, float yaricap, int cizgi) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(renk);
        g.setCornerRadius(dp(c, yaricap));
        if (cizgi != 0) g.setStroke(dp(c, 1), cizgi);
        return g;
    }

    static LinearLayout kart(Context c, boolean yatay) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(yatay ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        l.setGravity(yatay ? Gravity.CENTER_VERTICAL : Gravity.NO_GRAVITY);
        l.setBackground(yuvarlak(c, Color.WHITE, 20, CIZGI));
        l.setPadding(dp(c, 20), dp(c, 16), dp(c, 20), dp(c, 16));
        return l;
    }

    static TextView yazi(Context c, String s, float boy, int renk, boolean kalin) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(boy);
        t.setTextColor(renk);
        if (kalin) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    static Switch anahtar(Context c, boolean acik) {
        return anahtar(c, acik, 1f);
    }

    /** Kendi çizdiğimiz anahtar: sistemin anahtarı soluk ve küçük görünüyordu. boy: 1 = normal, 1.4 = büyük. */
    static Switch anahtar(Context c, boolean acik, float boy) {
        Switch s = new Switch(c);
        int h = dp(c, 32 * boy), pay = dp(c, 3 * boy);
        GradientDrawable top = new GradientDrawable();
        top.setShape(GradientDrawable.OVAL);
        top.setColor(Color.WHITE);
        top.setStroke(pay, Color.TRANSPARENT); // yuvarlağı kenardan içeri al
        top.setSize(h, h);
        android.graphics.drawable.StateListDrawable yol = new android.graphics.drawable.StateListDrawable();
        for (int i = 0; i < 2; i++) {
            GradientDrawable g = new GradientDrawable();
            g.setColor(i == 0 ? MAVI : Color.rgb(200, 200, 206));
            g.setCornerRadius(h / 2f);
            g.setSize(h * 2 - pay, h);
            yol.addState(i == 0 ? new int[]{android.R.attr.state_checked} : new int[]{}, g);
        }
        s.setThumbDrawable(top);
        s.setTrackDrawable(yol);
        s.setShowText(false);
        s.setChecked(acik);
        return s;
    }

    /** Başlık + açıklama, yanda bir parça (anahtar ya da düğme). */
    static LinearLayout satir(Context c, String baslik, String aciklama, View yan) {
        LinearLayout l = new LinearLayout(c);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(0, dp(c, 10), 0, dp(c, 10));
        LinearLayout metin = new LinearLayout(c);
        metin.setOrientation(LinearLayout.VERTICAL);
        metin.addView(yazi(c, baslik, 19, KOYU, false));
        if (aciklama != null) metin.addView(yazi(c, aciklama, 14, GRI, false));
        l.addView(metin, new LinearLayout.LayoutParams(0, -2, 1));
        if (yan != null) l.addView(yan);
        return l;
    }

    static View ayirac(Context c) {
        View v = new View(c);
        v.setBackgroundColor(Color.rgb(236, 236, 240));
        v.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(c, 1)));
        return v;
    }

    static TextView dugme(Context c, String s, View.OnClickListener tik) {
        TextView t = yazi(c, s, 17, MAVI, false);
        t.setGravity(Gravity.CENTER);
        t.setBackground(yuvarlak(c, Color.WHITE, 14, CIZGI));
        t.setPadding(dp(c, 18), dp(c, 12), dp(c, 18), dp(c, 12));
        t.setOnClickListener(tik);
        return t;
    }

    /** Açık zeminde durum çubuğu yazıları koyu olsun, içerik çubuğun altına girmesin. */
    static void ekranHazirla(android.app.Activity a, View kok) {
        a.getWindow().getInsetsController().setSystemBarsAppearance(
                android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        kok.setOnApplyWindowInsetsListener((v, ic) -> {
            android.graphics.Insets i = ic.getInsets(android.view.WindowInsets.Type.systemBars());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return ic;
        });
    }

    static LinearLayout.LayoutParams bosluk(Context c, int ust) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(c, ust);
        return p;
    }
}
