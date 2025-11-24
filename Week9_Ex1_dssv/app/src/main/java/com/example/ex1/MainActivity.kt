package com.example.ex1

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


 //Activity chính của ứng dụng quản lý sinh viên
 //Cho phép thêm, xóa, cập nhật thông tin sinh viên
class MainActivity : AppCompatActivity() {
    // Khai báo các view trong layout
    private lateinit var editTxtMSSV: EditText
    private lateinit var editTxtHoVaTen: EditText
    private lateinit var btnAdd: Button
    private lateinit var btnUpdate: Button
    private lateinit var listViewStudent: ListView
    
    // Danh sách sinh viên
    private val students = mutableListOf<Student>()
    // Adapter cho ListView
    private lateinit var adapter: StudentAdapter
    // Sinh viên đang được chọn để cập nhật
    private var selectedStudent: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        // Xử lý window insets để tránh bị che bởi system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Khởi tạo các view
        initViews()
        // Thiết lập adapter cho ListView
        setupAdapter()
        // Khởi tạo dữ liệu mẫu
        initSampleData()
        // Thiết lập các sự kiện click
        setupListeners()
    }

    
     // Khởi tạo và ánh xạ các view từ layout
     
    private fun initViews() {
        editTxtMSSV = findViewById(R.id.editTxtMSSV)
        editTxtHoVaTen = findViewById(R.id.editTxtHoVaTen)
        btnAdd = findViewById(R.id.btnAdd)
        btnUpdate = findViewById(R.id.btnUpdate)
        listViewStudent = findViewById(R.id.ListViewStudent)
    }

    
     //Khởi tạo dữ liệu mẫu cho danh sách sinh viên
     
    private fun initSampleData() {
        students.add(Student("20200001", "Nguyễn Văn A"))
        students.add(Student("20200002", "Trần Thị B"))
        students.add(Student("20200003", "Lê Văn C"))
        students.add(Student("20200004", "Phạm Thị D"))
        students.add(Student("20200005", "Hoàng Văn E"))
        students.add(Student("20200006", "Vũ Thị F"))
        students.add(Student("20200007", "Đặng Văn G"))
        students.add(Student("20200008", "Bùi Thị H"))
        students.add(Student("20200009", "Hồ Văn I"))
        adapter.notifyDataSetChanged()
    }

    
     //Thiết lập adapter cho ListView với các callback xử lý xóa và click vào item
     
    private fun setupAdapter() {
        adapter = StudentAdapter(
            students = students,
            // Xử lý khi người dùng nhấn nút xóa
            onDeleteClick = { position ->
                students.removeAt(position)
                adapter.notifyDataSetChanged()
                clearInputs()
            },
            // Xử lý khi người dùng click vào một item trong danh sách
            onItemClick = { student ->
                selectedStudent = student
                // Hiển thị thông tin sinh viên vào các EditText
                editTxtMSSV.setText(student.mssv)
                editTxtHoVaTen.setText(student.hoVaTen)
                // Vô hiệu hóa EditText MSSV khi đang cập nhật (không cho phép thay đổi MSSV)
                editTxtMSSV.isEnabled = false
            }
        )
        listViewStudent.adapter = adapter
    }

    
      //Thiết lập các sự kiện click cho các nút Add và Update
     
    private fun setupListeners() {
        // Xử lý khi nhấn nút Add
        btnAdd.setOnClickListener {
            val mssv = editTxtMSSV.text.toString().trim()
            val hoVaTen = editTxtHoVaTen.text.toString().trim()

            // Kiểm tra dữ liệu đầu vào có rỗng không
            if (mssv.isEmpty() || hoVaTen.isEmpty()) {
                return@setOnClickListener
            }

            // Kiểm tra MSSV đã tồn tại chưa (không cho phép trùng MSSV)
            if (students.any { it.mssv == mssv }) {
                return@setOnClickListener
            }

            // Thêm sinh viên mới vào danh sách
            students.add(Student(mssv, hoVaTen))
            adapter.notifyDataSetChanged()
            clearInputs()
        }

        // Xử lý khi nhấn nút Update
        btnUpdate.setOnClickListener {
            // Kiểm tra có sinh viên nào đang được chọn không
            val student = selectedStudent ?: return@setOnClickListener
            val hoVaTen = editTxtHoVaTen.text.toString().trim()

            // Kiểm tra họ tên có rỗng không
            if (hoVaTen.isEmpty()) {
                return@setOnClickListener
            }

            // Cập nhật họ tên của sinh viên
            student.hoVaTen = hoVaTen
            adapter.notifyDataSetChanged()
            clearInputs()
        }
    }

    
    //Xóa dữ liệu trong các EditText và reset trạng thái
     
    private fun clearInputs() {
        editTxtMSSV.text.clear()
        editTxtHoVaTen.text.clear()
        editTxtMSSV.isEnabled = true
        selectedStudent = null
    }
}