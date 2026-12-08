package com.mug.kumanda;

import android.app.Activity;

/** Görünmez sayfa: bir an ekrana gelir, servise mikrofon iznini aldırır, kapanır. */
public class Baslatici extends Activity {
    @Override
    protected void onResume() {
        super.onResume();
        if (KumandaServisi.ornek != null) KumandaServisi.ornek.onPlana();
        finish();
    }
}
