============================================================
 ÜNİVERSİTE HAYATI SİMÜLASYONU  (Reigns tarzı konsol oyunu)
 BMT-209 Nesne Yönelimli Programlama - Dönem Sonu Projesi
============================================================

JAVA SÜRÜMÜ
-----------
Proje Java 8 (1.8.0_481) uyumludur. Java 9+ sözdizimi (var, record, List.of vb.),
lambda, Stream API ve metot referansı KULLANILMAMIŞTIR.

NOT: Derlemek için JDK (javac) gerekir. Sadece JRE kuruluysa "javac" bulunamaz;
bu durumda JDK 8 kurun veya yolunu tam yazın.
Bu projede kaynak kodlar UTF-8 kaydedilmiştir, bu yüzden derlerken
"-encoding UTF-8" parametresi ZORUNLUDUR (Türkçe karakterler bozulmasın diye).


DERLEME VE ÇALIŞTIRMA  (proje klasöründe: DonemSonuProje)
---------------------------------------------------------
1) Çıktı klasörünü oluşturun:

   mkdir out

2) Derleyin (Windows cmd veya PowerShell):

   javac -encoding UTF-8 -d out src\uygulama\*.java src\istisna\*.java src\model\*.java src\servis\*.java src\araclar\*.java

3) Çalıştırın:

   java -cp out uygulama.Main

Oyun, çalıştırıldığı klasörde şu dosyaları kullanır/oluşturur:
   cards.txt       -> kart havuzu (yoksa otomatik oluşturulur)
   savegame.txt    -> kayıtlı oyun (Q tuşu ve otomatik kayıt)
   highscores.txt  -> skor tablosu
   game_logs.txt   -> oyun günlüğü
Tüm dosyalar (cards, savegame, highscores, game_logs) UTF-8 ile yazılır/okunur;
böylece Türkçe karakterler Java 8'de de, daha yeni JDK'larda da bozulmaz.

Konsol notu: Program Windows'ta konsolu otomatik olarak UTF-8'e (chcp 65001) alır.
Renkler ve Türkçe karakterler için Windows Terminal / PowerShell önerilir.


OYUN ÖZETİ
----------
- 4 metrik: Akademik, Ekonomik, Sosyal, Sağlık (0-100). Biri %0 olursa oyun biter.
- 8 dönem x 5 kart = 40 kart. Hepsini bitirirsen mezun olursun.
- Tuşlar: A = sol seçim, D = sağ seçim, Q = kaydet ve çık.
- Zorluk: KOLAY (Ekonomik 80, olumsuz etkiler -%20), NORMAL, ZOR (barlar 40, +%20).
- Pozitif etkiler yeşil, negatif etkiler kırmızı yazılır.


PAKET YAPISI (21 dosya)
-----------------------
src/
  uygulama/
    Main.java                 -> main metodu, 9 maddelik döngüsel menü
  istisna/
    GameOverException.java    -> unchecked (RuntimeException); bar <= 0 olunca
    KayitDosyasiException.java-> checked (Exception); dosya/kayıt hataları
  model/
    Etkilesimli.java          -> arayüz (secimUygula, secenekMetniGetir, etkiOzetiGetir)
    Kaydedilebilir.java       -> arayüz (dosyaSatirinaDonustur, satirdanYukle, kayitAnahtariGetir)
    OyunVarligi.java          -> abstract, kalıtım 1. basamak
    OyunKarti.java            -> abstract, Comparable, kalıtım 2. basamak
    OlayKarti.java            -> somut, kalıtım 3. basamak (Etkilesimli)
    KrizKarti.java            -> somut, kalıtım 3. basamak (Etkilesimli + Kaydedilebilir)
    ZorlukSeviyesi.java       -> abstract, 2. kalıtım hiyerarşisinin tabanı
    KolayMod / NormalMod / ZorMod .java
    OyuncuDurumu.java         -> 4 StatBar (iç sınıf), OyunKarti[8][10], tüm tipler
    SkorKaydi.java            -> Comparable + Kaydedilebilir
  servis/
    KayitDeposu.java          -> generic <T extends OyunVarligi & Kaydedilebilir>
    OyunYoneticisi.java       -> Singleton, oyun motoru, static kart bloğu
    OtomatikKayitThread.java  -> extends Thread, 15 sn'de bir yedek
    OturumSayaciGorevi.java   -> implements Runnable, süre sayacı
  araclar/
    DosyaYardimcisi.java      -> dosya ve LocalDateTime işlemleri
    KonsolYardimcisi.java     -> ANSI renkler, güvenli girdi, Comparator'lar


KALITIM HİYERARŞİLERİ
---------------------
1) OyunVarligi -> OyunKarti -> OlayKarti / KrizKarti
   (OyuncuDurumu da OyunVarligi'nden türer)
2) ZorlukSeviyesi -> KolayMod / NormalMod / ZorMod
