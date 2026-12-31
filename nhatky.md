# Nhật ký thực hiện dự án Dò Mìn

- **Sinh viên thực hiện:** Trần Lâm Vũ
- **Mã sinh viên:** `K235510205299`
- **Lớp:** `K59KTP.K01` (Nhóm học phần `59KMT`)
- **Trường:** Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (`TEE0419`)
- **Ứng dụng:** **Dò Mìn** (Minesweeper) — game giải trí chạy hoàn toàn offline
- **Thời gian thực hiện:** 31/12/2026
- **Link repository GitHub:** (điền link repo Public sau khi tạo)

---

## 1. Ý tưởng xây dựng ứng dụng Dò Mìn

- Phương án đã cân nhắc: quản lý chi tiêu, lật thẻ từ vựng, Pomodoro, game Dò Mìn
- Đề tài chốt: game Dò Mìn (Minesweeper)
- Lý do chọn:
  - Luật chơi rõ ràng, quen thuộc, dễ kiểm chứng đúng/sai
  - Chạy hoàn toàn offline, không cần đăng nhập, không cần server
  - Nhiều tình huống logic để kiểm thử: ô đầu tiên an toàn, mở lan ô trống, cắm cờ, thắng/thua, giới hạn kích thước bảng
  - Có chỗ để mở rộng: tùy chỉnh kích thước, hiệu ứng nổ, nhạc nền, kỷ lục

## 2. Mục tiêu và đối tượng sử dụng

- **Đối tượng sử dụng:** người chơi giải trí trên điện thoại Android, chơi ngắn trong lúc rảnh, không cần mạng
- **Mục tiêu:**
  - Xây dựng game Android chạy thực tế bằng Kotlin + Jetpack Compose + Material 3
  - Giao diện tiếng Việt, chơi bằng cảm ứng, có chế độ sáng/tối
  - Tách logic game khỏi giao diện để dễ kiểm tra và sửa lỗi
  - Lưu kỷ lục thời gian tốt nhất cho từng mức độ, tắt mở lại app không mất

## 3. Các chức năng đã xác định và hoàn thiện

1. **Ba mức độ cố định:** Dễ 9x9 có 10 mìn, Trung bình 12x12 có 24 mìn, Khó 16x16 có 40 mìn.
2. **Mở ô và cắm cờ:** chạm để mở ô, nhấn giữ để cắm/gỡ cờ; có nút **Cắm cờ** bật/tắt để đặt liên tiếp nhiều cờ bằng cách chạm, chạm lại ô đã có cờ để gỡ, khi đang bật thì không mở ô nào. Ô đang có cờ không thể mở nhầm.
3. **Ô đầu tiên an toàn:** ô đầu tiên được mở không bao giờ có mìn; mở ô số 0 thì tự mở lan các ô xung quanh.
4. **Thông tin ván đấu:** số mìn còn lại, đồng hồ đếm giây, nút chơi lại.
5. **Thắng/thua:** thắng khi mở hết ô an toàn; thua khi mở trúng mìn, mìn vừa bấm nổ trước, chờ 2 giây rồi các quả mìn còn lại mới nổ, sau đó hiện bảng kết quả ở phía dưới màn hình (icon, chữ WIN/LOSS, thời gian chơi, nút Chơi lại).
6. **Chế độ Tùy chỉnh:** chọn số hàng (9–30), số cột (9–30), tổng số ô tối đa 480 (ví dụ 16x30), số mìn từ 1 đến 35% tổng số ô; kiểm tra giá trị không hợp lệ và báo lỗi. Có nút **Ngẫu nhiên** tự chọn hàng, cột, mìn trong giới hạn trên. Vị trí mìn luôn ngẫu nhiên mỗi ván.
7. **Lá cờ và nhạc nền:** cờ đỏ vẽ bằng Compose, có hiệu ứng ghim xuống ô, khi thua đánh dấu cờ cắm sai; nhạc nền nhẹ lặp lại tự tạo bằng code (AudioTrack), không tải file từ mạng, có nút bật/tắt và dừng nhạc khi thoát app.
8. **Kỷ lục:** lưu thời gian tốt nhất cho ba mức cố định, không lưu cho chế độ Tùy chỉnh.
9. **Giao diện:** tiếng Việt, chế độ sáng/tối, mỗi con số một màu, bảng lớn cuộn được.

Phần đã loại bỏ để kịp tiến độ: đấu 1v1, bảng xếp hạng online, chế độ không đoán mò (cần server hoặc quá phức tạp).

## 4. Quá trình sử dụng AI để xây dựng prompt

- Công cụ trao đổi: Claude
- Cách làm: prompt nền do Claude soạn, sau đó bổ sung yêu cầu qua từng lượt, rà soát danh sách tính năng của một game dò mìn đầy đủ rồi loại bỏ phần cần server/quá phức tạp

| Lượt | Yêu cầu đặt ra | Đưa vào prompt |
|---|---|---|
| 1 | Làm game dò mìn | Luật cơ bản, ba mức độ, đồng hồ, kỷ lục |
| 2 | Tự chỉnh, random ma trận và số mìn, cờ, nhạc nền | Chế độ Tùy chỉnh, nút Ngẫu nhiên, hiệu ứng cờ, nhạc |
| 3 | Bảng tối thiểu 9x9, tối đa 480 ô | Giới hạn và báo lỗi khi nhập sai |
| 4 | Bom bấm trúng nổ trước, 2 giây sau nổ các bom còn lại | Hiệu ứng nổ, bảng WIN/LOSS kèm thời gian và icon |
| 5 | Nút cắm cờ đặt liên tiếp, xóa được cờ | Chế độ Cắm cờ bật/tắt |

![Trao đổi với AI để xây dựng và tinh chỉnh prompt](images/01-y-tuong-prompt.png)

**Yêu cầu bổ sung tính năng qua các lượt trao đổi**

![Yêu cầu bổ sung tính năng](images/01b-yeu-cau-bo-sung.png)

### Prompt cuối cùng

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

## 5. Quá trình tạo mã nguồn bằng Google AI Studio

- Thời gian thực hiện: 31/12/2026
- Cách làm: chọn nền tảng Android, dán toàn bộ prompt cuối vào Google AI Studio để sinh cấu trúc thư mục, cấu hình Gradle và mã nguồn Kotlin/Jetpack Compose kèm README.md
- Kết quả lần sinh đầu: sinh đủ mã nguồn và README, chơi thử được trên trình duyệt; kiểm tra lại các chức năng bổ sung (tùy chỉnh, cắm cờ, hiệu ứng nổ) trước khi đưa lên GitHub

![Chọn nền tảng Android trên Google AI Studio](images/02a-chon-nen-tang.png)

![Dán prompt hoàn chỉnh vào Google AI Studio](images/02b-dan-prompt.png)

![Google AI Studio sinh mã nguồn](images/02-aistudio-sinh-code.png)

![Cấu trúc mã nguồn được sinh](images/02c-ma-nguon.png)

![Chơi thử trên trình duyệt](images/02d-choi-thu-web.png)

## 6. Quá trình kiểm tra, nâng cấp và chỉnh sửa mã nguồn

- Đối chiếu từng yêu cầu trong prompt với kết quả chơi thử, ghi lại chỗ chưa đúng
- Prompt sửa lỗi đã dùng: yêu cầu sửa các chỗ chưa đúng yêu cầu (giới hạn 480 ô, chế độ Cắm cờ đặt/xóa liên tiếp, trình tự nổ mìn 2 giây, bảng WIN/LOSS) rồi sinh lại mã nguồn
- Kiểm tra riêng các trường hợp biên:
  - Ô đầu tiên không trúng mìn
  - Nhập kích thước vượt 480 ô thì báo lỗi, không tạo bảng
  - Bấm Chơi lại giữa lúc đang nổ thì hủy hiệu ứng, ván mới không bị ảnh hưởng
  - Tắt mở lại app vẫn còn kỷ lục

![Prompt sửa lỗi và kết quả sau khi sửa](images/02e-sua-loi.png)

## 7. Quá trình đưa mã nguồn lên GitHub

- Tạo repo Public trên GitHub
- Tải mã nguồn từ AI Studio về máy, đẩy lên repo bằng Git (add, commit, push)
- Repo gồm: mã nguồn, `README.md`, `nhatky.md`, thư mục `images/`
- Link repo: (điền link repo Public sau khi tạo)

![Tạo repo Public trên GitHub](images/03a-tao-repo.png)

![Đẩy mã nguồn lên repo bằng Git](images/03b-lenh-git.png)

![Repo trên GitHub](images/03-push-github.png)

## 8. Quá trình clone và mở dự án trên Android Studio

- Môi trường: Android Studio trên Windows, giả lập LDPlayer
- Clone repo về máy, mở dự án trong Android Studio, chờ Gradle Sync tải thư viện
- Lỗi khi sync/build: chờ Gradle sync tải thư viện lần đầu; nếu báo lỗi phiên bản thì sửa theo gợi ý của Android Studio rồi sync lại, build lại APK
- Build APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**, file APK nằm trong `app/build/outputs/apk/debug/`

![Clone repo về máy](images/04a-clone.png)

![Gradle Sync hoàn tất trên Android Studio](images/04b-gradle-sync.png)

![Build APK trên Android Studio](images/04-android-studio-build.png)

![File APK sau khi build](images/04c-file-apk.png)

## 9. Kết quả chạy thử thực tế

- Thiết bị: giả lập LDPlayer trên Windows
- Cách cài: kéo thả file APK vào cửa sổ LDPlayer, mở app và kiểm thử các chức năng chính

![Cài APK vào LDPlayer](images/05a-cai-apk.png)

![App đang chạy](images/05-app-chay-tren-dien-thoai.png)

### 9.1. Chọn mức độ và tùy chỉnh kích thước

![Chọn mức độ](images/05b-chon-muc-do.png)

![Tùy chỉnh kích thước bảng và số mìn](images/05c-tuy-chinh.png)

![Báo lỗi khi tổng số ô vượt quá 480](images/05d-bao-loi.png)

### 9.2. Mở ô, mở lan ô trống và chế độ cắm cờ

![Mở lan các ô trống xung quanh ô số 0](images/05e-mo-lan.png)

![Chế độ Cắm cờ đặt và xóa cờ liên tiếp](images/05f-cam-co.png)

### 9.3. Hiệu ứng nổ và bảng kết quả WIN/LOSS

![Hiệu ứng nổ khi mở trúng mìn](images/05g-no-min.png)

![Bảng LOSS kèm thời gian chơi](images/05h-loss.png)

![Bảng WIN kèm thời gian chơi](images/05i-win.png)

### 9.4. Bảng kiểm thử

| Trường hợp | Mong đợi | Kết quả |
|---|---|---|
| Bấm ô đầu tiên | Không trúng mìn | Đạt |
| Bấm ô trống | Tự mở lan | Đạt |
| Bật Cắm cờ, chạm nhiều ô, chạm lại | Đặt và xóa cờ, không mở ô | Đạt |
| Trúng mìn | Nổ ô đó, 2 giây sau nổ còn lại, LOSS | Đạt |
| Mở hết ô an toàn | Cúp, WIN, thời gian | Đạt |
| Nhập 30x30 | Báo lỗi quá 480 ô | Đạt |
| Tắt mở lại app | Còn kỷ lục | Đạt |

## 10. Những khó khăn gặp phải và hướng phát triển

### Khó khăn gặp phải và cách khắc phục

- **Prompt phải đủ chi tiết:** luật chơi và các trường hợp biên (ô đầu tiên an toàn, giới hạn 480 ô, trình tự nổ 2 giây, hủy hiệu ứng khi chơi lại) phải mô tả rõ ngay trong prompt, nếu không AI sinh code thiếu hoặc sai, phải sửa nhiều vòng. Cách khắc phục: bổ sung yêu cầu qua từng lượt trao đổi, chốt prompt cuối rồi mới dán vào AI Studio.
- **Kiểm tra mã nguồn AI sinh ra:** không tin ngay kết quả lần sinh đầu, phải chơi thử và đối chiếu từng yêu cầu, ghi lại chỗ chưa đúng rồi dùng prompt sửa lỗi.
- **Sync/build lần đầu:** Gradle cần tải thư viện, lỗi phiên bản phải sửa theo gợi ý của Android Studio rồi sync lại.

### Hướng phát triển trong tương lai

- Chế độ không đoán mò (bảng luôn giải được bằng suy luận)
- Bảng xếp hạng và đấu 1v1
- Thêm chủ đề giao diện, hiệu ứng âm thanh mở ô/cắm cờ
- Thống kê số ván thắng/thua theo từng mức độ
