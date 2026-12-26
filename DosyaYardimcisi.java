package araclar;

import istisna.KayitDosyasiException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Dosya okuma/yazma ve tarih işlemleri için yardımcı (utility) sınıf.
 * Tüm dosyalar, Türkçe karakterler hangi Java sürümünde çalışırsa çalışsın bozulmasın
 * diye her zaman UTF-8 ile yazılıp okunur.
 */
public final class DosyaYardimcisi {

    public static final String VERI_KLASORU = ".";
    public static final String KART_DOSYASI = "cards.txt";
    public static final String SKOR_DOSYASI = "highscores.txt";
    public static final String KAYIT_DOSYASI = "savegame.txt";
    public static final String LOG_DOSYASI = "game_logs.txt";

    // Dosya işlemlerinde kullanılan sabit karakter kümesi
    private static final Charset KARAKTER_KUMESI = StandardCharsets.UTF_8;

    private static final DateTimeFormatter TARIH_BICIMI =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Nesne oluşturulması engellenir (utility sınıfı)
    private DosyaYardimcisi() {
    }

    /** İşletim sistemine uygun ayraçla (File.separator) dosya yolu üretir. */
    public static String dosyaYoluOlustur(String dosyaAdi) {
        return VERI_KLASORU + File.separator + dosyaAdi;
    }

    /** Dosyayı UTF-8 ile satır satır okur (BufferedReader, try-with-resources). */
    public static List<String> satirlariOku(String yol) throws KayitDosyasiException {
        List<String> satirlar = new ArrayList<String>();
        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(yol), KARAKTER_KUMESI))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                // Not Defteri'nin eklediği BOM işareti ilk satırı bozmasın
                if (satirlar.isEmpty() && satir.startsWith("﻿")) {
                    satir = satir.substring(1);
                }
                satirlar.add(satir);
            }
        } catch (FileNotFoundException e) {
            throw new KayitDosyasiException("Dosya bulunamadı: " + yol, e);
        } catch (IOException e) {
            throw new KayitDosyasiException("Dosya okunamadı: " + yol, e);
        }
        return satirlar;
    }

    /** Satırları UTF-8 ile dosyaya yazar; dosya varsa üzerine yazılır. */
    public static void satirlariYaz(String yol, List<String> satirlar) throws KayitDosyasiException {
        try (BufferedWriter yazici = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(yol), KARAKTER_KUMESI))) {
            for (String satir : satirlar) {
                yazici.write(satir);
                yazici.newLine();
            }
        } catch (IOException e) {
            throw new KayitDosyasiException("Dosyaya yazılamadı: " + yol, e);
        }
    }

    /** Dosyanın sonuna tek satır ekler (append modu). */
    public static void satirEkle(String yol, String satir) throws KayitDosyasiException {
        try (BufferedWriter yazici = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(yol, true), KARAKTER_KUMESI))) {
            yazici.write(satir);
            yazici.newLine();
        } catch (IOException e) {
            throw new KayitDosyasiException("Dosyaya satır eklenemedi: " + yol, e);
        }
    }

    /** Dosyanın son N satırını döndürür (LinkedList ile eski satırlar silinir). */
    public static List<String> sonSatirlariOku(String yol, int adet) throws KayitDosyasiException {
        List<String> tumSatirlar = satirlariOku(yol);
        List<String> sonSatirlar = new java.util.LinkedList<String>();
        for (String satir : tumSatirlar) {
            sonSatirlar.add(satir);
            if (sonSatirlar.size() > adet) {
                sonSatirlar.remove(0);
            }
        }
        return sonSatirlar;
    }

    /** Scanner(File) ile dosyadaki toplam satır sayısını bulur; dosya yoksa 0 döner. */
    public static int satirSayisiBul(String yol) {
        int sayac = 0;
        try (Scanner tarayici = new Scanner(new File(yol), KARAKTER_KUMESI.name())) {
            while (tarayici.hasNextLine()) {
                tarayici.nextLine();
                sayac++;
            }
        } catch (FileNotFoundException e) {
            return 0;
        }
        return sayac;
    }

    /** Dosya var mı? */
    public static boolean dosyaVarMi(String yol) {
        File dosya = new File(yol);
        return dosya.exists() && dosya.isFile();
    }

    /** Dosyayı siler; silindiyse true döner. */
    public static boolean dosyaSil(String yol) {
        File dosya = new File(yol);
        if (dosya.exists()) {
            return dosya.delete();
        }
        return false;
    }

    /** Günlük dosyasına "zaman | mesaj" biçiminde satır ekler (renk kodları temizlenir). */
    public static void logSatiriEkle(String mesaj) throws KayitDosyasiException {
        logSatiriEkle("BILGI", mesaj);
    }

    /** Günlük dosyasına seviye bilgisiyle satır ekler (overload). */
    public static void logSatiriEkle(String seviye, String mesaj) throws KayitDosyasiException {
        String temizMesaj = KonsolYardimcisi.renkleriTemizle(mesaj);
        String satir = simdiMetniGetir() + " | " + seviye + " | " + temizMesaj;
        satirEkle(dosyaYoluOlustur(LOG_DOSYASI), satir);
    }

    // ---------------- Tarih işlemleri ----------------

    /** Şu anki zamanı "yyyy-MM-dd HH:mm:ss" biçiminde döndürür. */
    public static String simdiMetniGetir() {
        return LocalDateTime.now().format(TARIH_BICIMI);
    }

    /** Verilen tarihi biçimlendirilmiş yazıya çevirir. */
    public static String tarihiMetneCevir(LocalDateTime tarih) {
        return tarih.format(TARIH_BICIMI);
    }

    /** Biçimlendirilmiş yazıyı tarihe çevirir; hatalıysa DateTimeParseException fırlatır. */
    public static LocalDateTime tarihCoz(String metin) {
        return LocalDateTime.parse(metin.trim(), TARIH_BICIMI);
    }

    /** Birinci tarih ikinciden önce mi? */
    public static boolean tarihOnceMi(LocalDateTime birinci, LocalDateTime ikinci) {
        return birinci.isBefore(ikinci);
    }

    /** Birinci tarih ikinciden sonra mı? */
    public static boolean tarihSonraMi(LocalDateTime birinci, LocalDateTime ikinci) {
        return birinci.isAfter(ikinci);
    }

    /** Tarihe gün ekler. */
    public static LocalDateTime gunEkle(LocalDateTime tarih, long gun) {
        return tarih.plusDays(gun);
    }

    /** Tarihten gün çıkarır. */
    public static LocalDateTime gunCikar(LocalDateTime tarih, long gun) {
        return tarih.minusDays(gun);
    }
}
