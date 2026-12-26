package servis;

import istisna.KayitDosyasiException;
import model.OyuncuDurumu;

/**
 * Oyun sırasında arka planda belirli aralıklarla savegame.txt yedeği alan thread.
 */
public class OtomatikKayitThread extends Thread {

    private final OyuncuDurumu durum;
    private final long aralikMilisaniye;
    private volatile boolean calisiyor;

    /** Kaydedilecek oyuncu durumu ve yedekleme aralığı (milisaniye) ile oluşturur. */
    public OtomatikKayitThread(OyuncuDurumu durum, long aralikMilisaniye) {
        super("OtomatikKayit");
        this.durum = durum;
        this.aralikMilisaniye = aralikMilisaniye;
        this.calisiyor = true;
        setDaemon(true);
    }

    /** Thread'in döngüsünü durdurur. */
    public void durdur() {
        calisiyor = false;
    }

    @Override
    public void run() {
        OyunYoneticisi yonetici = OyunYoneticisi.getInstance();
        while (calisiyor) {
            try {
                Thread.sleep(aralikMilisaniye);
            } catch (InterruptedException e) {
                // Oyun bittiği için thread kesildi: döngüden çıkılır
                calisiyor = false;
                break;
            }
            if (calisiyor && !durum.isOyunBitti()) {
                try {
                    yonetici.oyunuKaydet(durum);
                    yonetici.logYaz("Otomatik kayıt alındı.");
                } catch (KayitDosyasiException e) {
                    yonetici.logYaz("Otomatik kayıt başarısız: " + e.getMessage());
                }
            }
        }
    }
}
