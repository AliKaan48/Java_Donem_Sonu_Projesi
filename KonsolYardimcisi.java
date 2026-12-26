package araclar;

import model.SkorKaydi;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Konsol girdi/çıktı işlemleri için yardımcı (utility) sınıf.
 * ANSI renkli yazdırma, güvenli sayı okuma ve skor Comparator'ları burada bulunur.
 */
public final class KonsolYardimcisi {

    // ANSI renk kodları
    public static final String KIRMIZI = "\u001B[31m";
    public static final String YESIL = "\u001B[32m";
    public static final String SARI = "\u001B[33m";
    public static final String CAMGOBEGI = "\u001B[36m";
    public static final String SIFIRLA = "\u001B[0m";

    private static final Scanner TARAYICI = new Scanner(System.in, "UTF-8");

    // Girdi akışı kapandıysa (örn. dosyadan yönlendirme bittiyse) true olur
    private static boolean girdiBitti = false;

    // Nesne oluşturulması engellenir (utility sınıfı)
    private KonsolYardimcisi() {
    }

    // ---------------- Yazdırma ----------------

    /** Düz metni satır sonu ile yazdırır. */
    public static void yazdir(String metin) {
        System.out.println(metin);
    }

    /** Metni verilen ANSI renginde yazdırır (overload); sonda sıfırlama kodu eklenir. */
    public static void yazdir(String metin, String renk) {
        System.out.println(renk + metin + SIFIRLA);
    }

    /** Hata mesajını kırmızı yazdırır. */
    public static void hataYaz(String metin) {
        yazdir(metin, KIRMIZI);
    }

    /** Metni renk kodlarıyla sarmalayıp döndürür (yazdırmaz). */
    public static String renklendir(String metin, String renk) {
        return renk + metin + SIFIRLA;
    }

    /**
     * Metrik etkisini renkli yazıya çevirir.
     * Pozitif etki yeşil (+10 Akademik), negatif etki kırmızı (-15 Ekonomik) olur.
     */
    public static String etkiRenklendir(int etki, String barAdi) {
        if (etki > 0) {
            return YESIL + "+" + etki + " " + barAdi + SIFIRLA;
        } else if (etki < 0) {
            return KIRMIZI + etki + " " + barAdi + SIFIRLA;
        }
        return "";
    }

    /** Çerçeveli başlık yazdırır. */
    public static void baslikYaz(String baslik) {
        String cizgi = ayiriciUret(60, '=');
        yazdir(cizgi, CAMGOBEGI);
        yazdir("  " + baslik, CAMGOBEGI);
        yazdir(cizgi, CAMGOBEGI);
    }

    // Paket içi (default erişimli) yardımcı: belirtilen karakterden çizgi üretir
    static String ayiriciUret(int uzunluk, char karakter) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < uzunluk; i++) {
            sb.append(karakter);
        }
        return sb.toString();
    }

    // Paket içi (default erişimli) yardımcı: metindeki ANSI renk kodlarını siler
    static String renkleriTemizle(String metin) {
        String sonuc = metin;
        sonuc = sonuc.replace(KIRMIZI, "");
        sonuc = sonuc.replace(YESIL, "");
        sonuc = sonuc.replace(SARI, "");
        sonuc = sonuc.replace(CAMGOBEGI, "");
        sonuc = sonuc.replace(SIFIRLA, "");
        return sonuc;
    }

    /** Barı 10 karakterle çizer: değer en yakın onluğa yuvarlanır, '#' dolu, '-' boş. */
    public static String cubukOlustur(int deger) {
        int dolu = (deger + 5) / 10;
        if (dolu > 10) {
            dolu = 10;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            if (i < dolu) {
                sb.append('#');
            } else {
                sb.append('-');
            }
        }
        return sb.toString();
    }

    /** Bar değerine göre renk seçer: 60+ yeşil, 30+ sarı, altı kırmızı. */
    public static String barRengiSec(int deger) {
        if (deger >= 60) {
            return YESIL;
        } else if (deger >= 30) {
            return SARI;
        }
        return KIRMIZI;
    }

    /** "Akademik  %60 ######----" biçiminde, yüzde ve çubuğu aynı renkte bar satırı üretir. */
    public static String barSatiriOlustur(String ad, int deger) {
        return String.format("%-9s", ad) + " " + barRengiSec(deger) + "%" + deger + " "
                + cubukOlustur(deger) + SIFIRLA;
    }

    // ---------------- Girdi okuma ----------------

    /** Mesajı yazdırıp bir satır okur; girdi akışı biterse boş yazı döndürür. */
    public static String metinOku(String mesaj) {
        System.out.print(mesaj);
        try {
            if (TARAYICI.hasNextLine()) {
                return TARAYICI.nextLine().trim();
            }
        } catch (NoSuchElementException | IllegalStateException e) {
            // Akış kapanmış demektir, aşağıda işaretlenir
        }
        girdiBitti = true;
        return "";
    }

    /** Geçerli bir tam sayı girilene kadar sorar. */
    public static int sayiOku(String mesaj) {
        while (true) {
            String giris = metinOku(mesaj);
            if (girdiBitti) {
                return 0;
            }
            try {
                return Integer.parseInt(giris);
            } catch (NumberFormatException e) {
                hataYaz("Lütfen geçerli bir sayı girin.");
            }
        }
    }

    /** Belirtilen aralıkta (min-max dahil) sayı girilene kadar sorar (overload). */
    public static int sayiOku(String mesaj, int min, int max) {
        while (true) {
            int sayi = sayiOku(mesaj);
            if (girdiBitti) {
                return min;
            }
            if (sayi >= min && sayi <= max) {
                return sayi;
            }
            hataYaz("Lütfen " + min + " ile " + max + " arasında bir sayı girin.");
        }
    }

    /** Girdi akışı bitti mi? */
    public static boolean girdiBittiMi() {
        return girdiBitti;
    }

    /** ENTER tuşuna basılmasını bekler. */
    public static void devamEt() {
        metinOku("Devam etmek için ENTER'a basın...");
    }

    /** Scanner'ı kapatır (program çıkışında çağrılır). */
    public static void tarayiciyiKapat() {
        TARAYICI.close();
    }

    // ---------------- Skor Comparator'ları (anonim iç sınıf) ----------------

    /** Skorları tarihe göre sıralar: en yeni kayıt önce gelir. */
    public static Comparator<SkorKaydi> tarihKarsilastiricisiGetir() {
        return new Comparator<SkorKaydi>() {
            @Override
            public int compare(SkorKaydi a, SkorKaydi b) {
                if (DosyaYardimcisi.tarihOnceMi(a.getTarih(), b.getTarih())) {
                    return 1;
                } else if (DosyaYardimcisi.tarihSonraMi(a.getTarih(), b.getTarih())) {
                    return -1;
                }
                return 0;
            }
        };
    }

    /** Skorları oyuncu adına göre A'dan Z'ye sıralar. */
    public static Comparator<SkorKaydi> isimKarsilastiricisiGetir() {
        return new Comparator<SkorKaydi>() {
            @Override
            public int compare(SkorKaydi a, SkorKaydi b) {
                return a.getOyuncuAdi().compareToIgnoreCase(b.getOyuncuAdi());
            }
        };
    }
}
