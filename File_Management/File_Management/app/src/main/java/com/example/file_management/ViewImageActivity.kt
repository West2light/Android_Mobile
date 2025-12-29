package com.example.file_management

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import java.io.File

/**
 * Activity để hiển thị ảnh
 * Sử dụng CoordinatorLayout với Toolbar có scroll behavior
 * ActionBar sẽ ẩn khi cuộn xuống và hiện khi cuộn lên
 */
class ViewImageActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_image)

        // Thiết lập Toolbar thay cho ActionBar mặc định
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val filePath = intent.getStringExtra("file_path")
        val imageViewContent: ImageView = findViewById(R.id.imageViewContent)

        if (filePath != null) {
            val file = File(filePath)
            if (file.exists() && file.canRead()) {
                try {
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    imageViewContent.setImageBitmap(bitmap)
                    supportActionBar?.title = file.name
                } catch (e: Exception) {
                    imageViewContent.setImageResource(android.R.drawable.ic_dialog_alert)
                }
            } else {
                imageViewContent.setImageResource(android.R.drawable.ic_dialog_alert)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
