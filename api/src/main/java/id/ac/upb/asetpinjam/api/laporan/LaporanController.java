package id.ac.upb.asetpinjam.api.laporan;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;

/** Minggu 13: laporan memakai stream dan metode generik. */
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository repository;

    public LaporanController(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Menghitung jumlah aset per jenis memakai Java Stream (Collectors.groupingBy dan counting).
     */
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return hitungPerKelompok(repository.semua(), aset -> aset.getJenis().name());
    }

    /**
     * Metode generik yang mengelompokkan dan menghitung jumlah elemen bertipe T berdasarkan kunci.
     * Dapat dipakai ulang untuk rekapitulasi entitas lain selain Aset.
     */
    public static <T> Map<String, Long> hitungPerKelompok(List<T> data, Function<T, String> penentuKunci) {
        if (data == null || penentuKunci == null) {
            throw new IllegalArgumentException("Data dan penentu kunci tidak boleh null");
        }
        return data.stream()
                .collect(Collectors.groupingBy(penentuKunci, Collectors.counting()));
    }
}
