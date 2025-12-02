package com.example.ex1

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Activity để thêm sinh viên mới vào danh sách
 */
class AddStudentActivity : AppCompatActivity() {
    private lateinit var editTxtMSSV: EditText
    private lateinit var editTxtHoVaTen: EditText
    private lateinit var editTxtSoDienThoai: EditText
    private lateinit var editTxtDiaChi: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_student)

        // Xử lý window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Thiết lập action bar title
        supportActionBar?.title = "Thêm sinh viên"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Khởi tạo các view
        initViews()
        // Thiết lập sự kiện
        setupListeners()
    }

    /**
     * Khởi tạo và ánh xạ các view từ layout
     */
    private fun initViews() {
        editTxtMSSV = findViewById(R.id.editTxtMSSV)
        editTxtHoVaTen = findViewById(R.id.editTxtHoVaTen)
        editTxtSoDienThoai = findViewById(R.id.editTxtSoDienThoai)
        editTxtDiaChi = findViewById(R.id.editTxtDiaChi)
        btnSave = findViewById(R.id.btnSave)
    }

    /**
     * Thiết lập các sự kiện
     */
    private fun setupListeners() {
        btnSave.setOnClickListener {
            saveStudent()
        }
    }

    /**
     * Lưu thông tin sinh viên và trả về MainActivity
     */
    private fun saveStudent() {
        val mssv = editTxtMSSV.text.toString().trim()
        val hoVaTen = editTxtHoVaTen.text.toString().trim()
        val soDienThoai = editTxtSoDienThoai.text.toString().trim()
        val diaChi = editTxtDiaChi.text.toString().trim()

        // Kiểm tra dữ liệu đầu vào
        if (mssv.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập MSSV", Toast.LENGTH_SHORT).show()
            editTxtMSSV.requestFocus()
            return
        }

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

        // Tạo sinh viên mới
        val student = Student(mssv, hoVaTen, soDienThoai, diaChi)

        // Trả kết quả về MainActivity
        intent.putExtra("student", student)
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
