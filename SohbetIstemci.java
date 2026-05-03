import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

    public class SohbetIstemci extends JFrame {
 
    private JPanel panelGiris, panelSohbet;
    private JTextField txtIp, txtPort, txtKullaniciAdi;
    private JButton btnBaglan;

    private JTextArea txtSohbet;
    private JTextField txtMesaj;
    private JButton btnGonder, btnDosyaSec, btnDosyaIndir;
    private JList<String> listKullanicilar;
    private DefaultListModel<String> listModel;

    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;
    private String myUsername;

    public SohbetIstemci() {
        setTitle("TCP Sohbet İstemcisi");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        setLayout(new CardLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cikisYap();
            }
        });

        girisPaneliniHazirla();
        sohbetPaneliniHazirla();

        add(panelGiris, "GIRIS");
        add(panelSohbet, "SOHBET");

        setVisible(true);
    }

    private void girisPaneliniHazirla() {
        panelGiris = new JPanel(new GridLayout(4, 2, 10, 10));
        panelGiris.setBorder(BorderFactory.createEmptyBorder(100, 100, 100, 100));

        panelGiris.add(new JLabel("Sunucu IP:"));
        txtIp = new JTextField("localhost");
        panelGiris.add(txtIp);

        panelGiris.add(new JLabel("Port:"));
        txtPort = new JTextField("1234");
        panelGiris.add(txtPort);

        panelGiris.add(new JLabel("Kullanici Adi:"));
        txtKullaniciAdi = new JTextField();
        panelGiris.add(txtKullaniciAdi);

        btnBaglan = new JButton("Bağlan");
        panelGiris.add(new JLabel("")); 
        panelGiris.add(btnBaglan);

        btnBaglan.addActionListener(e -> baglan());
    }

    private void sohbetPaneliniHazirla() {
        panelSohbet = new JPanel(new BorderLayout());

        txtSohbet = new JTextArea();
        txtSohbet.setEditable(false);
        panelSohbet.add(new JScrollPane(txtSohbet), BorderLayout.CENTER);

        listModel = new DefaultListModel<>();
        listKullanicilar = new JList<>(listModel);
        JScrollPane scrollListe = new JScrollPane(listKullanicilar);
        scrollListe.setPreferredSize(new Dimension(150, 0));
        scrollListe.setBorder(BorderFactory.createTitledBorder("Çevrimiçi"));
        panelSohbet.add(scrollListe, BorderLayout.EAST);

        JPanel altPanel = new JPanel(new BorderLayout());
        txtMesaj = new JTextField();
        btnGonder = new JButton("Gönder");
        btnDosyaSec = new JButton("Dosya Gönder");
        btnDosyaIndir = new JButton("Seçili Dosyayi İndir");

        JPanel butonPaneli = new JPanel();
        butonPaneli.add(btnGonder);
        butonPaneli.add(btnDosyaSec);
        butonPaneli.add(btnDosyaIndir);

        altPanel.add(txtMesaj, BorderLayout.CENTER);
        altPanel.add(butonPaneli, BorderLayout.EAST);
        panelSohbet.add(altPanel, BorderLayout.SOUTH);

        btnGonder.addActionListener(e -> mesajGonder());
        txtMesaj.addActionListener(e -> mesajGonder()); 
        btnDosyaSec.addActionListener(e -> dosyaGonder());
        btnDosyaIndir.addActionListener(e -> dosyaIndir());
    }

    private void baglan() {
        try {
            String ip = txtIp.getText();
            int port = Integer.parseInt(txtPort.getText());
            myUsername = txtKullaniciAdi.getText().trim();

            if (myUsername.isEmpty() || myUsername.contains("|")) {
                JOptionPane.showMessageDialog(this, "Geçerli bir kullanici adi girin ('|' karakteri içeremez).");
                return;
            }
            socket = new Socket(ip, port);
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());

            out.writeUTF("CONN|" + myUsername);
            out.flush();

            ((CardLayout) getContentPane().getLayout()).show(getContentPane(), "SOHBET");
            setTitle("Sohbet - " + myUsername);

            new Thread(new SunucuDinleyici()).start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Bağlanti hatası: " + ex.getMessage());
        }
    }

    private void mesajGonder() {
        String mesaj = txtMesaj.getText().trim();
        if (!mesaj.isEmpty()) {
            try {
              
                if (mesaj.startsWith("@")) {
                    int boslukIndex = mesaj.indexOf(" ");
                    if (boslukIndex != -1) {
                        String hedefKullanici = mesaj.substring(1, boslukIndex);
                        String asilMesaj = mesaj.substring(boslukIndex + 1);
                        out.writeUTF("PRIV|" + hedefKullanici + "|" + asilMesaj);
                    } else {
                        ekranaYaz("Sistem: Özel mesaj formati hatali. Kullanim: @kullaniciAdi mesaj");
                        return;
                    }
                } else {
                    out.writeUTF("MSG|" + mesaj);
                }
                out.flush();
                txtMesaj.setText(""); 
            } catch (IOException ex) {
                ekranaYaz("Hata: Mesaj gönderilemedi.");
            }
        }
    }

    private void dosyaGonder() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File dosya = fileChooser.getSelectedFile();
            try {

                out.writeUTF("FILE_UP|" + dosya.getName() + "|" + dosya.length());
                out.flush();

                FileInputStream fis = new FileInputStream(dosya);
                byte[] buffer = new byte[4096];
                int okunan;
                while ((okunan = fis.read(buffer)) > 0) {
                    out.write(buffer, 0, okunan);
                }
                fis.close();
                out.flush();
                ekranaYaz("Sistem: Dosya gönderildi -> " + dosya.getName());
            } catch (IOException ex) {
                ekranaYaz("Hata: Dosya yüklenemedi.");
            }
        }
    }
    private void dosyaIndir() {
        String dosyaAdi = JOptionPane.showInputDialog(this, "İndirmek istediğiniz dosyanın tam adını girin:");
        if (dosyaAdi != null && !dosyaAdi.trim().isEmpty()) {
            try {
                out.writeUTF("FILE_DOWN|" + dosyaAdi.trim());
                out.flush();
            } catch (IOException ex) {
                ekranaYaz("Hata: İndirme isteği gönderilemedi.");
            }
        }
    }
    private void ekranaYaz(String mesaj) {
        String zaman = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        SwingUtilities.invokeLater(() -> txtSohbet.append("[" + zaman + "] " + mesaj + "\n"));
    }

    private void cikisYap() {
        try {
            if (out != null) {
                out.writeUTF("QUIT|");
                out.flush();
            }
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ex) {}
        System.exit(0);
    }

    class SunucuDinleyici implements Runnable {
        @Override
        public void run() {
            try {
                while (true) {
                    String paket = in.readUTF(); 
                    String[] parcalar = paket.split("\\|");
                    String komut = parcalar[0];

                    if (komut.equals("MSG")) {
                        String gonderen = parcalar[1];
                        String metin = parcalar[2];
                        ekranaYaz(gonderen + ": " + metin);
                        
                    } else if (komut.equals("LIST")) {

                        SwingUtilities.invokeLater(() -> {
                            listModel.clear();
                            if (parcalar.length > 1) {
                                String[] isimler = parcalar[1].split(",");
                                for (String isim : isimler) {
                                    if (!isim.isEmpty()) listModel.addElement(isim);
                                }
                            }
                        });
                        
                    } else if (komut.equals("FILE_AVAIL")) {
          
                        String gonderen = parcalar[1];
                        String dosyaAdi = parcalar[2];
                        ekranaYaz("\n*** DOSYA PAYLAŞILDI ***");
                        ekranaYaz(gonderen + " bir dosya paylaşti: " + dosyaAdi);
                        ekranaYaz("(İndirmek için 'Dosyayi İndir' butonuna basın ve adını yazın)\n");
                        
                    } else if (komut.equals("FILE_DOWN_START")) {
                      
                        String dosyaAdi = parcalar[1];
                        long boyut = Long.parseLong(parcalar[2]);
                        
                        JFileChooser chooser = new JFileChooser();
                        chooser.setSelectedFile(new File(dosyaAdi));
                        if (chooser.showSaveDialog(SohbetIstemci.this) == JFileChooser.APPROVE_OPTION) {
                            File hedef = chooser.getSelectedFile();
                            FileOutputStream fos = new FileOutputStream(hedef);
                            byte[] buffer = new byte[4096];
                            int okunan;
                            long kalan = boyut;
                            
                            while (kalan > 0 && (okunan = in.read(buffer, 0, (int) Math.min(buffer.length, kalan))) > 0) {
                                fos.write(buffer, 0, okunan);
                                kalan -= okunan;
                            }
                            fos.close();
                            ekranaYaz("Sistem: Dosya başarıyla indirildi (" + dosyaAdi + ")");
                        } else {
                            in.skipBytes((int) boyut); 
                        }
                    }
                }
            } catch (IOException e) {
                ekranaYaz("Sistem: Sunucu bağlantısı koptu.");
            }
        }
    }
    public static void main(String[] args) {
        new SohbetIstemci();
    }
}