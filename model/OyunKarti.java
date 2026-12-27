package model;

import araclar.KonsolYardimcisi;
import istisna.KayitDosyasiException;

/**
 * Tüm oyun kartlarının soyut atası (3 seviyeli kalıtımın 2. basamağı).
 * Her kartın bir kategorisi, metni ve sol/sağ seçeneklerinin 4 barlık etki dizileri vardır.
 * Etki dizisi sırası: Akademik, Ekonomik, Sosyal, Sağlık
 */
public abstract class OyunKarti extends OyunVarligi implements Comparable<OyunKarti> {

    /** Bir seçimin aynı anda etkileyebileceği en fazla metrik sayısı. */
    public static final int MAKS_ETKILENEN_METRIK = 3;

    private String kategori;
    private String metin;
    private String solSecenek;
    private String sagSecenek;
    private int[] solEtki;
    private int[] sagEtki;

    /** Dosyadan yüklemek için boş bir kart oluşturur. */
    protected OyunKarti() {

        this("Genel", "Boş kart");
    }

    /** Sadece kategori ve metinle kart oluşturur (etkiler sıfır). */
    protected OyunKarti(String kategori, String metin) {
        this(kategori, metin, "Sol seçenek", "Sağ seçenek", new int[4], new int[4]);
    }

    /** Tüm alanları verilen kart oluşturur. */
    protected OyunKarti(String kategori, String metin, String solSecenek, String sagSecenek,
                        int[] solEtki, int[] sagEtki) {
        super("Kart-" + kategori);
        setKategori(kategori);
        setMetin(metin);
        setSolSecenek(solSecenek);
        setSagSecenek(sagSecenek);
        setSolEtki(solEtki);
        setSagEtki(sagEtki);
    }

    /** Kartın türünü ("OLAY" veya "KRIZ") döndürür. */
    public abstract String kartTuruGetir();

    /** Ham etkiyi zorluk seviyesine (ve kart türüne) göre hesaplar. */
    public abstract int etkiHesapla(int hamEtki, ZorlukSeviyesi zorluk);

    @Override
    public String varlikTuruGetir() {

        return "Kart";
    }

    @Override
    public String ozetGetir() {

        return "[" + kategori + "] " + metin;
    }

    /** Sol veya sağ seçimin etki dizisinin kopyasını döndürür. */
    public int[] etkiDizisiGetir(boolean sagSecim) {
        if (sagSecim) {
            return sagEtki.clone();
        }
        return solEtki.clone();
    }

    /** Sol veya sağ seçeneğin metnini döndürür. */
    public String secenekGetir(boolean sagSecim) {

        return sagSecim ? sagSecenek : solSecenek;
    }

    /** Seçimin etkilerini zorluğa göre hesaplayıp oyuncunun barlarına uygular. */
    protected void etkileriUygula(OyuncuDurumu durum, boolean sagSecim, ZorlukSeviyesi zorluk) {
        int[] etkiler = sagSecim ? sagEtki : solEtki;
        for (int i = 0; i < etkiler.length; i++) {
            int sonuc = etkiHesapla(etkiler[i], zorluk);
            durum.barDegistir(i, sonuc);
        }
    }

    /** Seçimin etkilerini renkli (yeşil/kırmızı) özet metin olarak üretir. */
    protected String etkiMetniOlustur(boolean sagSecim, ZorlukSeviyesi zorluk) {
        int[] etkiler = sagSecim ? sagEtki : solEtki;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < etkiler.length; i++) {
            int sonuc = etkiHesapla(etkiler[i], zorluk);
            if (sonuc != 0) {
                if (sb.length() > 0) {
                    sb.append("  ");
                }
                sb.append(KonsolYardimcisi.etkiRenklendir(sonuc, OyuncuDurumu.BAR_ADLARI[i]));
            }
        }
        if (sb.length() == 0) {
            return "Etki yok";
        }
        return sb.toString();
    }

    /** Kartı cards.txt formatında tek satıra dönüştürür. */
    public String kartSatiriGetir() {
        return kartTuruGetir() + ";" + kategori + ";" + metin + ";" + solSecenek + ";"
                + sagSecenek + ";" + diziyiMetneCevir(solEtki) + ";" + diziyiMetneCevir(sagEtki);
    }

    /** cards.txt satırını çözümleyip kartın alanlarını doldurur. */
    public void kartVerisiniYukle(String satir) throws KayitDosyasiException {
        if (satir == null) {
            throw new KayitDosyasiException("Kart satırı boş (null).");
        }
        String[] parcalar = satir.split(";");
        if (parcalar.length != 7) {
            throw new KayitDosyasiException("Bozuk kart satırı (7 alan bekleniyordu): " + satir);
        }
        try {
            int[] sol = metindenDiziye(parcalar[5]);
            int[] sag = metindenDiziye(parcalar[6]);
            setKategori(parcalar[1]);
            setMetin(parcalar[2]);
            setSolSecenek(parcalar[3]);
            setSagSecenek(parcalar[4]);
            setSolEtki(sol);
            setSagEtki(sag);
        } catch (NumberFormatException e) {
            throw new KayitDosyasiException("Kart etkileri sayı değil: " + satir, e);
        } catch (IllegalArgumentException e) {
            throw new KayitDosyasiException("Kart verisi geçersiz: " + satir, e);
        }
    }

    // Etki dizisini "10,-5,0,3" biçiminde yazıya çevirir
    private static String diziyiMetneCevir(int[] dizi) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < dizi.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(dizi[i]);
        }
        return sb.toString();
    }

    // "10,-5,0,3" yazısını 4 elemanlı int dizisine çevirir
    private static int[] metindenDiziye(String metin) {
        String[] parcalar = metin.split(",");
        if (parcalar.length != 4) {
            throw new IllegalArgumentException("Etki dizisi 4 elemanlı olmalıdır.");
        }
        int[] dizi = new int[4];
        for (int i = 0; i < 4; i++) {
            dizi[i] = Integer.parseInt(parcalar[i].trim());
        }
        return dizi;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Kart kategorisi boş olamaz.");
        }
        this.kategori = kategori.trim();
    }

    public String getMetin() {
        return metin;
    }

    public void setMetin(String metin) {
        if (metin == null || metin.trim().isEmpty()) {
            throw new IllegalArgumentException("Kart metni boş olamaz.");
        }
        this.metin = metin.trim();
    }

    public String getSolSecenek() {
        return solSecenek;
    }

    public void setSolSecenek(String solSecenek) {
        if (solSecenek == null || solSecenek.trim().isEmpty()) {
            throw new IllegalArgumentException("Sol seçenek boş olamaz.");
        }
        this.solSecenek = solSecenek.trim();
    }

    public String getSagSecenek() {
        return sagSecenek;
    }

    public void setSagSecenek(String sagSecenek) {
        if (sagSecenek == null || sagSecenek.trim().isEmpty()) {
            throw new IllegalArgumentException("Sağ seçenek boş olamaz.");
        }
        this.sagSecenek = sagSecenek.trim();
    }

    public void setSolEtki(int[] solEtki) {
        if (solEtki == null || solEtki.length != 4) {
            throw new IllegalArgumentException("Sol etki dizisi 4 elemanlı olmalıdır.");
        }
        etkiSayisiniDenetle(solEtki, "Sol");
        this.solEtki = solEtki.clone();
    }

    public void setSagEtki(int[] sagEtki) {
        if (sagEtki == null || sagEtki.length != 4) {
            throw new IllegalArgumentException("Sağ etki dizisi 4 elemanlı olmalıdır.");
        }
        etkiSayisiniDenetle(sagEtki, "Sağ");
        this.sagEtki = sagEtki.clone();
    }

    // Bir seçim en fazla 3 metriği etkileyebilir (4 metriği birden etkileyen kart olamaz)
    private static void etkiSayisiniDenetle(int[] etki, String taraf) {
        int etkilenen = 0;
        for (int i = 0; i < etki.length; i++) {
            if (etki[i] != 0) {
                etkilenen++;
            }
        }
        if (etkilenen > MAKS_ETKILENEN_METRIK) {
            throw new IllegalArgumentException(taraf + " seçim en fazla " + MAKS_ETKILENEN_METRIK
                    + " metriği etkileyebilir.");
        }
    }

    /** Kartları önce kategoriye, sonra metne göre sıralar. */
    @Override
    public int compareTo(OyunKarti diger) {
        int sonuc = kategori.compareTo(diger.kategori);
        if (sonuc == 0) {
            sonuc = metin.compareTo(diger.metin);
        }
        return sonuc;
    }

    /** İki kart aynı metne sahipse eşit sayılır (tekrarlı kartları HashSet engeller). */
    @Override
    public boolean equals(Object diger) {
        if (this == diger) {
            return true;
        }
        if (!(diger instanceof OyunKarti)) {
            return false;
        }
        OyunKarti d = (OyunKarti) diger;
        return metin.equalsIgnoreCase(d.metin);
    }

    @Override
    public int hashCode() {
        return metin.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return kartTuruGetir() + " | " + ozetGetir();
    }
}
