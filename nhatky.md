# Nhật ký thực hiện: game Dò Mìn

- Họ tên: Trần Lâm Vũ
- MSSV: K235510205299
- Lớp: K59KTP.K01 (nhóm học phần 59KMT)
- Học phần: Phát triển ứng dụng trên thiết bị di động (TEE0419)

## 1. Ý tưởng và yêu cầu

Đề tài được chọn từ nhiều phương án gợi ý (quản lý chi tiêu, lật thẻ, Pomodoro...). Game Dò Mìn phù hợp vì luật rõ ràng, chạy offline và có nhiều tình huống logic để kiểm thử.

Yêu cầu của dự án: chơi bằng cảm ứng, có nhiều mức độ, không cần mạng, giao diện tiếng Việt.

## 2. Xây dựng prompt với Claude

Prompt nền do Claude soạn, sau đó được bổ sung theo yêu cầu của tác giả qua từng lượt:

| Lượt | Yêu cầu đặt ra | Đưa vào prompt |
|---|---|---|
| 1 | Làm game dò mìn | Luật cơ bản, ba mức độ, đồng hồ, kỷ lục |
| 2 | Tự chỉnh, random ma trận và số mìn, cờ, nhạc nền | Chế độ Tùy chỉnh, nút Ngẫu nhiên, hiệu ứng cờ, nhạc |
| 3 | Bảng tối thiểu 9x9, tối đa 480 ô | Giới hạn và báo lỗi khi nhập sai |
| 4 | Bom bấm trúng nổ trước, 2 giây sau nổ các bom còn lại | Hiệu ứng nổ, bảng WIN/LOSS kèm thời gian và icon |
| 5 | Nút cắm cờ đặt liên tiếp, xóa được cờ | Chế độ Cắm cờ bật/tắt |

Sau khi rà soát danh sách tính năng của một game dò mìn đầy đủ, dự án loại bỏ những phần cần server hoặc quá phức tạp (đấu 1v1, bảng xếp hạng online, chế độ không đoán mò) để kịp tiến độ.

![Trao đổi với AI](images/01-y-tuong-prompt.png)

Prompt cuối cùng:

```text
Tạo game Android native bằng Kotlin và Jetpack Compose (Material 3), tên "Dò Mìn", mở và build được bằng Android Studio. Chạy hoàn toàn offline, không đăng nhập, không server, không dùng API key hay Gemini API.

Luật và chức năng:
1. Ba mức: Dễ 9x9 có 10 mìn, Trung bình 12x12 có 24 mìn, Khó 16x16 có 40 mìn.
2. Bình thường chạm để mở ô, nhấn giữ để cắm hoặc gỡ cờ. Có nút "Cắm cờ" bật/tắt: khi đang bật (nút đổi màu rõ ràng), mỗi lần chạm một ô chưa mở sẽ cắm cờ, chạm lại ô đã có cờ sẽ gỡ cờ, có thể đặt liên tiếp nhiều cờ và không mở ô nào. Bấm lại nút để tắt và giải tiếp. Ô đang có cờ không thể mở nhầm.
3. Ô đầu tiên được mở không bao giờ có mìn. Mở ô số 0 thì tự mở lan các ô xung quanh.
4. Hiện số mìn còn lại, đồng hồ đếm giây, nút chơi lại.
5. Thắng khi mở hết ô an toàn. Thua khi mở trúng mìn, khi đó mìn nổ theo trình tự ở mục 12.
6. Lưu thời gian tốt nhất của từng mức, tắt mở lại app không mất.

Chức năng bổ sung:
7. Chế độ Tùy chỉnh: người chơi chọn số hàng (9-30), số cột (9-30), tổng số ô tối đa 480 (ví dụ 16x30), số mìn (từ 1 đến 35% tổng số ô). Kiểm tra giá trị không hợp lệ và báo lỗi.
8. Nút "Ngẫu nhiên": tự chọn số hàng, cột, mìn trong giới hạn trên, không vượt quá 480 ô. Vị trí mìn luôn ngẫu nhiên mỗi ván.
9. Lá cờ đỏ vẽ bằng Compose, có hiệu ứng ghim xuống ô. Khi thua, đánh dấu cờ cắm sai.
10. Nhạc nền nhẹ lặp lại, tự tạo bằng code (AudioTrack), không tải file từ mạng. Có nút bật/tắt, dừng nhạc khi thoát ra ngoài app.
11. Kỷ lục chỉ lưu cho ba mức cố định, không lưu cho chế độ Tùy chỉnh.
12. Khi mở trúng mìn: khóa bảng, dừng đồng hồ, quả mìn vừa bấm nổ trước (hiệu ứng nổ). Chờ 2 giây rồi các quả mìn còn lại mới nổ.
13. Sau khi nổ xong, hiện bảng kết quả ở phía dưới màn hình: icon mặt thất vọng, chữ "LOSS", thời gian chơi, nút Chơi lại.
14. Khi thắng: dừng đồng hồ, hiện bảng kết quả ở phía dưới: icon cúp, chữ "WIN", thời gian chơi, nút Chơi lại.
15. Bấm Chơi lại giữa lúc đang nổ thì hủy hiệu ứng, không để ảnh hưởng ván mới.

Giao diện tiếng Việt, có chế độ sáng/tối, mỗi con số một màu, bảng lớn cuộn được.
Tách logic game khỏi giao diện.
Kèm README.md giới thiệu dự án. Tác giả: Trần Lâm Vũ, MSSV K235510205299, lớp K59KTP.K01.
```

## 3. Sinh mã nguồn bằng Google AI Studio

- Thời gian thực hiện: 31/12/2026
- Kết quả: sinh được toàn bộ mã nguồn Kotlin/Jetpack Compose, tải về máy để build bằng Android Studio.

![AI Studio sinh code](images/02-aistudio-sinh-code.png)

## 4. Đưa mã nguồn lên GitHub

- Repo Public chứa mã nguồn và README.md.
- Link repo: https://github.com/TrlvuzZz/BaiTap2_VibeCoding_DoMin

![Repo trên GitHub](images/03-push-github.png)

## 5. Clone và build bằng Android Studio

- Mở thư mục mã nguồn trong Android Studio, chờ Gradle Sync rồi build APK debug.
- Lỗi gặp khi sync/build: thiếu `settings.gradle.kts` và Gradle Wrapper trên repo; Android Studio mở nhầm thư mục `app` làm project gốc do `.idea/gradle.xml` liên kết sai; Gradle 8.7 không tương thích Java 25/26 đang chọn trên máy; sai tọa độ thư viện Compose BOM trong `app/build.gradle.kts`. Cách xử lý chi tiết ở mục 7. Sau khi sửa, build thành công (BUILD SUCCESSFUL), tạo được `app-debug.apk`.

![Build APK](images/04-android-studio-build.png)

## 6. Chạy thử

- Thiết bị: LDPlayer

| Trường hợp | Mong đợi | Kết quả |
|---|---|---|
| Bấm ô đầu tiên | Không trúng mìn | Đạt |
| Bấm ô trống | Tự mở lan | Đạt |
| Bật Cắm cờ, chạm nhiều ô, chạm lại | Đặt và xóa cờ, không mở ô | Đạt |
| Trúng mìn | Nổ ô đó, 2 giây sau nổ còn lại, LOSS | Đạt |
| Mở hết ô an toàn | Cúp, WIN, thời gian | Đạt |
| Nhập 30x30 | Báo lỗi quá 480 ô | Đạt |
| Tắt mở lại app | Còn kỷ lục | Chưa kiểm tra |

![App đang chạy](images/05-app-chay-tren-dien-thoai.png)

**Báo lỗi khi quá 480 ô**

![Báo lỗi khi quá 480 ô](images/05a-bao-loi.png)

**Chế độ cắm cờ**

![Chế độ cắm cờ](images/05b-cam-co.png)

**Bảng LOSS**

![Bảng LOSS](images/05c-loss.png)

**Bảng WIN**

![Bảng WIN](images/05d-win.png)

## 7. Khó khăn và bài học

### Khó khăn gặp phải

- **Xuất mã nguồn từ Google AI Studio:** mã nguồn sinh xong nằm trong Playground, không có nút tải toàn bộ dự án thành file ZIP, từng file phải lấy xuống và sắp xếp lại đúng cấu trúc thư mục Android, dễ đặt sai vị trí.
- **Gradle không tương thích phiên bản Java:** thông báo "The project's Gradle version 8.7 is incompatible with the Gradle JVM version 26 currently selected... Gradle 8.7 supports Java versions between 1.8 and 21". Chuyển sang Java đi kèm Android Studio thì lại là bản 25.0.4.1, chạy `gradlew.bat assembleDebug` vẫn BUILD FAILED.
- **Sai tọa độ thư viện Compose BOM:** build thất bại ở task `:app:checkDebugAarMetadata`, không tìm thấy `androidx.compose.bom:2024.10.01` cùng `material3` và `material-icons-extended`. Nguyên nhân là mã nguồn AI sinh ghi sai tên thư viện, đúng phải là `androidx.compose:compose-bom`.
- **Cảnh báo SDK khi build:** log báo SDK XML version 4 trong khi công cụ chỉ hiểu tới version 3, đồng thời project cần Android SDK Build-Tools 34 và Platform 35 chưa có sẵn trên máy.

### Cách xử lý

- Đối chiếu cây thư mục AI Studio đưa ra, đặt từng file Kotlin, XML, Gradle đúng vị trí.
- Bổ sung `settings.gradle.kts` ở thư mục gốc, sinh lại Gradle Wrapper 8.7 gồm `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, tạo `.gitignore`; xóa câu nhắc `gradle/libs.versions.toml` trong README vì dự án không dùng file này.
- Đóng Android Studio, tạo bản project sạch chỉ gồm `app`, `gradle`, `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, không chép theo `.idea`/`.gradle` cũ, chuyển project ra khỏi thư mục cài VS Code, mở đúng thư mục gốc chứa `settings.gradle.kts` và bấm Trust Project.
- Chọn Gradle JDK 21 (`jbr-21`) trong Settings > Build Tools > Gradle thay cho Java 25/26, đặt `JAVA_HOME` trỏ tới JDK 21 khi build bằng Terminal.
- Sửa `androidx.compose.bom:` thành `androidx.compose:compose-bom:` trong `app/build.gradle.kts`, chạy lại `gradlew.bat assembleDebug` và build thành công.
- Gỡ `.gradle`, `.idea`, `app/build` khỏi Git bằng `git rm -r --cached` (file trên máy vẫn còn), bổ sung `.gitignore` gồm `.gradle/`, `.idea/`, `build/`, `local.properties`.
- Bỏ qua cảnh báo SDK XML version 4, để Gradle tự chấp nhận license và cài Build-Tools 34 cùng Platform 35.

### Bài học rút ra

- Prompt càng rõ về luật chơi, giới hạn dữ liệu và trường hợp đặc biệt thì mã nguồn sinh ra càng ít phải sửa. Các yêu cầu như “ô đầu tiên không có mìn”, “bảng tối đa 480 ô” và “nổ cách nhau 2 giây” cần được ghi cụ thể ngay từ đầu.
- Mã nguồn do AI sinh ra vẫn phải được kiểm tra cấu trúc thư mục và file cấu hình trước khi build; có đủ file Kotlin chưa chắc dự án đã mở được trong Android Studio.
- Nên build và chạy thử sớm sau khi có mã nguồn, thay vì bổ sung quá nhiều tính năng rồi mới kiểm tra. Cách này giúp phát hiện lỗi cấu hình và lỗi logic theo từng phần.
- Ảnh chụp và nhật ký nên được thực hiện ngay trong quá trình làm để tránh phải dựng lại các bước đã qua khi hoàn thiện bài nộp.
- Thư mục hết màu đỏ trong Android Studio không phải bằng chứng đã xong; tiêu chí chắc chắn là Terminal hiện BUILD SUCCESSFUL, tồn tại file `app-debug.apk` và cài vào LDPlayer mở chơi được.
- Trước mỗi lần commit cần kiểm tra `git status` để không đẩy nhầm `.gradle/`, `.idea/`, `build/`, `local.properties` lên GitHub.

### Hướng phát triển

- Thêm chế độ không đoán mò, trong đó mỗi ván đều có cách suy luận để thắng mà không cần bấm ngẫu nhiên.
- Thêm bảng xếp hạng và thống kê số ván thắng/thua theo từng mức độ.
- Bổ sung rung phản hồi, hiệu ứng âm thanh khi mở ô/cắm cờ và thêm chủ đề giao diện.
