package istasyon.satisislemleri;

import java.util.Date;
import istasyon.hatalar.GecersizKayit;

public class Satis extends Islem {
    private final String plaka;
    private final String yakitTuru;
    private final double litre;
    private final double litreFiyati;
    private final String kartNo;
    // satış oluşturur
    public Satis(String no, Date tarih, String plaka, String tur, double litre, double fiyat, String kartNo) {
        super(no, tarih, litre*fiyat, "Yakıt satışı");
        if (plaka == null || tur == null || kartNo == null) {
            throw new GecersizKayit("Satışın plaka, yakıt türü ve kart numarası boş olamaz.");
        }
        if (!Double.isFinite(litre) || litre <= 0 || !Double.isFinite(fiyat) || fiyat <= 0) {
            throw new GecersizKayit("Satış miktarı ve litre fiyatı pozitif olmalıdır.");
        }
        this.plaka=plaka; this.yakitTuru=tur; this.litre=litre; this.litreFiyati=fiyat; this.kartNo=kartNo;
    }
    @Override public String islemTuru() { return "Yakıt satışı"; }
    @Override public String ekBilgi() { return plaka + " / " + yakitTuru + " / " + litre + " L"; }

    // plakayı verir
    public String getPlaka() { return plaka; }
    // yakıt türünü verir
    public String getYakitTuru() { return yakitTuru; }
    // litre miktarını verir
    public double getLitre() { return litre; }
    // litre fiyatını verir
    public double getLitreFiyati() { return litreFiyati; }
    // kart numarasını verir
    public String getKartNo() { return kartNo; }

    @Override
    public String toString() {
        return super.toString() + " / Kart: " + kartNo;
    }
}
