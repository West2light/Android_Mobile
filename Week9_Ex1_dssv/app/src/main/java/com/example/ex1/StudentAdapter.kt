package com.example.ex1

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ex1.databinding.ItemStudentBinding

/**
 * Adapter cho RecyclerView hiển thị danh sách sinh viên
 * @param students Danh sách sinh viên cần hiển thị
 * @param onDeleteClick Callback được gọi khi người dùng nhấn nút xóa
 * @param onItemClick Callback được gọi khi người dùng click vào một item
 */
class StudentAdapter(
    private var students: MutableList<Student>,
    private val onDeleteClick: (Student) -> Unit,
    private val onItemClick: (Student) -> Unit
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    /**
     * ViewHolder sử dụng View Binding để giữ reference đến các view
     */
    class StudentViewHolder(val binding: ItemStudentBinding) : 
        RecyclerView.ViewHolder(binding.root)

    /**
     * Tạo ViewHolder mới khi RecyclerView cần
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val binding = ItemStudentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StudentViewHolder(binding)
    }

    /**
     * Gắn dữ liệu vào ViewHolder tại vị trí position
     */
    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = students[position]
        
        // Hiển thị thông tin sinh viên
        holder.binding.txtHoVaTen.text = student.hoVaTen
        holder.binding.txtMSSV.text = student.mssv
        
        // Xử lý sự kiện click vào nút xóa
        holder.binding.btnDelete.setOnClickListener {
            onDeleteClick(student)
        }
        
        // Xử lý sự kiện click vào toàn bộ item
        holder.binding.root.setOnClickListener {
            onItemClick(student)
        }
    }

    /**
     * Trả về số lượng item trong danh sách
     */
    override fun getItemCount(): Int = students.size

    /**
     * Cập nhật danh sách sinh viên và refresh RecyclerView
     */
    fun updateStudents(newStudents: MutableList<Student>) {
        students = newStudents
        notifyDataSetChanged()
    }
}
