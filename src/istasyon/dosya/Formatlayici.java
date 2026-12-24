package istasyon.dosya;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Para ve yakıt miktarlarını gösterime hazırlar
public final class Formatlayici {
    public static final String PARA_BIRIMI = "TL";
    private static final String TARIH_FORMATI = "EEE MMM dd HH:mm:ss yyyy";
    // dışarıdan nesne oluşturulmasını engeller
    private Formatlayici() { }
    // tutarı biçimlendirir
    public static String para(double tutar) {
        return String.format(Locale.forLanguageTag("tr-TR"), "%.2f %s", tutar, PARA_BIRIMI);
    }

    // tarihi biçimlendirir
    public static String tarih(Date tarih) {
        return new SimpleDateFormat(TARIH_FORMATI, Locale.forLanguageTag("tr-TR")).format(tarih);
    }

    // litre miktarını biçimlendirir
    public static String litre(double miktar) {
        return String.format(Locale.forLanguageTag("tr-TR"), "%.2f L", miktar);
    }
}
