package ruangtugas;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import ruangtugas.util.AppLogger;

@Service
public class JasperReportService {

    private static final String REPORT_TEMPLATE_PATH = "reports/laporan_tugas.jrxml";

    private final TugasService tugasService;
    private volatile JasperReport compiledReport;

    // Constructor Injection melalui Spring
    public JasperReportService(TugasService tugasService) {
        this.tugasService = tugasService;
    }

    // Membuat laporan tugas dalam format PDF
    public byte[] generateLaporanTugas() {
        try {
            List<Tugas> daftarTugas = tugasService.ambilSemuaTugas();
            JasperReport jasperReport = getCompiledReport();

            JRBeanCollectionDataSource dataSource =
                new JRBeanCollectionDataSource(daftarTugas);

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("judulLaporan", "LAPORAN DAFTAR TUGAS RUANGTUGAS");
            parameters.put("totalTugas", daftarTugas.size());

            JasperPrint jasperPrint = JasperFillManager.fillReport(
                jasperReport,
                parameters,
                dataSource
            );

            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (JRException | IOException ex) {
            AppLogger.error("Gagal memproses template atau mengekspor laporan PDF.", ex);
            throw new IllegalStateException("Gagal membuat laporan PDF.", ex);
        } catch (RuntimeException ex) {
            AppLogger.error("Gagal mengambil data atau menyusun laporan tugas.", ex);
            throw ex;
        }
    }

    private JasperReport getCompiledReport() throws IOException, JRException {
        JasperReport report = compiledReport;
        if (report != null) {
            return report;
        }

        synchronized (this) {
            if (compiledReport == null) {
                ClassPathResource resource = new ClassPathResource(REPORT_TEMPLATE_PATH);
                if (!resource.exists()) {
                    throw new IOException("Template laporan tidak ditemukan: " + REPORT_TEMPLATE_PATH);
                }
                try (InputStream template = resource.getInputStream()) {
                    compiledReport = JasperCompileManager.compileReport(template);
                    AppLogger.info("Template laporan JasperReports berhasil dikompilasi dan di-cache.");
                }
            }
            return compiledReport;
        }
    }
}
