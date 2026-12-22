package istasyon.arayuz;

import istasyon.dosyaokuyaz.IstasyonMerkezi;
import istasyon.dosya.Formatlayici;
import istasyon.uyeislemleri.UyeHesabi;
import istasyon.uyeislemleri.YakitKarti;
import istasyon.yakitlar.Yakit;
import istasyon.satisislemleri.Depo;
import istasyon.satisislemleri.Satis;
import istasyon.hatalar.StokYetersiz;
import istasyon.hatalar.YetersizBakiye;
import java.util.*;

public class KonsolArayuzu {
    private static final String ISLETMECI_SIFRESI = "1905";
    private final IstasyonMerkezi merkez;
    private final Scanner klavye;
    public KonsolArayuzu(IstasyonMerkezi merkez) {
        this.merkez = merkez;
        this.klavye = new Scanner(System.in);
    }
    // program kapanana kadar ana menuyu gosteriyoruz
    public void baslat() {
        boolean calisiyor = true;
        System.out.println(merkez.istasyonAdi());
        try {
            while (calisiyor) {
                anaMenuyuGoster();
                int secim = sayiOku("Seciminiz: ");
                switch (secim) {
                    case 1:
                        kullaniciMenusu();
                        break;
                    case 2:
                        isletmeciGirisi();
                        break;
                    case 0:
                        calisiyor = false;
                        break;
                    default:
                        System.out.println("Gecersiz secim");
                }
            }
        } catch (NoSuchElementException hata) {
            // girdi bittiginde programi kapatiyoruz
        }
        System.out.println("Program kapatildi");
    }
    private void anaMenuyuGoster() {
        System.out.println("\n--- ANA MENU ---");
        System.out.println("1) Kullanici");
        System.out.println("2) Isletmeci");
        System.out.println("0) Cikis");
    }
    // kullanicinin kayit veya giris yapmasini sagliyoruz
    private void kullaniciMenusu() {
        System.out.println("\n--- KULLANICI ---");
        System.out.println("1) Uye girisi");
        System.out.println("2) Yeni uye olustur");
        System.out.println("0) Ana menu");

        int secim = sayiOku("Secim: ");
        if (secim == 1) {
            String telefon = metinOkuMinimum("Telefon numarasi: ", 1);
            String parola = sifreOku("Sifre: ");
            UyeHesabi uye = merkez.uyeDogrula(telefon, parola);
            if (uye == null) {
                System.out.println("Telefon veya sifre hatali");
            } else {
                uyeMenusu(uye);
            }
        } else if (secim == 2) {
            yeniUyeKaydi();
        } else if (secim != 0) {
            System.out.println("Gecersiz secim");
        }
    }
    private void yeniUyeKaydi() {
        String ad = metinOkuMinimum("Ad: ", 1);
        String soyad = metinOkuMinimum("Soyad: ", 1);
        String telefon = metinOkuMinimum("Telefon numarasi: ", 1);
        String parola = sifreOku("Sifre en az 4 karakter: ");
        UyeHesabi uye;
        try {
            uye = merkez.yeniUyeOlustur(ad, soyad, telefon, parola);
            System.out.println("Uyelik olusturuldu");
            System.out.println("Uye numaraniz: " + uye.getKullaniciNo());
            System.out.println("Giris icin telefon numaranizi kullanin");

        } catch (RuntimeException hata) {
            System.out.println("Uyelik olusturulamadi: " + hata.getMessage());
            return;}
        uyeMenusu(uye);}
    // uye kartini alip bakiyesini gosteriyoruz
    private void uyeMenusu(UyeHesabi uye) {
        YakitKarti kart = merkez.uyeKartiGetir(uye);
        if (kart == null) {
            System.out.println("Uye karti bulunamadi");
            return;}
        boolean menuAcik = true;
        while (menuAcik) {
            System.out.println("\n--- UYE MENUSU ---");
            System.out.println("Hos geldiniz " + uye.getAdSoyad());
            System.out.println("Bakiye: " + Formatlayici.para(kart.getBakiye()));
            System.out.println("1) Yakit al");
            System.out.println("2) Bakiye yukle");
            System.out.println("3) Satislarim");
            System.out.println("0) Cikis");
            int secim = sayiOku("Secim: ");
            switch (secim) {
                case 1:
                    yakitAl(kart);
                    break;
                case 2:
                    bakiyeYuklemeEkrani(kart);
                    break;
                case 3:
                    uyeSatislariniGoster(kart.getKartNo());
                    break;
                case 0:
                    menuAcik = false;
                    break;
                default:
                    System.out.println("Gecersiz secim");
            }
        }
    }

    // kullanicidan plaka yakit turu ve miktarini aliyoruz
    private void yakitAl(YakitKarti kart) {
        String plaka = metinOkuMinimum("Arac plakasi: ", 1);
        System.out.println("Kart bakiyesi: " + Formatlayici.para(kart.getBakiye()));
        System.out.println("Guncel yakit fiyatlari");
        fiyatlariGoster();
        String tur = yakitTuruSec();
        if (tur == null) {
            return;
        }
        double miktar = pozitifSayiOku("Alinacak yakit litre: ");
        try {
            Satis satis = merkez.satisBaslat(kart.getKartNo(), plaka, tur, miktar);
            fisiYazdir(satis);
            System.out.println("Yeni bakiye: " + Formatlayici.para(kart.getBakiye()));
        } catch (YetersizBakiye hata) {
            System.out.println("Bakiye yetersiz: " + hata.getMessage());
        } catch (StokYetersiz hata) {
            System.out.println("Stok yetersiz: " + hata.getMessage());
        } catch (RuntimeException hata) {
            System.out.println("Yakit alinamadi: " + hata.getMessage());
        } finally {
            System.out.println("Islem tamamlandi");}
    }
    private void bakiyeYuklemeEkrani(YakitKarti kart) {
        System.out.println("\n--- BAKIYE YUKLEME ---");
        System.out.println("En fazla 10000 TL yukleyebilirsiniz");
        double tutar = pozitifSayiOku("Yuklenecek tutar: ");
        try {
            merkez.bakiyeYukle(kart.getKartNo(), tutar);
            System.out.println("Bakiye yuklendi");
            System.out.println("Yeni bakiye: " + Formatlayici.para(kart.getBakiye()));
        } catch (RuntimeException hata) {
            System.out.println("Bakiye yuklenemedi: " + hata.getMessage());}
    }
    // sadece giris yapan uyeye ait satislari gosteriyoruz
    private void uyeSatislariniGoster(String kartNo) {
        List<Satis> liste = new ArrayList<>();
        for (Satis satis : merkez.satislariGetir()) {
            if (satis.getKartNo().equals(kartNo)) {
                liste.add(satis);
            }
        }
        if (liste.isEmpty()) {
            System.out.println("Henuz satisiniz yok");
        } else {
            Depo.yazdir(liste);
        }
    }
    private void isletmeciGirisi() {
        String sifre = metinOkuMinimum("Isletmeci sifresi: ", 1);
        if (sifre.equals(ISLETMECI_SIFRESI)) {
            System.out.println("Giris basarili");
            isletmeciMenusu();
        } else {
            System.out.println("Isletmeci sifresi hatali");
        }
    }
    // kullanicinin sectigi yakit turunu aliyoruz
    private String yakitTuruSec() {
        System.out.println("1) Benzin");
        System.out.println("2) Dizel");
        System.out.println("3) LPG");
        System.out.println("0) Iptal");
        int secim = sayiOku("Yakit turu: ");
        switch (secim) {
            case 1:
                return "BENZIN";
            case 2:
                return "DIZEL";
            case 3:
                return "LPG";
            case 0:
                return null;
            default:
                System.out.println("Gecersiz yakit turu");
                return null;
        }
    }
    // satis bilgilerini fis olarak yazdiriyoruz
    private void fisiYazdir(Satis satis) {
        System.out.println("\n========== YAKIT FISI ==========");
        System.out.println(merkez.istasyonAdi());
        System.out.println("Fis no: " + satis.getIslemNo());
        System.out.println("Tarih: " + Formatlayici.tarih(satis.getTarih()));
        System.out.println("Plaka: " + satis.getPlaka());
        System.out.println("Yakit turu: " + satis.getYakitTuru());
        System.out.println("Miktar: " + Formatlayici.litre(satis.getLitre()));
        System.out.println("Litre fiyati: " + Formatlayici.para(satis.getLitreFiyati()));
        System.out.println("Toplam: " + Formatlayici.para(satis.getTutar()));
        System.out.println("================================");
    }
    private void isletmeciMenusu() {
        boolean menuAcik = true;
        while (menuAcik) {
            System.out.println("\n--- ISTASYON ISLETMECISI ---");
            System.out.println("1) Satis gecmisi ve siralama");
            System.out.println("2) Depo stoklari");
            System.out.println("3) Yakit fiyati guncelle");
            System.out.println("4) Depoya yakit ekle");
            System.out.println("5) Kullanicilari goster");
            System.out.println("6) Yakit fiyatlari");
            System.out.println("7) Satis ve stok raporu");
            System.out.println("0) Ana menu");
            int secim = sayiOku("Secim: ");
            switch (secim) {
                case 1:
                    satisGecmisiGoster();
                    break;
                case 2:
                    stoklariGoster();
                    break;
                case 3:
                    fiyatDegistir();
                    break;
                case 4:
                    stokTeslimatiEkle();
                    break;
                case 5:
                    kullanicilariGoster();
                    break;
                case 6:
                    fiyatlariGoster();
                    break;
                case 7:
                    System.out.println("Raporlama henuz eklenmedi");
                    break;
                case 0:
                    menuAcik = false;
                    break;
                default:
                    System.out.println("Gecersiz secim");
            }
        }
    }
    // isletmeci yakit fiyatini degistirebilir
    private void fiyatDegistir() {
        String tur = yakitTuruSec();
        if (tur == null) {
            return;
        }
        double fiyat = pozitifSayiOku("Yeni litre fiyati: ");
        try {
            merkez.fiyatGuncelle(tur, fiyat);
            System.out.println("Fiyat guncellendi");
            System.out.println(merkez.yakitBul(tur));

        } catch (RuntimeException hata) {
            System.out.println("Fiyat guncellenemedi: " + hata.getMessage());
        }
    }
    // depoya eklenen yakit miktarini aliyoruz
    private void stokTeslimatiEkle() {
        String tur = yakitTuruSec();
        if (tur == null) {
            return;
        }
        double litre = pozitifSayiOku("Eklenecek litre: ");
        try {
            merkez.stokEkle(tur, litre);
            System.out.println("Yeni stok: "
                    + Formatlayici.litre(merkez.yakitBul(tur).getStokLitresi()));

        } catch (RuntimeException hata) {
            System.out.println("Stok guncellenemedi: " + hata.getMessage());
        }
    }
    private void stoklariGoster() {
        System.out.println("\n--- DEPO DURUMU ---");
        for (Yakit yakit : merkez.yakitlariGetir()) {
            System.out.println(yakit.urunAdi()
                    + " Stok: " + Formatlayici.litre(yakit.getStokLitresi())
                    + " Fiyat: " + Formatlayici.para(yakit.getLitreFiyati()));
        }
    }
    private void fiyatlariGoster() {
        for (Yakit yakit : merkez.yakitlariGetir()) {
            System.out.println(yakit.urunAdi() + ": "
                    + Formatlayici.para(yakit.getLitreFiyati()) + " / litre");
        }
    }
    // satislari kullanicinin sectigi siraya gore siraliyoruz
    private void satisGecmisiGoster() {
        List<Satis> satislar = merkez.satislariGetir();
        if (satislar.isEmpty()) {
            System.out.println("Henuz satis kaydi yok");
            return;
        }
        System.out.println("1) Tarihe gore");
        System.out.println("2) Tutara gore");
        System.out.println("3) Yeni tarihten eskiye");
        int secim = sayiOku("Secim: ");
        if (secim == 1) {
            Collections.sort(satislar);
        } else if (secim == 2) {
            satislar.sort(Comparator.comparingDouble(Satis::getTutar));
        } else if (secim == 3) {
            satislar.sort(Comparator.comparing(Satis::getTarih).reversed());
        } else {
            System.out.println("Gecersiz secim");
            return;
        }
        Depo.yazdir(satislar);
        System.out.println("Satis sayisi: " + Depo.say(satislar));
    }
    private void kullanicilariGoster() {
        List<UyeHesabi> kullanicilar = merkez.uyeHesaplariniGetir();
        System.out.println("Kayitli kullanici sayisi: " + kullanicilar.size());
        for (UyeHesabi kullanici : kullanicilar) {
            System.out.println("Kullanici no: " + kullanici.getKullaniciNo()
                    + " Ad soyad: " + kullanici.getAdSoyad()
                    + " Telefon: " + kullanici.getTelefon());
        }
    }
    // yanlis bir girdi olursa tekrar sayi istiyoruz
    private int sayiOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                return Integer.parseInt(klavye.nextLine().trim());
            } catch (NumberFormatException hata) {
                System.out.println("Lutfen tam sayi girin");
            }
        }
    }
    private String sifreOku(String mesaj) {
        return metinOkuMinimum(mesaj, 4);
    }
    private double pozitifSayiOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = klavye.nextLine().trim().replace(',', '.');
            try {
                double sayi = Double.parseDouble(girdi);
                if (Double.isFinite(sayi) && sayi > 0) {
                    return sayi;
                }
                System.out.println("Sayi sifirdan buyuk olmali");
            } catch (NumberFormatException hata) {
                System.out.println("Gecerli bir sayi girin");
            }
        }
    }
    // bos veya kisa metin girilmesini engelliyoruz
    private String metinOkuMinimum(String mesaj, int minimum) {
        while (true) {
            System.out.print(mesaj);
            String metin = klavye.nextLine().trim();
            if (metin.isEmpty()) {
                System.out.println("Bu alan bos birakilamaz");
            } else if (metin.length() < minimum) {
                System.out.println("En az " + minimum + " karakter girin");
            } else {
                return metin;
            }
        }
    }
}