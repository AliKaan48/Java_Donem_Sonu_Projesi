package model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Oyundaki tüm varlıkların (kart, oyuncu) ortak atası.
 * 3 seviyeli kalıtımın 1. basamağıdır: OyunVarligi -> OyunKarti -> OlayKarti/KrizKarti
 */
public abstract class OyunVarligi {

    // Her yeni varlığa benzersiz numara vermek için kullanılan static sayaç
    private static int sayac = 0;

    private final int id;
    private final LocalDateTime olusturmaZamani;
    private String ad;
    private boolean aktif;

    /** Otomatik id üreterek varlık oluşturur. */
    protected OyunVarligi(String ad) {
        this(sonrakiIdUret(), ad);
    }

    /** Belirtilen id ile varlık oluşturur (constructor overloading). */
    protected OyunVarligi(int id, String ad) {
        this.id = id;
        this.olusturmaZamani = LocalDateTime.now();
        this.aktif = true;
        setAd(ad);
    }

    /** Sıradaki benzersiz id değerini üretir. */
    private static synchronized int sonrakiIdUret() {
        sayac++;
        return sayac;
    }

    /** Şu ana kadar üretilen toplam varlık sayısını döndürür. */
    public static int uretilenVarlikSayisi() {
        return sayac;
    }

    /** Varlığın türünü yazı olarak döndürür (alt sınıflar doldurur). */
    public abstract String varlikTuruGetir();

    /** Varlığın tek satırlık özetini döndürür (alt sınıflar doldurur). */
    public abstract String ozetGetir();

    /** Varlığın id'sini döndürür. */
    public int getId() {
        return id;
    }

    /** Varlığın adını döndürür. */
    public String getAd() {
        return ad;
    }

    /** Varlığın adını değiştirir; boş veya null ise hata fırlatır. */
    public final void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new IllegalArgumentException("Varlık adı boş olamaz.");
        }
        this.ad = ad.trim();
    }

    /** Oluşturulma zamanını döndürür. */
    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    /** Varlığın aktif olup olmadığını döndürür. */
    public boolean isAktif() {
        return aktif;
    }

    /** Varlığın aktiflik durumunu değiştirir. */
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    /** Alt sınıfların kullanabilmesi için adı büyük harfe çevirip döndürür. */
    protected String adiBicimlendir() {
        return ad.toUpperCase();
    }

    /** "TUR-ID" biçiminde kimlik metni üretir; alt sınıflar değiştiremez. */
    public final String kimlikMetniGetir() {
        return varlikTuruGetir() + "-" + id;
    }

    @Override
    public String toString() {
        return kimlikMetniGetir() + " (" + ad + ")";
    }

    @Override
    public boolean equals(Object diger) {
        if (this == diger) {
            return true;
        }
        if (diger == null || getClass() != diger.getClass()) {
            return false;
        }
        OyunVarligi d = (OyunVarligi) diger;
        return id == d.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
