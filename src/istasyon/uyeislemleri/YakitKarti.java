package istasyon.uyeislemleri;

import istasyon.hatalar.GecersizKayit;
import istasyon.hatalar.YetersizBakiye;

// Üyenin kartını ve bakiyesini tutar
public class YakitKarti implements Odenebilir {
    private final String kartNo;
    private double bakiye;
    private final String uyeNo;
    private boolean aktif;

    // Üye numarasını kart numarası olarak kullanır
    public YakitKarti(String kartNo, double bakiye) {
        this(kartNo, kartNo, bakiye);
    }

    // kartı ve bakiyeyi oluşturur
    public YakitKarti(String kartNo, String uyeNo, double bakiye) {
        if (kartNo == null || kartNo.isBlank()) {
            throw new GecersizKayit("Kart numarası boş olamaz");
        }
        this.kartNo = kartNo.trim();
        if (uyeNo == null || uyeNo.isBlank()) {
            throw new GecersizKayit("Kart sahibi numarası boş olamaz.");
        }
        this.uyeNo = uyeNo;
        this.aktif = true;
        setBakiye(bakiye);
    }

    // kart numarasını verir
    public String getKartNo() {
        return kartNo;
    }

    // üye numarasını verir
    public String getUyeNo() {
        return uyeNo;
    }

    // kartın aktif olup olmadığını verir
    public boolean isAktif() {
        return aktif;
    }

    // kartın durumunu değiştirir
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    // bakiyeyi ayarlar
    public final void setBakiye(double bakiye) {
        setBakiye(Double.valueOf(bakiye));
    }

    // Boş ve negatif bakiye değerlerini reddeder
    public final void setBakiye(Double bakiye) {
        if (bakiye == null) throw new GecersizKayit("Bakiye boş olamaz");
        if (!Double.isFinite(bakiye) || bakiye < 0 || bakiye > 1_000_000_000_000.0) {
            throw new GecersizKayit("Bakiye negatif veya geçersiz olamaz.");
        }
        this.bakiye = kurusaYuvarla(bakiye);
    }

    // bakiyeyi verir
    public double getBakiye() {
        return bakiye;
    }

    // karttan ödeme yapar
    @Override
    public boolean odemeYap(double tutar) {
        if (!aktif) {
            throw new GecersizKayit("Pasif kartla ödeme yapılamaz.");
        }
        if (!Double.isFinite(tutar) || tutar <= 0 || tutar > 1_000_000_000_000.0) {
            throw new GecersizKayit("Ödeme tutarı geçersiz");
        }
        double odeme = kurusaYuvarla(tutar);
        if (odeme <= 0 || bakiye < odeme) {
            throw new YetersizBakiye("Kart bakiyesi yetersiz.");
        }
        setBakiye(bakiye - odeme);
        return true;
    }

    // bakiyeyi verir
    @Override
    public double bakiyeGetir() {
        return bakiye;
    }

    // karta bakiye yükler
    @Override
    public void bakiyeYukle(double tutar) {
        if (!aktif) {
            throw new GecersizKayit("Pasif karta bakiye yüklenemez.");
        }
        if (!Double.isFinite(tutar) || tutar <= 0 || tutar > 1_000_000_000_000.0) {
            throw new GecersizKayit("Yükleme tutarı pozitif olmalı.");
        }
        double yukleme = kurusaYuvarla(tutar);
        if (yukleme <= 0) throw new GecersizKayit("Yükleme tutarı en az bir kuruş olmalı");
        setBakiye(bakiye + yukleme);
    }

    // Para değerini en yakın kuruşa yuvarlar
    private static double kurusaYuvarla(double tutar) {
        return Math.round(tutar * 100) / 100.0;
    }

    // kart numarasına göre eşitliği kontrol eder
    @Override
    public boolean equals(Object nesne) {
        if (this == nesne) {
            return true;
        }
        if (!(nesne instanceof YakitKarti kart)) {
            return false;
        }
        return kartNo.equals(kart.kartNo);
    }

    // kart numarasına göre hash kodu verir
    @Override
    public int hashCode() {
        return kartNo.hashCode();
    }

    // kart bilgilerini gösterir
    @Override
    public String toString() {
        return "Kart " + kartNo + " (üye " + uyeNo + ") - "
                + (aktif ? "aktif" : "pasif") + ", bakiye " + bakiye + " TL";
    }
}
