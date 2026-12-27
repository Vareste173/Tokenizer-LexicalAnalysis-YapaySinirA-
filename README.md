# Program Yapısı ve Anlamı Ödevleri

Program Yapısı ve Anlamı dersi için Java ile yazdığım ödevler. Kodlar yalnızca standart Java kütüphanelerini kullanır.

| Ödev | Klasör | Konu |
|---|---|---|
| 1 | [Odev1-Tokenizer](Odev1-Tokenizer) | HTML dosyasını tokenlara ayırıp Swing arayüzüne dönüştürme |
| 2 | [Odev2-LexicalAnalyzer](Odev2-LexicalAnalyzer) | YSA tanım dosyası için sözcük analizi ve gramer kontrolü |
| 3 ve 4 | [Odev3-4-YapaySinirAgi](Odev3-4-YapaySinirAgi) | Yapay sinir ağı kodu üretme: hata, türev ve ağırlık güncelleme |

## Klasör yapısı

```
.
├── Odev1-Tokenizer/
│   ├── _02240224173_Medine_Gul_Enser.java
│   └── ornek.html
├── Odev2-LexicalAnalyzer/
│   ├── _02240224173_Medine_Gul_Enser.java
│   └── YSA.txt
├── Odev3-4-YapaySinirAgi/
│   ├── _02240224173_Medine_Gul_Enser.java
│   └── YSA.txt
├── .gitignore
└── README.md
```

## Çalıştırma

JDK kurulu olmalıdır. Her program girdi dosyasını bulunduğunuz klasörden okur, bu yüzden önce ilgili klasöre girin (Windows cmd):

```
chcp 65001
cd Odev1-Tokenizer
javac -encoding UTF-8 _02240224173_Medine_Gul_Enser.java
java -Dfile.encoding=UTF-8 _02240224173_Medine_Gul_Enser
```

Diğer ödevler için yalnızca klasör adını değiştirin.

## Ödev 1: Tokenizer

`ornek.html` dosyası karakter karakter okunur, etiketler ve metinler ayrılır, her etiket için uygun Swing bileşeni oluşturulur.

Desteklenen etiketler: `title`, `h1`-`h6`, `p`, `span`, `br`, `a`, `input`, `button`, `textarea`

## Ödev 2: Lexical Analyzer

`YSA.txt` dosyası tokenlara ayrılır ve kurallara uygunluğu kontrol edilir. Hatalar satır numarasıyla listelenir.

- Her tanım ayrı satırda ve `sayı tane giris/dugum` biçimindedir.
- Sayılar: `bir`, `iki`, `uc`, `dort`, `bes`
- Sıra: giriş tanımı, giriş katmanı, varsa gizli katmanlar, çıkış katmanı
- Son satır aktivasyon fonksiyonudur: `Sigmoid` veya `Relu`
- Fazladan boşluklar hata sayılır.

Örnek `YSA.txt`:

```
iki tane giris
iki tane dugum
bir tane dugum
Sigmoid
```

## Ödev 3 ve 4: Yapay Sinir Ağı

`YSA.txt` okunur, tanıma uygun `UretilenYSA.java` dosyası üretilir, derlenir ve çalıştırılır. Üretilen ağ XOR problemi üzerinde eğitilir.

- İleri yayılım, hata hesaplama, türev, ağırlık ve bias güncelleme adımlarını içerir.
- `Relu` seçilirse gizli katmanlarda ReLU kullanılır; çıkış katmanı her zaman Sigmoid'dir.
- XOR iki girişli olduğu için `YSA.txt` içinde `iki tane giris` ve çıkışta `bir tane dugum` kullanın.

Örnek çıktı:

```
0 XOR 0 -> 0.086
0 XOR 1 -> 0.956
1 XOR 0 -> 0.917
1 XOR 1 -> 0.060
```
