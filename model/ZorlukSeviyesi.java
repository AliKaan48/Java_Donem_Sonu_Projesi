package model;

/**
 * Zorluk seviyelerinin ortak atası (2. kalıtım hiyerarşisi).
 * Alt sınıflar: KolayMod, NormalMod, ZorMod
 */
public abstract class ZorlukSeviyesi {

    private final String ad;
    private final String aciklama;

    /** Zorluk adı ve açıklaması ile oluşturur. */
    protected ZorlukSeviyesi(String ad, String aciklama) {
        this.ad = ad;
        this.aciklama = aciklama;
    }

    /** Belirtilen barın (0=Akademik, 1=Ekonomik, 2=Sosyal, 3=Sağlık) başlangıç değerini döndürür. */
    public abstract int baslangicDegeriGetir(int barNo);

    /** Negatif etkilerle çarpılacak katsayıyı döndürür. */
    public abstract double negatifCarpanGetir();

    /** Skor hesabında kullanılan puan çarpanını döndürür. */
    public abstract double puanCarpaniGetir();

    /** Zorluk adını döndürür. */
    public String getAd() {
        return ad;
    }

    /** Zorluk açıklamasını döndürür. */
    public String getAciklama() {
        return aciklama;
    }

    /** Ham etkiyi zorluğa göre ayarlar: sadece negatif etkiler çarpanla değişir. */
    public int etkiyiAyarla(int hamEtki) {
        if (hamEtki < 0) {
            double sonuc = hamEtki * negatifCarpanGetir();
            return (int) Math.round(sonuc);
        }
        return hamEtki;
    }

    @Override
    public String toString() {
        return ad + " - " + aciklama;
    }
}
