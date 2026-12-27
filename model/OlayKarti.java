package model;

/**
 * Sıradan üniversite olayı kartı (3 seviyeli kalıtımın 3. basamağı).
 * Etkiler sadece zorluk seviyesine göre ayarlanır.
 */
public class OlayKarti extends OyunKarti implements Etkilesimli {

    /** Dosyadan yüklenmek üzere boş olay kartı oluşturur. */
    public OlayKarti() {
        super();
    }

    /** Tüm alanları verilen olay kartı oluşturur. */
    public OlayKarti(String kategori, String metin, String solSecenek, String sagSecenek,
                     int[] solEtki, int[] sagEtki) {
        super(kategori, metin, solSecenek, sagSecenek, solEtki, sagEtki);
    }

    @Override
    public String kartTuruGetir() {
        return "OLAY";
    }

    @Override
    public int etkiHesapla(int hamEtki, ZorlukSeviyesi zorluk) {
        return zorluk.etkiyiAyarla(hamEtki);
    }

    @Override
    public void secimUygula(OyuncuDurumu durum, boolean sagSecim, ZorlukSeviyesi zorluk) {
        etkileriUygula(durum, sagSecim, zorluk);
    }

    @Override
    public String secenekMetniGetir(boolean sagSecim) {
        return secenekGetir(sagSecim);
    }

    @Override
    public String etkiOzetiGetir(boolean sagSecim, ZorlukSeviyesi zorluk) {
        return etkiMetniOlustur(sagSecim, zorluk);
    }
}
