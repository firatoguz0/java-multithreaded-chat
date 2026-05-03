# Java Multi-Threaded TCP Sohbet Sunucusu ve İstemcisi

Bu proje, Java Socket programlama prensipleri kullanılarak geliştirilmiş, çoklu kullanıcı destekli (multi-threaded) bir sohbet sunucusu ve istemcisi (client-server) mimarisidir. Kullanıcılar sunucuya bağlanarak genel sohbet odasında mesajlaşabilir, birbirlerine özel mesaj gönderebilir ve sunucu üzerinden dosya alışverişi yapabilirler.

## 🚀 Özellikler

* **Çoklu İş Parçacığı (Multi-threading):** Sunucu, bağlanan her istemci için ayrı bir `Thread` (`ClientHandler`) oluşturarak eşzamanlı ve kesintisiz iletişim sağlar.
* **Özel Haberleşme Protokolü:** Veri transferleri `|` karakteri ile ayrıştırılmış özel komut setleri (örn: `MSG`, `PRIV`, `FILE_UP`) ile yönetilir.
* **Gerçek Zamanlı Haberleşme:** TCP protokolü üzerinden `DataInputStream` ve `DataOutputStream` kullanılarak anlık veri aktarımı yapılır.
* **Özel Mesajlaşma (Private Chat):** Kullanıcılar `@kullaniciadi mesaj` formatını kullanarak belirli kişilere uçtan uca özel mesaj gönderebilir.
* **Dosya Transferi (File I/O):** Kullanıcılar sunucuya dosya yükleyebilir (`server_storage` klasöründe tutulur) ve sunucudaki dosyaları bilgisayarlarına indirebilirler.
* **Kullanıcı Takibi ve Loglama:** Sunucuya bağlanan ve ayrılan kullanıcılar zaman damgasıyla (timestamp) loglanır, çevrimiçi kullanıcı listesi tüm istemcilerde anlık olarak güncellenir.
* **Grafik Kullanıcı Arayüzü (GUI):** İstemci ve sunucu tarafı Java Swing kullanılarak geliştirilmiştir.

## 🛠️ Kullanılan Teknolojiler

* **Dil:** Java
* **Ağ & Soket Programlama:** `java.net.Socket`, `java.net.ServerSocket`
* **Eşzamanlılık:** `Thread`, `Runnable`
* **Dosya Yönetimi:** `FileInputStream`, `FileOutputStream`, `File`
* **Arayüz (GUI):** Java Swing, AWT

## ⚙️ Nasıl Çalıştırılır?

1. Projeyi bilgisayarınıza klonlayın.
2. Önce `SohbetSunucu.java` dosyasını derleyip çalıştırın. Sunucu varsayılan olarak `1234` portunu dinlemeye başlayacaktır. İşlem başarılıysa sunucu log panelinde `server_storage` klasörünün oluşturulduğunu ve bağlantı beklendiğini göreceksiniz.
3. Ardından `SohbetIstemci.java` dosyasını çalıştırın.
4. İstemci arayüzünde sunucu IP'sini (yerel testler için `localhost`), portunu (`1234`) ve benzersiz bir kullanıcı adı girerek "Bağlan" butonuna tıklayın.
5. Farklı kullanıcıları simüle etmek için birden fazla istemci penceresi başlatabilirsiniz.
