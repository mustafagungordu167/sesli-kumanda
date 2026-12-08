package com.mug.kumanda;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileWriter;
import java.io.RandomAccessFile;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Duyulan sözlerin kaydı: hangi sözler yanlış anlaşılıyor, komutları ona göre ayarlamak için.
 *  Gizlilik: anlaşılmayan uzun cümleler (odadaki konuşma) kaydedilmez. Ana ekrandan "Kayıtları gönder" ile paylaşılır. */
public class Kayit extends ContentProvider {
    static final Uri ADRES = Uri.parse("content://com.mug.kumanda.kayit/kayit.txt");
    private static final long SINIR = 1_000_000; // ~1 MB'ı geçince eski yarısı atılır

    static File dosya(Context c) {
        return new File(c.getFilesDir(), "kayit.txt");
    }

    static synchronized void ekle(Context c, List<String> duyulan, String komut) {
        if (duyulan == null || duyulan.isEmpty() || duyulan.get(0).isEmpty()) return;
        if (komut == null && duyulan.get(0).split(" ").length > 6) return;
        File f = dosya(c);
        String zaman = new SimpleDateFormat("dd.MM HH:mm:ss", Locale.US).format(new Date());
        try {
            if (f.length() > SINIR) kirp(f);
            try (FileWriter w = new FileWriter(f, true)) {
                w.write(zaman + (komut != null ? "  ✓ " + komut : "  ✗ anlamadı") + "  |  " + String.join("  /  ", duyulan) + "\n");
            }
        } catch (Exception ignored) {
        }
    }

    private static void kirp(File f) throws Exception {
        byte[] b;
        try (RandomAccessFile r = new RandomAccessFile(f, "r")) {
            r.seek(f.length() / 2);
            r.readLine(); // yarım satırı atla
            b = new byte[(int) (f.length() - r.getFilePointer())];
            r.readFully(b);
        }
        try (java.io.FileOutputStream o = new java.io.FileOutputStream(f)) {
            o.write(b);
        }
    }

    static int satirSayisi(Context c) {
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(dosya(c)))) {
            return (int) r.lines().count();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Paylaş penceresini açar (WhatsApp, Gmail…). */
    static Intent gonder() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_STREAM, ADRES);
        i.putExtra(Intent.EXTRA_SUBJECT, "Sesli Kumanda kayıtları");
        i.setClipData(android.content.ClipData.newRawUri("", ADRES));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return Intent.createChooser(i, "Kayıtları gönder").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }

    // --- dosyayı başka uygulamaya vermek için en küçük paylaşım sağlayıcısı ---
    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
        MatrixCursor m = new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
        m.addRow(new Object[]{"sesli-kumanda-kayit.txt", dosya(getContext()).length()});
        return m;
    }

    @Override
    public String getType(Uri u) {
        return "text/plain";
    }

    @Override
    public ParcelFileDescriptor openFile(Uri u, String mod) throws java.io.FileNotFoundException {
        return ParcelFileDescriptor.open(dosya(getContext()), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Uri insert(Uri u, ContentValues v) {
        return null;
    }

    @Override
    public int delete(Uri u, String s, String[] a) {
        return 0;
    }

    @Override
    public int update(Uri u, ContentValues v, String s, String[] a) {
        return 0;
    }
}
