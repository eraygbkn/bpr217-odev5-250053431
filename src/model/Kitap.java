package model;

public class Kitap {
    private final String kitapKodu;
    private final String baslik;
    private final String yazar;
    private final Tur tur;
    private final int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi) {
        this(kitapKodu, baslik, yazar, tur, sayfaSayisi, OkumaDurumu.OKUNACAK, 0);
    }

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi,
                 OkumaDurumu durum, int puan) {
        if (!kitapKoduGecerliMi(kitapKodu)) {
            throw new IllegalArgumentException("Geçersiz kitap kodu: " + kitapKodu);
        }
        if (baslik == null || baslik.isBlank()) {
            throw new IllegalArgumentException("Başlık boş olamaz");
        }
        if (yazar == null || yazar.isBlank()) {
            throw new IllegalArgumentException("Yazar boş olamaz");
        }

        String temizBaslik = baslik.trim();
        String temizYazar = yazar.trim();
        if (temizBaslik.contains(";")) {
            throw new IllegalArgumentException("Başlıkta ';' karakteri olamaz");
        }
        if (temizYazar.contains(";")) {
            throw new IllegalArgumentException("Yazarda ';' karakteri olamaz");
        }
        if (sayfaSayisi < 1 || sayfaSayisi > 3000) {
            throw new IllegalArgumentException("Sayfa sayısı 1-3000 arasında olmalı");
        }
        if (tur == null || durum == null) {
            throw new IllegalArgumentException("Tür ve okuma durumu boş olamaz");
        }
        if (puan < 0 || puan > 5) {
            throw new IllegalArgumentException("Puan 0-5 arasında olmalı");
        }
        if (puan != 0 && durum != OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Puan yalnızca BITTI durumda verilebilir");
        }

        this.kitapKodu = kitapKodu;
        this.baslik = temizBaslik;
        this.yazar = temizYazar;
        this.tur = tur;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = durum;
        this.puan = puan;
    }

    public static boolean kitapKoduGecerliMi(String kitapKodu) {
        return kitapKodu != null && kitapKodu.matches("KT-[0-9]{3}");
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getYazar() {
        return yazar;
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public int getPuan() {
        return puan;
    }

    public void durumGuncelle(OkumaDurumu durum) {
        this.durum = durum;
    }

    public void puanVer(int puan) {
        if (durum != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Puan yalnızca bitmiş kitaba verilebilir");
        }
        if (puan < 1 || puan > 5) {
            throw new IllegalArgumentException("Puan 1-5 arasında olmalı");
        }
        this.puan = puan;
    }

    public String csvSatirinaCevir() {
        return String.join(";",
                kitapKodu, baslik, yazar, tur.name(),
                String.valueOf(sayfaSayisi), durum.name(), String.valueOf(puan));
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        if (satir == null) {
            throw new IllegalArgumentException("Eksik alan");
        }
        String[] alanlar = satir.split(";", -1);
        if (alanlar.length != 7) {
            throw new IllegalArgumentException("Eksik alan");
        }
        try {
            String kitapKodu = alanlar[0].trim();
            String baslik = alanlar[1].trim();
            String yazar = alanlar[2].trim();
            Tur tur = Tur.fromString(alanlar[3].trim());

            int sayfaSayisi;
            try {
                sayfaSayisi = Integer.parseInt(alanlar[4].trim());
            } catch (NumberFormatException hata) {
                throw new IllegalArgumentException("Sayfa sayısı sayı değil");
            }

            OkumaDurumu durum = OkumaDurumu.fromString(alanlar[5].trim());
            int puan;
            try {
                puan = Integer.parseInt(alanlar[6].trim());
            } catch (NumberFormatException hata) {
                throw new IllegalArgumentException("Puan sayı değil");
            }
            return new Kitap(kitapKodu, baslik, yazar, tur, sayfaSayisi, durum, puan);
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException(hata.getMessage(), hata);
        }
    }

    @Override
    public String toString() {
        return kitapKodu + " | " + baslik + " | " + yazar + " | "
                + tur.getGorunenAd() + " | " + sayfaSayisi + " sayfa | "
                + durum.getGorunenAd() + " | Puan: " + puan;
    }
}
