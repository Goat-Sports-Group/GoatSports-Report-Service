# GoatSports Report Service

Tạo báo cáo và xuất file (PDF, Excel) bằng JasperReports cho chủ sân và quản trị viên.

## Chức năng chính

- **Báo cáo**: doanh thu, đặt sân, tài chính, người dùng; dữ liệu lấy từ service sở hữu qua Feign
  (report-service không đọc thẳng DB của service khác).
- **Xuất file có bước xem trước**: người dùng xem bản preview, sau đó tạo yêu cầu xuất; `ReportExportWorker` dựng file
  ở nền và báo khi xong. Mọi chức năng xuất file của hệ thống đều đi qua service này.
- **Báo cáo định kỳ** (`PeriodicReportAdapter`).

## API chính

| Đường dẫn | Mô tả |
|---|---|
| `/api/v1/reports` | Xem dữ liệu báo cáo, bản xem trước |
| `/api/v1/reports/exports` | Tạo, theo dõi, tải file xuất |

## Cấu trúc

```
src/main/java/iuh/fit/reportservice/
├── application/     # DTO, enum, port
├── infrastructure/  # JPA, Jasper, Feign, worker
└── presentation/    # REST controller
src/main/resources/  # mẫu báo cáo Jasper
shared-kernel/       # @AuditLog, Feign interceptor dùng chung
```

## Tích hợp

- **PostgreSQL** (Liquibase) lưu yêu cầu xuất và trạng thái.
- **Feign**: auth (tóm tắt người dùng), venue, payment, notification.
- **Kafka phát**: `user-log`.

## Chạy và kiểm thử

```bash
mvn -f shared-kernel/pom.xml clean install -DskipTests
mvn spring-boot:run -Dspring-boot.run.profiles=dev     # cần application-dev.properties (bị .gitignore)
mvn test
```

## CI/CD

`.gitlab-ci.yml`: test → `jib:build` lên Docker Hub → gọi Jenkins job `GoatSports-CD`.
