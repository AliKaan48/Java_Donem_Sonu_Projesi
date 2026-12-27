package model;

import istisna.GameOverException;
import istisna.KayitDosyasiException;

/**
 * Oyuncunun anlık oyun durumunu tutan sınıf (OyunVarligi'nden türer).
 * 4 StatBar dizisi, 8x10 OyunKarti matrisi ve tüm primitive/wrapper tiplerini barındırır.
 * Kaydedilebilir arayüzü sayesinde savegame.txt dosyasına yazılıp okunabilir.
 */
public class OyuncuDurumu extends OyunVarligi implements Kaydedilebilir {

    /** Barların adları: 0=Akademik, 1=Ekonomik, 2=Sosyal, 3=Sağlık */
    public static final String[] BAR_ADLARI = {"Akademik", "Ekonomik", "Sosyal", "Sağlık"};
    public static final int BAR_SAYISI = 4;
    public static final int DONEM_SAYISI = 8;
    public static final int DONEM_TUR_SAYISI = 5;
    public static final int AZAMI_BAR_DEGERI = 100;

    /**
     * Tek bir metriği (Akademik, Ekonomik...) temsil eden iç sınıf.
     * Değer her zaman 0 ile 100 arasında tutulur (tavan sınırı = clamping).
     */
    public static class StatBar {
        private final String ad;
        private int deger;

        /** Ad ve başlangıç değeri ile bar oluşturur. */
        public StatBar(String ad, int deger) {
            this.ad = ad;
            setDeger(deger);
        }

        public String getAd() {
            return ad;
        }

        public int getDeger() {
            return deger;
        }

        /** Değeri doğrudan atar; 0-100 dışındaysa hata fırlatır. */
        public void setDeger(int deger) {
            if (deger < 0 || deger > AZAMI_BAR_DEGERI) {
                throw new IllegalArgumentException(ad + " değeri 0 ile 100 arasında olmalıdır.");
            }
            this.deger = deger;
        }

        /** Değere miktar ekler; 100'ü aşarsa 100'e, 0'ın altına inerse 0'a sabitler. */
        public void degerEkle(int miktar) {
            int yeni = deger + miktar;
            if (yeni > AZAMI_BAR_DEGERI) {
                yeni = AZAMI_BAR_DEGERI;
            }
            if (yeni < 0) {
                yeni = 0;
            }
            deger = yeni;
        }
    }

    // --- 8 primitive tip ---
    private byte donem;            // 1..8
    private short toplamTur;       // 0..40
    private int tur;               // dönem içindeki tur: 0..5
    private long oturumSuresi;     // saniye cinsinden aktif oyun süresi
    private float ortalamaBar;     // 4 barın ortalaması
    private double gano;           // 0.00 - 4.00 arası
    private char notHarfi;         // A, B, C, D, F
    private boolean oyunBitti;

    // --- Wrapper sınıfları ---
    private Integer kararSayisi;
    private Double basariYuzdesi;
    private Boolean mezunOldu;

    // --- Diğer alanlar ---
    private String zorlukAdi;
    private StatBar[] barlar;
    private OyunKarti[][] kartMatrisi;

    /** Varsayılan değerlerle oyuncu durumu oluşturur. */
    public OyuncuDurumu() {

        this("Oyuncu", new NormalMod());
    }

    /** Oyuncu adı ve zorluğu ile yeni oyun durumu oluşturur. */
    public OyuncuDurumu(String oyuncuAdi, ZorlukSeviyesi zorluk) {
        super(adiTemizle(oyuncuAdi));
        if (zorluk == null) {
            throw new IllegalArgumentException("Zorluk seviyesi null olamaz.");
        }
        this.barlar = new StatBar[BAR_SAYISI];
        for (int i = 0; i < BAR_SAYISI; i++) {
            this.barlar[i] = new StatBar(BAR_ADLARI[i], 50);
        }
        this.kartMatrisi = new OyunKarti[DONEM_SAYISI][DONEM_TUR_SAYISI];
        setZorlukAdi(zorluk.getAd());
        this.donem = 1;
        this.tur = 0;
        this.toplamTur = 0;
        this.oturumSuresi = 0L;
        this.oyunBitti = false;
        this.kararSayisi = Integer.valueOf(0);
        this.basariYuzdesi = Double.valueOf(0.0);
        this.mezunOldu = Boolean.FALSE;
        barlariZorlugaGoreAyarla(zorluk);
        istatistikleriGuncelle();
    }

    // Kayıt dosyasını bozmaması için ';' karakterini boşluğa çevirir
    private static String adiTemizle(String ad) {
        if (ad == null) {
            throw new IllegalArgumentException("Oyuncu adı null olamaz.");
        }
        return ad.replace(';', ' ').trim();
    }

    @Override
    public String varlikTuruGetir() {
        return "Oyuncu";
    }

    @Override
    public String ozetGetir() {
        return String.format("%s | Dönem %d, Tur %d | GANO %.2f (%c)",
                getAd(), (int) donem, tur, gano, notHarfi);
    }

    /** Barları zorluk seviyesinin başlangıç değerlerine ayarlar. */
    public void barlariZorlugaGoreAyarla(ZorlukSeviyesi zorluk) {
        for (int i = 0; i < BAR_SAYISI; i++) {
            barlar[i].setDeger(zorluk.baslangicDegeriGetir(i));
        }
    }

    /** Barın değerini numarasına göre değiştirir (0=Akademik ... 3=Sağlık). */
    public void barDegistir(int barNo, int miktar) {
        if (barNo < 0 || barNo >= BAR_SAYISI) {
            throw new IllegalArgumentException("Geçersiz bar numarası: " + barNo);
        }
        barlar[barNo].degerEkle(miktar);
    }

    /** Barın değerini adına göre değiştirir (overload). */
    public void barDegistir(String barAdi, int miktar) {
        for (int i = 0; i < BAR_SAYISI; i++) {
            if (BAR_ADLARI[i].equalsIgnoreCase(barAdi)) {
                barDegistir(i, miktar);
                return;
            }
        }
        throw new IllegalArgumentException("Bilinmeyen bar adı: " + barAdi);
    }

    /** Barın anlık değerini döndürür. */
    public int barDegeriGetir(int barNo) {
        if (barNo < 0 || barNo >= BAR_SAYISI) {
            throw new IllegalArgumentException("Geçersiz bar numarası: " + barNo);
        }
        return barlar[barNo].getDeger();
    }

    /**
     * Herhangi bir bar 0 veya altındaysa GameOverException fırlatır.
     * Mesajlar bara göre özel olarak seçilir.
     */
    public void oyunBitisiniKontrolEt() throws GameOverException {
        int[] kontrolSirasi = {3, 0, 2, 1};
        for (int i = 0; i < kontrolSirasi.length; i++) {
            int barNo = kontrolSirasi[i];
            if (barlar[barNo].getDeger() <= 0) {
                oyunBitti = true;
                mezunOldu = Boolean.FALSE;
                throw new GameOverException(bitisMesajiGetir(barNo), BAR_ADLARI[barNo]);
            }
        }
    }

    // Biten bara göre özel oyun sonu mesajını döndürür
    private String bitisMesajiGetir(int barNo) {
        switch (barNo) {
            case 0:
                return "OYUN BİTTİ! (Akademik %0) - GANO yerlerde süründü, transkriptin FF doldu ve okuldan ilişiğin kesildi.";
            case 1:
                return "OYUN BİTTİ! (Ekonomik %0) - İflas ettin! Yurt aidatını ödeyecek paran kalmadı, borçlarını ödemek için tam zamanlı çalışmaya başladın ve okulu bıraktın.";
            case 2:
                return "OYUN BİTTİ! (Sosyal %0) - Herkes senden uzaklaştı, ağır depresyona girdin ve okulu bıraktın.";
            case 3:
                return "OYUN BİTTİ! (Sağlık %0) - Bünyen bu üniversite temposunu daha fazla kaldıramadı ve hastanelik oldun.";
            default:
                return "OYUN BİTTİ!";
        }
    }

    /** Bir tur oynandığında sayaçları artırır ve istatistikleri günceller. */
    public void turuIlerlet() {
        tur++;
        toplamTur++;
        kararSayisi = Integer.valueOf(kararSayisi.intValue() + 1);
        istatistikleriGuncelle();
    }

    /** Dönemin 5 kartı da oynandı mı? */
    public boolean donemBittiMi() {
        return tur >= DONEM_TUR_SAYISI;
    }

    /** Oyuncu son dönemde (8. dönem) mi? */
    public boolean sonDonemMi() {
        return donem >= DONEM_SAYISI;
    }

    /** Bir sonraki döneme geçer ve tur sayacını sıfırlar. */
    public void sonrakiDonemeGec() {
        donem++;
        tur = 0;
    }

    /** Ortalama bar, GANO, harf notu ve başarı yüzdesini yeniden hesaplar. */
    public void istatistikleriGuncelle() {
        int toplam = 0;
        for (StatBar bar : barlar) {
            toplam += bar.getDeger();
        }
        ortalamaBar = toplam / 4.0f;                      // int -> float (otomatik dönüşüm)
        gano = barlar[0].getDeger() * 4.0 / AZAMI_BAR_DEGERI;
        if (gano >= 3.5) {
            notHarfi = 'A';
        } else if (gano >= 3.0) {
            notHarfi = 'B';
        } else if (gano >= 2.0) {
            notHarfi = 'C';
        } else if (gano >= 1.0) {
            notHarfi = 'D';
        } else {
            notHarfi = 'F';
        }
        basariYuzdesi = Double.valueOf(toplamTur * 100.0 / (DONEM_SAYISI * DONEM_TUR_SAYISI));
    }

    /** Oyun sonu skorunu hesaplar: oynanan tur ve bar toplamı, zorluk çarpanıyla büyütülür. */
    public int puanHesapla(ZorlukSeviyesi zorluk) {
        int barToplami = 0;
        for (int i = 0; i < BAR_SAYISI; i++) {
            barToplami += barlar[i].getDeger();
        }
        double ham = toplamTur * 10 + barToplami * 5;
        return (int) (ham * zorluk.puanCarpaniGetir());
    }

    /** Oturum süresini artırır; sayaç thread'i ile paylaşıldığı için synchronized'dır. */
    public synchronized void oturumSuresiniArtir(long saniye) {
        oturumSuresi += saniye;
    }

    /** Oturum süresini saniye olarak döndürür. */
    public synchronized long getOturumSuresi() {
        return oturumSuresi;
    }

    /** Oturum süresini "dd:ss" biçiminde döndürür (bölme ve mod işlemi). */
    public String oturumSuresiMetni() {
        long saniye = getOturumSuresi();
        long dakika = saniye / 60;
        long kalanSaniye = saniye % 60;
        return String.format("%02d:%02d", dakika, kalanSaniye);
    }

    /** Verilen dönem ve tur konumuna kart yerleştirir (indeksler 0'dan başlar). */
    public void kartKoy(int donemIndeksi, int turIndeksi, OyunKarti kart) {
        if (donemIndeksi < 0 || donemIndeksi >= DONEM_SAYISI
                || turIndeksi < 0 || turIndeksi >= DONEM_TUR_SAYISI) {
            throw new IllegalArgumentException("Kart matrisi konumu geçersiz.");
        }
        kartMatrisi[donemIndeksi][turIndeksi] = kart;
    }

    /** Verilen konumdaki kartı döndürür (indeksler 0'dan başlar). */
    public OyunKarti kartGetir(int donemIndeksi, int turIndeksi) {
        if (donemIndeksi < 0 || donemIndeksi >= DONEM_SAYISI
                || turIndeksi < 0 || turIndeksi >= DONEM_TUR_SAYISI) {
            throw new IllegalArgumentException("Kart matrisi konumu geçersiz.");
        }
        return kartMatrisi[donemIndeksi][turIndeksi];
    }

    // ---------------- Kaydedilebilir arayüzü ----------------

    @Override
    public synchronized String dosyaSatirinaDonustur() {
        StringBuilder sb = new StringBuilder();
        sb.append(getAd()).append(";");
        sb.append(zorlukAdi).append(";");
        sb.append(donem).append(";");
        sb.append(tur).append(";");
        sb.append(toplamTur).append(";");
        sb.append(oturumSuresi).append(";");
        for (int i = 0; i < BAR_SAYISI; i++) {
            sb.append(barlar[i].getDeger()).append(";");
        }
        sb.append(kararSayisi);
        return sb.toString();
    }

    @Override
    public synchronized void satirdanYukle(String satir) throws KayitDosyasiException {
        if (satir == null) {
            throw new KayitDosyasiException("Kayıt satırı boş (null).");
        }
        String[] p = satir.split(";");
        if (p.length != 11) {
            throw new KayitDosyasiException("Bozuk kayıt satırı (11 alan bekleniyordu): " + satir);
        }
        try {
            byte yeniDonem = Byte.parseByte(p[2].trim());
            int yeniTur = Integer.parseInt(p[3].trim());
            short yeniToplamTur = Short.parseShort(p[4].trim());
            long yeniSure = Long.parseLong(p[5].trim());
            int[] degerler = new int[BAR_SAYISI];
            for (int i = 0; i < BAR_SAYISI; i++) {
                degerler[i] = Integer.parseInt(p[6 + i].trim());
            }
            int yeniKarar = Integer.parseInt(p[10].trim());

            setAd(adiTemizle(p[0]));
            setZorlukAdi(p[1]);
            setDonem(yeniDonem);
            setTur(yeniTur);
            setToplamTur(yeniToplamTur);
            for (int i = 0; i < BAR_SAYISI; i++) {
                barlar[i].setDeger(degerler[i]);
            }
            oturumSuresi = yeniSure;
            kararSayisi = Integer.valueOf(yeniKarar);
            oyunBitti = false;
            mezunOldu = Boolean.FALSE;
            istatistikleriGuncelle();
        } catch (NumberFormatException e) {
            throw new KayitDosyasiException("Kayıt dosyasında sayı bekleyen alan bozuk: " + satir, e);
        } catch (IllegalArgumentException e) {
            throw new KayitDosyasiException("Kayıt değerleri geçersiz: " + e.getMessage(), e);
        }
    }

    @Override
    public String kayitAnahtariGetir() {
        return "OYUNCU-" + getAd();
    }

    // ---------------- Getter / Setter ----------------

    public String getOyuncuAdi() {
        return getAd();
    }

    public String getZorlukAdi() {
        return zorlukAdi;
    }

    public void setZorlukAdi(String zorlukAdi) {
        if (zorlukAdi == null || zorlukAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Zorluk adı boş olamaz.");
        }
        this.zorlukAdi = zorlukAdi.trim();
    }

    public int getDonem() {
        return donem;
    }

    public void setDonem(int donem) {
        if (donem < 1 || donem > DONEM_SAYISI) {
            throw new IllegalArgumentException("Dönem 1 ile 8 arasında olmalıdır: " + donem);
        }
        this.donem = (byte) donem;     // int -> byte (bilinçli daraltma dönüşümü)
    }

    public int getTur() {
        return tur;
    }

    public void setTur(int tur) {
        if (tur < 0 || tur > DONEM_TUR_SAYISI) {
            throw new IllegalArgumentException("Tur 0 ile 10 arasında olmalıdır: " + tur);
        }
        this.tur = tur;
    }

    public int getToplamTur() {
        return toplamTur;
    }

    public void setToplamTur(int toplamTur) {
        if (toplamTur < 0 || toplamTur > DONEM_SAYISI * DONEM_TUR_SAYISI) {
            throw new IllegalArgumentException("Toplam tur 0 ile 40 arasında olmalıdır: " + toplamTur);
        }
        this.toplamTur = (short) toplamTur;
    }

    public float getOrtalamaBar() {
        return ortalamaBar;
    }

    public double getGano() {
        return gano;
    }

    public char getNotHarfi() {
        return notHarfi;
    }

    public synchronized boolean isOyunBitti() {
        return oyunBitti;
    }

    public synchronized void setOyunBitti(boolean oyunBitti) {
        this.oyunBitti = oyunBitti;
    }

    public Integer getKararSayisi() {
        return kararSayisi;
    }

    public Double getBasariYuzdesi() {
        return basariYuzdesi;
    }

    public Boolean getMezunOldu() {
        return mezunOldu;
    }

    public void setMezunOldu(Boolean mezunOldu) {
        if (mezunOldu == null) {
            throw new IllegalArgumentException("Mezuniyet durumu null olamaz.");
        }
        this.mezunOldu = mezunOldu;
    }

    public StatBar[] getBarlar() {
        return barlar;
    }
}
