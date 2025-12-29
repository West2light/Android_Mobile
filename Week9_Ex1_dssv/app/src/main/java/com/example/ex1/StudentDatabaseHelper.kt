package com.example.ex1

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * SQLiteOpenHelper để quản lý cơ sở dữ liệu SQLite cho ứng dụng quản lý sinh viên
 * Lớp này chịu trách nhiệm tạo, nâng cấp database và cung cấp các phương thức CRUD
 */
class StudentDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        // Tên database và phiên bản
        private const val DATABASE_NAME = "student_database.db"
        private const val DATABASE_VERSION = 1

        // Tên bảng và các cột
        const val TABLE_STUDENTS = "students"
        const val COLUMN_ID = "id"
        const val COLUMN_MSSV = "mssv"
        const val COLUMN_HO_VA_TEN = "ho_va_ten"

        // Câu lệnh SQL tạo bảng
        private const val SQL_CREATE_TABLE = """
            CREATE TABLE $TABLE_STUDENTS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_MSSV TEXT UNIQUE NOT NULL,
                $COLUMN_HO_VA_TEN TEXT NOT NULL
            )
        """

        // Câu lệnh SQL xóa bảng
        private const val SQL_DROP_TABLE = "DROP TABLE IF EXISTS $TABLE_STUDENTS"
    }

    /**
     * Được gọi khi database được tạo lần đầu tiên
     * Tạo bảng students và thêm dữ liệu mẫu
     */
    override fun onCreate(db: SQLiteDatabase) {
        // Tạo bảng students
        db.execSQL(SQL_CREATE_TABLE)
        
        // Thêm dữ liệu mẫu
        insertSampleData(db)
    }

    /**
     * Được gọi khi phiên bản database tăng lên
     * Xóa bảng cũ và tạo bảng mới
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(SQL_DROP_TABLE)
        onCreate(db)
    }

    /**
     * Thêm dữ liệu sinh viên mẫu vào database
     */
    private fun insertSampleData(db: SQLiteDatabase) {
        val sampleStudents = listOf(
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

        sampleStudents.forEach { student ->
            val values = ContentValues().apply {
                put(COLUMN_MSSV, student.mssv)
                put(COLUMN_HO_VA_TEN, student.hoVaTen)
            }
            db.insert(TABLE_STUDENTS, null, values)
        }
    }

    /**
     * Lấy tất cả sinh viên từ database
     * @return Danh sách tất cả sinh viên
     */
    fun getAllStudents(): MutableList<Student> {
        val students = mutableListOf<Student>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_STUDENTS,
            arrayOf(COLUMN_MSSV, COLUMN_HO_VA_TEN),
            null, null, null, null,
            "$COLUMN_MSSV ASC" // Sắp xếp theo MSSV tăng dần
        )

        cursor.use {
            while (it.moveToNext()) {
                val mssv = it.getString(it.getColumnIndexOrThrow(COLUMN_MSSV))
                val hoVaTen = it.getString(it.getColumnIndexOrThrow(COLUMN_HO_VA_TEN))
                students.add(Student(mssv, hoVaTen))
            }
        }

        return students
    }

    /**
     * Thêm sinh viên mới vào database
     * @param student Sinh viên cần thêm
     * @return true nếu thêm thành công, false nếu MSSV đã tồn tại
     */
    fun addStudent(student: Student): Boolean {
        // Kiểm tra MSSV đã tồn tại chưa
        if (isStudentExists(student.mssv)) {
            return false
        }

        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_MSSV, student.mssv)
            put(COLUMN_HO_VA_TEN, student.hoVaTen)
        }

        val result = db.insert(TABLE_STUDENTS, null, values)
        return result != -1L
    }

    /**
     * Cập nhật thông tin sinh viên
     * @param mssv MSSV của sinh viên cần cập nhật
     * @param newName Họ tên mới
     * @return true nếu cập nhật thành công, false nếu không tìm thấy sinh viên
     */
    fun updateStudent(mssv: String, newName: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_HO_VA_TEN, newName)
        }

        val rowsAffected = db.update(
            TABLE_STUDENTS,
            values,
            "$COLUMN_MSSV = ?",
            arrayOf(mssv)
        )

        return rowsAffected > 0
    }

    /**
     * Xóa sinh viên khỏi database
     * @param mssv MSSV của sinh viên cần xóa
     * @return true nếu xóa thành công
     */
    fun deleteStudent(mssv: String): Boolean {
        val db = writableDatabase
        val rowsDeleted = db.delete(
            TABLE_STUDENTS,
            "$COLUMN_MSSV = ?",
            arrayOf(mssv)
        )
        return rowsDeleted > 0
    }

    /**
     * Kiểm tra MSSV đã tồn tại trong database chưa
     * @param mssv MSSV cần kiểm tra
     * @return true nếu MSSV đã tồn tại
     */
    fun isStudentExists(mssv: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_STUDENTS,
            arrayOf(COLUMN_MSSV),
            "$COLUMN_MSSV = ?",
            arrayOf(mssv),
            null, null, null
        )

        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    /**
     * Lấy thông tin sinh viên theo MSSV
     * @param mssv MSSV của sinh viên cần tìm
     * @return Sinh viên nếu tìm thấy, null nếu không
     */
    fun getStudentByMssv(mssv: String): Student? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_STUDENTS,
            arrayOf(COLUMN_MSSV, COLUMN_HO_VA_TEN),
            "$COLUMN_MSSV = ?",
            arrayOf(mssv),
            null, null, null
        )

        var student: Student? = null
        cursor.use {
            if (it.moveToFirst()) {
                val hoVaTen = it.getString(it.getColumnIndexOrThrow(COLUMN_HO_VA_TEN))
                student = Student(mssv, hoVaTen)
            }
        }

        return student
    }
}
