package com.example.ex1

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Activity chính của ứng dụng quản lý sinh viên
 * Hiển thị danh sách sinh viên và cho phép xem chi tiết
 */
class MainActivity : AppCompatActivity() {
    // Khai báo các view trong layout
    private lateinit var listViewStudent: ListView
    
    // Danh sách sinh viên
    private val students = mutableListOf<Student>()
    // Adapter cho ListView
    private lateinit var adapter: StudentAdapter

    // Activity Result Launcher để nhận kết quả từ AddStudentActivity
    private val addStudentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.getParcelableExtra<Student>("student")?.let { student ->
                students.add(student)
                adapter.notifyDataSetChanged()
            }
        }
    }

    // Activity Result Launcher để nhận kết quả từ StudentDetailActivity
    private val studentDetailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val action = result.data?.getStringExtra("action")
            val position = result.data?.getIntExtra("position", -1) ?: -1
            
            when (action) {
                "update" -> {
                    result.data?.getParcelableExtra<Student>("student")?.let { updatedStudent ->
                        if (position >= 0 && position < students.size) {
                            students[position] = updatedStudent
                            adapter.notifyDataSetChanged()
                        }
                    }
                }
                "delete" -> {
                    if (position >= 0 && position < students.size) {
                        students.removeAt(position)
                        adapter.notifyDataSetChanged()
                    }
                }
            }
        }
    }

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
    }

    /**
     * Khởi tạo và ánh xạ các view từ layout
     */
    private fun initViews() {
        listViewStudent = findViewById(R.id.ListViewStudent)
    }

    /**
     * Khởi tạo dữ liệu mẫu cho danh sách sinh viên
     */
    private fun initSampleData() {
        students.add(Student("20200001", "Nguyễn Văn A", "0901234567", "Hà Nội"))
        students.add(Student("20200002", "Trần Thị B", "0901234568", "Hồ Chí Minh"))
        students.add(Student("20200003", "Lê Văn C", "0901234569", "Đà Nẵng"))
        students.add(Student("20200004", "Phạm Thị D", "0901234570", "Hải Phòng"))
        students.add(Student("20200005", "Hoàng Văn E", "0901234571", "Cần Thơ"))
        adapter.notifyDataSetChanged()
    }

    /**
     * Thiết lập adapter cho ListView với callback xử lý click vào item
     */
    private fun setupAdapter() {
        adapter = StudentAdapter(
            students = students,
            // Xử lý khi người dùng nhấn nút xóa
            onDeleteClick = { position ->
                // Không sử dụng delete button trong item nữa
            },
            // Xử lý khi người dùng click vào một item trong danh sách
            onItemClick = { student ->
                // Mở activity chi tiết sinh viên
                val position = students.indexOf(student)
                val intent = Intent(this, StudentDetailActivity::class.java).apply {
                    putExtra("student", student)
                    putExtra("position", position)
                }
                studentDetailLauncher.launch(intent)
            }
        )
        listViewStudent.adapter = adapter
    }

    /**
     * Tạo Options Menu
     */
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    /**
     * Xử lý sự kiện khi chọn item trong Options Menu
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_add_student -> {
                // Mở activity thêm sinh viên
                val intent = Intent(this, AddStudentActivity::class.java)
                addStudentLauncher.launch(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}