package model;

import istisna.KayitDosyasiException;

/**
 * Dosyaya tek satır olarak yazılıp okunabilen nesneler için arayüz.
 */
public interface Kaydedilebilir {

    /** Nesneyi dosyaya yazılacak tek satırlık metne dönüştürür. */
    String dosyaSatirinaDonustur();

    /** Dosyadan okunan satırı çözümleyip nesnenin alanlarını doldurur. */
    void satirdanYukle(String satir) throws KayitDosyasiException;

    /** Kaydı benzersiz tanımlayan anahtarı döndürür. */
    String kayitAnahtariGetir();
}
