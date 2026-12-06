package beasiswa;

import beasiswa.ai.PenarikGemini;
import beasiswa.repository.FileBeasiswaRepository;
import beasiswa.service.BeasiswaService;
import beasiswa.ui.MainFrame;

import javax.swing.*;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // tetap jalan dengan tampilan default Swing
            }
            // ganti baris ini dengan RemoteBeasiswaRepository saat server sudah ada
            BeasiswaService service = new BeasiswaService(new FileBeasiswaRepository(Paths.get("data", "beasiswa.json")));
            // kunci API dan model dibaca dari file .env di folder tempat aplikasi dijalankan
            MainFrame frame = new MainFrame(service, PenarikGemini.dariEnv(Paths.get(".env")));
            frame.setVisible(true);
            frame.muatAwal();
        });
    }
}
