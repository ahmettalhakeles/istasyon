package istasyon.arayuz;

import istasyon.dosyaokuyaz.IstasyonMerkezi;
import istasyon.uyeislemleri.UyeHesabi;
import istasyon.uyeislemleri.YakitKarti;
import java.util.Scanner;
import java.util.NoSuchElementException;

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
        System.out.println("0) Cikis");}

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

        try {
            UyeHesabi uye = merkez.yeniUyeOlustur(ad, soyad, telefon, parola);
            System.out.println("Uyelik olusturuldu");
            System.out.println("Uye numaraniz: " + uye.getKullaniciNo());
            System.out.println("Giris icin telefon numaranizi kullanin");
            uyeMenusu(uye);
        } catch (RuntimeException hata) {
            System.out.println("Uyelik olusturulamadi: " + hata.getMessage());
        }
    }

    // uye kartini alip bakiyesini gosteriyoruz
    private void uyeMenusu(UyeHesabi uye) {
        YakitKarti kart = merkez.uyeKartiGetir(uye);
        if (kart == null) {
            System.out.println("Uye karti bulunamadi");
            return;
        }
        boolean menuAcik = true;

        while (menuAcik) {
            System.out.println("\n--- UYE MENUSU ---");
            System.out.println("Hos geldiniz " + uye.getAdSoyad());
            System.out.printf("Bakiye: %.2f TL%n", kart.getBakiye());
            System.out.println("1) Yakit al");
            System.out.println("2) Bakiye yukle");
            System.out.println("3) Satislarim");
            System.out.println("0) Cikis");

            int secim = sayiOku("Secim: ");

            switch (secim) {
                case 1:
                    System.out.println("Yakit alimi henuz eklenmedi");
                    break;
                case 2:
                    bakiyeYuklemeEkrani(kart);
                    break;
                case 3:
                    System.out.println("Satis islemleri henuz eklenmedi");
                    break;
                case 0:
                    menuAcik = false;
                    break;
                default:
                    System.out.println("Gecersiz secim");
            }
        }
    }

    // karta yuklenecek miktari aliyoruz
    private void bakiyeYuklemeEkrani(YakitKarti kart) {
        System.out.println("\n--- BAKIYE YUKLEME ---");
        System.out.println("En fazla 10000 TL yukleyebilirsiniz");
        double tutar = pozitifSayiOku("Yuklenecek tutar: ");

        try {
            merkez.bakiyeYukle(kart.getKartNo(), tutar);
            System.out.println("Bakiye yuklendi");
            System.out.printf("Yeni bakiye: %.2f TL%n", kart.getBakiye());
        } catch (RuntimeException hata) {
            System.out.println("Bakiye yuklenemedi: " + hata.getMessage());
        }
    }

    private void isletmeciGirisi() {
        String sifre = metinOkuMinimum("Isletmeci sifresi: ", 1);
        if (sifre.equals(ISLETMECI_SIFRESI)) {
            System.out.println("Giris basarili");
            System.out.println("Isletmeci islemleri henuz eklenmedi");
        } else {
            System.out.println("Isletmeci sifresi hatali");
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
        return metinOkuMinimum(mesaj, 4);}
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