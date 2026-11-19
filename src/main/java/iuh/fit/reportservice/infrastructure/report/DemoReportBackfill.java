package iuh.fit.reportservice.infrastructure.report;

import iuh.fit.reportservice.application.port.report.PeriodicReportPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.TimeUnit;

/**
 * Báo cáo định kỳ cho các kỳ đã qua của dữ liệu mô phỏng (dev / demo): job đêm chỉ tạo kỳ vừa kết thúc, nên ở đây gọi
 * lại đúng logic đó ({@link PeriodicReportPort#generateDueReports}) cho từng thứ Hai từ đầu tháng 8, để chủ sân có đủ
 * báo cáo tuần / tháng / quý với số liệu thật từ venue-service. Báo cáo đã có thì bỏ qua.
 *
 * <p>venue-service có thể khởi động sau: thử mỗi giờ tới khi tạo được (hoặc thấy đã đủ) báo cáo.
 * Bật bằng {@code app.demo-data.simulation.enabled=true}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.demo-data.simulation", name = "enabled", havingValue = "true")
public class DemoReportBackfill {
    private static final LocalDate FROM = LocalDate.of(2026, 8, 3);
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private static final int MAX_ATTEMPTS = 24;

    private final PeriodicReportPort periodicReports;
    private int attempts;

    @Scheduled(initialDelay = 6, fixedDelay = 60, timeUnit = TimeUnit.MINUTES)
    public void backfillUntilDone() {
        if (attempts >= MAX_ATTEMPTS) return;
        attempts++;
        LocalDate today = LocalDate.now(ZONE);
        int created = 0;
        for (LocalDate monday = FROM.with(DayOfWeek.MONDAY); !monday.isAfter(today); monday = monday.plusWeeks(1)) {
            created += periodicReports.generateDueReports(monday);
        }
        // Tạo được là venue-service đã sẵn sàng và mọi kỳ thiếu đã đủ: dừng. Chưa tạo được (venue-service chưa lên, hoặc
        // báo cáo đã đủ từ lần khởi động trước) thì thử lại, tối đa một ngày.
        if (created > 0) attempts = MAX_ATTEMPTS;
        log.info("Báo cáo định kỳ mô phỏng: tạo thêm {} báo cáo cho các kỳ từ {}", created, FROM);
    }
}
