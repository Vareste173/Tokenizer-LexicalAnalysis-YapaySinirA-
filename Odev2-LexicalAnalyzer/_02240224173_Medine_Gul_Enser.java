import java.io.FileReader;

class okuma {
    String path = "YSA.txt";

    // Tokenlar ve her tokenin bulundugu satir numarasi
    String[] tokens = new String[100];
    int[] satirlar = new int[100];
    int tokenSayisi = 0;

    // Bulunan hatalar
    String[] hatalar = new String[100];
    int hataSayisi = 0;

    // Tokenizer durumu
    String kelime = "";
    int satir = 1;
    boolean satirdaKelimeVar = false; // bu satirda bosluk disinda karakter goruldu mu
    boolean oncekiBosluk = false; // bir onceki karakter bosluk muydu kontrolu flag

    String dosyaoku() {
        String str = "";
        try {
            FileReader fr = new FileReader(path);
            int i = 0;
            while ((i = fr.read()) != -1) {
                str += (char) i;
            }
            fr.close();
        } catch (Exception e) {
            System.out.println("Dosya bulunamadı veya okunamadı: " + e.getMessage());
            return null;
        }
        return str;
    }
    // Hata ekleme fonksiyonu, hatalar dizisini dinamik olarak büyütür
    void hataEkle(String mesaj) {
        if (hataSayisi == hatalar.length) {
            String[] yeni = new String[hatalar.length * 2];
            for (int i = 0; i < hataSayisi; i++) {
                yeni[i] = hatalar[i];
            }
            hatalar = yeni;
        }
        hatalar[hataSayisi] = mesaj;
        hataSayisi++;
    }
    // Token ekleme fonksiyonu, tokenlar ve satirlar dizisini dinamik olarak büyütür
    void tokenEkle() {
        if (kelime.length() == 0) {
            return;
        }
        if (tokenSayisi == tokens.length) {
            String[] yeniTokens = new String[tokens.length * 2];
            int[] yeniSatirlar = new int[satirlar.length * 2];
            for (int i = 0; i < tokenSayisi; i++) {
                yeniTokens[i] = tokens[i];
                yeniSatirlar[i] = satirlar[i];
            }
            tokens = yeniTokens;
            satirlar = yeniSatirlar;
        }
        tokens[tokenSayisi] = kelime;
        satirlar[tokenSayisi] = satir;
        tokenSayisi++;
        kelime = "";
    }

    // Satir bittiginde (\n veya dosya sonu) cagrilir
    void satirBitir() {
        tokenEkle();
        if (satirdaKelimeVar && oncekiBosluk) {
            hataEkle("Satır " + satir + ": satır sonunda fazladan boşluk var.");
        }
        satir++;
        satirdaKelimeVar = false;
        oncekiBosluk = false;
    }

    public void tokenizasyonYap(String metin) {
        for (int i = 0; i < metin.length(); i++) {
            char c = metin.charAt(i);
            
            if (i == 0 && c == '\uFEFF') {
                continue; // UTF-8 BOM karakterini atla
            }
            if (c == '\r') {
                continue;
            }

            if (c == '\n') {
                satirBitir();
            } else if (c == ' ' || c == '\t') {
                tokenEkle();
                if (!satirdaKelimeVar) {
                    if (!oncekiBosluk) {
                        hataEkle("Satır " + satir + ": satır başında fazladan boşluk var.");
                    }
                } else if (oncekiBosluk) {
                    hataEkle("Satır " + satir + ": kelimeler arasında birden fazla boşluk var.");
                }
                oncekiBosluk = true;
            } else {
                kelime += c;
                satirdaKelimeVar = true;
                oncekiBosluk = false;
            }
        }

        // Dosya sonunda yeni satir yoksa son satiri da bitir.
        if (kelime.length() > 0 || satirdaKelimeVar) {
            satirBitir();
        }
    } 
    // tokenin sayi olup olmadigini kontrol eder.
    boolean sayiMi(String k) {
        return k.equals("bir") || k.equals("iki") || k.equals("uc") || k.equals("dort") || k.equals("bes");
    }
    // tokenin aktivasyon fonksiyonu olup olmadigini kontrol eder.
    boolean fonksiyonMu(String k) {
        return k.equals("Sigmoid") || k.equals("sigmoid") || k.equals("Relu") || k.equals("relu");
    }

    // j. grup: 3 tokenlik tanim (sayi + tane + giris/dugum)
    void grupKontrol(int j, int grupSayisi) {
        // ysa tanimi:3 tokenlik tanimlar+1 tokenlik aktivasyon fonksiyonu içerir.
        int b = 3 * j;
        String ad;
        String son;
        if (j == 0) {
            ad = "Giriş tanımı";
            son = "giris";
        } else if (j == 1) {
            ad = "Giriş katmanı";
            son = "dugum";
        } else if (j == grupSayisi - 1) {
            ad = "Çıkış katmanı";
            son = "dugum";
        } else {
            ad = (j - 1) + ". gizli katman";
            son = "dugum";
        }
        int l = satirlar[b];

        if (!sayiMi(tokens[b])) {
            hataEkle("Satır " + l + ": " + ad + " için geçersiz sayı '" + tokens[b]
                    + "' (bir, iki, uc, dort veya bes olmalı).");
        }
        if (!tokens[b + 1].equals("tane")) {
            hataEkle("Satır " + satirlar[b + 1] + ": " + ad + " için 'tane' bekleniyordu, gelen: '"
                    + tokens[b + 1] + "'.");
        }
        if (!tokens[b + 2].equals(son)) {
            String ek = "";
            if (j == 0) {
                ek = " (giriş tanımı ilk sırada olmalı)";
            }
            hataEkle("Satır " + satirlar[b + 2] + ": " + ad + " için '" + son + "' bekleniyordu, gelen: '"
                    + tokens[b + 2] + "'" + ek + ".");
        }
        if (satirlar[b] != satirlar[b + 1] || satirlar[b + 1] != satirlar[b + 2]) {
            hataEkle("Satır " + l + ": " + ad + " üç kelime olarak aynı satırda olmalı.");
        }
        if (b > 0 && satirlar[b - 1] == satirlar[b]) {
            hataEkle("Satır " + l + ": " + ad + " bir önceki tanımla aynı satırda; her tanım ayrı satırda olmalı.");
        }
    }
    // YSA parsel edilir, token sayisi ve gruplar kontrol edilir, hatalar eklenir, geçerli veya geçersiz mesajı yazdırılır.
    public void parserYap() {
        if (tokenSayisi == 0) {
            hataEkle("Dosya boş, YSA tanımı bulunamadı.");
        } else {
            int grupSayisi = (tokenSayisi - 1) / 3;
            if ((tokenSayisi - 1) % 3 != 0) {
                hataEkle("Eksik veya fazla kelime var: " + tokenSayisi
                        + " kelime bulundu. Her tanım 3 kelimeden (sayı, tane, giris/dugum), "
                        + "aktivasyon fonksiyonu 1 kelimeden oluşmalı; bir tanımda kelime eksik veya fazla.");
            } else if (grupSayisi == 0) {
                hataEkle("Giriş tanımı, giriş katmanı ve çıkış katmanı eksik: "
                        + "yalnızca aktivasyon fonksiyonu bulundu.");
            } else if (grupSayisi == 1) {
                hataEkle("Giriş katmanı ve çıkış katmanı eksik: giriş tanımından sonra "
                        + "en az iki katman (sayı + tane dugum) tanımlanmalı.");
            } else if (grupSayisi == 2) {
                hataEkle("Çıkış katmanı eksik: giriş katmanından sonra "
                        + "çıkış katmanı (sayı + tane dugum) bulunamadı.");
            }
            for (int j = 0; j < grupSayisi; j++) {
                grupKontrol(j, grupSayisi);
            }

            int f = tokenSayisi - 1;
            if (!fonksiyonMu(tokens[f])) {
                hataEkle("Satır " + satirlar[f] + ": geçersiz aktivasyon fonksiyonu '" + tokens[f]
                        + "' (Sigmoid veya Relu olmalı).");
            }
            if (f > 0 && satirlar[f - 1] == satirlar[f]) {
                hataEkle("Satır " + satirlar[f] + ": aktivasyon fonksiyonu ayrı bir satırda olmalı.");
            }
        }

        if (hataSayisi == 0) {
            System.out.println("YSA tanımı geçerlidir.");
        } else {
            for (int i = 0; i < hataSayisi; i++) {
                System.out.println("Hata " + (i + 1) + " -> " + hatalar[i]);
            }
            System.out.println("YSA tanımı geçersizdir.");
            System.out.println("Toplam hata sayısı: " + hataSayisi);
        }
    }
}

public class _02240224173_Medine_Gul_Enser {
    public static void main(String[] args) {
        okuma o = new okuma();
        String metin = o.dosyaoku();
        if (metin == null) {
            return;
        }
        o.tokenizasyonYap(metin);
        o.parserYap();
    }
}