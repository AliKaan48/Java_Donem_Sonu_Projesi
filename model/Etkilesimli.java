package model;

/**
 * Oyuncunun sol/sağ seçim yapabildiği (etkileşimli) kartlar için arayüz.
 */
public interface Etkilesimli {

    /** Seçimin etkilerini oyuncunun barlarına uygular. */
    void secimUygula(OyuncuDurumu durum, boolean sagSecim, ZorlukSeviyesi zorluk);

    /** Seçime ait kısa açıklama metnini döndürür. */
    String secenekMetniGetir(boolean sagSecim);

    /** Seçimin metriklere etkisini renkli (ANSI) özet metin olarak döndürür. */
    String etkiOzetiGetir(boolean sagSecim, ZorlukSeviyesi zorluk);
}
