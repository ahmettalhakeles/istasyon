package istasyon.dosya;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Rapor tarihlerini hesaplar
public final class TarihHesaplayici {
    // Tarih işlemleri için nesne oluşturulmaz
    private TarihHesaplayici() { }

    // Verilen tarihin istenen gününün başlangıcını bulur
    public static Date gunBaslangici(Date tarih, int gunFarki) {
        Calendar takvim = Calendar.getInstance();
        takvim.setTime(tarih);
        takvim.add(Calendar.DAY_OF_MONTH, gunFarki);
        takvim.set(Calendar.HOUR_OF_DAY, 0);
        takvim.set(Calendar.MINUTE, 0);
        takvim.set(Calendar.SECOND, 0);
        takvim.set(Calendar.MILLISECOND, 0);
        return takvim.getTime();
    }

    // Günlük kayıtlar için tarih metni oluşturur
    public static String gunAnahtari(Date tarih) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(tarih);
    }
}
