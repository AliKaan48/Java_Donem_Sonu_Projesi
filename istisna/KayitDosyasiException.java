package istisna;

/**
 * Dosya okuma/yazma hatalarında ve bozuk kayıt satırlarında fırlatılan
 * özel istisna. Exception'dan türediği için "checked" bir istisnadır.
 */
public class KayitDosyasiException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Sadece mesaj ile istisna oluşturur. */
    public KayitDosyasiException(String mesaj) {
        super(mesaj);
    }

    /** Mesaj ve asıl hata nedeni ile istisna oluşturur. */
    public KayitDosyasiException(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }
}
