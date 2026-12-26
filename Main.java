package uygulama;

import araclar.DosyaYardimcisi;
import araclar.KonsolYardimcisi;
import istisna.KayitDosyasiException;
import model.KrizKarti;
import model.OyunKarti;
import model.SkorKaydi;
import servis.OyunYoneticisi;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

/**
 * Üniversite Hayatı Simülasyonu - ana sınıf.
 * 9 maddelik döngüsel menüyü gösterir ve kullanıcı girdilerini yönetir.
 */
public class Main {

    private static OyunYoneticisi yonetici;

    /** Programın giriş noktası. */
    public static void main(String[] args) {
        konsoluHazirla();
        yonetici = OyunYoneticisi.getInstance();
        yonetici.logYaz("Program başlatıldı.");

        boolean calisiyor = true;
        do {
            menuyuYazdir();
            int secim = KonsolYardimcisi.sayiOku("Seçiminiz (1-9): ", 1, 9);
            if (KonsolYardimcisi.girdiBittiMi()) {
                secim = 9;
            }

            switch (secim) {
                case 1:
                    yeniOyunMenusu();
                    break;
                case 2:
                    yonetici.oyunaDevamEt();
                    break;
                case 3:
                    zorlukMenusu();
                    break;
                case 4:
                    skorEkrani();
                    break;
                case 5:
                    kartKatalogu();
                    break;
                case 6:
                    gunlukEkrani();
                    break;
                case 7:
                    yardimEkrani();
                    break;
                case 8:
                    yapimcilarEkrani();
                    break;
                case 9:
                    calisiyor = false;
                    break;
                default:
                    KonsolYardimcisi.hataYaz("Geçersiz seçim!");
                    break;
            }
        } while (calisiyor);

        // Çıkış: thread'ler ve açık akışlar güvenle kapatılır
        yonetici.sistemiKapat();
        KonsolYardimcisi.yazdir("Görüşmek üzere, iyi dersler!", KonsolYardimcisi.CAMGOBEGI);
        KonsolYardimcisi.tarayiciyiKapat();
    }

    // Konsolu UTF-8 çıktıya ve (Windows'ta) 65001 kod sayfasına hazırlar
    private static void konsoluHazirla() {
        try {
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8"));
            System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            System.err.println("UTF-8 desteklenmiyor, varsayılan çıktı kullanılacak.");
        }
        String isletimSistemi = System.getProperty("os.name").toLowerCase();
        if (isletimSistemi.contains("win")) {
            try {
                // stdin miras bırakılmaz (klavye girdisini çalmasın); sadece konsol kod sayfası değişir
                Process islem = new ProcessBuilder("cmd", "/c", "chcp 65001 > nul").start();
                islem.getOutputStream().close();
                islem.waitFor();
            } catch (IOException | InterruptedException e) {
                System.err.println("Konsol kod sayfası ayarlanamadı: " + e.getMessage());
            }
        }
    }

    // Ana menüyü ekrana yazdırır
    private static void menuyuYazdir() {
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.baslikYaz("ÜNİVERSİTE HAYATI SİMÜLASYONU");
        KonsolYardimcisi.yazdir("  1. Yeni Oyun");
        KonsolYardimcisi.yazdir("  2. Oyuna Devam Et");
        KonsolYardimcisi.yazdir("  3. Zorluk Seviyesi Seçimi  (Şu an: " + yonetici.zorlukGetir().getAd() + ")");
        KonsolYardimcisi.yazdir("  4. Yüksek Skorlar ve Liderlik Tablosu");
        KonsolYardimcisi.yazdir("  5. Kart Kataloğu / Kütüphanesi");
        KonsolYardimcisi.yazdir("  6. Son Oyun Geçmişi ve Oyun Günlükleri");
        KonsolYardimcisi.yazdir("  7. Nasıl Oynanır?");
        KonsolYardimcisi.yazdir("  8. Yapımcılar / Emeği Geçenler");
        KonsolYardimcisi.yazdir("  9. Çıkış");
    }

    // 1. Menü: oyuncu adını alıp yeni oyun başlatır
    private static void yeniOyunMenusu() {
        String ad = KonsolYardimcisi.metinOku("Oyuncu adınız: ");
        if (ad.isEmpty()) {
            ad = "Oyuncu";
        }
        yonetici.yeniOyunBaslat(ad);
    }

    // 3. Menü: zorluk seviyesi seçimi
    private static void zorlukMenusu() {
        KonsolYardimcisi.baslikYaz("ZORLUK SEVİYESİ");
        KonsolYardimcisi.yazdir("  1. KOLAY  - Ekonomik bar 80 başlar, olumsuz etkiler %20 azalır");
        KonsolYardimcisi.yazdir("  2. NORMAL - Tüm barlar 50 başlar, etkiler standarttır");
        KonsolYardimcisi.yazdir("  3. ZOR    - Tüm barlar 40 başlar, olumsuz etkiler %20 artar");
        KonsolYardimcisi.yazdir("  0. Geri");
        int secim = KonsolYardimcisi.sayiOku("Seçiminiz (0-3): ", 0, 3);
        if (secim != 0) {
            yonetici.zorlukSec(secim);
            KonsolYardimcisi.yazdir("Zorluk seviyesi: " + yonetici.zorlukGetir().getAd(), KonsolYardimcisi.YESIL);
        }
    }

    // 4. Menü: skor tablosu, sıralama ölçütü kullanıcıdan seçilir
    private static void skorEkrani() {
        int secim;
        do {
            KonsolYardimcisi.baslikYaz("YÜKSEK SKORLAR VE LİDERLİK TABLOSU");
            KonsolYardimcisi.yazdir("  1. Puana göre sırala (Comparable - doğal sıralama)");
            KonsolYardimcisi.yazdir("  2. Tarihe göre sırala (Comparator - en yeni önce)");
            KonsolYardimcisi.yazdir("  3. Oyuncu adına göre sırala (Comparator - A'dan Z'ye)");
            KonsolYardimcisi.yazdir("  4. Son 7 günün skorları");
            KonsolYardimcisi.yazdir("  5. Oyuncu adına göre ara");
            KonsolYardimcisi.yazdir("  0. Geri");
            secim = KonsolYardimcisi.sayiOku("Seçiminiz (0-5): ", 0, 5);

            List<SkorKaydi> liste = null;
            switch (secim) {
                case 1:
                    liste = yonetici.skorlariGetir();
                    break;
                case 2:
                    liste = yonetici.skorlariGetir(KonsolYardimcisi.tarihKarsilastiricisiGetir());
                    break;
                case 3:
                    liste = yonetici.skorlariGetir(KonsolYardimcisi.isimKarsilastiricisiGetir());
                    break;
                case 4:
                    liste = yonetici.sonGunlerinSkorlari(7);
                    break;
                case 5:
                    String aranan = KonsolYardimcisi.metinOku("Aranacak oyuncu adı: ");
                    liste = yonetici.oyuncuyaGoreAra(aranan);
                    break;
                default:
                    break;
            }
            if (liste != null) {
                skorTablosuYazdir(liste);
            }
        } while (secim != 0);
    }

    // Skor listesini tablo halinde yazdırır (en fazla 20 satır)
    private static void skorTablosuYazdir(List<SkorKaydi> liste) {
        if (liste.isEmpty()) {
            KonsolYardimcisi.yazdir("Gösterilecek skor kaydı bulunamadı.", KonsolYardimcisi.SARI);
            return;
        }
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.yazdir(String.format("%-4s %-14s %-7s %6s  %-19s  %s",
                "Sıra", "Oyuncu", "Zorluk", "Puan", "Tarih", "Sonuç"), KonsolYardimcisi.CAMGOBEGI);
        for (int i = 0; i < liste.size(); i++) {
            if (i >= 20) {
                KonsolYardimcisi.yazdir("... ve " + (liste.size() - 20) + " kayıt daha.");
                break;
            }
            KonsolYardimcisi.yazdir(String.format("%-4d %s", i + 1, liste.get(i).toString()));
        }
    }

    // 5. Menü: kart kataloğu
    private static void kartKatalogu() {
        int secim;
        do {
            KonsolYardimcisi.baslikYaz("KART KATALOĞU / KÜTÜPHANESİ");
            KonsolYardimcisi.yazdir("  1. Tüm kartları kategorilere göre listele");
            KonsolYardimcisi.yazdir("  2. Kelimeye göre kart ara");
            KonsolYardimcisi.yazdir("  3. Kategori istatistikleri");
            KonsolYardimcisi.yazdir("  0. Geri");
            secim = KonsolYardimcisi.sayiOku("Seçiminiz (0-3): ", 0, 3);

            switch (secim) {
                case 1:
                    tumKartlariListele();
                    break;
                case 2:
                    String kelime = KonsolYardimcisi.metinOku("Aranacak kelime: ");
                    List<OyunKarti> bulunanlar = yonetici.kartAra(kelime);
                    if (bulunanlar.isEmpty()) {
                        KonsolYardimcisi.yazdir("Eşleşen kart bulunamadı.", KonsolYardimcisi.SARI);
                    }
                    for (OyunKarti kart : bulunanlar) {
                        KonsolYardimcisi.yazdir("  " + etiketGetir(kart) + " " + kart.ozetGetir());
                    }
                    break;
                case 3:
                    Map<String, Integer> istatistik = yonetici.kategoriIstatistigiGetir();
                    for (Map.Entry<String, Integer> girdi : istatistik.entrySet()) {
                        KonsolYardimcisi.yazdir("  " + girdi.getKey() + ": " + girdi.getValue() + " kart");
                    }
                    break;
                default:
                    break;
            }
        } while (secim != 0);
    }

    // Kartları kategori kategori listeler (Map keySet ile dolaşılır)
    private static void tumKartlariListele() {
        Map<String, List<OyunKarti>> harita = yonetici.kategorileriGetir();
        int toplam = 0;
        for (String kategori : harita.keySet()) {
            List<OyunKarti> kartlar = harita.get(kategori);
            KonsolYardimcisi.yazdir("");
            KonsolYardimcisi.yazdir("== " + kategori + " (" + kartlar.size() + " kart) ==", KonsolYardimcisi.CAMGOBEGI);
            for (OyunKarti kart : kartlar) {
                KonsolYardimcisi.yazdir("  " + etiketGetir(kart) + " " + kart.getMetin());
                toplam++;
            }
        }
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.yazdir("Toplam kart sayısı: " + toplam);
        yonetici.krizOzetiYazdir();
    }

    // Kart türüne göre etiket üretir; kriz kartına instanceof ile downcast yapılır
    private static String etiketGetir(OyunKarti kart) {
        if (kart instanceof KrizKarti) {
            KrizKarti kriz = (KrizKarti) kart;
            return KonsolYardimcisi.renklendir("[KRİZ x" + kriz.getKrizCarpani() + "]", KonsolYardimcisi.KIRMIZI);
        }
        return KonsolYardimcisi.renklendir("[OLAY]", KonsolYardimcisi.SARI);
    }

    // 6. Menü: game_logs.txt dosyasındaki son aksiyonlar
    private static void gunlukEkrani() {
        KonsolYardimcisi.baslikYaz("SON OYUN GEÇMİŞİ VE GÜNLÜKLER");
        String yol = DosyaYardimcisi.dosyaYoluOlustur(DosyaYardimcisi.LOG_DOSYASI);
        if (!DosyaYardimcisi.dosyaVarMi(yol)) {
            KonsolYardimcisi.yazdir("Henüz günlük kaydı yok.", KonsolYardimcisi.SARI);
            return;
        }
        try {
            List<String> satirlar = DosyaYardimcisi.sonSatirlariOku(yol, 20);
            for (String satir : satirlar) {
                KonsolYardimcisi.yazdir(satir);
            }
            KonsolYardimcisi.yazdir("");
            KonsolYardimcisi.yazdir("Dosyadaki toplam kayıt sayısı: " + DosyaYardimcisi.satirSayisiBul(yol)
                    + " (son 20 gösterildi)");
        } catch (KayitDosyasiException e) {
            KonsolYardimcisi.hataYaz("Günlük dosyası okunamadı: " + e.getMessage());
        }
    }

    // 7. Menü: yardım ekranı
    private static void yardimEkrani() {
        KonsolYardimcisi.baslikYaz("NASIL OYNANIR?");
        KonsolYardimcisi.yazdir("Amaç: 8 dönemi (her dönem 5 kart, toplam 40 kart) tamamlayıp mezun olmak.");
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.yazdir("4 Temel Metrik: Akademik, Ekonomik, Sosyal, Sağlık (0-100 arası).");
        KonsolYardimcisi.yazdir("  - Herhangi biri %0 olursa oyun biter.");
        KonsolYardimcisi.yazdir("  - %100'ü aşan değerler 100'de kalır (oyun bitmez).");
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.yazdir("Her turda bir olay kartı çıkar ve iki seçenekten birini seçersin:");
        KonsolYardimcisi.yazdir("  A -> Sol seçenek");
        KonsolYardimcisi.yazdir("  D -> Sağ seçenek");
        KonsolYardimcisi.yazdir("  Q -> Oyunu kaydet ve ana menüye dön");
        KonsolYardimcisi.yazdir("(Büyük/küçük harf fark etmez.)");
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.yazdir("Seçimden sonra etkiler gösterilir: "
                + KonsolYardimcisi.etkiRenklendir(10, "Akademik") + " yeşil (artış), "
                + KonsolYardimcisi.etkiRenklendir(-15, "Ekonomik") + " kırmızı (azalış).");
        KonsolYardimcisi.yazdir("KRİZ kartlarında hem kazanç hem kayıp ekstra büyür.");
        KonsolYardimcisi.yazdir("Oyun her 15 saniyede bir otomatik kaydedilir.");
        KonsolYardimcisi.yazdir("Zorluk: KOLAY (Ekonomik 80, kayıplar -%20), NORMAL, ZOR (barlar 40, kayıplar +%20).");
    }

    // 8. Menü: yapımcılar
    private static void yapimcilarEkrani() {
        KonsolYardimcisi.baslikYaz("YAPIMCILAR / EMEĞİ GEÇENLER");
        KonsolYardimcisi.yazdir("Rahmetullah DÜĞER - Öğrenci No: 25181616043");
        KonsolYardimcisi.yazdir("Ali Kaan ARICI - Öğrenci No: 25181616036");
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.yazdir("BMT-209 Nesne Yönelimli Programlama - Dönem Sonu Projesi");
    }
}
