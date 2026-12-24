import depo.CsvKitapDeposu;
import depo.KitapDeposu;
import model.Kitap;
import model.OkumaDurumu;
import model.Tur;
import servis.Kitaplik;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner GIRIS = new Scanner(System.in);
    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    public static void main(String[] args) {
        System.out.println("BPR217 Ödev 5 | Eray Göğebakan | 250053431");

        KitapDeposu depo = new CsvKitapDeposu();
        Kitaplik kitaplik;
        try {
            kitaplik = new Kitaplik(depo.kitaplariYukle(), depo.oturumlariYukle());
        } catch (IOException hata) {
            System.out.println("Dosya hatası: " + hata.getMessage());
            kitaplik = new Kitaplik(List.of(), List.of());
        }

        while (true) {
            menuYazdir();
            String secim = GIRIS.nextLine().trim();
            try {
                switch (secim) {
                    case "1" -> kitapEkle(kitaplik);
                    case "2" -> kitaplariListele(kitaplik);
                    case "3" -> kitaplariFiltrele(kitaplik);
                    case "4" -> oturumEkle(kitaplik);
                    case "5" -> puanVer(kitaplik);
                    case "6" -> istatistikleriYazdir(kitaplik);
                    case "7" -> kitapSil(kitaplik);
                    case "8" -> kaydet(depo, kitaplik);
                    case "0" -> {
                        kaydet(depo, kitaplik);
                        System.out.println("Programdan çıkılıyor.");
                        return;
                    }
                    default -> System.out.println("Geçersiz seçim.");
                }
            } catch (IllegalArgumentException | IllegalStateException hata) {
                System.out.println("Hata: " + hata.getMessage());
            } catch (IOException hata) {
                System.out.println("Dosya hatası: " + hata.getMessage());
            }
        }
    }

    private static void menuYazdir() {
        System.out.println("\n1) Kitap ekle");
        System.out.println("2) Kitapları listele");
        System.out.println("3) Kitapları filtrele");
        System.out.println("4) Okuma oturumu ekle");
        System.out.println("5) Puan ver");
        System.out.println("6) İstatistikler");
        System.out.println("7) Kitap sil");
        System.out.println("8) Kaydet");
        System.out.println("0) Kaydet ve çık");
        System.out.print("Seçiminiz: ");
    }

    private static void kitapEkle(Kitaplik kitaplik) {
        System.out.print("Kitap kodu (KT-123): ");
        String kitapKodu = GIRIS.nextLine().trim();
        System.out.print("Başlık: ");
        String baslik = GIRIS.nextLine();
        System.out.print("Yazar: ");
        String yazar = GIRIS.nextLine();
        Tur tur = turSec();
        int sayfaSayisi = tamSayiOku("Sayfa sayısı: ");
        Kitap kitap = new Kitap(kitapKodu, baslik, yazar, tur, sayfaSayisi);
        kitaplik.kitapEkle(kitap);
        System.out.println("Kitap eklendi: " + kitap);
    }

    private static void kitaplariListele(Kitaplik kitaplik) {
        System.out.println("1) Başlığa göre");
        System.out.println("2) Önce türe sonra başlığa göre");
        System.out.println("3) Sayfa sayısına göre büyükten küçüğe");
        System.out.print("Sıralama: ");
        String secim = GIRIS.nextLine().trim();

        List<Kitap> sirali;
        switch (secim) {
            case "1":
                sirali = kitaplik.sirala(Comparator.comparing(Kitap::getBaslik));
                break;
            case "2":
                sirali = kitaplik.sirala(
                        Comparator.comparing((Kitap kitap) -> kitap.getTur().getGorunenAd())
                                .thenComparing(Kitap::getBaslik));
                break;
            case "3":
                sirali = kitaplik.sirala(Comparator.comparingInt(Kitap::getSayfaSayisi).reversed());
                break;
            default:
                System.out.println("Geçersiz sıralama.");
                return;
        }
        sirali.forEach(kitap -> System.out.println(kitap));
    }

    private static void kitaplariFiltrele(Kitaplik kitaplik) {
        System.out.println("1) Bitenler");
        System.out.println("2) 300 sayfadan uzunlar");
        System.out.println("3) Seçilen türdekiler");
        System.out.println("4) Yazarında metin geçenler");
        System.out.print("Filtre: ");
        String secim = GIRIS.nextLine().trim();

        List<Kitap> bulunan;
        switch (secim) {
            case "1":
                bulunan = kitaplik.filtrele(kitap -> kitap.getDurum() == OkumaDurumu.BITTI);
                break;
            case "2":
                bulunan = kitaplik.filtrele(kitap -> kitap.getSayfaSayisi() > 300);
                break;
            case "3":
                Tur tur = turSec();
                bulunan = kitaplik.filtrele(kitap -> kitap.getTur() == tur);
                break;
            case "4":
                System.out.print("Yazar metni: ");
                String aranan = GIRIS.nextLine().trim().toLowerCase(TURKCE);
                bulunan = kitaplik.filtrele(kitap ->
                        kitap.getYazar().toLowerCase(TURKCE).contains(aranan));
                break;
            default:
                System.out.println("Geçersiz filtre.");
                return;
        }
        if (bulunan.isEmpty()) {
            System.out.println("Eşleşen kitap bulunamadı.");
        } else {
            bulunan.forEach(kitap -> System.out.println(kitap));
        }
    }

    private static void oturumEkle(Kitaplik kitaplik) {
        System.out.print("Kitap kodu: ");
        String kitapKodu = GIRIS.nextLine().trim();
        System.out.print("Tarih (yyyy-aa-gg, boş = bugün): ");
        String tarihMetni = GIRIS.nextLine().trim();
        LocalDate tarih;
        try {
            tarih = tarihMetni.isEmpty() ? LocalDate.now() : LocalDate.parse(tarihMetni);
        } catch (DateTimeParseException hata) {
            throw new IllegalArgumentException("Tarih yyyy-aa-gg biçiminde olmalı");
        }
        int okunanSayfa = tamSayiOku("Okunan sayfa: ");
        kitaplik.oturumEkle(kitapKodu, tarih, okunanSayfa);
        System.out.println("Okuma oturumu eklendi.");
    }

    private static void puanVer(Kitaplik kitaplik) {
        System.out.print("Kitap kodu: ");
        String kitapKodu = GIRIS.nextLine().trim();
        int puan = tamSayiOku("Puan (1-5): ");
        kitaplik.puanVer(kitapKodu, puan);
        System.out.println("Puan kaydedildi.");
    }

    private static void kitapSil(Kitaplik kitaplik) {
        System.out.print("Silinecek kitap kodu: ");
        String kitapKodu = GIRIS.nextLine().trim();
        kitaplik.kitapSil(kitapKodu);
        System.out.println("Kitap ve oturumları silindi.");
    }

    private static void istatistikleriYazdir(Kitaplik kitaplik) {
        System.out.println("Toplam kitap sayısı: " + kitaplik.toplamKitapSayisi());

        Map<OkumaDurumu, Integer> durumlar = kitaplik.durumaGoreKitapSayilari();
        durumlar.forEach((durum, sayi) ->
                System.out.println(durum.getGorunenAd() + ": " + sayi));

        Map<Tur, Integer> turToplamlari = kitaplik.turBazindaOkunanSayfa();
        if (turToplamlari.isEmpty()) {
            System.out.println("Tür bazında okunan sayfa: Oturum yok.");
        } else {
            turToplamlari.forEach((tur, toplam) ->
                    System.out.println(tur.getGorunenAd() + ": " + toplam + " sayfa"));
        }

        Kitap enCok = kitaplik.enCokSayfaOkunanKitap();
        if (enCok == null) {
            System.out.println("En çok sayfa okunan kitap: Oturum yok.");
        } else {
            System.out.println("En çok sayfa okunan kitap: " + enCok.getBaslik()
                    + " (" + kitaplik.toplamOkunanSayfa(enCok.getKitapKodu()) + " sayfa)");
        }

        Double ortalama = kitaplik.ortalamaPuan();
        if (ortalama == null) {
            System.out.println("Puan verilmiş bitmiş kitap yok.");
        } else {
            System.out.printf(TURKCE, "Ortalama puan: %.2f%n", ortalama);
        }
    }

    private static Tur turSec() {
        System.out.println("1) ROMAN");
        System.out.println("2) BILIM");
        System.out.println("3) TARIH");
        System.out.println("4) KISISEL_GELISIM");
        System.out.println("5) DIGER");
        System.out.print("Tür: ");
        String secim = GIRIS.nextLine().trim();
        return switch (secim) {
            case "1" -> Tur.ROMAN;
            case "2" -> Tur.BILIM;
            case "3" -> Tur.TARIH;
            case "4" -> Tur.KISISEL_GELISIM;
            case "5" -> Tur.DIGER;
            default -> throw new IllegalArgumentException("Geçersiz tür seçimi");
        };
    }

    private static int tamSayiOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                return Integer.parseInt(GIRIS.nextLine().trim());
            } catch (NumberFormatException hata) {
                System.out.println("Hata: Geçerli bir tam sayı girin.");
            }
        }
    }

    private static void kaydet(KitapDeposu depo, Kitaplik kitaplik) throws IOException {
        depo.kitaplariKaydet(kitaplik.getKitaplar());
        depo.oturumlariKaydet(kitaplik.getOturumlar());
        System.out.println("Kaydedildi.");
    }
}
