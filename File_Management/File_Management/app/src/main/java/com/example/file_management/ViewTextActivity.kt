package com.example.file_management

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import java.io.File

/**
 * Activity để hiển thị nội dung file văn bản
 * Sử dụng CoordinatorLayout với Toolbar có scroll behavior
 * ActionBar sẽ ẩn khi cuộn xuống và hiện khi cuộn lên
 */
class ViewTextActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_text)

        // Thiết lập Toolbar thay cho ActionBar mặc định
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val filePath = intent.getStringExtra("file_path")
        val textViewContent: TextView = findViewById(R.id.textViewContent)

        if (filePath != null) {
            val file = File(filePath)
            if (file.exists() && file.canRead()) {
                try {
                    val content = file.readText()
                    textViewContent.text = content
                    supportActionBar?.title = file.name
                } catch (e: Exception) {
                    textViewContent.text = "Lỗi khi đọc file: ${e.message}"
                }
            } else {
                textViewContent.text = "Không thể đọc file"
            }
        } else {
            textViewContent.text = "Không có đường dẫn file"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
