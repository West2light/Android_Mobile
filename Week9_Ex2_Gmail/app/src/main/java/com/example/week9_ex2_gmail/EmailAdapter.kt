package com.example.week9_ex2_gmail

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Adapter để hiển thị danh sách email trong RecyclerView
class EmailAdapter(private val emails: List<Email>) : RecyclerView.Adapter<EmailAdapter.EmailViewHolder>() {

    // ViewHolder chứa các view của một item email
    class EmailViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val avatarText: TextView = itemView.findViewById(R.id.avatarText)
        val senderName: TextView = itemView.findViewById(R.id.senderName)
        val subject: TextView = itemView.findViewById(R.id.subject)
        val description: TextView = itemView.findViewById(R.id.description)
        val time: TextView = itemView.findViewById(R.id.time)
        val starIcon: ImageView = itemView.findViewById(R.id.imageViewStar)
        val importantMarker: ImageView = itemView.findViewById(R.id.importantMarker)
    }

    // Tạo ViewHolder mới khi cần
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmailViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.email_item, parent, false)
        return EmailViewHolder(view)
    }

    // Gắn dữ liệu email vào ViewHolder tại vị trí position
    override fun onBindViewHolder(holder: EmailViewHolder, position: Int) {
        val email = emails[position]
        
        // Thiết lập avatar với chữ cái đầu và màu nền
        holder.avatarText.text = email.avatarInitial
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(email.avatarColor)
        }
        holder.avatarText.background = drawable
        
        // Gán dữ liệu vào các TextView
        holder.senderName.text = email.senderName
        holder.subject.text = email.subject
        holder.description.text = email.description
        holder.time.text = email.time
        
        // Hiển thị/ẩn dấu đánh dấu email quan trọng
        holder.importantMarker.visibility = if (email.isImportant) View.VISIBLE else View.GONE
    }

    // Trả về tổng số email trong danh sách
    override fun getItemCount() = emails.size
}

