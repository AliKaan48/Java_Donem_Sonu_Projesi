package servis;

import model.OyuncuDurumu;

/**
 * Aktif oyun süresini sayan görev (Runnable).
 * Her saniye OyuncuDurumu'ndaki oturum süresini 1 artırır.
 */
public class OturumSayaciGorevi implements Runnable {

    private final OyuncuDurumu durum;
    private volatile boolean calisiyor;

    /** Sayacın çalışacağı oyuncu durumunu alır. */
    public OturumSayaciGorevi(OyuncuDurumu durum) {
        this.durum = durum;
        this.calisiyor = true;
    }

    /** Sayacı durdurur. */
    public void durdur() {
        calisiyor = false;
    }

    @Override
    public void run() {
        while (calisiyor) {
            try {
                Thread.sleep(1000L);
            } catch (InterruptedException e) {
                // Thread kesildi: döngüden çıkılır
                calisiyor = false;
                break;
            }
            saniyeIsle();
        }
    }

    // Bir saniyeyi oyuncu durumuna işler (synchronized)
    private synchronized void saniyeIsle() {
        durum.oturumSuresiniArtir(1L);
    }
}
