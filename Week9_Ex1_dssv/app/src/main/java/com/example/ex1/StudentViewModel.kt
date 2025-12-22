package com.example.ex1

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel dùng để quản lý và chia sẻ dữ liệu sinh viên giữa các Fragment
 * Sử dụng LiveData để các Fragment có thể quan sát (observe) sự thay đổi dữ liệu
 */
class StudentViewModel : ViewModel() {
    
    // LiveData private để chỉ ViewModel có thể cập nhật
    private val _students = MutableLiveData<MutableList<Student>>(mutableListOf())
    
    // LiveData public để các Fragment có thể observe
    val students: LiveData<MutableList<Student>> = _students
    
    init {
        // Khởi tạo dữ liệu mẫu khi ViewModel được tạo
        initSampleData()
    }
    
    /**
     * Khởi tạo danh sách sinh viên mẫu
     */
    private fun initSampleData() {
        val sampleStudents = mutableListOf(
            Student("20200001", "Nguyễn Văn A"),
            Student("20200002", "Trần Thị B"),
            Student("20200003", "Lê Văn C"),
            Student("20200004", "Phạm Thị D"),
            Student("20200005", "Hoàng Văn E"),
            Student("20200006", "Vũ Thị F"),
            Student("20200007", "Đặng Văn G"),
            Student("20200008", "Bùi Thị H"),
            Student("20200009", "Hồ Văn I")
        )
        _students.value = sampleStudents
    }
    
    /**
     * Thêm sinh viên mới vào danh sách
     * @param student Sinh viên cần thêm
     * @return true nếu thêm thành công, false nếu MSSV đã tồn tại
     */
    fun addStudent(student: Student): Boolean {
        val currentList = _students.value ?: mutableListOf()
        
        // Kiểm tra MSSV đã tồn tại chưa
        if (currentList.any { it.mssv == student.mssv }) {
            return false
        }
        
        // Thêm sinh viên mới
        currentList.add(student)
        _students.value = currentList // Trigger LiveData update
        return true
    }
    
    /**
     * Cập nhật thông tin sinh viên
     * @param mssv MSSV của sinh viên cần cập nhật
     * @param newName Họ tên mới
     * @return true nếu cập nhật thành công, false nếu không tìm thấy sinh viên
     */
    fun updateStudent(mssv: String, newName: String): Boolean {
        val currentList = _students.value ?: return false
        
        // Tìm sinh viên theo MSSV
        val student = currentList.find { it.mssv == mssv } ?: return false
        
        // Cập nhật họ tên
        student.hoVaTen = newName
        _students.value = currentList // Trigger LiveData update
        return true
    }
    
    /**
     * Xóa sinh viên khỏi danh sách
     * @param student Sinh viên cần xóa
     */
    fun deleteStudent(student: Student) {
        val currentList = _students.value ?: return
        currentList.remove(student)
        _students.value = currentList // Trigger LiveData update
    }
    
    /**
     * Kiểm tra MSSV đã tồn tại chưa
     * @param mssv MSSV cần kiểm tra
     * @return true nếu MSSV đã tồn tại
     */
    fun isStudentExists(mssv: String): Boolean {
        return _students.value?.any { it.mssv == mssv } ?: false
    }
}
