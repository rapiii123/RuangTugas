package ruangtugas;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class JasperReportService {

    private final TugasService tugasService;

    // Constructor Injection melalui Spring
    public JasperReportService(TugasService tugasService) {
        this.tugasService = tugasService;
    }

    // Membuat laporan tugas dalam format PDF
    public byte[] generateLaporanTugas() {

        try {
            // Mengambil data tugas dari database
            List<Tugas> daftarTugas =
                tugasService.ambilSemuaTugas();

            // Membaca template laporan JRXML
            ClassPathResource resource =
                new ClassPathResource(
                    "reports/laporan_tugas.jrxml"
                );

            InputStream template =
                resource.getInputStream();

            // Mengompilasi template JRXML
            JasperReport jasperReport =
                JasperCompileManager.compileReport(template);

            template.close();

            // Mengubah daftar tugas menjadi data source JasperReports
            JRBeanCollectionDataSource dataSource =
                new JRBeanCollectionDataSource(daftarTugas);

            // Menyiapkan parameter laporan
            Map<String, Object> parameters =
                new HashMap<>();

            parameters.put(
                "judulLaporan",
                "LAPORAN DAFTAR TUGAS RUANGTUGAS"
            );

            parameters.put(
                "totalTugas",
                daftarTugas.size()
            );

            // Mengisi template dengan data
            JasperPrint jasperPrint =
                JasperFillManager.fillReport(
                    jasperReport,
                    parameters,
                    dataSource
                );

            // Mengekspor hasil laporan menjadi PDF
            return JasperExportManager.exportReportToPdf(
                jasperPrint
            );

        } catch (Exception ex) {
            throw new RuntimeException(
                "Gagal membuat laporan tugas: "
                + ex.getMessage(),
                ex
            );
        }
    }
}