package com.example.ex1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * ViewModel dùng để quản lý và chia sẻ dữ liệu sinh viên giữa các Fragment
 * Sử dụng SQLite database để lưu trữ dữ liệu bền vững
 * Kế thừa AndroidViewModel để có thể truy cập Application Context
 */
class StudentViewModel(application: Application) : AndroidViewModel(application) {
    
    // Database helper để thao tác với SQLite
    private val dbHelper: StudentDatabaseHelper = StudentDatabaseHelper(application)
    
    // LiveData private để chỉ ViewModel có thể cập nhật
    private val _students = MutableLiveData<MutableList<Student>>()
    
    // LiveData public để các Fragment có thể observe
    val students: LiveData<MutableList<Student>> = _students
    
    init {
        // Tải dữ liệu từ database khi ViewModel được khởi tạo
        loadStudentsFromDatabase()
    }
    
    /**
     * Tải danh sách sinh viên từ database SQLite
     */
    private fun loadStudentsFromDatabase() {
        _students.value = dbHelper.getAllStudents()
    }
    
    /**
     * Làm mới dữ liệu từ database
     * Gọi hàm này sau khi thực hiện các thao tác CRUD để cập nhật UI
     */
    fun refreshData() {
        loadStudentsFromDatabase()
    }
    
    /**
     * Thêm sinh viên mới vào database
     * @param student Sinh viên cần thêm
     * @return true nếu thêm thành công, false nếu MSSV đã tồn tại
     */
    fun addStudent(student: Student): Boolean {
        val success = dbHelper.addStudent(student)
        if (success) {
            // Cập nhật LiveData sau khi thêm thành công
            refreshData()
        }
        return success
    }
    
    /**
     * Cập nhật thông tin sinh viên
     * @param mssv MSSV của sinh viên cần cập nhật
     * @param newName Họ tên mới
     * @return true nếu cập nhật thành công, false nếu không tìm thấy sinh viên
     */
    fun updateStudent(mssv: String, newName: String): Boolean {
        val success = dbHelper.updateStudent(mssv, newName)
        if (success) {
            // Cập nhật LiveData sau khi cập nhật thành công
            refreshData()
        }
        return success
    }
    
    /**
     * Xóa sinh viên khỏi database
     * @param student Sinh viên cần xóa
     */
    fun deleteStudent(student: Student) {
        dbHelper.deleteStudent(student.mssv)
        // Cập nhật LiveData sau khi xóa
        refreshData()
    }
    
    /**
     * Kiểm tra MSSV đã tồn tại chưa
     * @param mssv MSSV cần kiểm tra
     * @return true nếu MSSV đã tồn tại
     */
    fun isStudentExists(mssv: String): Boolean {
        return dbHelper.isStudentExists(mssv)
    }
    
    /**
     * Đóng database khi ViewModel bị hủy
     */
    override fun onCleared() {
        super.onCleared()
        dbHelper.close()
    }
}
