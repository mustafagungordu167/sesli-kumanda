package com.mug.kumanda;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Ekranın üstüne dokunulamaz şeffaf bir katman: düğmelere sarı, kayan alanlara mavi numara çizer. */
public class NumaraKatmani extends View {
    private List<Rect> hedefler = new ArrayList<>();
    private Set<Rect> kayanlar = new HashSet<>();
    private final Paint sari = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mavi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint yazi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint beyazYazi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cerceve = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint maviCerceve = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] konum = new int[2];

    public NumaraKatmani(Context c) {
        super(c);
        float d = c.getResources().getDisplayMetrics().density;
        sari.setColor(Color.argb(225, 255, 214, 0)); // biraz saydam: altındaki yazı sezilsin
        mavi.setColor(Color.argb(235, 21, 101, 192));
        yazi.setColor(Color.BLACK);
        yazi.setTextSize(20 * d);
        yazi.setFakeBoldText(true);
        beyazYazi.set(yazi);
        beyazYazi.setColor(Color.WHITE);
        cerceve.setStyle(Paint.Style.STROKE);
        cerceve.setStrokeWidth(2 * d);
        cerceve.setColor(Color.argb(170, 255, 214, 0));
        maviCerceve.set(cerceve);
        maviCerceve.setStrokeWidth(3 * d);
        maviCerceve.setColor(Color.argb(200, 21, 101, 192));
    }

    static final int ANLASILDI = 0, ANLAMADIM = 1, UYKU = 2, DINLIYOR = 3;
    private String durum = null;
    private int durumTip = ANLASILDI;
    private float gorunum = 1f; // 0 -> 1: şerit aşağıdan kayarak belirir

    /** Ekranın altında koyu cam şerit; null verilirse kaybolur. */
    void durum(String s, int tip) {
        boolean yeni = s != null && (!s.equals(durum) || tip != durumTip);
        durum = s;
        durumTip = tip;
        if (yeni) {
            android.animation.ValueAnimator a = android.animation.ValueAnimator.ofFloat(0f, 1f).setDuration(260);
            a.setInterpolator(new android.view.animation.DecelerateInterpolator());
            a.addUpdateListener(v -> { gorunum = (float) v.getAnimatedValue(); invalidate(); });
            a.start();
        }
        invalidate();
    }

    private void seritCiz(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        Paint yz = new Paint(Paint.ANTI_ALIAS_FLAG);
        yz.setColor(Color.WHITE);
        yz.setTextSize(22 * d);
        yz.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
        float h = 48 * d, r = 15 * d;
        float w = yz.measureText(durum) + 75 * d, x = (getWidth() - w) / 2;
        float y = getHeight() - 120 * d + (1 - gorunum) * 18 * d;
        RectF hap = new RectF(x, y, x + w, y + h);
        int kat = c.saveLayerAlpha(x - 20 * d, y - 20 * d, x + w + 20 * d, y + h + 20 * d, (int) (255 * gorunum));

        Paint zemin = new Paint(Paint.ANTI_ALIAS_FLAG);
        zemin.setColor(Color.argb(225, 24, 24, 28));
        zemin.setShadowLayer(9 * d, 0, 3 * d, Color.argb(110, 0, 0, 0));
        c.drawRoundRect(hap, h / 2, h / 2, zemin);
        Paint kenar = new Paint(Paint.ANTI_ALIAS_FLAG);
        kenar.setStyle(Paint.Style.STROKE);
        kenar.setStrokeWidth(d);
        kenar.setColor(Color.argb(40, 255, 255, 255));
        c.drawRoundRect(hap, h / 2, h / 2, kenar);

        float cx = x + 26 * d, cy = y + h / 2;
        Paint daire = new Paint(Paint.ANTI_ALIAS_FLAG);
        daire.setColor(durumTip == ANLASILDI || durumTip == DINLIYOR ? Color.rgb(46, 196, 110)
                : durumTip == UYKU ? Color.rgb(92, 94, 140) : Color.rgb(120, 120, 128));
        c.drawCircle(cx, cy, r, daire);
        Paint isaret = new Paint(Paint.ANTI_ALIAS_FLAG);
        isaret.setColor(Color.WHITE);
        if (durumTip == DINLIYOR) { // mikrofon: kapsül + kavis + ayak
            c.drawRoundRect(new RectF(cx - r * .25f, cy - r * .6f, cx + r * .25f, cy + r * .15f), r * .25f, r * .25f, isaret);
            isaret.setStyle(Paint.Style.STROKE);
            isaret.setStrokeWidth(2.2f * d);
            isaret.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(new RectF(cx - r * .45f, cy - r * .45f, cx + r * .45f, cy + r * .35f), 20, 140, false, isaret);
            c.drawLine(cx, cy + r * .35f, cx, cy + r * .6f, isaret);
        } else if (durumTip == UYKU) { // hilal ay
            c.drawCircle(cx, cy, r * .5f, isaret);
            c.drawCircle(cx + r * .25f, cy - r * .2f, r * .42f, daire);
        } else if (durumTip == ANLASILDI) {
            isaret.setStyle(Paint.Style.STROKE);
            isaret.setStrokeWidth(3.5f * d);
            isaret.setStrokeCap(Paint.Cap.ROUND);
            isaret.setStrokeJoin(Paint.Join.ROUND);
            android.graphics.Path p = new android.graphics.Path();
            p.moveTo(cx - r * .45f, cy);
            p.lineTo(cx - r * .1f, cy + r * .35f);
            p.lineTo(cx + r * .5f, cy - r * .35f);
            c.drawPath(p, isaret);
        } else {
            isaret.setTextSize(20 * d);
            isaret.setFakeBoldText(true);
            isaret.setTextAlign(Paint.Align.CENTER);
            c.drawText("?", cx, cy + 7 * d, isaret);
        }
        c.drawText(durum, x + 50 * d, cy - (yz.descent() + yz.ascent()) / 2, yz);
        c.restoreToCount(kat);
    }

    void ayarla(List<Rect> yeni, Set<Rect> kayan) {
        hedefler = yeni;
        kayanlar = kayan;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        getLocationOnScreen(konum); // hedefler ekran koordinatında; katmanın kaymasını düş
        float pay = yazi.getTextSize() * 0.25f, h = yazi.getTextSize() + pay;
        List<RectF> cizilen = new ArrayList<>();
        for (int i = 0; i < hedefler.size(); i++) {
            Rect r = hedefler.get(i);
            boolean kayan = kayanlar.contains(r);
            float left = r.left - konum[0], top = r.top - konum[1];
            c.drawRect(left, top, r.right - konum[0], r.bottom - konum[1], kayan ? maviCerceve : cerceve);
            String s = String.valueOf(i + 1);
            float w = yazi.measureText(s) + 2 * pay;
            // kayan alan: sol kenarın ortası; düğme: sol üst köşe
            float x = left, y = kayan ? top + (r.height() - h) / 2 : top;
            RectF kutu = new RectF(x, y, x + w, y + h);
            for (int deneme = 0; deneme < 6 && cakisiyor(kutu, cizilen); deneme++) kutu.offset(w + pay, 0); // üst üste binmesin
            cizilen.add(kutu);
            c.drawRoundRect(kutu, pay, pay, kayan ? mavi : sari);
            c.drawText(s, kutu.left + pay, kutu.top + yazi.getTextSize() * 0.95f, kayan ? beyazYazi : yazi);
        }
        if (durum != null) seritCiz(c); // alt ortada, gezinme çubuğunun üstünde
    }

    private static boolean cakisiyor(RectF k, List<RectF> l) {
        for (RectF o : l) if (RectF.intersects(k, o)) return true;
        return false;
    }
}
