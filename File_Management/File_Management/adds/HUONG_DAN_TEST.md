# HƯỚNG DẪN TEST ỨNG DỤNG QUẢN LÝ FILE

## BƯỚC 1: CHẠY ỨNG DỤNG TRÊN EMULATOR HOẶC THIẾT BỊ

1. Mở Android Studio
2. Kết nối emulator hoặc thiết bị Android
3. Chạy ứng dụng bằng cách nhấn **Run** (Shift + F10) hoặc click vào nút Run

---

## BƯỚC 2: TẠO DỮ LIỆU TEST TRONG SD CARD

### Cách 1: Sử dụng Device File Explorer trong Android Studio (Khuyến nghị)

1. **Mở Device File Explorer:**
   - Trong Android Studio, click vào tab **View** → **Tool Windows** → **Device File Explorer**
   - Hoặc click vào biểu tượng **Device File Explorer** ở góc dưới bên phải

2. **Truy cập External Storage:**
   - Điều hướng đến: `/storage/emulated/0/` hoặc `/sdcard/`
   - Đây là thư mục gốc của SD card trên emulator

3. **Tạo các thư mục test:**
   - Click chuột phải vào thư mục `/storage/emulated/0/`
   - Chọn **New** → **Directory**
   - Tạo các thư mục sau:
     - `TestFolder1`
     - `TestFolder2`
     - `MyDocuments`
     - `Images`

4. **Tạo file văn bản test:**
   - Click chuột phải vào thư mục `/storage/emulated/0/`
   - Chọn **New** → **File**
   - Tạo các file sau:
     - `test1.txt` (nội dung: "Đây là file test 1")
     - `test2.txt` (nội dung: "Đây là file test 2")
     - `readme.txt` (nội dung: "File hướng dẫn sử dụng")

5. **Tạo file văn bản trong thư mục con:**
   - Vào thư mục `MyDocuments`
   - Tạo file `document.txt` (nội dung: "Tài liệu quan trọng")

6. **Upload ảnh test:**
   - Chuẩn bị một vài file ảnh (.jpg, .png) trên máy tính
   - Trong Device File Explorer, điều hướng đến `/storage/emulated/0/Images/`
   - Click chuột phải → **Upload**
   - Chọn các file ảnh từ máy tính để upload
   - Hoặc kéo thả file ảnh vào thư mục

### Cách 2: Sử dụng ADB Commands (Command Line)

Mở Terminal trong Android Studio hoặc Command Prompt và chạy các lệnh sau:

```bash
# Kiểm tra thiết bị đã kết nối
adb devices

# Tạo các thư mục test
adb shell mkdir -p /storage/emulated/0/TestFolder1
adb shell mkdir -p /storage/emulated/0/TestFolder2
adb shell mkdir -p /storage/emulated/0/MyDocuments
adb shell mkdir -p /storage/emulated/0/Images

# Tạo file văn bản test
adb shell "echo 'Đây là file test 1' > /storage/emulated/0/test1.txt"
adb shell "echo 'Đây là file test 2' > /storage/emulated/0/test2.txt"
adb shell "echo 'File hướng dẫn sử dụng' > /storage/emulated/0/readme.txt"
adb shell "echo 'Tài liệu quan trọng' > /storage/emulated/0/MyDocuments/document.txt"

# Upload ảnh từ máy tính (thay đường dẫn bằng đường dẫn thực tế)
adb push "C:\path\to\your\image1.jpg" /storage/emulated/0/Images/
adb push "C:\path\to\your\image2.png" /storage/emulated/0/Images/
```

### Cách 3: Sử dụng ứng dụng File Manager trên thiết bị

1. Cài đặt ứng dụng File Manager từ Play Store (nếu chưa có)
2. Tạo thư mục và file trực tiếp trên thiết bị
3. Chụp ảnh bằng camera để có ảnh test

---

## BƯỚC 3: CẤP QUYỀN CHO ỨNG DỤNG

Khi chạy ứng dụng lần đầu:

1. Ứng dụng sẽ yêu cầu quyền truy cập bộ nhớ
2. Click **Allow** để cấp quyền
3. Nếu đã từ chối, vào **Settings** → **Apps** → **File_Management** → **Permissions** → Bật quyền truy cập bộ nhớ

---

## BƯỚC 4: TEST CÁC CHỨC NĂNG

### Test 1: Hiển thị danh sách file và thư mục

1. Mở ứng dụng
2. Kiểm tra xem danh sách có hiển thị các thư mục và file đã tạo không
3. Kiểm tra icon và thông tin hiển thị đúng không

**Kết quả mong đợi:**
- Thấy các thư mục: TestFolder1, TestFolder2, MyDocuments, Images
- Thấy các file: test1.txt, test2.txt, readme.txt
- Icon thư mục khác icon file
- Thông tin hiển thị: số mục cho thư mục, kích thước cho file

---

### Test 2: Điều hướng vào thư mục

1. Click vào thư mục `MyDocuments`
2. Kiểm tra xem có hiển thị file `document.txt` không
3. Nhấn nút **Back** để quay lại

**Kết quả mong đợi:**
- Vào được bên trong thư mục
- Hiển thị file trong thư mục
- Nút Back hoạt động đúng

---

### Test 3: Xem file văn bản

1. Click vào file `test1.txt`
2. Kiểm tra xem nội dung file có hiển thị đúng không
3. Nhấn nút **Back** để quay lại

**Kết quả mong đợi:**
- Mở được ViewTextActivity
- Hiển thị nội dung: "Đây là file test 1"
- Có thể scroll nếu nội dung dài

---

### Test 4: Xem ảnh

1. Click vào thư mục `Images`
2. Click vào một file ảnh (.jpg hoặc .png)
3. Kiểm tra xem ảnh có hiển thị đúng không

**Kết quả mong đợi:**
- Mở được ViewImageActivity
- Ảnh hiển thị rõ ràng, có thể zoom/scroll

---

### Test 5: Context Menu cho thư mục

1. **Long press** (nhấn giữ) vào thư mục `TestFolder1`
2. Kiểm tra context menu có hiển thị không
3. Test các chức năng:

   **a) Đổi tên:**
   - Click **Đổi tên**
   - Nhập tên mới: `TestFolder1_Renamed`
   - Click **OK**
   - Kiểm tra xem tên có đổi không

   **b) Xóa:**
   - Long press vào thư mục `TestFolder2`
   - Click **Xóa**
   - Trong AlertDialog, click **Xóa** để xác nhận
   - Kiểm tra xem thư mục có bị xóa không

**Kết quả mong đợi:**
- Context menu hiển thị đúng
- Đổi tên thành công
- Xóa thành công (có AlertDialog xác nhận)

---

### Test 6: Context Menu cho file

1. **Long press** vào file `test2.txt`
2. Test các chức năng:

   **a) Đổi tên:**
   - Click **Đổi tên**
   - Nhập tên mới: `test2_renamed.txt`
   - Click **OK**

   **b) Xóa:**
   - Long press vào file `readme.txt`
   - Click **Xóa**
   - Xác nhận xóa trong AlertDialog

   **c) Sao chép:**
   - Long press vào file `test1.txt`
   - Click **Sao chép**
   - Chọn thư mục đích (ví dụ: `MyDocuments`)
   - Kiểm tra xem file có được sao chép không

**Kết quả mong đợi:**
- Tất cả các chức năng hoạt động đúng
- File được sao chép vào thư mục đích

---

### Test 7: Option Menu - Tạo thư mục mới

1. Click vào biểu tượng **menu** (3 chấm) ở góc trên bên phải
2. Click **Tạo thư mục mới**
3. Nhập tên: `NewFolder`
4. Click **Tạo**
5. Kiểm tra xem thư mục mới có xuất hiện trong danh sách không

**Kết quả mong đợi:**
- Thư mục mới được tạo thành công
- Hiển thị trong danh sách

---

### Test 8: Option Menu - Tạo file văn bản mới

1. Click vào biểu tượng **menu**
2. Click **Tạo file văn bản mới**
3. Nhập tên: `newfile` (không cần .txt)
4. Click **Tạo**
5. Kiểm tra xem file mới có xuất hiện không
6. Click vào file mới để xem nội dung (sẽ trống)

**Kết quả mong đợi:**
- File mới được tạo thành công
- Tự động thêm extension .txt
- File có thể mở được (nội dung trống)

---

## BƯỚC 5: TEST CÁC TRƯỜNG HỢP ĐẶC BIỆT

### Test 9: Xử lý lỗi

1. **Thử xóa file không tồn tại:**
   - Không cần test (ứng dụng chỉ hiển thị file tồn tại)

2. **Thử tạo file trùng tên:**
   - Tạo file mới với tên đã tồn tại
   - Kiểm tra xem có thông báo lỗi không

3. **Thử đổi tên thành tên trùng:**
   - Đổi tên file thành tên đã tồn tại
   - Kiểm tra xem có thông báo lỗi không

### Test 10: Test với thư mục rỗng

1. Tạo thư mục rỗng
2. Vào thư mục đó
3. Kiểm tra xem có hiển thị thông báo "Không có file hoặc thư mục nào" không

---

## LƯU Ý QUAN TRỌNG

### Về External Storage trên Android:

1. **Android 10+ (API 29+):**
   - Sử dụng Scoped Storage
   - Ứng dụng chỉ truy cập được thư mục riêng của nó hoặc thư mục được cấp quyền
   - Để test đầy đủ, có thể cần cấp quyền `MANAGE_EXTERNAL_STORAGE` (yêu cầu thủ công trong Settings)

2. **Android 13+ (API 33+):**
   - Quyền `READ_EXTERNAL_STORAGE` bị thay thế bằng `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`
   - Ứng dụng đã xử lý tự động

3. **Trên Emulator:**
   - External storage thường nằm ở `/storage/emulated/0/`
   - Có thể truy cập dễ dàng qua Device File Explorer

4. **Trên thiết bị thật:**
   - Có thể cần cấp quyền thủ công trong Settings
   - Một số thiết bị có thể có đường dẫn khác

---

## TROUBLESHOOTING

### Vấn đề: Không thấy file/thư mục trong ứng dụng

**Giải pháp:**
1. Kiểm tra quyền truy cập bộ nhớ đã được cấp chưa
2. Đảm bảo file/thư mục nằm trong external storage
3. Thử refresh bằng cách quay lại và vào lại thư mục
4. Kiểm tra đường dẫn trong `getExternalStorageDirectory()`

### Vấn đề: Không thể tạo/xóa file

**Giải pháp:**
1. Kiểm tra quyền `WRITE_EXTERNAL_STORAGE` (Android 10 trở xuống)
2. Đảm bảo có đủ dung lượng
3. Kiểm tra xem thư mục có quyền ghi không

### Vấn đề: Ảnh không hiển thị

**Giải pháp:**
1. Kiểm tra file ảnh có đúng định dạng không (.jpg, .png, .bmp)
2. Kiểm tra quyền `READ_MEDIA_IMAGES` (Android 13+)
3. Kiểm tra file ảnh có bị hỏng không

---

## CHECKLIST TEST

- [ ] Hiển thị danh sách file và thư mục
- [ ] Điều hướng vào thư mục
- [ ] Xem file văn bản (.txt)
- [ ] Xem ảnh (.jpg, .png, .bmp)
- [ ] Context menu cho thư mục (đổi tên, xóa)
- [ ] Context menu cho file (đổi tên, xóa, sao chép)
- [ ] Option menu tạo thư mục mới
- [ ] Option menu tạo file văn bản mới
- [ ] AlertDialog xác nhận xóa
- [ ] Xử lý nút Back để quay lại thư mục cha
- [ ] Xử lý thư mục rỗng
- [ ] Xử lý lỗi (file trùng tên, không có quyền, v.v.)

---

**Chúc bạn test thành công!** 🎉

