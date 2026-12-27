package model;

import istisna.KayitDosyasiException;

/**
 * Kriz kartı (3 seviyeli kalıtımın 3. basamağı).
 * Hem Etkilesimli hem Kaydedilebilir arayüzlerini uygular.
 * Kriz anlarında hem kazanç hem kayıp, zorluk çarpanının üstüne ayrıca büyütülür.
 */
public class KrizKarti extends OyunKarti implements Etkilesimli, Kaydedilebilir {

    /** Varsayılan kriz büyütme çarpanı. */
    public static final double VARSAYILAN_KRIZ_CARPANI = 1.5;

    private double krizCarpani;

    /** Dosyadan yüklenmek üzere boş kriz kartı oluşturur. */
    public KrizKarti() {
        super();
        this.krizCarpani = VARSAYILAN_KRIZ_CARPANI;
    }

    /** Tüm alanları verilen kriz kartı oluşturur. */
    public KrizKarti(String kategori, String metin, String solSecenek, String sagSecenek,
                     int[] solEtki, int[] sagEtki, double krizCarpani) {
        super(kategori, metin, solSecenek, sagSecenek, solEtki, sagEtki);
        setKrizCarpani(krizCarpani);
    }

    public double getKrizCarpani() {
        return krizCarpani;
    }

    public void setKrizCarpani(double krizCarpani) {
        if (krizCarpani < 1.0 || krizCarpani > 3.0) {
            throw new IllegalArgumentException("Kriz çarpanı 1.0 ile 3.0 arasında olmalıdır.");
        }
        this.krizCarpani = krizCarpani;
    }

    @Override
    public String kartTuruGetir() {
        return "KRIZ";
    }

    /** Önce zorluk ayarı yapılır, sonra kriz çarpanıyla büyütülür. */
    @Override
    public int etkiHesapla(int hamEtki, ZorlukSeviyesi zorluk) {
        int ayarli = zorluk.etkiyiAyarla(hamEtki);
        double buyutulmus = ayarli * krizCarpani;
        return (int) Math.round(buyutulmus);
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

    @Override
    public String dosyaSatirinaDonustur() {
        return kartSatiriGetir();
    }

    @Override
    public void satirdanYukle(String satir) throws KayitDosyasiException {
        kartVerisiniYukle(satir);
    }

    @Override
    public String kayitAnahtariGetir() {
        return "KRIZ-" + getId();
    }
}
