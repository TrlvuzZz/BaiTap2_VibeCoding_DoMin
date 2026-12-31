# BÀI TẬP VỀ NHÀ SỐ 2 — PHÁT TRIỂN ỨNG DỤNG TRÊN THIẾT BỊ DI ĐỘNG

- **Họ và tên:** Trần Lâm Vũ
- **Mã sinh viên:** `K235510205299`
- **Lớp:** `K59KTP.K01` (Nhóm học phần `59KMT`)
- **Trường:** Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (`TEE0419`)
- **Ứng dụng:** **Dò Mìn** (Minesweeper) — game giải trí chạy hoàn toàn offline
- **Nhật ký thực hiện:** xem [nhatky.md](nhatky.md)

Game Dò Mìn cổ điển trên Android: mở ô tránh mìn, dùng con số gợi ý để suy luận vị trí mìn, cắm cờ đánh dấu ô nghi ngờ. Ba mức độ cố định, chế độ Tùy chỉnh kích thước bảng, hiệu ứng nổ theo trình tự, nhạc nền tự tạo bằng code và kỷ lục thời gian cho từng mức. Không cần mạng, không cần đăng nhập.

---

## 1. Giới thiệu ứng dụng Dò Mìn

- Giao diện tiếng Việt, chơi bằng cảm ứng, chế độ sáng/tối
- Mỗi con số một màu, bảng lớn cuộn được
- Hoạt động hoàn toàn ngoại tuyến, không tài khoản, không server, không API key

## 2. Mục tiêu xây dựng

1. Tạo game Android chạy thực tế bằng Kotlin + Jetpack Compose + Material 3.
2. Tách logic game khỏi giao diện để dễ kiểm tra và sửa lỗi.
3. Lưu kỷ lục thời gian tốt nhất cho từng mức độ, tắt mở lại app không mất.
4. Thực hành quy trình vibe coding: tinh chỉnh prompt với AI, sinh mã nguồn bằng Google AI Studio, đưa lên GitHub, clone về Android Studio build APK và chạy thử.

## 3. Danh sách chức năng

- **Ba mức độ cố định:** Dễ 9x9 có 10 mìn, Trung bình 12x12 có 24 mìn, Khó 16x16 có 40 mìn.
- **Mở ô:** chạm để mở ô; ô đầu tiên được mở không bao giờ có mìn; mở ô số 0 thì tự mở lan các ô xung quanh; số trên ô là số mìn ở 8 ô kề.
- **Cắm cờ:** nhấn giữ để cắm/gỡ cờ; nút **Cắm cờ** bật/tắt để đặt liên tiếp nhiều cờ bằng cách chạm, chạm lại ô đã có cờ để gỡ, khi đang bật thì không mở ô nào; ô đang có cờ không thể mở nhầm. Cờ đỏ vẽ bằng Compose, có hiệu ứng ghim xuống ô, khi thua đánh dấu cờ cắm sai.
- **Thông tin ván đấu:** số mìn còn lại, đồng hồ đếm giây, nút chơi lại.
- **Thắng:** mở hết ô an toàn thì hiện bảng kết quả ở phía dưới màn hình gồm icon cúp, chữ **WIN**, thời gian chơi và nút Chơi lại.
- **Thua:** mở trúng mìn thì khóa bảng, dừng đồng hồ, quả mìn vừa bấm nổ trước, chờ 2 giây rồi các quả mìn còn lại mới nổ, sau đó hiện bảng kết quả gồm icon mặt thất vọng, chữ **LOSS**, thời gian chơi và nút Chơi lại. Bấm Chơi lại giữa lúc đang nổ thì hủy hiệu ứng, không ảnh hưởng ván mới.
- **Chế độ Tùy chỉnh:** chọn số hàng (9–30), số cột (9–30), tổng số ô tối đa 480 (ví dụ 16x30), số mìn từ 1 đến 35% tổng số ô; nhập sai thì báo lỗi. Nút **Ngẫu nhiên** tự chọn hàng, cột, mìn trong giới hạn trên. Vị trí mìn luôn ngẫu nhiên mỗi ván.
- **Nhạc nền:** nhạc nhẹ lặp lại tự tạo bằng code (AudioTrack), không tải file từ mạng; có nút bật/tắt, dừng nhạc khi thoát ra ngoài app.
- **Kỷ lục:** thời gian tốt nhất của ba mức cố định, không lưu cho chế độ Tùy chỉnh.
- **Giao diện:** tiếng Việt, sáng/tối, mỗi con số một màu, bảng lớn cuộn được.

## 4. Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Kotlin |
| Giao diện | Jetpack Compose + Material 3 |
| Kiến trúc | Tách logic game khỏi giao diện (UI) |
| Âm thanh | `AudioTrack` tự tạo nhạc nền bằng code |
| Lưu trữ | Lưu kỷ lục trên máy (không cần mạng) |
| Build | Android Studio, Gradle Wrapper (`gradlew`) |
| Sinh mã nguồn | Google AI Studio từ prompt đã tinh chỉnh với AI |

Phiên bản SDK, Gradle và thư viện cụ thể xem trong `app/build.gradle.kts` và `gradle/libs.versions.toml` của mã nguồn được sinh.

## 5. Cấu trúc thư mục

```
DoMin/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── res/
│       └── java/            (mã nguồn Kotlin: logic game + giao diện Compose)
├── gradle/
│   └── wrapper/
├── images/                  (ảnh chụp quá trình làm và chạy thử)
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── README.md
└── nhatky.md
```

Tên thư mục gốc và package theo mã nguồn Google AI Studio sinh ra.

## 6. Cách chơi

1. Chọn mức độ Dễ / Trung bình / Khó, hoặc vào Tùy chỉnh để tự đặt hàng, cột, số mìn.
2. Chạm vào một ô để mở. Ô đầu tiên luôn an toàn.
3. Số trên ô cho biết có bao nhiêu quả mìn ở 8 ô xung quanh.
4. Nhấn giữ để cắm cờ vào ô nghi có mìn, hoặc bật nút **Cắm cờ** rồi chạm liên tiếp để đặt nhiều cờ, chạm lại để gỡ.
5. Mở hết ô an toàn để thắng. Mở trúng mìn là thua.
6. Bấm Chơi lại để bắt đầu ván mới, vị trí mìn được xáo lại ngẫu nhiên.

## 7. Hướng dẫn cài đặt Android Studio

1. Tải và cài **Android Studio** bản ổn định tại https://developer.android.com/studio
2. Mở lần đầu, hoàn tất trình cài đặt để tải Android SDK và Build-Tools.
3. Kiểm tra JDK trong `Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK`, chọn JDK đi kèm Android Studio (17 hoặc 21).

## 8. Hướng dẫn mở dự án

1. Clone repo về máy: `git clone <link-repo>`
2. Mở Android Studio, chọn **File > Open...**, trỏ tới thư mục dự án, nhấn **OK**.

## 9. Hướng dẫn đồng bộ Gradle

1. Sau khi mở dự án, Android Studio tự chạy **Gradle Sync**.
2. Nếu chưa tự chạy, bấm biểu tượng **Sync Project with Gradle Files** hoặc vào **File > Sync Project with Gradle Files**.
3. Đợi tải thư viện xong, không còn lỗi đỏ.

## 10. Hướng dẫn chạy ứng dụng

### Trên giả lập LDPlayer

1. Build APK theo mục 11.
2. Mở LDPlayer, kéo thả file APK vào cửa sổ giả lập để cài.
3. Mở app **Dò Mìn** và chơi thử.

### Trên điện thoại Android thật

1. Vào **Cài đặt > Giới thiệu điện thoại**, chạm 7 lần vào **Số bản dựng** để bật **Tùy chọn nhà phát triển**.
2. Vào **Tùy chọn nhà phát triển**, bật **Gỡ lỗi USB**.
3. Cắm cáp USB nối điện thoại với máy tính, bấm **Cho phép** trên hộp thoại gỡ lỗi.
4. Chọn tên điện thoại trên thanh công cụ Android Studio và bấm **Run**.

## 11. Hướng dẫn build APK Debug

### Cách 1: bằng giao diện Android Studio

1. Mở dự án, chờ Gradle Sync hoàn tất.
2. Chọn **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. Đợi build xong, bấm **locate** trong thông báo để mở thư mục chứa APK.

### Cách 2: bằng Terminal (Gradle Wrapper)

- Windows (PowerShell / CMD): `.\gradlew.bat assembleDebug`
- macOS / Linux: `./gradlew assembleDebug`

## 12. Vị trí file APK sau khi build

```
app/build/outputs/apk/debug/app-debug.apk
```

## 13. Xử lý lỗi thường gặp

- **Gradle Sync lỗi phiên bản Java:** vào `Settings > Build Tools > Gradle`, chọn JDK 17 hoặc 21 đi kèm Android Studio, sync lại.
- **Thiếu `sdk.dir` (`SDK location not found`):** mở dự án bằng Android Studio để máy tự tạo `local.properties`, hoặc tạo file `local.properties` ở thư mục gốc với dòng `sdk.dir=<đường dẫn Android SDK trên máy>`. File này không đẩy lên GitHub.
- **Build lỗi thư viện:** kiểm tra mạng, bấm **Sync Project with Gradle Files** để tải lại, rồi build lại.
- **Cài APK bị chặn:** cho phép cài ứng dụng từ nguồn này trong cài đặt điện thoại khi được hỏi.

## 14. Nhật ký thực hiện

Toàn bộ quá trình làm bài (ý tưởng, xây dựng prompt, sinh mã nguồn bằng Google AI Studio, đưa lên GitHub, build và chạy thử kèm ảnh chụp) nằm ở [nhatky.md](nhatky.md).
