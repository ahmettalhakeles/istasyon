package istasyon.satisislemleri;

import istasyon.dosya.Formatlayici;
import istasyon.hatalar.GecersizKayit;
import java.util.Date;

// Satış ve yükleme kayıtlarının ortak bilgilerini tutar
public abstract class Islem implements Comparable<Islem> {
    private final String islemNo;
    private final Date tarih;
    private final double tutar;
    private final String aciklama;
    // işlem oluşturur
    protected Islem(String no, Date tarih, double tutar, String aciklama) {
        if (no == null || no.isBlank() || tarih == null || aciklama == null || aciklama.isBlank()) {
            throw new GecersizKayit("İşlem numarası, tarihi ve açıklaması boş olamaz.");
        }
        if (!Double.isFinite(tutar) || tutar < 0) {
            throw new GecersizKayit("İşlem tutarı negatif veya geçersiz olamaz.");
        }
        this.islemNo=no; this.tarih=new Date(tarih.getTime()); this.tutar=tutar; this.aciklama=aciklama;
    }
    // işlem türünü verir
    public abstract String islemTuru();
    // ek bilgiyi verir
    public abstract String ekBilgi();

    // işlem numarasını verir
    public String getIslemNo() { return islemNo; }
    // işlem tarihini verir
    public Date getTarih() { return new Date(tarih.getTime()); }
    // işlem tutarını verir
    public double getTutar() { return tutar; }
    // işlem açıklamasını verir
    public String getAciklama() { return aciklama; }
    // ortak işlem bilgisini hazırlar
    protected final String temelIslemBilgisi() {
        return islemNo + " " + Formatlayici.tarih(tarih) + " " + aciklama + " " + tutar + " TL";
    }
    // işlemleri tarihe göre sıralar
    @Override public int compareTo(Islem diger) { return tarih.compareTo(diger.tarih); }
    @Override
    public String toString() {
        return temelIslemBilgisi() + " " + ekBilgi();
    }
}
