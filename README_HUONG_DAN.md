# CarDeck – màn hình xe thông minh qua Android Auto

CarDeck là app cài trên điện thoại Android. Khi điện thoại kết nối Android Auto (có dây hoặc không dây), CarDeck hiện lên màn hình ô tô một màn hình chọn ứng dụng và một trình duyệt: YouTube, TikTok, Google Maps, Facebook, nghe nhạc, xem tin tức, mọi trang web bạn thêm vào.

> ⚠️ Chỉ dùng khi xe đã dừng / đỗ an toàn. Xem video khi đang lái xe là nguy hiểm và vi phạm pháp luật.

## Tính năng

- Màn hình chọn app trên xe (12 app mặc định, tự thêm/xoá trên điện thoại).
- Trình duyệt tối ưu cho màn hình xe: nút lớn, Về/Tiến/Tải lại, phóng to/thu nhỏ chữ (A− A+), chuyển giao diện điện thoại ↔ máy tính (📱/🖥️).
- Xem video toàn màn hình, có nút "Thu nhỏ".
- Bàn phím ngay trên màn hình xe (gõ không dấu): tìm YouTube, tìm Google, mở địa chỉ web.
- Điều khiển từ điện thoại: gõ chữ có dấu hoặc nói tiếng Việt (🎤), bấm gửi là màn hình xe tự mở/tìm.
- Nhớ trang đang xem, mở lại khi kết nối xe lần sau.
- Âm thanh phát qua loa xe như bình thường.

## Phần 1 – Tạo file APK (không cần cài gì lên máy tính)

1. Vào https://github.com, đăng ký tài khoản (miễn phí) và đăng nhập.
2. Bấm dấu **+** góc trên phải → **New repository** → đặt tên `CarDeck` → chọn **Private** → **Create repository**.
3. Giải nén file `CarDeck.zip` trên máy tính.
4. Ở trang repository vừa tạo bấm **uploading an existing file**. Mở thư mục đã giải nén, chọn **tất cả** bên trong (nhớ cả thư mục `.github`) và kéo thả vào trình duyệt. Chờ tải xong rồi bấm **Commit changes**.
   - Nếu không thấy thư mục `.github`, bật "Hiện tệp ẩn" (Show hidden files) trong File Explorer.
5. Bấm tab **Actions**. Quá trình **Build APK** sẽ tự chạy (khoảng 5–10 phút). Nếu không tự chạy: chọn **Build APK** ở cột trái → **Run workflow**.
6. Khi có dấu ✅ xanh, bấm vào lần chạy đó, kéo xuống mục **Artifacts**, tải **CarDeck-debug-apk**. Giải nén sẽ ra file `app-debug.apk`.
7. Chép `app-debug.apk` sang điện thoại, mở file và cho phép "Cài ứng dụng từ nguồn này".

**Nếu bước 5 báo lỗi ❌:** bấm vào lần chạy lỗi, chép phần chữ đỏ và gửi cho Claude để sửa. Code này chưa được biên dịch thử ở môi trường của Claude, nên có thể cần chỉnh một vài lỗi nhỏ.

### Cách khác: dùng Android Studio

Cài Android Studio → **Open** thư mục `CarDeck` → chờ đồng bộ xong → nối điện thoại bằng cáp, bật Gỡ lỗi USB → bấm nút ▶ Run. Hoặc **Build → Build APK(s)**.

## Phần 2 – Bật Android Auto cho phép app ngoài

Chỉ làm một lần.

1. Mở **Android Auto** trên điện thoại (Cài đặt → Thiết bị đã kết nối → Tuỳ chọn kết nối → Android Auto).
2. Kéo xuống cuối, bấm **10 lần** vào dòng **Phiên bản** cho đến khi hiện thông báo bật chế độ nhà phát triển.
3. Bấm **⋮** góc trên phải → **Cài đặt dành cho nhà phát triển** → bật **Nguồn không xác định**.
4. Trở lại Android Auto → **Tuỳ chỉnh trình chạy** → đảm bảo **CarDeck** được tích.
5. Ngắt kết nối rồi kết nối lại với xe (Android Auto không dây: tắt/bật Bluetooth điện thoại, hoặc tắt máy xe rồi bật lại).
6. Trên màn hình xe, mở lưới ứng dụng và chọn **CarDeck**.

## Phần 3 – Dùng

- Chạm vào ô ứng dụng để mở. 🏠 quay lại màn hình chọn app.
- Vuốt lên/xuống trên màn hình xe để cuộn trang. Nếu thấy vuốt **ngược chiều**, mở app CarDeck trên điện thoại và bật "Đảo chiều vuốt".
- 🔍 hoặc thanh địa chỉ: mở bàn phím trên xe. Gõ rồi bấm **▶ YouTube**, **🔍 Google** hoặc **Mở web**.
- Muốn gõ tiếng Việt có dấu hoặc nói: dùng ô "Điều khiển từ điện thoại" trong app CarDeck.
- Thêm app mới: ở app CarDeck trên điện thoại nhập biểu tượng, tên và địa chỉ web rồi bấm **＋ Thêm**.

## Giới hạn cần biết

- **Chỉ chạy được web**, không hiện được các app có sẵn của điện thoại như app Zalo, app TikTok hay Netflix. Muốn hiện toàn bộ app điện thoại lên màn hình xe cần thêm Shizuku hoặc root. Đó là phiên bản nâng cấp riêng.
- **Đăng nhập Google/YouTube** trong trình duyệt nhúng có thể bị Google từ chối. Xem video không cần đăng nhập vẫn bình thường.
- **Netflix, Spotify** có thể không phát vì bản quyền DRM trong WebView.
- **YouTube không chặn được quảng cáo** vì quảng cáo nằm chung nguồn video.
- Khi Android Auto chuyển sang app khác (ví dụ bản đồ) thì CarDeck dừng, video và nhạc dừng theo.
- Cảm ứng trên xe chỉ gồm chạm và vuốt, chưa có kéo thả hay chụm hai ngón.
- Google đang triển khai YouTube chính thức cho Android Auto (khi xe đỗ). Nếu xe bạn đã có thì app chính thức ổn định hơn cho riêng YouTube. CarDeck dành cho các trang web còn lại.
- Điện thoại Android 14 trở lên đôi khi không hiện app ngoài trong lưới ứng dụng. Thử thêm: Cài đặt Android Auto → xoá bộ nhớ đệm → kết nối lại.

## Nếu app không hiện / màn hình đen

1. Kiểm tra đã bật **Nguồn không xác định** (Phần 2, bước 3) và tích CarDeck trong **Tuỳ chỉnh trình chạy**.
2. Mở CarDeck trên điện thoại một lần trước khi kết nối xe.
3. Kết nối lại xe.
4. Vẫn lỗi: gửi Claude tên điện thoại, phiên bản Android, phiên bản Android Auto và mô tả hiện tượng.
