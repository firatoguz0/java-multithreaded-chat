import java.awt.*;
import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import javax.swing.*;

public class SohbetSunucu extends JFrame {
    
    private JTextArea logAlani;
    private ServerSocket serverSocket;
    
    private HashMap<String, ClientHandler> bagliKullanicilar = new HashMap<>();
    
    private final int PORT = 1234;
    private final File dosyaKlasoru = new File("server_storage");

    public SohbetSunucu() {
        setTitle("Sohbet Sunucusu Log Paneli");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        logAlani = new JTextArea();
        logAlani.setEditable(false);
        logAlani.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(logAlani), BorderLayout.CENTER);
        setVisible(true);

        if (!dosyaKlasoru.exists()) {
            dosyaKlasoru.mkdirs();
            logEkle("Sistem: 'server_storage' klasörü oluşturuldu.");
        }
        
        baslat();
    }

    private void baslat() {
        try {
            serverSocket = new ServerSocket(PORT);
            logEkle("Sunucu " + PORT + " portunda başlatildi. Bağlanti bekleniyor...");

            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(socket).start();
            }
        } catch (IOException e) {
            logEkle("Sunucu Hatasi: " + e.getMessage());
        }
    }

    public void logEkle(String mesaj) {
        String zaman = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        logAlani.append("[" + zaman + "] " + mesaj + "\n");
    }

    public void herkeseYayinla(String mesaj) {
        for (ClientHandler handler : bagliKullanicilar.values()) {
            handler.komutGonder(mesaj);
        }
    }

    public void listeyiGuncelle() {
        StringBuilder sb = new StringBuilder("LIST|");
        for (String isim : bagliKullanicilar.keySet()) {
            sb.append(isim).append(",");
        }
        herkeseYayinla(sb.toString());
    }

    class ClientHandler extends Thread {
        private Socket socket;
        private DataInputStream in;
        private DataOutputStream out;
        private String kullaniciAdi;

        public ClientHandler(Socket s) {
            this.socket = s;
        }

        public void komutGonder(String komut) {
            try {
                out.writeUTF(komut);
                out.flush();
            } catch (IOException e) {
                System.out.println("Komut gönderme hatasi: " + e.getMessage());
            }
        }

        @Override
        public void run() {
            try {
                in = new DataInputStream(socket.getInputStream());
                out = new DataOutputStream(socket.getOutputStream());

                while (true) {
                    String paket = in.readUTF(); 
                    String[] parcalar = paket.split("\\|");
                    String komut = parcalar[0];

                    switch (komut) {
                        case "CONN": 
                            kullaniciAdi = parcalar[1];
                            bagliKullanicilar.put(kullaniciAdi, this);
                            logEkle(kullaniciAdi + " sisteme bağlandi. (IP: " + socket.getInetAddress() + ")");
                            listeyiGuncelle();
                            herkeseYayinla("MSG|Sistem|" + kullaniciAdi + " sohbete katildi.");
                            break;

                    case "MSG": 
                        herkeseYayinla("MSG|" + kullaniciAdi + "|" + parcalar[1]);
                        break;

                    case "PRIV": 
                        String hedef = parcalar[1];
                        String ozelMesaj = parcalar[2];
    
                        if (bagliKullanicilar.containsKey(hedef)) {
                        //logEkle("Bilgi: " + kullaniciAdi + " kullanici " + hedef + " kullaniciya özel mesaj iletti.");
        
                       bagliKullanicilar.get(hedef).komutGonder("MSG|[Özel] " + kullaniciAdi + "|" + ozelMesaj);
                       this.komutGonder("MSG|[Özel] " + kullaniciAdi + " -> " + hedef + "|" + ozelMesaj);
                    
                    } else {
                      this.komutGonder("MSG|Sistem|Hata: " + hedef + " adlı kullanıcı bulunamadı.");
                      }
                          break;

                        case "FILE_UP": 
                            String dosyaAdi = parcalar[1];
                            long boyut = Long.parseLong(parcalar[2]);
                            logEkle(kullaniciAdi + " dosya gönderiyor: " + dosyaAdi + " (" + boyut + " byte)");
                            
                            File yeniDosya = new File(dosyaKlasoru, dosyaAdi);
                            FileOutputStream fos = new FileOutputStream(yeniDosya);
                            byte[] buffer = new byte[4096]; 
                            int okunan;
                            long kalanByte = boyut;
                            
                            while (kalanByte > 0 && (okunan = in.read(buffer, 0, (int) Math.min(buffer.length, kalanByte))) > 0) {
                                fos.write(buffer, 0, okunan);
                                kalanByte -= okunan;
                            }
                            fos.close();
                            logEkle("Dosya kaydedildi: " + dosyaAdi);
                            
                            herkeseYayinla("FILE_AVAIL|" + kullaniciAdi + "|" + dosyaAdi);
                            break;

                        case "FILE_DOWN": 
                            String istenenDosya = parcalar[1];
                            File d = new File(dosyaKlasoru, istenenDosya);
                            
                            if (d.exists()) { 
                                logEkle(kullaniciAdi + " dosya indiriyor: " + istenenDosya);
                                out.writeUTF("FILE_DOWN_START|" + istenenDosya + "|" + d.length());
                                out.flush();
                                
                                FileInputStream fis = new FileInputStream(d);
                                byte[] sendBuffer = new byte[4096];
                                int sendOkunan;
                                while ((sendOkunan = fis.read(sendBuffer)) > 0) {
                                    out.write(sendBuffer, 0, sendOkunan);
                                }
                                fis.close();
                                out.flush();
                            } else {
                                this.komutGonder("MSG|Sistem|Hata: Dosya sunucuda bulunamadı.");
                            }
                            break;

                        case "QUIT": 
                            throw new IOException("Kullanıci çıkiş yaptı.");
                    }
                }
            } catch (IOException e) {
                if (kullaniciAdi != null) {
                    bagliKullanicilar.remove(kullaniciAdi); 
                    logEkle(kullaniciAdi + " ayrildi.");
                    listeyiGuncelle(); 
                    herkeseYayinla("MSG|Sistem|" + kullaniciAdi + " ayrildi.");
                }
            } finally {
                try { socket.close(); } catch (IOException ex) {}
            }
        }
    }
    public static void main(String[] args) {
        new SohbetSunucu();
    }
}