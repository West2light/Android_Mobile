# HƯỚNG DẪN SỬA LỖI KHÔNG HIỂN THỊ THƯ MỤC TRONG SD CARD

## VẤN ĐỀ

Ứng dụng không hiển thị các thư mục công khai trong SD card (như Downloads, DCIM, Pictures, Music, v.v.) mặc dù các thư mục này tồn tại.

## NGUYÊN NHÂN

Trên Android 10+ (API 29+), Google đã thay đổi cách truy cập external storage với **Scoped Storage**:
- Ứng dụng chỉ có thể truy cập thư mục riêng của nó (`/Android/data/com.example.file_management/`)
- Không thể truy cập trực tiếp các thư mục công khai như trước

## GIẢI PHÁP ĐÃ ÁP DỤNG

### 1. Thêm `requestLegacyExternalStorage` trong AndroidManifest.xml

```xml
<application
    ...
    android:requestLegacyExternalStorage="true"
    ...>
```

**Lưu ý:** Thuộc tính này chỉ hoạt động trên Android 10 (API 29), không hoạt động trên Android 11+.

### 2. Sửa hàm `getExternalStorageDirectory()`

Code đã được cập nhật để:
- Thử truy cập `Environment.getExternalStorageDirectory()` trước (thư mục công khai)
- Kiểm tra quyền truy cập bằng cách thử `listFiles()`
- Nếu không được, thử các đường dẫn thay thế
- Cuối cùng fallback về thư mục riêng của ứng dụng

### 3. Cải thiện xử lý lỗi trong `loadFiles()`

- Thêm try-catch để bắt `SecurityException`
- Hiển thị thông báo lỗi rõ ràng hơn
- Hiển thị đường dẫn đang truy cập

## CÁCH KIỂM TRA VÀ SỬA LỖI

### Bước 1: Kiểm tra quyền

1. Mở ứng dụng
2. Khi được yêu cầu, cấp quyền **READ_EXTERNAL_STORAGE**
3. Vào **Settings** → **Apps** → **File_Management** → **Permissions**
4. Đảm bảo quyền **Storage** đã được bật

### Bước 2: Trên Android 11+ (API 30+)

Nếu vẫn không hiển thị, có thể cần cấp quyền `MANAGE_EXTERNAL_STORAGE`:

1. Vào **Settings** → **Apps** → **File_Management** → **Permissions** → **All files access**
2. Bật **Allow access to all files**

**Lưu ý:** Quyền này yêu cầu người dùng cấp thủ công trong Settings, không thể request tự động.

### Bước 3: Kiểm tra đường dẫn

Thêm log để kiểm tra đường dẫn đang được sử dụng:

```kotlin
private fun getExternalStorageDirectory(): File? {
    val publicStorage = Environment.getExternalStorageDirectory()
    android.util.Log.d("MainActivity", "Trying to access: ${publicStorage?.absolutePath}")
    // ... rest of code
}
```

Xem log trong Logcat để biết đường dẫn thực tế.

### Bước 4: Test trên Emulator

1. Mở **Device File Explorer** trong Android Studio
2. Điều hướng đến `/storage/emulated/0/`
3. Tạo một số thư mục và file test
4. Chạy lại ứng dụng và kiểm tra

## GIẢI PHÁP THAY THẾ (Nếu vẫn không hoạt động)

### Option 1: Sử dụng MediaStore (cho Android 10+)

Thay vì truy cập trực tiếp file system, sử dụng MediaStore API:

```kotlin
import android.provider.MediaStore

// Lấy thư mục Downloads
val downloadsUri = MediaStore.Downloads.EXTERNAL_CONTENT_URI
// Query files từ MediaStore
```

**Nhược điểm:** Chỉ truy cập được các file đã được MediaStore index, không phải tất cả file.

### Option 2: Sử dụng Storage Access Framework (SAF)

Cho phép người dùng chọn thư mục thông qua system picker:

```kotlin
val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
startActivityForResult(intent, REQUEST_CODE)
```

**Ưu điểm:** Hoạt động trên mọi phiên bản Android
**Nhược điểm:** Người dùng phải chọn thư mục mỗi lần

### Option 3: Request MANAGE_EXTERNAL_STORAGE (Android 11+)

Yêu cầu quyền đặc biệt để truy cập toàn bộ storage:

```kotlin
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
    if (!Environment.isExternalStorageManager()) {
        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
        intent.data = Uri.parse("package:$packageName")
        startActivity(intent)
    }
}
```

**Lưu ý:** 
- Cần thêm permission trong manifest
- Người dùng phải cấp thủ công trong Settings
- Google Play có thể yêu cầu giải thích lý do sử dụng quyền này

## KIỂM TRA CODE HIỆN TẠI

Code đã được cập nhật với các cải tiến sau:

1. ✅ Thêm `requestLegacyExternalStorage="true"` trong manifest
2. ✅ Cải thiện hàm `getExternalStorageDirectory()` để thử nhiều đường dẫn
3. ✅ Thêm xử lý exception trong `loadFiles()`
4. ✅ Hiển thị thông báo lỗi rõ ràng hơn

## TEST LẠI

Sau khi cập nhật code:

1. **Uninstall** ứng dụng cũ (để reset permissions)
2. **Rebuild** và **Install** lại ứng dụng
3. Cấp quyền khi được yêu cầu
4. Kiểm tra xem có hiển thị các thư mục công khai không

Nếu vẫn không hiển thị:
- Kiểm tra log trong Logcat
- Kiểm tra quyền trong Settings
- Thử trên emulator Android 9 (API 28) để so sánh

## THAM KHẢO

- [Android Scoped Storage](https://developer.android.com/training/data-storage)
- [Request Legacy Storage](https://developer.android.com/training/data-storage/use-cases#opt-out-scoped-storage)
- [MANAGE_EXTERNAL_STORAGE](https://developer.android.com/training/data-storage/manage-all-files)

