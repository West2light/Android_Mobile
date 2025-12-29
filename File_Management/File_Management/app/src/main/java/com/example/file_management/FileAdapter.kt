package com.example.file_management

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.io.File

/**
 * Adapter cho RecyclerView hiển thị danh sách file và thư mục
 */
class FileAdapter(
    private val files: MutableList<File>,
    private val onItemClick: (File) -> Unit,
    private val onItemLongClick: (File, View) -> Unit
) : RecyclerView.Adapter<FileAdapter.FileViewHolder>() {

    class FileViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageViewIcon: ImageView = itemView.findViewById(R.id.imageViewIcon)
        val textViewFileName: TextView = itemView.findViewById(R.id.textViewFileName)
        val textViewFileInfo: TextView = itemView.findViewById(R.id.textViewFileInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_file, parent, false)
        return FileViewHolder(view)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val file = files[position]

        // Hiển thị tên file/thư mục
        holder.textViewFileName.text = file.name

        // Hiển thị thông tin
        if (file.isDirectory) {
            holder.imageViewIcon.setImageResource(android.R.drawable.ic_menu_agenda)
            val fileCount = file.listFiles()?.size ?: 0
            holder.textViewFileInfo.text = "$fileCount mục"
        } else {
            // Xác định icon dựa trên extension
            when (file.extension.lowercase()) {
                "txt" -> holder.imageViewIcon.setImageResource(android.R.drawable.ic_menu_edit)
                "jpg", "jpeg", "png", "bmp" -> holder.imageViewIcon.setImageResource(android.R.drawable.ic_menu_gallery)
                else -> holder.imageViewIcon.setImageResource(android.R.drawable.ic_menu_view)
            }
            
            // Hiển thị kích thước file
            val size = file.length()
            val sizeText = when {
                size < 1024 -> "$size B"
                size < 1024 * 1024 -> "${size / 1024} KB"
                else -> "${size / (1024 * 1024)} MB"
            }
            holder.textViewFileInfo.text = sizeText
        }

        // Xử lý click
        holder.itemView.setOnClickListener {
            onItemClick(file)
        }

        // Xử lý long click để hiển thị context menu
        holder.itemView.setOnLongClickListener {
            onItemLongClick(file, it)
            true
        }
    }

    override fun getItemCount(): Int = files.size

    fun updateFiles(newFiles: List<File>) {
        files.clear()
        files.addAll(newFiles)
        notifyDataSetChanged()
    }
}

