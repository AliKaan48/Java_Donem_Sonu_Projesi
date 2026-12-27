package servis;

import araclar.DosyaYardimcisi;
import araclar.KonsolYardimcisi;
import istisna.GameOverException;
import istisna.KayitDosyasiException;
import model.Etkilesimli;
import model.KolayMod;
import model.KrizKarti;
import model.NormalMod;
import model.OlayKarti;
import model.OyunKarti;
import model.OyuncuDurumu;
import model.SkorKaydi;
import model.ZorMod;
import model.ZorlukSeviyesi;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Oyun motoru (Singleton). Kart havuzunu, zorluk ayarını, oyun döngüsünü,
 * kayıt/yükleme ve skor işlemlerini yönetir.
 */
public class OyunYoneticisi {

    // Singleton'ın tek örneği
    private static OyunYoneticisi ornek;

    // Yerleşik kart satırları (cards.txt yoksa dosyaya yazılır)
    private static final List<String> VARSAYILAN_KARTLAR = new ArrayList<String>();

    private static final long OTOMATIK_KAYIT_ARALIGI = 15000L;

    // Static blok: program açılırken yerleşik kart havuzu hazırlanır
    static {
        // Etki sırası: Akademik, Ekonomik, Sosyal, Sağlık (her seçimde en fazla 3 metrik etkilenir)
        // --- Olay kartları ---
        kartEkle("OLAY", "Sosyal", "Halısaha Maçı: Sınıf takımı son dakikada kadroyu tamamlamak için seni arıyor.",
                "Oyna", "Çalışmam lazım", "0,-5,15,0", "10,0,-10,0");
        kartEkle("OLAY", "Sosyal", "Arkadaş 101 Daveti: Arkadaşların bu akşam 101 oynamak için seni yurda çağırıyor.",
                "Git", "Yurtta takıl", "0,0,15,-5", "0,0,-10,5");
        kartEkle("OLAY", "Akademik", "Bitirme Projesi Danışmanı: Hoca seni zor ama prestijli bir bitirme projesine almak istiyor.",
                "İsteği kabul et", "Hocayla pazarlık et", "15,0,0,-10", "5,0,-10,0");
        kartEkle("OLAY", "Ekonomi", "Borç İsteği: Sınıf arkadaşın ay sonunu getiremeyip senden borç istiyor.",
                "Borç ver", "Hayır de", "0,-15,10,0", "0,5,-10,0");
        kartEkle("OLAY", "Ekonomi", "Burs Başvurusu: Vakıf bursunun son başvuru günü yarın, evrakların yarısı eksik.",
                "Burs için başvur", "Başvurudan vazgeç", "0,15,0,-5", "5,-10,0,0");
        kartEkle("OLAY", "Yurt", "Çamaşırhane Sırası: Yurt çamaşırhanesinde kuyruk bitmiyor, elindeki tek temiz tişört de kirlendi.",
                "Sırada bekle", "Çamaşırlarını dışarıda yıkat", "-5,5,0,0", "5,-10,0,0");
        kartEkle("OLAY", "Akademik", "Değişim Programı: Yurt dışı değişim programının başvuruları açıldı.",
                "Değişim için başvur", "Okulda kalıp çalış", "10,-15,0,0", "5,0,-5,0");
        kartEkle("OLAY", "Akademik", "Ders Notları: Tuttuğun özenli ders notları sınıfta dilden dile dolaşıyor.",
                "Notları paylaş", "Notları sat", "-5,0,15,0", "0,15,-10,0");
        kartEkle("OLAY", "Sosyal", "Gece Oyun Turnuvası: Yurtta sabaha kadar sürecek bir oyun turnuvası düzenleniyor.",
                "Katıl", "Uyu", "-10,0,15,-10", "5,0,-5,10");
        kartEkle("OLAY", "Akademik", "Grup Ödevi: Grup arkadaşın bütün dönem ortada yoktu ama teslimde ismini istiyor.",
                "Adını yaz", "Hocaya söyle", "-5,0,10,0", "10,0,-15,0");
        kartEkle("OLAY", "Kariyer", "Hackathon: Şehirde 48 saatlik bir yazılım maratonu başlıyor.",
                "Hackathon'a katıl", "Dinlenip izle", "10,0,5,-15", "-5,0,5,10");
        kartEkle("OLAY", "Sosyal", "Kampüs Konseri: Meydandaki sahnede sevdiğin grup konser verecek.",
                "Konsere git", "Çalışarak geçir", "0,-10,15,0", "10,0,-10,-5");
        kartEkle("OLAY", "Kariyer", "Kariyer Fuarı: Kampüse onlarca şirket gelmiş, standlar kalabalık.",
                "Fuara git, CV bırak", "Derse odaklan", "-5,10,10,0", "10,0,-5,0");
        kartEkle("OLAY", "Sosyal", "Kulüp Seçmeleri: Üniversitenin en popüler kulübü yeni üye alıyor.",
                "Kulübe katıl", "Sadece derse odaklan", "-5,0,15,0", "10,0,-10,0");
        kartEkle("OLAY", "Akademik", "Kütüphane Gece Mesaisi: Final haftası geldi, kütüphane sabaha kadar açık.",
                "Sabaha kadar çalış", "Yurda dönüp uyu", "15,0,0,-15", "-10,0,0,15");
        kartEkle("OLAY", "Akademik", "Kütüphanede Yer Kapma: Kütüphane girişinde sabahın köründe kuyruk oluşmuş.",
                "Sabah 6'da sırada bekle", "Kafede çalış", "10,0,0,-10", "5,-10,5,0");
        kartEkle("OLAY", "Kariyer", "Mezunlarla Mentorluk Buluşması: Bölümün mezunları tecrübelerini anlatmaya geliyor.",
                "Katıl", "Gitme", "5,10,0,-5", "0,-5,0,5");
        kartEkle("OLAY", "Yurt", "Oda Arkadaşı Gürültüsü: Oda arkadaşın gece yarısı yüksek sesle müzik dinliyor.",
                "Nazikçe uyar", "Kütüphaneye git", "5,0,-10,5", "10,0,0,-10");
        kartEkle("OLAY", "Sosyal", "Öğrenci Konseyi Seçimi: Arkadaşların seni konsey başkan adayı olmaya zorluyor.",
                "Aday ol", "Sadece oy kullan", "-10,-10,20,0", "5,0,5,0");
        kartEkle("OLAY", "Ekonomi", "Part-time İş Teklifi: Bir kafe senden haftada üç gün çalışmanı istiyor.",
                "İş teklifini kabul et", "İş teklifini reddet", "-10,15,0,0", "5,-5,0,0");
        kartEkle("OLAY", "Akademik", "Sabah Dersi: Saat 08.30, dışarısı soğuk, yatağın ise çok sıcak.",
                "Kalk, derse git", "Uyumaya devam et", "10,0,0,-5", "-10,0,0,10");
        kartEkle("OLAY", "Sosyal", "Arkadaşının Derdi: Yakın arkadaşın moral bozukluğu yaşıyor ve seninle konuşmak istiyor.",
                "Dinle", "Çalışmam lazım", "-5,0,15,0", "10,0,-15,0");
        kartEkle("OLAY", "Sosyal", "Sinema Akşamı: Arkadaşların vizyondaki filme gitmek için bilet alıyor.",
                "Git", "Yurtta kal", "0,-10,10,5", "5,5,-5,0");
        kartEkle("OLAY", "Akademik", "Sınıf Temsilciliği: Sınıf seni temsilci olarak aday gösterdi.",
                "Kabul et", "Reddet", "10,0,10,-10", "0,0,-5,5");
        kartEkle("OLAY", "Sağlık", "Spor Salonu Üyeliği: Kampüs spor salonu öğrencilere yıllık üyelik satıyor.",
                "Spor salonuna üye ol", "Spora para harcama", "0,-10,5,15", "0,10,0,-10");
        kartEkle("OLAY", "Kariyer", "Staj İlanı: Sektörün ünlü bir firması yaz stajı ilanı yayımladı.",
                "Staja başvur", "Yaz tatili yap", "10,10,0,-10", "-5,0,10,10");
        kartEkle("OLAY", "Yurt", "Yurt Kat Etkinliği: Katta herkesin katıldığı bir pizza akşamı düzenleniyor.",
                "Etkinliğe katıl", "Odanda dinlen", "0,-5,15,0", "5,0,-10,10");
        kartEkle("OLAY", "Yurt", "Yurt Oda Denetimi: Yurt yönetimi yarın sabah oda denetimine gelecek.",
                "Odanı topla", "Denetimi umursama", "-5,0,5,5", "5,-15,0,0");
        kartEkle("OLAY", "Yurt", "Yurt Odası Seçimi: Yeni dönem için yurt odası seçme günü geldi.",
                "Tek kişilik oda seç", "4 kişilik oda seç", "10,-15,0,0", "-5,10,10,0");
        kartEkle("OLAY", "Sosyal", "Yurt Partisi: Bu akşam yurdun çatısında parti var.",
                "Parti akşamı git", "Ders çalış", "-10,0,15,-5", "10,0,-10,0");
        kartEkle("OLAY", "Yurt", "Yurt Saat Sınırı: Saat 23.50, yurdun kapısı kapanmak üzere.",
                "Saatinde yurda dön", "Geç kalıp gizlice gir", "5,0,-5,5", "-5,0,10,-5");
        kartEkle("OLAY", "Yurt", "Yurt Yemekhanesi: Bugünün menüsü yine bulgur pilavı.",
                "Yemekhanede ye", "Dışarıdan sipariş ver", "0,5,0,-5", "0,-10,5,5");
        kartEkle("OLAY", "Kariyer", "Teknofest Takımı: Bölümden bir grup Teknofest için takım kuruyor.",
                "Takıma katıl", "Derslere odaklan", "10,0,10,-10", "5,5,-10,0");
        kartEkle("OLAY", "Ekonomi", "Kampüs Kahve Dükkanı: Kampüsteki kahve dükkanı barista arıyor.",
                "Barista olarak çalış", "Çalışmayı reddet", "-5,15,0,-5", "5,-5,0,0");
        kartEkle("OLAY", "Sosyal", "Bahar Şenliği: Kampüste bahar şenliği başlıyor, standlar kuruluyor.",
                "Stand görevlisi ol", "Ziyaretçi olarak gez", "-5,5,10,0", "0,-5,5,5");
        kartEkle("OLAY", "Akademik", "Yazılım Topluluğu Atölyesi: Yazılım topluluğu ücretsiz bir uygulama geliştirme atölyesi düzenliyor.",
                "Atölyeye katıl", "Yurtta dizi izle", "15,0,5,-5", "-10,0,-5,10");
        kartEkle("OLAY", "Sosyal", "Gönüllü Köy Okulu Projesi: Bir grup öğrenci köy okullarına kitap ve oyuncak götürüyor.",
                "Projeye katıl", "Vaktim yok de", "0,-5,15,5", "5,0,-10,0");
        kartEkle("OLAY", "Sosyal", "Memleket Ziyareti: Annenin yemeklerini özledin, hafta sonu otobüs bileti de ucuz.",
                "Hafta sonu git", "Yurtta kal", "0,-10,10,10", "10,0,-10,-5");
        kartEkle("OLAY", "Ekonomi", "İkinci El Kitap Pazarı: Kampüste ikinci el kitap pazarı kuruluyor.",
                "Eski kitapları sat", "Arşivinde tut", "-5,15,5,0", "5,-5,0,0");
        kartEkle("OLAY", "Yurt", "Kütüphane Sabahlama Çorbası: Final haftasında kütüphane önünde sabahlayanlara sıcak çorba dağıtılıyor.",
                "Sıraya gir", "Yurda dön", "0,5,5,-5", "-5,0,0,10");
        kartEkle("OLAY", "Kariyer", "Mezunlar Buluşması: Üniversitenin mezunlar derneği toplantı düzenliyor.",
                "Networking yap", "Katılma", "0,10,10,-5", "5,0,-5,0");
        kartEkle("OLAY", "Sosyal", "Topluluk Etkinliği: Öğrenci topluluğu bu hafta sonu bir etkinlik düzenliyor.",
                "Katıl", "Katılma", "-5,0,15,0", "5,0,-10,0");
        kartEkle("OLAY", "Akademik", "Lab Föyleri: Laboratuvar föylerini yarın teslim etmen gerekiyor.",
                "Yapay zekâya yaptır", "Kendin yap", "-10,0,5,10", "15,0,0,-10");
        kartEkle("OLAY", "Akademik", "Arkadaşından Not İsteme: Kaçırdığın derslerin notları arkadaşında duruyor.",
                "Not iste", "Kendin oluştur", "10,0,-5,0", "5,0,5,-10");
        kartEkle("OLAY", "Ekonomi", "İşkur Başvurusu: Öğrencilere yönelik geçici iş programına başvurular başladı.",
                "Başvur", "Başvurma", "-5,15,0,-5", "0,-10,0,5");
        // --- Kriz kartları (etkiler 1.5 kat büyür) ---
        kartEkle("KRIZ", "Akademik", "Matematik Vizesi: Matematik vizesine bir gece kaldı ve konuların yarısını görmedin.",
                "Gece boyu çalış", "Çalışmadan gir", "15,0,0,-15", "-15,0,0,5");
        kartEkle("KRIZ", "Akademik", "Programlama Quiz'i: Hoca habersiz bir programlama quiz'i yapacağını duyurdu.",
                "Kodları hızlıca tekrar et", "Yan sıradakine bak", "10,0,0,-5", "5,0,-15,0");
        kartEkle("KRIZ", "Akademik", "Fizik Laboratuvarı: Fizik laboratuvarı raporunun teslim saati geldi.",
                "Raporu kendin yaz", "Arkadaşından al", "10,0,0,-10", "-10,0,-5,0");
        kartEkle("KRIZ", "Akademik", "Veri Yapıları Finali: Veri yapıları finali başlamak üzere, soru tipi belirsiz.",
                "Çıkmış soruları çöz", "Şansını dene", "15,0,0,-10", "-15,0,0,5");
        kartEkle("KRIZ", "Akademik", "Nesne Yönelimli Programlama Finali: Dönemin en uzun finali başlıyor.",
                "Çıkmışlara bak", "Sadece slaytları oku", "15,0,0,-10", "-10,0,0,5");
        kartEkle("KRIZ", "Kariyer", "Staj Raporu Teslimi: Staj raporunun teslimine bir gün kaldı.",
                "Detaylı yaz", "Kopyala yapıştır", "10,0,0,-10", "-10,0,5,0");
        kartEkle("KRIZ", "Akademik", "Olasılık ve İstatistik Finali: Sınavda formül kâğıdı verilmeyecek.",
                "Çıkmış soruları çöz", "Ders notuna güven", "10,0,0,-10", "-10,0,0,5");
        kartEkle("KRIZ", "Akademik", "Devre Analizi Finali: Devre analizi finali geliyor ve devreler gözünde canlanmıyor.",
                "Çalış", "Kopya çek", "15,0,0,-10", "-10,0,-10,0");
        kartEkle("KRIZ", "Sağlık", "Grip Salgını: Kampüste grip salgını başladı, yan yana oturan herkes hasta.",
                "Yurtta dinlen", "Derslere devam et", "-10,0,0,15", "5,0,0,-15");
        kartEkle("KRIZ", "Akademik", "Hatalı Ödev Dosyası: Teslim ettiğin ödev dosyası bozuk çıktı.",
                "Hocaya durumu anlat", "Hiçbir şey yapma", "5,0,-5,0", "-15,0,0,5");
        kartEkle("KRIZ", "Ekonomi", "Kantin Zammı: Kantinde yemek fiyatları bir gecede ikiye katlandı.",
                "Yurt mutfağında yemek yap", "Kantinde yemeye devam et", "-5,10,0,0", "0,-15,5,0");
        kartEkle("KRIZ", "Ekonomi", "Laptop Arızası: Laptopun proje teslim haftasında açılmayı reddediyor.",
                "Tamire ver", "Kütüphane bilgisayarını kullan", "5,-15,0,0", "-10,0,-5,0");
        kartEkle("KRIZ", "Yurt", "Sıcak Su Kesintisi: Yurtta sıcak su kesildi, dışarısı buz gibi.",
                "Soğuk suyla duş al", "Arkadaşının evine git", "5,0,0,-15", "-5,-5,10,0");
        kartEkle("KRIZ", "Yurt", "Yurt Aidat Zammı: Yurt yönetimi aidatı bir anda artırdı.",
                "Zammı öde", "Sekiz kişilik odaya geç", "0,-15,0,5", "0,10,-10,0");
        kartEkle("KRIZ", "Yurt", "Yurt İnterneti Kesintisi: Yurtta internet günlerdir yok, teslim tarihleri yaklaşıyor.",
                "Kütüphanede çalış", "Telefon kotası kullan", "5,0,0,-10", "5,-15,0,0");
        kartEkle("KRIZ", "Sağlık", "Gıda Zehirlenmesi: Yemekhanede yediğin yemek midene dokundu.",
                "Acile git", "Yurtta dinlen", "0,-10,0,10", "-5,0,0,-10");
        kartEkle("KRIZ", "Yurt", "Elektrik Kesintisi: Yurtta elektrik kesildi, telefonunun şarjı yüzde on.",
                "Kütüphaneye koş", "Şarj bitene kadar bekle", "10,0,0,-10", "-10,0,5,0");
        kartEkle("KRIZ", "Akademik", "GitHub Repo Silindi: Projenin bulunduğu GitHub deposu yanlışlıkla silindi.",
                "Yedekten kurtarmaya çalış", "Baştan kodla", "5,0,0,-5", "10,0,-5,-10");
        kartEkle("KRIZ", "Yurt", "Ev Arkadaşı Taşınıyor: Ev arkadaşın bu hafta sonu taşınıyor ve kolileri hazır.",
                "Yardım et", "Bahane uydur", "-5,0,10,-10", "0,0,-15,5");
        kartEkle("KRIZ", "Akademik", "Devamsızlık Sınırı: Bir derste devamsızlık sınırına dayandın.",
                "Tüm derslere gir", "Rapor almaya çalış", "10,0,0,-10", "-5,-10,0,5");
        kartEkle("KRIZ", "Ekonomi", "Telefon Ekranı Kırıldı: Telefonun cebinden kayıp ekranı çatladı.",
                "Tamir ettir", "Çatlak ekranla idare et", "0,-15,5,0", "0,5,-10,0");
        kartEkle("KRIZ", "Sağlık", "Final Haftası Uykusuzluğu: Final haftasında üst üste üç gündür düzgün uyumadın.",
                "Enerji içeceği iç", "3 saat uyu", "10,-5,0,-10", "-10,0,0,10");
        kartEkle("KRIZ", "Akademik", "Sistem Çökmesi: Bilgisayarında mavi ekran çıktı ve proje dosyaların içinde.",
                "Format at", "Teknik servise götür", "-10,0,0,-5", "5,-15,0,0");
        kartEkle("KRIZ", "Akademik", "Dönem Sonu Projesi: Dönem sonu projesinin teslimi yaklaştı ve konuların çoğu eksik.",
                "Vibe coding yap", "Konuları baştan öğren", "-5,0,5,10", "15,0,0,-15");
        kartEkle("KRIZ", "Akademik", "Öğrenci İşlerine İşin Düştü: Öğrenci işlerinde bir kuyruk, bir kırtasiye ve bir yığın dilekçe var.",
                "Yapacak bir şey yok", "Yapacak bir şey yok", "-5,0,0,-5", "0,-5,-5,0");
    }

    // Yerleşik kart listesine bir kart satırı ekler
    private static void kartEkle(String tur, String kategori, String metin, String sol, String sag,
                                 String solEtki, String sagEtki) {
        VARSAYILAN_KARTLAR.add(tur + ";" + kategori + ";" + metin + ";" + sol + ";" + sag + ";"
                + solEtki + ";" + sagEtki);
    }

    private List<OyunKarti> kartListesi;
    private Map<String, List<OyunKarti>> kategoriHaritasi;
    private Set<OyunKarti> benzersizKartlar;
    private KayitDeposu<KrizKarti> krizDeposu;
    private ZorlukSeviyesi aktifZorluk;
    private Random rastgele;
    private OtomatikKayitThread aktifOtomatikKayit;
    private Thread aktifSayacThread;

    // Singleton: dışarıdan nesne oluşturulamaz
    private OyunYoneticisi() {
        kartListesi = new ArrayList<OyunKarti>();
        kategoriHaritasi = new TreeMap<String, List<OyunKarti>>();
        benzersizKartlar = new HashSet<OyunKarti>();
        krizDeposu = new KayitDeposu<KrizKarti>();
        aktifZorluk = new NormalMod();
        rastgele = new Random();
        kartlariHazirla();
    }

    /** Tek örneği döndürür; yoksa oluşturur (thread güvenli). */
    public static synchronized OyunYoneticisi getInstance() {
        if (ornek == null) {
            ornek = new OyunYoneticisi();
        }
        return ornek;
    }

    // ---------------- Kart havuzu ----------------

    /** cards.txt yoksa oluşturur, sonra dosyadan kartları okuyup havuzu doldurur. */
    public synchronized void kartlariHazirla() {
        kartListesi.clear();
        kategoriHaritasi.clear();
        benzersizKartlar.clear();
        krizDeposu = new KayitDeposu<KrizKarti>();

        String yol = DosyaYardimcisi.dosyaYoluOlustur(DosyaYardimcisi.KART_DOSYASI);
        List<String> satirlar;
        try {
            if (!DosyaYardimcisi.dosyaVarMi(yol)) {
                DosyaYardimcisi.satirlariYaz(yol, VARSAYILAN_KARTLAR);
                logYaz("cards.txt bulunamadı, yerleşik kartlarla otomatik oluşturuldu.");
            }
            satirlar = DosyaYardimcisi.satirlariOku(yol);
        } catch (KayitDosyasiException e) {
            KonsolYardimcisi.hataYaz("Kart dosyası işlenemedi, yerleşik kartlar kullanılacak: " + e.getMessage());
            satirlar = VARSAYILAN_KARTLAR;
        }

        List<KrizKarti> krizler = new ArrayList<KrizKarti>();
        for (String satir : satirlar) {
            String temiz = satir.trim();
            if (temiz.isEmpty() || temiz.startsWith("#")) {
                continue;
            }
            try {
                OyunKarti kart = kartOlustur(temiz);
                // HashSet.add false dönerse aynı metinli kart zaten vardır
                if (benzersizKartlar.add(kart)) {
                    kartListesi.add(kart);
                    kategoriyeEkle(kart);
                    if (kart instanceof KrizKarti) {
                        krizler.add((KrizKarti) kart);
                    }
                }
            } catch (KayitDosyasiException e) {
                KonsolYardimcisi.hataYaz("Bozuk kart satırı atlandı: " + e.getMessage());
            }
        }
        krizDeposu.topluEkle(krizler);
    }

    // Satırın türüne göre OlayKarti veya KrizKarti üretir
    private OyunKarti kartOlustur(String satir) throws KayitDosyasiException {
        if (satir.startsWith("KRIZ;")) {
            KrizKarti kriz = new KrizKarti();
            kriz.satirdanYukle(satir);
            return kriz;
        } else if (satir.startsWith("OLAY;")) {
            OlayKarti olay = new OlayKarti();
            olay.kartVerisiniYukle(satir);
            return olay;
        }
        throw new KayitDosyasiException("Bilinmeyen kart türü: " + satir);
    }

    // Kartı kategorisine göre iç içe koleksiyona ekler
    private void kategoriyeEkle(OyunKarti kart) {
        List<OyunKarti> liste = kategoriHaritasi.get(kart.getKategori());
        if (liste == null) {
            liste = new ArrayList<OyunKarti>();
            kategoriHaritasi.put(kart.getKategori(), liste);
        }
        liste.add(kart);
    }

    /** Tüm kartların kopyasını döndürür. */
    public synchronized List<OyunKarti> kartlariGetir() {
        return new ArrayList<OyunKarti>(kartListesi);
    }

    /** Kategori -> kart listesi haritasının kopyasını döndürür. */
    public synchronized Map<String, List<OyunKarti>> kategorileriGetir() {
        return new TreeMap<String, List<OyunKarti>>(kategoriHaritasi);
    }

    /** Kategori adlarını alfabetik sıralı kümede döndürür. */
    public synchronized Set<String> kategoriAdlariniGetir() {
        return new TreeSet<String>(kategoriHaritasi.keySet());
    }

    /** Her kategoride kaç kart olduğunu HashMap olarak döndürür. */
    public synchronized Map<String, Integer> kategoriIstatistigiGetir() {
        Map<String, Integer> sayilar = new HashMap<String, Integer>();
        for (Map.Entry<String, List<OyunKarti>> girdi : kategoriHaritasi.entrySet()) {
            sayilar.put(girdi.getKey(), girdi.getValue().size());
        }
        return sayilar;
    }

    /** Kart metninde veya kategorisinde kelime geçen kartları arar. */
    public synchronized List<OyunKarti> kartAra(String kelime) {
        List<OyunKarti> bulunanlar = new ArrayList<OyunKarti>();
        String aranan = kelime.toLowerCase();
        for (OyunKarti kart : kartListesi) {
            if (kart.getMetin().toLowerCase().contains(aranan)
                    || kart.getKategori().toLowerCase().contains(aranan)) {
                bulunanlar.add(kart);
            }
        }
        Collections.sort(bulunanlar);
        return bulunanlar;
    }

    /** Kriz kartı deposunun özetini yazdırır (wildcard kullanan static metot). */
    public synchronized void krizOzetiYazdir() {
        KayitDeposu.ozetYazdir(krizDeposu);
    }

    // ---------------- Zorluk ----------------

    /** Menü numarasına göre zorluk seçer: 1=Kolay, 2=Normal, 3=Zor. */
    public synchronized void zorlukSec(int secim) {
        switch (secim) {
            case 1:
                aktifZorluk = new KolayMod();
                break;
            case 2:
                aktifZorluk = new NormalMod();
                break;
            case 3:
                aktifZorluk = new ZorMod();
                break;
            default:
                throw new IllegalArgumentException("Geçersiz zorluk seçimi: " + secim);
        }
        logYaz("Zorluk seviyesi değiştirildi: " + aktifZorluk.getAd());
    }

    /** Aktif zorluk seviyesini döndürür. */
    public synchronized ZorlukSeviyesi zorlukGetir() {
        return aktifZorluk;
    }

    /** Zorluk adından (KOLAY/NORMAL/ZOR) zorluk nesnesi üretir. */
    public ZorlukSeviyesi zorlukAdiylaGetir(String ad) {
        if ("KOLAY".equalsIgnoreCase(ad)) {
            return new KolayMod();
        } else if ("ZOR".equalsIgnoreCase(ad)) {
            return new ZorMod();
        }
        return new NormalMod();
    }

    // ---------------- Günlük (log) ----------------

    /** Günlük dosyasına mesaj yazar; hata olursa oyunu durdurmaz. */
    public void logYaz(String mesaj) {
        try {
            DosyaYardimcisi.logSatiriEkle(mesaj);
        } catch (KayitDosyasiException e) {
            System.err.println("Günlük yazılamadı: " + e.getMessage());
        }
    }

    // ---------------- Kayıt / Yükleme ----------------

    /** Oyun durumunu savegame.txt dosyasına yazar (thread'ler arasında güvenli). */
    public synchronized void oyunuKaydet(OyuncuDurumu durum) throws KayitDosyasiException {
        KayitDeposu<OyuncuDurumu> depo = new KayitDeposu<OyuncuDurumu>();
        String yol = DosyaYardimcisi.dosyaYoluOlustur(DosyaYardimcisi.KAYIT_DOSYASI);
        synchronized (durum) {
            depo.ekle(durum);
            depo.dosyayaKaydet(yol);
        }
    }

    /** Yeni oyun başlatır. */
    public void yeniOyunBaslat(String oyuncuAdi) {
        OyuncuDurumu durum = new OyuncuDurumu(oyuncuAdi, zorlukGetir());
        logYaz("Yeni oyun başlatıldı: " + durum.ozetGetir() + " | Zorluk: " + durum.getZorlukAdi());
        oyunuOynat(durum);
    }

    /** savegame.txt dosyasından oyunu yükleyip kaldığı yerden devam ettirir. */
    public void oyunaDevamEt() {
        String yol = DosyaYardimcisi.dosyaYoluOlustur(DosyaYardimcisi.KAYIT_DOSYASI);
        if (!DosyaYardimcisi.dosyaVarMi(yol)) {
            KonsolYardimcisi.hataYaz("Kayıtlı oyun bulunamadı. Önce yeni bir oyun başlatıp Q ile kaydedin.");
            return;
        }
        KayitDeposu<OyuncuDurumu> depo = new KayitDeposu<OyuncuDurumu>();
        try {
            OyuncuDurumu durum = depo.dosyadanYukle(yol, new OyuncuDurumu());
            synchronized (this) {
                aktifZorluk = zorlukAdiylaGetir(durum.getZorlukAdi());
            }
            KonsolYardimcisi.yazdir("Kayıt yüklendi: " + durum.ozetGetir(), KonsolYardimcisi.YESIL);
            logYaz("Kayıtlı oyun yüklendi: " + durum.ozetGetir());
            oyunuOynat(durum);
        } catch (KayitDosyasiException e) {
            KonsolYardimcisi.hataYaz("Kayıt yüklenemedi: " + e.getMessage());
            logYaz("Kayıt yüklenemedi: " + e.getMessage());
        }
    }

    // ---------------- Oyun döngüsü ----------------

    // Dönemin 5 kartını karışık havuzdan seçip 8x5 kart matrisinin ilgili satırına yerleştirir
    private synchronized void donemKartlariniDagit(OyuncuDurumu durum) {
        List<OyunKarti> havuz = new ArrayList<OyunKarti>(kartListesi);
        Collections.shuffle(havuz, rastgele);
        int satir = durum.getDonem() - 1;
        for (int tur = 0; tur < OyuncuDurumu.DONEM_TUR_SAYISI; tur++) {
            if (havuz.isEmpty()) {
                havuz = new ArrayList<OyunKarti>(kartListesi);
                Collections.shuffle(havuz, rastgele);
            }
            OyunKarti kart = havuz.remove(0);
            durum.kartKoy(satir, tur, kart);
        }
    }

    // Verilen oyun durumuyla oyunu baştan sona oynatır
    private void oyunuOynat(OyuncuDurumu durum) {
        if (kartlariGetir().isEmpty()) {
            KonsolYardimcisi.hataYaz("Kart havuzu boş, oyun başlatılamıyor.");
            return;
        }
        ZorlukSeviyesi zorluk = zorlukAdiylaGetir(durum.getZorlukAdi());

        // Arka plan thread'leri başlatılır: otomatik kayıt (Thread) ve süre sayacı (Runnable)
        OturumSayaciGorevi sayacGorevi = new OturumSayaciGorevi(durum);
        Thread sayacThread = new Thread(sayacGorevi, "OturumSayaci");
        sayacThread.setDaemon(true);
        OtomatikKayitThread otomatikKayit = new OtomatikKayitThread(durum, OTOMATIK_KAYIT_ARALIGI);
        aktifOtomatikKayit = otomatikKayit;
        aktifSayacThread = sayacThread;
        otomatikKayit.start();
        sayacThread.start();

        boolean kaydedipCikildi = false;
        boolean kazandi = false;
        boolean kaybetti = false;
        String bitenBar = "";

        try {
            while (!kaydedipCikildi && !kazandi) {
                donemKartlariniDagit(durum);
                KonsolYardimcisi.yazdir("");
                KonsolYardimcisi.baslikYaz("DÖNEM " + durum.getDonem() + " BAŞLADI");

                while (!durum.donemBittiMi() && !kaydedipCikildi) {
                    OyunKarti kart = durum.kartGetir(durum.getDonem() - 1, durum.getTur());
                    ekraniCiz(durum, kart);
                    String secim = secimOku();

                    if (secim.equals("Q")) {
                        oyunuKaydet(durum);
                        logYaz("Oyun kaydedilip çıkıldı: " + durum.ozetGetir());
                        KonsolYardimcisi.yazdir("Oyun kaydedildi. Ana menüye dönülüyor...", KonsolYardimcisi.YESIL);
                        kaydedipCikildi = true;
                    } else {
                        boolean sagSecim = secim.equals("D");
                        secimiIsle(durum, kart, sagSecim, zorluk);
                    }
                }

                if (!kaydedipCikildi) {
                    donemSonunuGoster(durum);
                    if (durum.sonDonemMi()) {
                        kazandi = true;
                    } else {
                        durum.sonrakiDonemeGec();
                    }
                }
            }

            if (kazandi) {
                durum.setMezunOldu(Boolean.TRUE);
                durum.setOyunBitti(true);
                KonsolYardimcisi.yazdir("TEBRİKLER! MEZUN OLDUNUZ! Artık A101'de kasiyer olmaya hak kazandınız!",
                        KonsolYardimcisi.YESIL);
            }
        } catch (GameOverException e) {
            durum.setOyunBitti(true);
            kaybetti = true;
            bitenBar = e.getBitenBar();
            KonsolYardimcisi.yazdir("");
            KonsolYardimcisi.yazdir(e.getMessage(), KonsolYardimcisi.KIRMIZI);
        } catch (KayitDosyasiException e) {
            KonsolYardimcisi.hataYaz("Oyun kaydedilemedi: " + e.getMessage());
            logYaz("Kayıt hatası: " + e.getMessage());
        } finally {
            yardimciThreadleriDurdur();
        }

        // Thread'ler durduktan sonra sonuç işlemleri yapılır (savegame ile yarış olmaması için)
        if (kazandi || kaybetti) {
            durum.istatistikleriGuncelle();
            int puan = durum.puanHesapla(zorluk);
            String sonuc = kazandi ? "MEZUN" : "Elendi: Dönem " + durum.getDonem() + " - " + bitenBar;
            ozetiGoster(durum, puan);
            try {
                skorKaydet(new SkorKaydi(durum.getOyuncuAdi(), durum.getZorlukAdi(),
                        puan, sonuc));
            } catch (KayitDosyasiException e) {
                KonsolYardimcisi.hataYaz("Skor kaydedilemedi: " + e.getMessage());
            }
            DosyaYardimcisi.dosyaSil(DosyaYardimcisi.dosyaYoluOlustur(DosyaYardimcisi.KAYIT_DOSYASI));
            logYaz("Oyun sona erdi: " + durum.getOyuncuAdi() + " | " + sonuc + " | Puan: " + puan);
        }
    }

    // Seçimi uygular, etkileri renkli yazdırır, tur sayacını ilerletir
    private void secimiIsle(OyuncuDurumu durum, OyunKarti kart, boolean sagSecim, ZorlukSeviyesi zorluk) {
        if (!(kart instanceof Etkilesimli)) {
            throw new IllegalStateException("Kart etkileşimli değil: " + kart);
        }
        Etkilesimli etkilesim = (Etkilesimli) kart;
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.yazdir("Kararın: " + etkilesim.secenekMetniGetir(sagSecim), KonsolYardimcisi.CAMGOBEGI);
        KonsolYardimcisi.yazdir("Etkiler: " + etkilesim.etkiOzetiGetir(sagSecim, zorluk));

        // Oyuncu durumu diğer thread'lerle paylaşıldığı için synchronized blokta değiştirilir
        synchronized (durum) {
            etkilesim.secimUygula(durum, sagSecim, zorluk);
            durum.oyunBitisiniKontrolEt();
            durum.turuIlerlet();
        }
        logYaz(durum.getOyuncuAdi() + " | Dönem " + durum.getDonem() + " Tur " + durum.getTur()
                + " | " + kart.getMetin() + " -> " + (sagSecim ? "D: " : "A: ")
                + etkilesim.secenekMetniGetir(sagSecim));
    }

    // Oyuncudan A, D veya Q tuşunu geçerli girilene kadar ister
    private String secimOku() {
        while (true) {
            String giris = KonsolYardimcisi.metinOku("Kararın [A = Sol, D = Sağ, Q = Kaydet ve Çık]: ")
                    .toUpperCase();
            if (KonsolYardimcisi.girdiBittiMi()) {
                return "Q";
            }
            if (giris.equals("A") || giris.equals("D") || giris.equals("Q")) {
                return giris;
            }
            KonsolYardimcisi.hataYaz("Geçersiz tuş! Sadece A, D veya Q girebilirsiniz.");
        }
    }

    // Barları ve kartı ekrana çizer
    private void ekraniCiz(OyuncuDurumu durum, OyunKarti kart) {
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.yazdir("------------------------------------------------------------");
        KonsolYardimcisi.yazdir("Dönem " + durum.getDonem() + "/" + OyuncuDurumu.DONEM_SAYISI
                + "  |  Kart " + (durum.getTur() + 1) + "/" + OyuncuDurumu.DONEM_TUR_SAYISI
                + "  |  " + durum.getOyuncuAdi()
                + "  |  " + durum.getZorlukAdi() + "  |  Süre " + durum.oturumSuresiMetni());
        for (int i = 0; i < OyuncuDurumu.BAR_SAYISI; i++) {
            KonsolYardimcisi.yazdir(KonsolYardimcisi.barSatiriOlustur(OyuncuDurumu.BAR_ADLARI[i],
                    durum.barDegeriGetir(i)));
        }
        KonsolYardimcisi.yazdir("------------------------------------------------------------");

        // instanceof ile güvenli downcasting: kriz kartıysa farklı etiket gösterilir
        if (kart instanceof KrizKarti) {
            KrizKarti kriz = (KrizKarti) kart;
            KonsolYardimcisi.yazdir("[KRİZ x" + kriz.getKrizCarpani() + "] " + kart.getKategori(),
                    KonsolYardimcisi.KIRMIZI);
        } else {
            KonsolYardimcisi.yazdir("[OLAY] " + kart.getKategori(), KonsolYardimcisi.SARI);
        }
        KonsolYardimcisi.yazdir(kart.getMetin());
        if (kart instanceof Etkilesimli) {
            Etkilesimli etkilesim = (Etkilesimli) kart;
            KonsolYardimcisi.yazdir("  A) " + etkilesim.secenekMetniGetir(false));
            KonsolYardimcisi.yazdir("  D) " + etkilesim.secenekMetniGetir(true));
        }
    }

    // Dönem sonunda GANO ve harf notunu gösterir
    private void donemSonunuGoster(OyuncuDurumu durum) {
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.baslikYaz("DÖNEM " + durum.getDonem() + " TAMAMLANDI");
        KonsolYardimcisi.yazdir(String.format("GANO: %.2f  |  Harf notu: %c  |  Bar ortalaması: %.1f",
                durum.getGano(), durum.getNotHarfi(), durum.getOrtalamaBar()), KonsolYardimcisi.YESIL);
        if (!durum.sonDonemMi()) {
            KonsolYardimcisi.devamEt();
        }
    }

    // Oyun sonu özet ekranı
    private void ozetiGoster(OyuncuDurumu durum, int puan) {
        KonsolYardimcisi.yazdir("");
        KonsolYardimcisi.baslikYaz("OYUN ÖZETİ");
        KonsolYardimcisi.yazdir("Oyuncu          : " + durum.getOyuncuAdi());
        KonsolYardimcisi.yazdir("Zorluk          : " + durum.getZorlukAdi());
        KonsolYardimcisi.yazdir("Oynanan tur     : " + durum.getToplamTur() + "/" + (OyuncuDurumu.DONEM_SAYISI * OyuncuDurumu.DONEM_TUR_SAYISI) + "  (%"
                + String.format("%.1f", durum.getBasariYuzdesi().doubleValue()) + ")");
        KonsolYardimcisi.yazdir("Oyun süresi     : " + durum.oturumSuresiMetni());
        KonsolYardimcisi.yazdir("Son GANO        : " + String.format("%.2f", durum.getGano())
                + " (" + durum.getNotHarfi() + ")");
        KonsolYardimcisi.yazdir("Toplam puan     : " + puan);
    }

    // Arka plan thread'lerini durdurur ve join() ile bitmelerini bekler
    private void yardimciThreadleriDurdur() {
        if (aktifOtomatikKayit != null) {
            aktifOtomatikKayit.durdur();
            aktifOtomatikKayit.interrupt();
        }
        if (aktifSayacThread != null) {
            aktifSayacThread.interrupt();
        }
        try {
            if (aktifOtomatikKayit != null) {
                aktifOtomatikKayit.join(2000L);
            }
            if (aktifSayacThread != null) {
                aktifSayacThread.join(2000L);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            aktifOtomatikKayit = null;
            aktifSayacThread = null;
        }
    }

    /** Program kapanırken açık kalan thread'leri güvenle kapatır. */
    public void sistemiKapat() {
        yardimciThreadleriDurdur();
        logYaz("Program kapatıldı.");
    }

    // ---------------- Skorlar ----------------

    /** highscores.txt dosyasındaki tüm skorları yükler (bozuk satırlar atlanır). */
    public synchronized List<SkorKaydi> skorlariYukle() {
        List<SkorKaydi> skorlar = new ArrayList<SkorKaydi>();
        String yol = DosyaYardimcisi.dosyaYoluOlustur(DosyaYardimcisi.SKOR_DOSYASI);
        if (!DosyaYardimcisi.dosyaVarMi(yol)) {
            return skorlar;
        }
        try {
            List<String> satirlar = DosyaYardimcisi.satirlariOku(yol);
            for (String satir : satirlar) {
                if (satir.trim().isEmpty()) {
                    continue;
                }
                SkorKaydi kayit = new SkorKaydi();
                try {
                    kayit.satirdanYukle(satir);
                    skorlar.add(kayit);
                } catch (KayitDosyasiException e) {
                    logYaz("Bozuk skor satırı atlandı: " + e.getMessage());
                }
            }
        } catch (KayitDosyasiException e) {
            KonsolYardimcisi.hataYaz("Skor dosyası okunamadı: " + e.getMessage());
        }
        return skorlar;
    }

    /** Yeni skoru highscores.txt dosyasının sonuna ekler. */
    public synchronized void skorKaydet(SkorKaydi kayit) throws KayitDosyasiException {
        DosyaYardimcisi.satirEkle(DosyaYardimcisi.dosyaYoluOlustur(DosyaYardimcisi.SKOR_DOSYASI),
                kayit.dosyaSatirinaDonustur());
    }

    /** Skorları Comparable (doğal sıralama: puana göre) ile sıralı döndürür. */
    public List<SkorKaydi> skorlariGetir() {
        List<SkorKaydi> liste = skorlariYukle();
        Collections.sort(liste);
        return liste;
    }

    /** Skorları verilen Comparator ile sıralı döndürür (overload). */
    public List<SkorKaydi> skorlariGetir(Comparator<SkorKaydi> karsilastirici) {
        List<SkorKaydi> liste = skorlariYukle();
        Collections.sort(liste, karsilastirici);
        return liste;
    }

    /** Son N gün içindeki skorları puana göre sıralı döndürür. */
    public List<SkorKaydi> sonGunlerinSkorlari(int gun) {
        LocalDateTime sinir = DosyaYardimcisi.gunCikar(LocalDateTime.now(), gun);
        List<SkorKaydi> sonuc = new ArrayList<SkorKaydi>();
        for (SkorKaydi kayit : skorlariGetir()) {
            if (DosyaYardimcisi.tarihSonraMi(kayit.getTarih(), sinir)) {
                sonuc.add(kayit);
            }
        }
        return sonuc;
    }

    /** Oyuncu adında aranan metin geçen skorları döndürür. */
    public List<SkorKaydi> oyuncuyaGoreAra(String ad) {
        List<SkorKaydi> sonuc = new ArrayList<SkorKaydi>();
        String aranan = ad.toLowerCase();
        for (SkorKaydi kayit : skorlariGetir()) {
            if (kayit.getOyuncuAdi().toLowerCase().contains(aranan)) {
                sonuc.add(kayit);
            }
        }
        return sonuc;
    }
}
