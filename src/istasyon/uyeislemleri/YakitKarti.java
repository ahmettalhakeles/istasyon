package istasyon.uyeislemleri;

import istasyon.hatalar.GecersizKayit;
import istasyon.hatalar.YetersizBakiye;

public class YakitKarti implements Odenebilir {
    private String kartNo;
    private double bakiye;
    private final String uyeNo;
    private boolean aktif;

    public YakitKarti(String kartNo, double bakiye) {
        this(kartNo, kartNo, bakiye);
    }

    // kartı ve bakiyeyi oluşturur
    public YakitKarti(String kartNo, String uyeNo, double bakiye) {
        setKartNo(kartNo);
        if (uyeNo == null || uyeNo.isBlank()) {
            throw new GecersizKayit("Kart sahibi numarası boş olamaz.");
        }
        this.uyeNo = uyeNo;
        this.aktif = true;
        setBakiye(bakiye);
    }

    // kart numarasını ayarlar
    public final void setKartNo(String kartNo) {
        if (kartNo == null || kartNo.trim().isEmpty()) {
            throw new GecersizKayit("Kart numarası boş olamaz.");
        }
        this.kartNo = kartNo.trim();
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
        if (!Double.isFinite(bakiye) || bakiye < 0) {
            throw new GecersizKayit("Bakiye negatif veya geçersiz olamaz.");
        }
        this.bakiye = bakiye;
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
        if (!Double.isFinite(tutar) || tutar <= 0 || bakiye < tutar) {
            throw new YetersizBakiye("Kart bakiyesi yetersiz.");
        }
        bakiye -= tutar;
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
        if (!Double.isFinite(tutar) || tutar <= 0) {
            throw new GecersizKayit("Yükleme tutarı pozitif olmalı.");
        }
        bakiye += tutar;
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
