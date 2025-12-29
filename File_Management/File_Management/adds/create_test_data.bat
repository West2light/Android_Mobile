@echo off
REM Script tạo dữ liệu test cho ứng dụng File Management (Windows)
REM Sử dụng: chạy script này sau khi emulator đã khởi động

echo Đang tạo dữ liệu test trong SD card...

REM Kiểm tra thiết bị đã kết nối
adb devices | findstr "device" >nul
if errorlevel 1 (
    echo Lỗi: Không tìm thấy thiết bị Android. Vui lòng kết nối emulator hoặc thiết bị.
    pause
    exit /b 1
)

REM Đường dẫn SD card
set SD_CARD=/storage/emulated/0

REM Tạo các thư mục test
echo Tạo thư mục test...
adb shell mkdir -p %SD_CARD%/TestFolder1
adb shell mkdir -p %SD_CARD%/TestFolder2
adb shell mkdir -p %SD_CARD%/MyDocuments
adb shell mkdir -p %SD_CARD%/Images
adb shell mkdir -p %SD_CARD%/TestFolder1/SubFolder1
adb shell mkdir -p %SD_CARD%/TestFolder1/SubFolder2

REM Tạo file văn bản test
echo Tạo file văn bản test...
adb shell "echo Đây là file test 1 - Nội dung mẫu để kiểm tra hiển thị file văn bản trong ứng dụng. > %SD_CARD%/test1.txt"
adb shell "echo Đây là file test 2 - File này có thể được đổi tên hoặc xóa để test các chức năng. > %SD_CARD%/test2.txt"
adb shell "echo File README - Hướng dẫn sử dụng ứng dụng quản lý file. > %SD_CARD%/readme.txt"
adb shell "echo Tài liệu quan trọng - File này nằm trong thư mục MyDocuments. > %SD_CARD%/MyDocuments/document.txt"
adb shell "echo File trong SubFolder1 > %SD_CARD%/TestFolder1/SubFolder1/file1.txt"
adb shell "echo File trong SubFolder2 > %SD_CARD%/TestFolder1/SubFolder2/file2.txt"

REM Tạo file văn bản dài để test scroll
echo Tạo file văn bản dài...
for /L %%i in (1,1,50) do (
    adb shell "echo Dòng %%i: Đây là nội dung dài để test chức năng scroll trong ViewTextActivity. >> %SD_CARD%/long_text.txt"
)

echo.
echo Hoàn thành! Đã tạo:
echo - 5 thư mục test
echo - 7 file văn bản test
echo.
echo Lưu ý: Để test xem ảnh, vui lòng upload ảnh vào thư mục %SD_CARD%/Images/ bằng Device File Explorer
echo.
pause

