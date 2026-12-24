package istasyon.satisislemleri;

import java.util.Date;

import istasyon.hatalar.GecersizKayit;

// Karta yüklenen bakiyeyi tutar
public class BakiyeYukleme extends Islem {
    private final String kartNo;

    // bakiye yükleme işlemi oluşturur
    public BakiyeYukleme(String no, Date tarih, double tutar, String kartNo) {
        super(no, tarih, tutar, "Bakiye yükleme");
        if (kartNo == null || kartNo.isBlank()) {
            throw new GecersizKayit("Kart numarası boş olamaz.");
        }
        this.kartNo = kartNo;
    }

    // kart numarasını verir
    public String getKartNo() {
        return kartNo;
    }

    // işlem türünü verir
    @Override
    public String islemTuru() {
        return "Bakiye yükleme";
    }

    // kart bilgisini verir
    @Override
    public String ekBilgi() {
        return "Kart " + kartNo;
    }

    // Yüklemeyi ortak işlem bilgileriyle gösterir
    @Override
    public String toString() {
        return super.toString();
    }
}
