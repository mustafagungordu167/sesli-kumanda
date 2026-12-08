package com.mug.kumanda;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Bildirimdeki "Kapat / Aç" düğmesi buraya gelir. */
public class DegistirAlici extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Ayarlar.koy(c, Ayarlar.ACIK, !Ayarlar.al(c, Ayarlar.ACIK));
        if (KumandaServisi.ornek != null) KumandaServisi.ornek.ayarDegisti();
    }
}
