package servis;

import araclar.DosyaYardimcisi;
import istisna.KayitDosyasiException;
import model.Kaydedilebilir;
import model.OyunVarligi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hem OyunVarligi hem Kaydedilebilir olan nesneleri anahtarlarıyla saklayan generic depo.
 * T tipi sınırlandırılmıştır: T extends OyunVarligi & Kaydedilebilir
 */
public class KayitDeposu<T extends OyunVarligi & Kaydedilebilir> {

    private Map<String, T> kayitlar;

    /** Boş bir depo oluşturur. */
    public KayitDeposu() {
        this.kayitlar = new HashMap<String, T>();
    }

    /** Kaydı ekler; aynı anahtar varsa eskisini günceller (üzerine yazar). */
    public void ekle(T kayit) {
        if (kayit == null) {
            throw new IllegalArgumentException("Depoya null kayıt eklenemez.");
        }
        kayitlar.put(kayit.kayitAnahtariGetir(), kayit);
    }

    /** Wildcard: T veya T'nin alt sınıflarından oluşan listeyi toplu ekler. */
    public void topluEkle(List<? extends T> liste) {
        for (T kayit : liste) {
            ekle(kayit);
        }
    }

    /** Anahtara göre kaydı arar; yoksa null döner. */
    public T getir(String anahtar) {
        return kayitlar.get(anahtar);
    }

    /** Anahtara göre kaydı siler; silindiyse true döner. */
    public boolean sil(String anahtar) {
        return kayitlar.remove(anahtar) != null;
    }

    /** Depodaki kayıt sayısını döndürür. */
    public int boyutGetir() {
        return kayitlar.size();
    }

    /** Generic metot 1: Kaydedilebilir nesnelerden oluşan listeyi satır listesine çevirir. */
    public <K extends Kaydedilebilir> List<String> satirlaraDonustur(List<K> liste) {
        List<String> satirlar = new ArrayList<String>();
        for (K kayit : liste) {
            satirlar.add(kayit.dosyaSatirinaDonustur());
        }
        return satirlar;
    }

    /** Generic metot 2: Herhangi bir listenin ilk elemanını döndürür; boşsa null döner. */
    public <E> E ilkElemaniGetir(List<E> liste) {
        if (liste == null || liste.isEmpty()) {
            return null;
        }
        return liste.get(0);
    }

    /** Depodaki tüm kayıtları dosyaya satır satır yazar. */
    public void dosyayaKaydet(String yol) throws KayitDosyasiException {
        List<T> tumKayitlar = new ArrayList<T>();
        for (Map.Entry<String, T> girdi : kayitlar.entrySet()) {
            tumKayitlar.add(girdi.getValue());
        }
        List<String> satirlar = satirlaraDonustur(tumKayitlar);
        DosyaYardimcisi.satirlariYaz(yol, satirlar);
    }

    /** Dosyadaki ilk dolu satırı verilen boş nesneye yükler ve depoya ekler. */
    public T dosyadanYukle(String yol, T bosNesne) throws KayitDosyasiException {
        List<String> satirlar = DosyaYardimcisi.satirlariOku(yol);
        String ilkSatir = ilkElemaniGetir(satirlar);
        if (ilkSatir == null || ilkSatir.trim().isEmpty()) {
            throw new KayitDosyasiException("Kayıt dosyası boş: " + yol);
        }
        bosNesne.satirdanYukle(ilkSatir);
        ekle(bosNesne);
        return bosNesne;
    }

    /** Wildcard: herhangi bir tipteki deponun özetini yazdırır. */
    public static void ozetYazdir(KayitDeposu<?> depo) {
        System.out.println("Depo özeti: " + depo.boyutGetir() + " kayıt bulunuyor.");
    }
}
