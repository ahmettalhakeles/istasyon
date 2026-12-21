package istasyon.uyeislemleri;

public class UyeHesabi {
    private final String kullaniciNo;
    private final String adSoyad;
    private final String telefon;
    private final String parola;

    // üye hesabı oluşturur
    public UyeHesabi(String kullaniciNo, String adSoyad, String telefon, String parola) {
        this.kullaniciNo = kullaniciNo;
        this.adSoyad = adSoyad;
        this.telefon = telefon;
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
