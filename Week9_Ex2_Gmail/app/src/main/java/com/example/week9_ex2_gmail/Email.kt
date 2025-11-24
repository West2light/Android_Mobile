package com.example.week9_ex2_gmail

// Data class đại diện cho một email trong danh sách
data class Email(
    val senderName: String,        // Tên người gửi
    val subject: String,             // Tiêu đề email
    val description: String,         // Nội dung mô tả ngắn
    val time: String,                // Thời gian nhận email
    val avatarColor: Int,            // Màu nền của avatar
    val avatarInitial: String,       // Chữ cái đầu hiển thị trên avatar
    val isImportant: Boolean = false  // Đánh dấu email quan trọng
)

