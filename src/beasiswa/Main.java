package beasiswa;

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
            MainFrame frame = new MainFrame(service);
            frame.setVisible(true);
            frame.muatAwal();
        });
    }
}
