package com.example.ex1

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Activity hiển thị chi tiết thông tin sinh viên
 * Cho phép cập nhật và xóa sinh viên
 */
class StudentDetailActivity : AppCompatActivity() {
    private lateinit var txtMSSV: TextView
    private lateinit var editTxtHoVaTen: EditText
    private lateinit var editTxtSoDienThoai: EditText
    private lateinit var editTxtDiaChi: EditText
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button

    private lateinit var student: Student
    private var position: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_detail)

        // Xử lý window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Thiết lập action bar title
        supportActionBar?.title = "Chi tiết sinh viên"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Lấy dữ liệu sinh viên từ Intent
        student = intent.getParcelableExtra<Student>("student") ?: run {
            finish()
            return
        }
        position = intent.getIntExtra("position", -1)

        // Khởi tạo các view
        initViews()
        // Hiển thị thông tin sinh viên
        displayStudentInfo()
        // Thiết lập sự kiện
        setupListeners()
    }

    /**
     * Khởi tạo và ánh xạ các view từ layout
     */
    private fun initViews() {
        txtMSSV = findViewById(R.id.txtMSSV)
        editTxtHoVaTen = findViewById(R.id.editTxtHoVaTen)
        editTxtSoDienThoai = findViewById(R.id.editTxtSoDienThoai)
        editTxtDiaChi = findViewById(R.id.editTxtDiaChi)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnDelete = findViewById(R.id.btnDelete)
    }

    /**
     * Hiển thị thông tin sinh viên lên các view
     */
    private fun displayStudentInfo() {
        txtMSSV.text = student.mssv
        editTxtHoVaTen.setText(student.hoVaTen)
        editTxtSoDienThoai.setText(student.soDienThoai)
        editTxtDiaChi.setText(student.diaChi)
    }

    /**
     * Thiết lập các sự kiện
     */
    private fun setupListeners() {
        btnUpdate.setOnClickListener {
            updateStudent()
        }

        btnDelete.setOnClickListener {
            confirmDelete()
        }
    }

    /**
     * Cập nhật thông tin sinh viên
     */
    private fun updateStudent() {
        val hoVaTen = editTxtHoVaTen.text.toString().trim()
        val soDienThoai = editTxtSoDienThoai.text.toString().trim()
        val diaChi = editTxtDiaChi.text.toString().trim()

        // Kiểm tra dữ liệu đầu vào
        if (hoVaTen.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập họ tên", Toast.LENGTH_SHORT).show()
            editTxtHoVaTen.requestFocus()
            return
        }

        if (soDienThoai.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show()
            editTxtSoDienThoai.requestFocus()
            return
        }

        if (diaChi.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập địa chỉ", Toast.LENGTH_SHORT).show()
            editTxtDiaChi.requestFocus()
            return
        }

        // Cập nhật thông tin sinh viên
        val updatedStudent = Student(student.mssv, hoVaTen, soDienThoai, diaChi)

        // Trả kết quả về MainActivity
        intent.putExtra("action", "update")
        intent.putExtra("student", updatedStudent)
        intent.putExtra("position", position)
        setResult(RESULT_OK, intent)
        finish()
    }

    /**
     * Hiển thị dialog xác nhận xóa
     */
    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa sinh viên ${student.hoVaTen}?")
            .setPositiveButton("Xóa") { _, _ ->
                deleteStudent()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    /**
     * Xóa sinh viên
     */
    private fun deleteStudent() {
        // Trả kết quả về MainActivity
        intent.putExtra("action", "delete")
        intent.putExtra("position", position)
        setResult(RESULT_OK, intent)
        finish()
    }

    /**
     * Xử lý nút back trên action bar
     */
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
