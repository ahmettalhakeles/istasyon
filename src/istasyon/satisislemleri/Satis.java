package istasyon.satisislemleri;

import java.util.Date;
import istasyon.hatalar.GecersizKayit;

// Bir yakıt satışının bilgilerini tutar
public class Satis extends Islem {
    private final String plaka;
    private final String yakitTuru;
    private final double litre;
    private final double litreFiyati;
    private final String kartNo;
    // satış oluşturur
    public Satis(String no, Date tarih, String plaka, String tur, double litre, double fiyat, String kartNo) {
        super(no, tarih, tutarHesapla(litre, fiyat), "Yakıt satışı");
        if (plaka == null || tur == null || kartNo == null) {
            throw new GecersizKayit("Satışın plaka, yakıt türü ve kart numarası boş olamaz.");
        }
        if (!Double.isFinite(litre) || litre <= 0 || !Double.isFinite(fiyat) || fiyat <= 0) {
            throw new GecersizKayit("Satış miktarı ve litre fiyatı pozitif olmalıdır.");
        }
        this.plaka=plaka; this.yakitTuru=tur; this.litre=litre; this.litreFiyati=fiyat; this.kartNo=kartNo;
    }
    // Satış tutarını kuruşa yuvarlar
    private static double tutarHesapla(double litre, double fiyat) {
        double tutar = litre * fiyat;
        if (!Double.isFinite(tutar) || litre <= 0 || fiyat <= 0 || tutar > 1_000_000_000) {
            throw new GecersizKayit("Satış miktarı ve fiyatı geçersiz");
        }
        return Math.round(tutar * 100) / 100.0;
    }

    // İşlem türünü verir
    @Override
    public String islemTuru() { return "Yakıt satışı"; }

    // Satışın araç ve yakıt bilgilerini verir
    @Override
    public String ekBilgi() { return plaka + " / " + yakitTuru + " / " + litre + " L"; }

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

    // Ortak işlem bilgilerine kart numarasını ekler
    @Override
    public String toString() {
        return super.toString() + " / Kart: " + kartNo;
    }
}
