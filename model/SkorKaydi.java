package model;

import araclar.DosyaYardimcisi;
import istisna.KayitDosyasiException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Yüksek skor tablosundaki tek bir kaydı temsil eder.
 * Doğal sıralaması (Comparable) puana göredir: yüksek puan önce gelir.
 */
public class SkorKaydi implements Comparable<SkorKaydi>, Kaydedilebilir {

    private String oyuncuAdi;
    private String zorlukAdi;
    private int puan;
    private String sonuc;
    private LocalDateTime tarih;

    /** Dosyadan yüklemek için boş kayıt oluşturur. */
    public SkorKaydi() {
        this("Bilinmeyen", "NORMAL", 0, "-");
    }

    /** Şu anki tarih ile skor kaydı oluşturur. */
    public SkorKaydi(String oyuncuAdi, String zorlukAdi, int puan, String sonuc) {
        this(oyuncuAdi, zorlukAdi, puan, sonuc, LocalDateTime.now());
    }

    /** Tüm alanları verilen skor kaydı oluşturur. */
    public SkorKaydi(String oyuncuAdi, String zorlukAdi, int puan,
                     String sonuc, LocalDateTime tarih) {
        setOyuncuAdi(oyuncuAdi);
        setZorlukAdi(zorlukAdi);
        setPuan(puan);
        setSonuc(sonuc);
        setTarih(tarih);
    }

    // Kayıt dosyasını bozmaması için ';' karakterini temizler
    private static String metniTemizle(String metin, String alanAdi) {
        if (metin == null || metin.trim().isEmpty()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return metin.replace(';', ' ').trim();
    }

    public String getOyuncuAdi() {
        return oyuncuAdi;
    }

    public void setOyuncuAdi(String oyuncuAdi) {
        this.oyuncuAdi = metniTemizle(oyuncuAdi, "Oyuncu adı");
    }

    public String getZorlukAdi() {
        return zorlukAdi;
    }

    public void setZorlukAdi(String zorlukAdi) {
        this.zorlukAdi = metniTemizle(zorlukAdi, "Zorluk");
    }

    public int getPuan() {
        return puan;
    }

    public void setPuan(int puan) {
        if (puan < 0) {
            throw new IllegalArgumentException("Puan negatif olamaz: " + puan);
        }
        this.puan = puan;
    }

    public String getSonuc() {
        return sonuc;
    }

    public void setSonuc(String sonuc) {
        this.sonuc = metniTemizle(sonuc, "Sonuç");
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public void setTarih(LocalDateTime tarih) {
        if (tarih == null) {
            throw new IllegalArgumentException("Tarih null olamaz.");
        }
        this.tarih = tarih;
    }

    @Override
    public String dosyaSatirinaDonustur() {
        return oyuncuAdi + ";" + zorlukAdi + ";" + puan + ";"
                + DosyaYardimcisi.tarihiMetneCevir(tarih) + ";" + sonuc;
    }

    @Override
    public void satirdanYukle(String satir) throws KayitDosyasiException {
        if (satir == null) {
            throw new KayitDosyasiException("Skor satırı boş (null).");
        }
        String[] p = satir.split(";");
        if (p.length != 5) {
            throw new KayitDosyasiException("Bozuk skor satırı (5 alan bekleniyordu): " + satir);
        }
        try {
            int yeniPuan = Integer.parseInt(p[2].trim());
            LocalDateTime yeniTarih = DosyaYardimcisi.tarihCoz(p[3]);
            setOyuncuAdi(p[0]);
            setZorlukAdi(p[1]);
            setPuan(yeniPuan);
            setTarih(yeniTarih);
            setSonuc(p[4]);
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new KayitDosyasiException("Skor satırında sayı veya tarih bozuk: " + satir, e);
        } catch (IllegalArgumentException e) {
            throw new KayitDosyasiException("Skor değerleri geçersiz: " + e.getMessage(), e);
        }
    }

    @Override
    public String kayitAnahtariGetir() {
        return oyuncuAdi + "-" + DosyaYardimcisi.tarihiMetneCevir(tarih);
    }

    /** Önce puana göre (büyükten küçüğe), eşitse tarihe göre (yeni önce) sıralar. */
    @Override
    public int compareTo(SkorKaydi diger) {
        int sonucKarsilastirma = Integer.compare(diger.puan, this.puan);
        if (sonucKarsilastirma == 0) {
            sonucKarsilastirma = diger.tarih.compareTo(this.tarih);
        }
        return sonucKarsilastirma;
    }

    @Override
    public boolean equals(Object diger) {
        if (this == diger) {
            return true;
        }
        if (!(diger instanceof SkorKaydi)) {
            return false;
        }
        SkorKaydi d = (SkorKaydi) diger;
        return oyuncuAdi.equals(d.oyuncuAdi) && puan == d.puan && tarih.equals(d.tarih);
    }

    @Override
    public int hashCode() {
        int sonuc = 17;
        sonuc = 31 * sonuc + oyuncuAdi.hashCode();
        sonuc = 31 * sonuc + puan;
        sonuc = 31 * sonuc + tarih.hashCode();
        return sonuc;
    }

    @Override
    public String toString() {
        return String.format("%-14s %-7s %6d  %s  %s", oyuncuAdi, zorlukAdi, puan,
                DosyaYardimcisi.tarihiMetneCevir(tarih), sonuc);
    }
}
