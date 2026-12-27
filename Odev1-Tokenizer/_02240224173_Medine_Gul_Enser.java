//ornek.html dosyasını okuyabilmek için FileReader  sınıfını kullanıyoruz//
import java.io.FileReader;
 
//Html etiketlerine karşılık gelen arayüz bileşenlerini oluşturmak için Swing kütüphanesini kullanıyoruz//
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JComponent;
import javax.swing.Box;
import javax.swing.JTextArea;
 
//HTML dosyasını okuyup arayüze dönüştüren sınıf//
class okuma{
    String path="ornek.html";
 
    //sınıfın her yerinden erişilebilmesi için JFrame ve JPanel nesnelerini global değişken olarak tanımlıyoruz//
    JFrame frame=new JFrame("Ödev 1- Tokenizer-Medine Gül Enser");
    JPanel panel=new JPanel();
 
    //p, span ve başlık etiketlerinin içindekileri yan yana göstermek için kullandığımız satır (iç içe etiketler için)//
    JPanel satir=null;
    //şu an bir başlık (h1-h6) etiketinin içinde miyiz, içindeyse metinleri kalın yazarız//
    boolean baslik=false;
 
    //HTML dosyasını karakter karekter okuyarak String değişkenine aktaran metot//
    String dosyaoku(){
 
        //okunan dosyayı tutması için bir String değişkeni tanımlıyoruz//
        String str="";
        try{
            FileReader fr=new FileReader(path);
            int i;
            //dosya okuma işlemi sırasında her karakteri tek tek okuyarak String değişkenine atıyor (-1) gelene kadar//
            while((i=fr.read())!=-1){
                str+=(char)i;
            }
            fr.close();
        }catch(Exception e){
            System.out.println("dosya okunamadi. hata detayı"+e.getMessage());
        }
        return str;
    }
 
    //Arayüz pencere ve yerleşim ayarlarını yapar//
    void arayuzOlustur(){
        //paneli dikey olarak ayarlıyoruz//
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //pencereyi boyutunu ayarlıyoruz//
        frame.setSize(500,500);
        //oluşturulan pencereye panel ekliyoruz//
        frame.add(new JScrollPane(panel));
    }
 
    //JLabel varsayılan olarak kalın yazar, bu metot yazıyı düz (normal) yapar//
    JLabel yaziOlustur(String yazi){
        JLabel etiket = new JLabel(yazi);
        //JTextField'ın yazı tipi düzdür, onu JLabel'a veriyoruz//
        etiket.setFont(new JTextField().getFont());
        return etiket;
    }
 
    //Metin sadece boşluk karakterlerinden oluşuyorsa true döner, böylece etiketler arasındaki boşluklar için boş JLabel eklenmez.//
    boolean bosMu(String s){
        for(int i = 0; i < s.length(); i++){
            char c = s.charAt(i);
            if(c != ' ' && c != '\n' && c != '\r' && c != '\t'){
                return false;
            }
        }
        return true;
    }
 
    //Metindeki satır sonu ve tab karakterlerini boşluğa çevirir, art arda gelen boşlukları tek boşluk yapar//
    String metniDuzenle(String s){
        String sonuc = "";
        boolean oncekiBosluk = false;
        for(int i = 0; i < s.length(); i++){
            char c = s.charAt(i);
            if(c == ' ' || c == '\n' || c == '\r' || c == '\t'){
                if(!oncekiBosluk){
                    sonuc += ' ';
                }
                oncekiBosluk = true;
            }else{
                sonuc += c;
                oncekiBosluk = false;
            }
        }
        return sonuc;
    }
 
    //Düz metin için JLabel oluşturur, başlık etiketinin içindeysek metni kalın yapar//
    JLabel metinOlustur(String yazi){
        yazi = metniDuzenle(yazi);
        if(baslik){    
            return yaziOlustur("<html><b>" + yazi + "</b></html>");
        }
        return yaziOlustur(yazi);
    }
 
    //Bileşeni içinde bulunduğumuz satıra ekler, satır yoksa doğrudan panele ekler//
    void bilesenEkle(JComponent bilesen){
        if(satir != null){
            satir.add(bilesen);
        }else{
            panel.add(bilesen);
        }
    }
 
    //p, span veya başlık etiketi açılınca yan yana dizilen bileşenler için yeni bir satır başlatır//
    void satiriBaslat(){
        satir = new JPanel();
        satir.setLayout(new BoxLayout(satir, BoxLayout.X_AXIS));
        satir.setAlignmentX(0);
    }
 
    //Satır doluysa panele ekler ve satırı kapatır, böylece BoxLayout satırı dikeyde uzatmaz//
    void satiriBitir(){
        if(satir != null && satir.getComponentCount() > 0){
            // yazı genişlikleri biraz farklı ölçüldüğü için satırın sonuna küçük bir boşluk bırakıyoruz, son harf kesilmesin diye//
            satir.add(Box.createHorizontalStrut(8));
            satir.setMaximumSize(satir.getPreferredSize());
            panel.add(satir);
        }
        satir = null;
    }
 
    //a etiketinden href="..." adresini bulur, yoksa boş döner. Etiketi karakter karakter (charAt ile) tarar//
    String hrefBul(String token){
        String kucuk = token.toLowerCase();
        String adres = "";
        for(int i = 0; i + 5 < token.length(); i++){
            if(kucuk.charAt(i) == 'h' && kucuk.charAt(i + 1) == 'r' && kucuk.charAt(i + 2) == 'e' && kucuk.charAt(i + 3) == 'f' && kucuk.charAt(i + 4) == '='){
                char tirnak = token.charAt(i + 5);
                int j = i + 6;
                //adres tırnak içinde değilse boşluğa veya > karakterine kadar okur//
                if(tirnak != '"' && tirnak != '\''){
                    tirnak = ' ';
                    j = i + 5;
                }
                while(j < token.length() && token.charAt(j) != tirnak && token.charAt(j) != '>'){
                    adres += token.charAt(j);
                    j++;
                }
                break;
            }
        }
        return adres;
    }
 
    //Etiketin adını bulur. Örnek: <a href="#"> -> a, </h1> -> /h1, <br/> -> br, <INPUT type="text"> -> input//
    String etiketAdiBul(String token){
        String ad = "";
        for(int i = 1; i < token.length(); i++){
            char c = token.charAt(i);
            //boşluk, satır sonu, tab veya > karakteri gelince etiket adı bitmiştir//
            if(c == ' ' || c == '\n' || c == '\r' || c == '\t' || c == '>'){
                break;
            }
            //<br/> gibi yazımlarda / karakteri adın sonudur, </h1> gibi kapanış etiketlerinde ise başta olduğu için i > 1 şartı var//
            if(c == '/' && i > 1){
                break;
            }
            ad += c;
        }
        //HTML büyük küçük harf duyarsız olduğu için adı küçük harfe çeviriyoruz//
        return ad.toLowerCase();
    }
    //Etiket kendi kendini kapatıyor mu kontrol eder. Örnek: <input/>, <br />, <button/>//
    boolean kendiniKapatiyorMu(String token){
        return token.length() > 2 && token.charAt(token.length() - 2) == '/';
    }
    //HTML metinini charAt ile tarayıp arayüze donusturen metot//
    void tokenizasyonYapArayuzeDonusdur(String metin){
 
        boolean etiketIcindemi = false;
        String token = "";
        String etiketIciMetin = "";
        String aktifEtiket = ""; //Şuan hangi etiket içinde olduğumuzu kontrol eder//
        String linkAdresi = ""; //a etiketindeki href adresini tutar//
        int satirDerinligi = 0; //p, span ve başlık etiketlerinden kaç tanesi açık, iç içe etiketleri sadece bir sayaçla takip ediyoruz//
 
        for(int i = 0; i < metin.length(); i++){
            char c = metin.charAt(i);
 
            //1.durumda c == '<' dir. Etiket başlıyor,önceki metin işleniyor ve yeni etiket başlatılıyor.//
            if(c == '<'){
                if(etiketIcindemi == false && token.length() > 0){
                    //Metni içinde biriktiren etiketlerin (button, textarea, a, title) içindeki metinleri ayrı bir JLabel yapmamak için tutuyor//
                    if(aktifEtiket.equals("button") || aktifEtiket.equals("textarea") ||
                       aktifEtiket.equals("a") || aktifEtiket.equals("title")){
                        etiketIciMetin += token;
                    } else {
                        // Düz metinleri (p, span ve başlık içindekiler dahil) JLabel olarak içinde bulunduğumuz satıra ekliyoruz//
                        if(!bosMu(token)){
                            bilesenEkle(metinOlustur(token));
                        }
                    }
                    token = "";
                }
                etiketIcindemi = true;
                token += c;
            }
 
 
            //2. durumda c == '>'dir.Etiket kapanıyor ve etiket işleniyor.
            else if(c == '>'){
                token += c;
 
                String ad=etiketAdiBul(token);
                boolean kapali=kendiniKapatiyorMu(token);
                //Bulunan etiket türüne göre uygun Swing bileşenini arayüze ekliyoruz//
                if(ad.equals("input")){
                    JTextField kutu = new JTextField(15);
                    //BoxLayout kutuyu dikeyde uzatmasın diye en büyük boyutunu normal boyutuna eşitliyoruz, setAlignmentX(0) ile de sola yaslıyoruz.//
                    kutu.setMaximumSize(kutu.getPreferredSize());
                    kutu.setAlignmentX(0);
                    bilesenEkle(kutu);
                }
                else if(ad.equals("button")){
                    if(kapali){
                        //<button/> gibi içi boş yazımlarda butonun yazısı Button olur//
                        JButton buton = new JButton("Button");
                        buton.setFont(new JTextField().getFont());
                        bilesenEkle(buton);
                    }else{
                        aktifEtiket = "button";
                        etiketIciMetin = "";
                    }
                }
                else if(ad.equals("/button")){
                    etiketIciMetin = metniDuzenle(etiketIciMetin);
                    if(bosMu(etiketIciMetin)){
                        etiketIciMetin = "Button";
                    }
                    JButton buton = new JButton(etiketIciMetin);
                    buton.setFont(new JTextField().getFont());
                    bilesenEkle(buton);
                    aktifEtiket = "";
                    etiketIciMetin = "";
                }
                else if(ad.equals("textarea")){
                    if(kapali){
                        JTextArea alan = new JTextArea(3,15);
                        alan.setFont(new JTextField().getFont());
                        //JtextArea nın kenarlığıve kaydırma çubuğu olmadığı için JScrollPane içine koyuyoruz//
                        JScrollPane kutu=new JScrollPane(alan);
                        //BoxLayout kutuyu dikeyde uzatmasın diye en büyük boyutunu normal boyutuna eşitliyoruz, setAlignmentX(0) ile de sola yaslıyoruz.//
                        kutu.setMaximumSize(kutu.getPreferredSize());
                        kutu.setAlignmentX(0);
                        bilesenEkle(kutu);
                    }else{
                        aktifEtiket = "textarea";
                        etiketIciMetin = "";
                    }
                }
                else if(ad.equals("/textarea")){
                    JTextArea metinalani = new JTextArea(3,15);//kutuyu oluşturuyoruz
                    metinalani.setFont(new JTextField().getFont());
                    if(!bosMu(etiketIciMetin)){
                        metinalani.setText(etiketIciMetin);//oluşturulan metin kutusunun içine etiketIciMetinde tuttuğumuz metini yerleştiririz.
                    }
                    JScrollPane metinkutusu=new JScrollPane(metinalani);
                    metinkutusu.setMaximumSize(metinkutusu.getPreferredSize());
                    metinkutusu.setAlignmentX(0);
 
                    bilesenEkle(metinkutusu);
                    aktifEtiket = "";
                    etiketIciMetin = "";
                }
                // H1 - H6 başlık etiketleri//
                else if(ad.length() == 2 && ad.charAt(0) == 'h' && ad.charAt(1) >= '1' && ad.charAt(1) <= '6'){
                    if(!kapali){
                        //başlık açılınca yeni bir satır başlatıp içindeki her şeyi kalın göstermek için baslik değişkenini true yapıyoruz//
                        if(satir == null){
                            satiriBaslat();
                        }
                        satirDerinligi++;
                        baslik = true;
                    }
                }
                //</h1> ile </h6> arasındaki kapanış etiketlerinde, açık etiket kalmadıysa satır panele eklenir ve başlık kapatılır.//
                else if(ad.length() == 3 && ad.charAt(0) == '/' && ad.charAt(1) == 'h' && ad.charAt(2) >= '1' && ad.charAt(2) <= '6'){
                    if(satirDerinligi > 0){
                        satirDerinligi--;
                    }
                    if(satirDerinligi == 0){
                        satiriBitir();
                    }
                    baslik = false;
                }
                // P (Paragraf) Etiketi
                else if(ad.equals("p")){
                    if(!kapali){
                        if(satir == null){
                            satiriBaslat();
                        }
                        satirDerinligi++;
                    }
                }
                else if(ad.equals("/p")){
                    if(satirDerinligi > 0){
                        satirDerinligi--;
                    }
                    if(satirDerinligi == 0){
                        satiriBitir();
                    }
                }
                // Span Etiketi
                else if(ad.equals("span")){
                    if(!kapali){
                        if(satir == null){
                            satiriBaslat();
                        }
                        satirDerinligi++;
                    }
                }
                else if(ad.equals("/span")){
                    if(satirDerinligi > 0){
                        satirDerinligi--;
                    }
                    if(satirDerinligi == 0){
                        satiriBitir();
                    }
                }
                // link için Etiket
                //<a> ve <a href="https://..."> gibi özellikli açılış etiketleri etiket adı a olduğu için link olarak kabul edilir, href adresini de saklar//
                else if(ad.equals("a")){
                    if(!kapali){
                        aktifEtiket = "a";
                        etiketIciMetin = "";
                        linkAdresi = hrefBul(token);
                    }
                }
                else if(ad.equals("/a")){
                    etiketIciMetin = metniDuzenle(etiketIciMetin);
                    //a etiketinin içinde yazı yoksa href adresini link olarak gösteriyoruz//
                    if(bosMu(etiketIciMetin)){
                        etiketIciMetin = linkAdresi;
                    }
                    if(!bosMu(etiketIciMetin)){
                        String adres = linkAdresi;
                        if(bosMu(adres)){
                            adres = "#";
                        }
                        JLabel link = yaziOlustur("<html><a href=\"" + adres + "\">" + etiketIciMetin + "</a></html>");
                        if(!bosMu(linkAdresi)){
                            link.setToolTipText(linkAdresi);
                        }
                        bilesenEkle(link);
                    }
                    aktifEtiket = "";
                    etiketIciMetin = "";
                    linkAdresi = "";
                }
                // Title Etiketi
                else if(ad.equals("title")){
                    if(!kapali){
                        aktifEtiket = "title";
                        etiketIciMetin = "";
                    }
                }
                else if(ad.equals("/title")){
                    if(!bosMu(etiketIciMetin)){
                        frame.setTitle(metniDuzenle(etiketIciMetin)); 
                    }
                    aktifEtiket = "";
                    etiketIciMetin = "";
                }
                // br Etiketi
                else if(ad.equals("br")){
                    if(satir != null){
                        //p, span veya başlığın içindeysek satırı bitirip yeni satır başlatıyoruz//
                        satiriBitir();
                        satiriBaslat();
                    }else{
                        panel.add(yaziOlustur(" "));
                    }
                }
 
                token = "";
                etiketIcindemi = false;
            }
 
            //3. durum ise ekranda yazacak olan düz bir metin harfidir.//
            else{
                token += c;
            }
        }
 
 
        // Döngü bittikten sonra sonda kalan metin varsa panele ekler.
        if(token.length() > 0 && !etiketIcindemi){
            if(!bosMu(token)){
                bilesenEkle(metinOlustur(token));
            }
        }
        //kapanış etiketi unutulmuş bir p, span veya başlık varsa satırı panele ekler.//
        satiriBitir();
 
        frame.setVisible(true);
    }
}
public class _02240224173_Medine_Gul_Enser{
    public static void main(String args[]){
        //okuma sınıfından bir nesne oluşturuyoruz//
        okuma o=new okuma();
        //arayuzOlustur() metodu ile arayüzü oluşturuyoruz//
        o.arayuzOlustur();
        //dosyaoku() metodu ile ornek.html dosyasını okuyoruz//
        String dosyaIcerigi=o.dosyaoku();
        //tokenizasyonYapArayuzeDonusdur() metodu ile okunan dosyayı tokenize ediyoruz//
        o.tokenizasyonYapArayuzeDonusdur(dosyaIcerigi);
    }
}