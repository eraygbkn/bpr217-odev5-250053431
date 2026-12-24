package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa) {
    public OkumaOturumu {
        if (!Kitap.kitapKoduGecerliMi(kitapKodu)) {
            throw new IllegalArgumentException("Geçersiz kitap kodu");
        }
        if (tarih == null) {
            throw new IllegalArgumentException("Geçersiz tarih");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sıfır veya negatif olamaz");
        }
    }

    public String csvSatirinaCevir() {
        return kitapKodu + ";" + tarih + ";" + okunanSayfa;
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("Boş satır");
        }
        String[] alanlar = satir.split(";", -1);
        if (alanlar.length != 3) {
            throw new IllegalArgumentException("Eksik veya fazla alan");
        }

        LocalDate tarih;
        try {
            tarih = LocalDate.parse(alanlar[1].trim());
        } catch (DateTimeParseException hata) {
            throw new IllegalArgumentException("Geçersiz tarih");
        }

        int okunanSayfa;
        try {
            okunanSayfa = Integer.parseInt(alanlar[2].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("Okunan sayfa sayı değil");
        }
        return new OkumaOturumu(alanlar[0].trim(), tarih, okunanSayfa);
    }
}
