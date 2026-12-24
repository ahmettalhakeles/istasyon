package istasyon.uyeislemleri;

import istasyon.hatalar.GecersizKayit;

// Üye girişinde kullanılan bilgileri tutar
public class UyeHesabi {
    private final String kullaniciNo;
    private final String adSoyad;
    private String telefon;
    private final String parola;

    // üye hesabı oluşturur
    public UyeHesabi(String kullaniciNo, String adSoyad, String telefon, String parola) {
        this.kullaniciNo = kullaniciNo;
        this.adSoyad = adSoyad;
        setTelefon(telefon);
        this.parola = parola;
    }

    // parolayı kontrol eder
    public boolean parolaDogruMu(String girilenParola) {
        return girilenParola != null && parola.equals(girilenParola);
    }

    // kullanıcı numarasını verir
    public String getKullaniciNo() {
        return kullaniciNo;
    }

    // ad soyadı verir
    public String getAdSoyad() {
        return adSoyad;
    }

    // telefon numarasını verir
    public String getTelefon() {
        return telefon;
    }

    // Telefon bilgisini kontrol edip kaydeder
    public void setTelefon(String telefon) {
        if (telefon == null || telefon.isBlank() || telefon.trim().length() > 30) {
            throw new GecersizKayit("Telefon bilgisi boş veya çok uzun");
        }
        this.telefon = telefon.trim();
    }

    // parolayı verir
    public String parolaGetir() {
        return parola;
    }

    // üye bilgilerini gösterir
    @Override
    public String toString() {
        return "Üye " + kullaniciNo + " - " + adSoyad + " (" + telefon + ")";
    }
}
