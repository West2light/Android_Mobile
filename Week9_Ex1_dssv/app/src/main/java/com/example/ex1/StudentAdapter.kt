package com.example.ex1

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.TextView


    //Adapter tùy chỉnh cho ListView hiển thị danh sách sinh viên
    //@param students Danh sách sinh viên cần hiển thị
    //@param onDeleteClick Callback được gọi khi người dùng nhấn nút xóa
    //@param onItemClick Callback được gọi khi người dùng click vào một item
 
class StudentAdapter(
    private val students: MutableList<Student>,
    private val onDeleteClick: (Int) -> Unit,
    private val onItemClick: (Student) -> Unit
) : BaseAdapter() {

    
     //Trả về số lượng item trong danh sách
     
    override fun getCount(): Int = students.size

    
     //Trả về sinh viên tại vị trí position
     
    override fun getItem(position: Int): Student = students[position]

    
     //Trả về ID của item tại vị trí position
     
    override fun getItemId(position: Int): Long = position.toLong()

    
      //Tạo và trả về view cho mỗi item trong ListView
      //@param position Vị trí của item trong danh sách
      //@param convertView View được tái sử dụng (nếu có)
      //@param parent ViewGroup chứa view này
     
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        // Tái sử dụng view nếu có, nếu không thì tạo mới
        val view = convertView ?: LayoutInflater.from(parent?.context)
            .inflate(R.layout.item_student, parent, false)

        // Lấy thông tin sinh viên tại vị trí position
        val student = students[position]
        
        // Ánh xạ các view trong item layout
        val txtHoVaTen = view.findViewById<TextView>(R.id.txtHoVaTen)
        val txtMSSV = view.findViewById<TextView>(R.id.txtMSSV)
        val btnDelete = view.findViewById<ImageButton>(R.id.btnDelete)

        // Hiển thị thông tin sinh viên lên view
        txtHoVaTen.text = student.hoVaTen
        txtMSSV.text = student.mssv

        // Xử lý sự kiện click vào nút xóa
        btnDelete.setOnClickListener {
            onDeleteClick(position)
        }

        // Xử lý sự kiện click vào toàn bộ item
        view.setOnClickListener {
            onItemClick(student)
        }

        return view
    }
}

