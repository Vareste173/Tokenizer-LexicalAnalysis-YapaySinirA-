import java.io.BufferedReader;//
import java.io.FileInputStream;//dosya ve input stream reader icin
import java.io.InputStreamReader;//
import java.nio.charset.StandardCharsets;//utf-8 icin
import java.nio.file.Files;//uygulama dosya yazmak icin
import java.nio.file.Paths;//dosya yazmak icin
import java.util.ArrayList;//token listesi icin
import java.util.List;//token listesi icin

class Okuma {
    String path = "YSA.txt";

    String dosyaOku() {
        StringBuilder sb = new StringBuilder();
        try {
            InputStreamReader okuyucu = new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8);//bytlari okuyup utf-8 kurallari ile karaktere ceviriyor
            int i;
            while ((i = okuyucu.read()) != -1) {
                sb.append((char) i);
            }
            okuyucu.close();
        } catch (Exception e) {
            System.out.println("Dosya bulunamadi veya okunamadi: " + e.getMessage());
            return null;
        }
        // Bazi editorler dosyanin basina gorunmez BOM karakteri koyar, temizle
        return sb.toString().replace("\uFEFF", "");
    }
}

class LexicalVeParser {
    private static final String[] SAYI_ADLARI = {"bir", "iki", "uc", "dort", "bes"};

    int girisSayisi;
    int[] katmanlar; // katmanlarin her birinin dugum sayilarini tutan dizi
    String aktivasyon;

    private int sayiBul(String kelime) {
        for (int i = 0; i < SAYI_ADLARI.length; i++) {
            if (SAYI_ADLARI[i].equals(kelime)) { 
                return i + 1;
            }
        }
        return -1;
    }

    // 1. Lexical analiz: metni bosluklara gore parcalayip token listesi uretir
    List<String> tokenize(String metin) {
        List<String> tokens = new ArrayList<String>();
        if (metin == null) {
            return tokens;
        }
        String temiz = metin.trim();
        if (temiz.isEmpty()) {
            return tokens;
        }
        for (String parca : temiz.split("\\s+")) {
            tokens.add(parca);
        }
        return tokens;
    }

    // 2. Gramer kontrolu ve parametre cikarma
    boolean analizEt(String metin) {
        List<String> tokens = tokenize(metin);

        // En az: <giris> (3) + <girisKatman> (3) + <cikisKatman> (3) + <Fonksiyon> (1) = 10 token
        if (tokens.size() < 10 || (tokens.size() - 1) % 3 != 0) {
            System.out.println("Gramer hatasi: beklenen kelime sayisi uyusmuyor.");
            return false;
        }

        int grupSayisi = (tokens.size() - 1) / 3;
        int[] bulunanKatmanlar = new int[grupSayisi - 1];// cunku ilk blok(giris) bir katman degildir. sadece giris sayisini soyler.

        for (int g = 0; g < grupSayisi; g++) {
            int idx = g * 3;
            int sayi = sayiBul(tokens.get(idx));
            String tane = tokens.get(idx + 1);
            String etiket = tokens.get(idx + 2);
            String beklenenEtiket = (g == 0) ? "giris" : "dugum";

            if (sayi == -1 || !"tane".equals(tane) || !beklenenEtiket.equals(etiket)) {
                System.out.println("Gramer hatasi: " + (g + 1) + ". blok hatali.");
                return false;
            }

            if (g == 0) {
                this.girisSayisi = sayi;
            } else {
                bulunanKatmanlar[g - 1] = sayi;
            }
        }

        String fonk = tokens.get(tokens.size() - 1);
        if ("Sigmoid".equalsIgnoreCase(fonk)) {
            this.aktivasyon = "Sigmoid";
        } else if ("Relu".equalsIgnoreCase(fonk)) {
            this.aktivasyon = "Relu";
        } else {
            System.out.println("Gramer hatasi: gecersiz aktivasyon fonksiyonu -> " + fonk);
            return false;
        }

        this.katmanlar = bulunanKatmanlar;
        return true;
    }
}

class KodUretici {

    // int[] dizisini "{2, 4, 1}" seklinde Java dizi baslangic metnine cevirir
    String diziMetniOlustur(int[] katmanlar) {
        // "{2, 4, 1}" seklinde Java dizi baslangic metni olusturur
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < katmanlar.length; i++) {
            sb.append(katmanlar[i]);
            if (i < katmanlar.length - 1) {
                sb.append(", ");
            }
        }
        sb.append("}");
        return sb.toString();
    }

    // UretilenYSA.java dosyasinin tam kaynak kodunu olusturur
    String kaynakKoduOlustur(int girisSayisi, int[] katmanlar, String aktivasyon) {
        StringBuilder k = new StringBuilder();
        k.append("import java.util.Locale;\n");
        k.append("import java.util.Random;\n");
        k.append("\n");
        k.append("public class UretilenYSA {\n");
        k.append("    static int girisSayisi = @GIRIS@;\n");
        k.append("    static int[] katmanlar = @KATMANLAR@;\n");
        k.append("    static String aktivasyon = \"@AKT@\";\n");
        k.append("    static boolean reluKullan = @RELU@;\n");
        k.append("    static double[][][] agirliklar;\n");
        k.append("    static double[][] biaslar;\n");
        k.append("    static double[][] netDegerler;\n");
        k.append("    static double[][] aktivasyonDegerleri;\n");
        k.append("    static double ogrenmeOrani = @OGRENME@;\n");
        k.append("    static double hataEsigi = 0.01;\n");
        k.append("    static int maxAdim = 50000;\n");
        k.append("    static int maxDeneme = 30;\n");
        k.append("\n");
        k.append("    // Gizli katmanlarda secilen fonksiyon, cikis katmaninda her zaman Sigmoid kullanilir\n");
        k.append("    static double aktiveEt(int katman, double net) {\n");
        k.append("        boolean cikis = (katman == katmanlar.length - 1);\n");
        k.append("        if (reluKullan && !cikis) {\n");
        k.append("            return net > 0 ? net : 0.0;\n");
        k.append("        }\n");
        k.append("        return 1.0 / (1.0 + Math.exp(-net));\n");
        k.append("    }\n");
        k.append("\n");
        k.append("    static double turevAl(int katman, double cikti, double net) {\n");
        k.append("        boolean cikis = (katman == katmanlar.length - 1);\n");
        k.append("        if (reluKullan && !cikis) {\n");
        k.append("            return net > 0 ? 1.0 : 0.0;\n");
        k.append("        }\n");
        k.append("        return cikti * (1.0 - cikti);\n");
        k.append("    }\n");
        k.append("\n");
        k.append("    static void agirliklariBaslat(long seed) {\n");
        k.append("        Random rnd = new Random(seed);\n");
        k.append("        // Derin Sigmoid aglarda ogrenmenin takilmamasi icin daha genis baslangic araligi\n");
        k.append("        double aralik = reluKullan ? 1.0 : 3.0;\n");
        k.append("        agirliklar = new double[katmanlar.length - 1][][];\n");
        k.append("        biaslar = new double[katmanlar.length - 1][];\n");
        k.append("        for (int k = 0; k < katmanlar.length - 1; k++) {\n");
        k.append("            agirliklar[k] = new double[katmanlar[k]][katmanlar[k + 1]];\n");
        k.append("            biaslar[k] = new double[katmanlar[k + 1]];\n");
        k.append("            for (int i = 0; i < katmanlar[k]; i++) {\n");
        k.append("                for (int j = 0; j < katmanlar[k + 1]; j++) {\n");
        k.append("                    agirliklar[k][i][j] = ((rnd.nextDouble() * 2.0) - 1.0) * aralik;\n");
        k.append("                }\n");
        k.append("            }\n");
        k.append("            for (int j = 0; j < katmanlar[k + 1]; j++) {\n");
        k.append("                boolean gizliRelu = reluKullan && (k + 1 != katmanlar.length - 1);\n");
        k.append("                biaslar[k][j] = gizliRelu ? 0.1 : 0.0;\n");
        k.append("            }\n");
        k.append("        }\n");
        k.append("    }\n");
        k.append("\n");
        k.append("    static double[] ileriYayilim(double[] girdi) {\n");
        k.append("        int L = katmanlar.length;\n");
        k.append("        netDegerler = new double[L][];\n");
        k.append("        aktivasyonDegerleri = new double[L][];\n");
        k.append("\n");
        k.append("        aktivasyonDegerleri[0] = new double[katmanlar[0]];\n");
        k.append("        for (int i = 0; i < katmanlar[0]; i++) {\n");
        k.append("            aktivasyonDegerleri[0][i] = (i < girdi.length) ? girdi[i] : 0.0;\n");
        k.append("        }\n");
        k.append("\n");
        k.append("        for (int k = 0; k < L - 1; k++) {\n");
        k.append("            netDegerler[k + 1] = new double[katmanlar[k + 1]];\n");
        k.append("            aktivasyonDegerleri[k + 1] = new double[katmanlar[k + 1]];\n");
        k.append("            for (int j = 0; j < katmanlar[k + 1]; j++) {\n");
        k.append("                double toplam = biaslar[k][j];\n");
        k.append("                for (int i = 0; i < katmanlar[k]; i++) {\n");
        k.append("                    toplam += aktivasyonDegerleri[k][i] * agirliklar[k][i][j];\n");
        k.append("                }\n");
        k.append("                netDegerler[k + 1][j] = toplam;\n");
        k.append("                aktivasyonDegerleri[k + 1][j] = aktiveEt(k + 1, toplam);\n");
        k.append("            }\n");
        k.append("        }\n");
        k.append("        return aktivasyonDegerleri[L - 1];\n");
        k.append("    }\n");
        k.append("\n");
        k.append("    // Verilen seed ile agirliklari baslatip egitir, son toplam hatayi dondurur\n");
        k.append("    static double egit(long seed, double[][] girdiler, double[] hedefler) {\n");
        k.append("        agirliklariBaslat(seed);\n");
        k.append("        int L = katmanlar.length;\n");
        k.append("        double toplamHata = Double.MAX_VALUE;\n");
        k.append("        int adim = 0;\n");
        k.append("\n");
        k.append("        while (toplamHata > hataEsigi && adim < maxAdim) {\n");
        k.append("            toplamHata = 0.0;\n");
        k.append("\n");
        k.append("            for (int n = 0; n < girdiler.length; n++) {\n");
        k.append("                double[] cikti = ileriYayilim(girdiler[n]);\n");
        k.append("\n");
        k.append("                // Hata Hesaplama\n");
        k.append("                double[] hatalar = new double[cikti.length];\n");
        k.append("                for (int j = 0; j < cikti.length; j++) {\n");
        k.append("                    hatalar[j] = hedefler[n] - cikti[j];\n");
        k.append("                    toplamHata += 0.5 * hatalar[j] * hatalar[j];\n");
        k.append("                }\n");
        k.append("\n");
        k.append("                // Hataya Gore Turev\n");
        k.append("                double[][] deltalar = new double[L][];\n");
        k.append("                int son = L - 1;\n");
        k.append("                deltalar[son] = new double[katmanlar[son]];\n");
        k.append("                for (int j = 0; j < katmanlar[son]; j++) {\n");
        k.append("                    deltalar[son][j] = hatalar[j] * turevAl(son, aktivasyonDegerleri[son][j], netDegerler[son][j]);\n");
        k.append("                }\n");
        k.append("\n");
        k.append("                for (int k = son - 1; k >= 1; k--) {\n");
        k.append("                    deltalar[k] = new double[katmanlar[k]];\n");
        k.append("                    for (int i = 0; i < katmanlar[k]; i++) {\n");
        k.append("                        double toplamDelta = 0.0;\n");
        k.append("                        for (int j = 0; j < katmanlar[k + 1]; j++) {\n");
        k.append("                            toplamDelta += deltalar[k + 1][j] * agirliklar[k][i][j];\n");
        k.append("                        }\n");
        k.append("                        deltalar[k][i] = toplamDelta * turevAl(k, aktivasyonDegerleri[k][i], netDegerler[k][i]);\n");
        k.append("                    }\n");
        k.append("                }\n");
        k.append("\n");
        k.append("                // Agirlik ve Bias Guncelleme\n");
        k.append("                for (int k = 0; k < L - 1; k++) {\n");
        k.append("                    for (int j = 0; j < katmanlar[k + 1]; j++) {\n");
        k.append("                        for (int i = 0; i < katmanlar[k]; i++) {\n");
        k.append("                            agirliklar[k][i][j] += ogrenmeOrani * deltalar[k + 1][j] * aktivasyonDegerleri[k][i];\n");
        k.append("                        }\n");
        k.append("                        biaslar[k][j] += ogrenmeOrani * deltalar[k + 1][j];\n");
        k.append("                    }\n");
        k.append("                }\n");
        k.append("            }\n");
        k.append("            adim++;\n");
        k.append("        }\n");
        k.append("        return toplamHata;\n");
        k.append("    }\n");
        k.append("\n");
        k.append("    public static void main(String[] args) {\n");
        k.append("        double[][] xorGirdiler = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};\n");
        k.append("        double[] xorHedefler = {0, 1, 1, 0};\n");
        k.append("\n");
        k.append("        // Egitim: ReLU gibi durumlarda kotu baslangic olursa farkli seed ile yeniden dener\n");
        k.append("        double enIyiHata = Double.MAX_VALUE;\n");
        k.append("        long enIyiSeed = 1;\n");
        k.append("        for (int deneme = 1; deneme <= maxDeneme; deneme++) {\n");
        k.append("            double hata = egit(deneme, xorGirdiler, xorHedefler);\n");
        k.append("            if (hata < enIyiHata) {\n");
        k.append("                enIyiHata = hata;\n");
        k.append("                enIyiSeed = deneme;\n");
        k.append("            }\n");
        k.append("            if (hata <= hataEsigi) {\n");
        k.append("                break;\n");
        k.append("            }\n");
        k.append("        }\n");
        k.append("        if (enIyiHata > hataEsigi) {\n");
        k.append("            egit(enIyiSeed, xorGirdiler, xorHedefler);\n");
        k.append("        }\n");
        k.append("\n");
        k.append("        // Test\n");
        k.append("        for (int n = 0; n < xorGirdiler.length; n++) {\n");
        k.append("            double[] sonuc = ileriYayilim(xorGirdiler[n]);\n");
        k.append("            StringBuilder sb = new StringBuilder();\n");
        k.append("            sb.append((int) xorGirdiler[n][0]).append(\" XOR \").append((int) xorGirdiler[n][1]).append(\" -> \");\n");
        k.append("            for (int j = 0; j < sonuc.length; j++) {\n");
        k.append("                if (j > 0) {\n");
        k.append("                    sb.append(\", \");\n");
        k.append("                }\n");
        k.append("                sb.append(String.format(Locale.US, \"%.3f\", sonuc[j]));\n");
        k.append("            }\n");
        k.append("            System.out.println(sb.toString());\n");
        k.append("        }\n");
        k.append("    }\n");
        k.append("}\n");

        // Girisler giris katmanina baglanir: giris katmani da agirlik ve aktivasyon uygular
        int[] agYapisi = new int[katmanlar.length + 1];
        agYapisi[0] = girisSayisi;
        for (int i = 0; i < katmanlar.length; i++) {
            agYapisi[i + 1] = katmanlar[i];
        }

        boolean relu = "Relu".equalsIgnoreCase(aktivasyon);
        return k.toString()
                .replace("@GIRIS@", String.valueOf(girisSayisi))
                .replace("@KATMANLAR@", diziMetniOlustur(agYapisi))
                .replace("@AKT@", aktivasyon)
                .replace("@RELU@", String.valueOf(relu))
                .replace("@OGRENME@", relu ? "0.05" : "0.5");
    }

    // Komutu calistirir, ciktisini ekrana yazar ve cikis kodunu dondurur
    private int komutCalistir(String... komut) throws Exception {
        Process p = new ProcessBuilder(komut).redirectErrorStream(true).start();//komutu calistirmaya hazirlar, hata mesajlarini da standart ciktiya yonlendirir.
        BufferedReader okuyucu = new BufferedReader(new InputStreamReader(p.getInputStream()));//komutun ciktisini okuyacak bir okuyucu olusturur
        String satir;
        while ((satir = okuyucu.readLine()) != null) {
            System.out.println(satir);
        }
        okuyucu.close();
        return p.waitFor();//komutun bitmesini bekler ve cikis kodunu dondurur.
    }

    // Uretilen kodu diske yazar, derler ve calistirir
    void uretVeCalistir(int girisSayisi, int[] katmanlar, String aktivasyon) {
        try {
            String kod = kaynakKoduOlustur(girisSayisi, katmanlar, aktivasyon);
            Files.write(Paths.get("UretilenYSA.java"), kod.getBytes(StandardCharsets.UTF_8));

            // javac cikis kodu 0 ise derleme basarilidir, aksi halde hata vardir.
            if (komutCalistir("javac", "UretilenYSA.java") != 0) {
                System.out.println("Uretilen kod derlenemedi.");
                return;
            }

            // 2. Calistirma: java UretilenYSA 
            komutCalistir("java", "-cp", ".", "UretilenYSA");
        } catch (Exception e) {
            System.out.println("Uretilen kod calistirilirken hata olustu: " + e.getMessage());
        }
    }
}

public class _02240224173_Medine_Gul_Enser {
    public static void main(String[] args) {
        Okuma okuyucu = new Okuma();
        String icerik = okuyucu.dosyaOku(); //dosya okunuyor ve icerik degiskenine ataniyor//
        if (icerik == null) {
            return;
        }

        LexicalVeParser parser = new LexicalVeParser();
        boolean gecerli = parser.analizEt(icerik);
        if (!gecerli) {
            return;
        }

        KodUretici uretici = new KodUretici();
        uretici.uretVeCalistir(parser.girisSayisi, parser.katmanlar, parser.aktivasyon);
    }
}