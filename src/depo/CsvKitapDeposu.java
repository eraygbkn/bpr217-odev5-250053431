package depo;

import model.Kitap;
import model.OkumaOturumu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvKitapDeposu implements KitapDeposu {
    private static final String KITAP_BASLIK_SATIRI =
            "kitapKodu;baslik;yazar;tur;sayfaSayisi;durum;puan";
    private static final String OTURUM_BASLIK_SATIRI =
            "kitapKodu;tarih;okunanSayfa";

    private final Path kitaplarYolu = Path.of("veri", "kitaplar.csv");
    private final Path oturumlarYolu = Path.of("veri", "oturumlar.csv");

    private void klasoruOlustur(Path dosyaYolu) throws IOException {
        Path ustKlasor = dosyaYolu.getParent();
        if (ustKlasor != null && Files.notExists(ustKlasor)) {
            Files.createDirectories(ustKlasor);
        }
    }

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        klasoruOlustur(kitaplarYolu);
        try (BufferedWriter yazici = Files.newBufferedWriter(kitaplarYolu, StandardCharsets.UTF_8)) {
            yazici.write(KITAP_BASLIK_SATIRI);
            yazici.newLine();
            for (Kitap kitap : kitaplar) {
                yazici.write(kitap.csvSatirinaCevir());
                yazici.newLine();
            }
        }
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {
        List<Kitap> yuklenenKitaplar = new ArrayList<>();
        if (Files.notExists(kitaplarYolu)) {
            return yuklenenKitaplar;
        }

        int yuklenenSayisi = 0;
        int atlananSayisi = 0;
        int satirNo = 0;

        try (BufferedReader okuyucu = Files.newBufferedReader(kitaplarYolu, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue; // Sütun başlığı satırı
                }
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    Kitap kitap = Kitap.csvSatirindanOlustur(satir);
                    yuklenenKitaplar.add(kitap);
                    yuklenenSayisi++;
                } catch (IllegalArgumentException hata) {
                    atlananSayisi++;
                    System.out.println(
                            kitaplarYolu.getFileName() + " " + satirNo + ". satır atlandı: " + hata.getMessage()
                    );
                }
            }
        }

        System.out.println(
                kitaplarYolu.getFileName() + ": " + yuklenenSayisi + " satır yüklendi, "
                        + atlananSayisi + " satır atlandı."
        );
        return yuklenenKitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        klasoruOlustur(oturumlarYolu);
        try (BufferedWriter yazici = Files.newBufferedWriter(oturumlarYolu, StandardCharsets.UTF_8)) {
            yazici.write(OTURUM_BASLIK_SATIRI);
            yazici.newLine();
            for (OkumaOturumu oturum : oturumlar) {
                yazici.write(oturum.csvSatirinaCevir());
                yazici.newLine();
            }
        }
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        List<OkumaOturumu> yuklenenOturumlar = new ArrayList<>();
        if (Files.notExists(oturumlarYolu)) {
            return yuklenenOturumlar;
        }

        int yuklenenSayisi = 0;
        int atlananSayisi = 0;
        int satirNo = 0;

        try (BufferedReader okuyucu = Files.newBufferedReader(oturumlarYolu, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue; // Sütun başlığı satırı
                }
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    OkumaOturumu oturum = OkumaOturumu.csvSatirindanOlustur(satir);
                    yuklenenOturumlar.add(oturum);
                    yuklenenSayisi++;
                } catch (IllegalArgumentException hata) {
                    atlananSayisi++;
                    System.out.println(
                            oturumlarYolu.getFileName() + " " + satirNo + ". satır atlandı: " + hata.getMessage()
                    );
                }
            }
        }

        System.out.println(
                oturumlarYolu.getFileName() + ": " + yuklenenSayisi + " satır yüklendi, "
                        + atlananSayisi + " satır atlandı."
        );
        return yuklenenOturumlar;
    }
}
