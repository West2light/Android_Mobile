package com.example.week9_ex2_gmail

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        // Xử lý window insets để tránh nội dung bị che bởi system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupBannerClose()
    }

    // Thiết lập RecyclerView với danh sách email
    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewEmails)
        val emails = getSampleEmails()
        val adapter = EmailAdapter(emails)
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    // Thiết lập sự kiện đóng banner thông báo
    private fun setupBannerClose() {
        val bannerNotice = findViewById<View>(R.id.bannerNotice)
        val btnCloseBanner = findViewById<View>(R.id.btnCloseBanner)
        
        btnCloseBanner.setOnClickListener {
            bannerNotice.visibility = View.GONE
        }
    }

    // Tạo danh sách email mẫu để hiển thị
    private fun getSampleEmails(): List<Email> {
        return listOf(
            Email(
                senderName = "Edurila.com",
                subject = "$19 Only (First 10 spots) - Bestselling...",
                description = "Are you looking to Learn Web Designin...",
                time = "12:34 PM",
                avatarColor = Color.parseColor("#4285F4"),
                avatarInitial = "E",
                isImportant = true
            ),
            Email(
                senderName = "Chris Abad",
                subject = "Help make Campaign Monitor better",
                description = "Let us know your thoughts! No Images...",
                time = "11:22 AM",
                avatarColor = Color.parseColor("#FF9800"),
                avatarInitial = "C",
                isImportant = false
            ),
            Email(
                senderName = "Tuto.com",
                subject = "8h de formation gratuite et les nouvea...",
                description = "Photoshop, SEO, Blender, CSS, WordPre...",
                time = "11:04 AM",
                avatarColor = Color.parseColor("#34A853"),
                avatarInitial = "T",
                isImportant = true
            ),
            Email(
                senderName = "support",
                subject = "Société Ovh : suivi de vos services - hp...",
                description = "SAS OVH - http://www.ovh.com 2 rue K...",
                time = "10:26 AM",
                avatarColor = Color.parseColor("#9E9E9E"),
                avatarInitial = "S",
                isImportant = false
            ),
            Email(
                senderName = "Matt from Ionic",
                subject = "The New Ionic Creator Is Here!",
                description = "Announcing the all-new Creator, build...",
                time = "10:15 AM",
                avatarColor = Color.parseColor("#34A853"),
                avatarInitial = "M",
                isImportant = true
            )
        )
    }
}