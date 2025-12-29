# BÁO CÁO BÀI TẬP QUẢN LÝ SINH VIÊN VỚI SQLITE

## THÔNG TIN SINH VIÊN

**Họ và tên:** [Điền họ tên sinh viên]  
**MSSV:** [Điền mã số sinh viên]  
**Lớp:** [Điền lớp]

---

## MÔ TẢ BÀI TẬP

Cập nhật ứng dụng Quản lý sinh viên để lưu dữ liệu sinh viên vào cơ sở dữ liệu SQLite, thay vì lưu trong bộ nhớ (in-memory).

**Yêu cầu đã thực hiện:**
- ✅ Tạo cơ sở dữ liệu SQLite để lưu trữ thông tin sinh viên
- ✅ Thực hiện các thao tác CRUD (Create, Read, Update, Delete)
- ✅ Dữ liệu được lưu trữ bền vững, không mất khi đóng ứng dụng
- ✅ Tích hợp với kiến trúc Fragment + ViewModel + Navigation có sẵn

---

## KIẾN TRÚC ỨNG DỤNG

### Sơ đồ kiến trúc:

```
┌─────────────────────────────────────────────────────┐
│                    MainActivity                      │
│              (NavHostFragment Container)             │
└─────────────────────────────────────────────────────┘
                          │
         ┌────────────────┼────────────────┐
         ▼                ▼                ▼
┌─────────────────┐ ┌──────────────┐ ┌─────────────────┐
│StudentListFragment│ │AddStudentFragment│ │UpdateStudentFragment│
└─────────────────┘ └──────────────┘ └─────────────────┘
         │                │                │
         └────────────────┼────────────────┘
                          ▼
              ┌───────────────────────┐
              │    StudentViewModel   │
              │   (AndroidViewModel)  │
              └───────────────────────┘
                          │
                          ▼
              ┌───────────────────────┐
              │ StudentDatabaseHelper │
              │   (SQLiteOpenHelper)  │
              └───────────────────────┘
                          │
                          ▼
              ┌───────────────────────┐
              │   SQLite Database     │
              │ (student_database.db) │
              └───────────────────────┘
```

### Các thành phần chính:

| Thành phần | Mô tả |
|------------|-------|
| `StudentDatabaseHelper` | Lớp kế thừa SQLiteOpenHelper, quản lý database và thao tác CRUD |
| `StudentViewModel` | Kế thừa AndroidViewModel, làm cầu nối giữa UI và Database |
| `Student` | Data class chứa thông tin sinh viên (MSSV, Họ tên) |
| Các Fragment | Giao diện người dùng: danh sách, thêm, cập nhật sinh viên |

---

## CẤU TRÚC DATABASE

### Bảng `students`:

| Cột | Kiểu dữ liệu | Mô tả |
|-----|-------------|-------|
| `id` | INTEGER PRIMARY KEY AUTOINCREMENT | Khóa chính tự tăng |
| `mssv` | TEXT UNIQUE NOT NULL | Mã số sinh viên (duy nhất) |
| `ho_va_ten` | TEXT NOT NULL | Họ và tên sinh viên |

### Câu lệnh SQL tạo bảng:

```sql
CREATE TABLE students (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    mssv TEXT UNIQUE NOT NULL,
    ho_va_ten TEXT NOT NULL
)
```

---

## NỘI DUNG CÁC FILE MÃ NGUỒN

### 1. StudentDatabaseHelper.kt (MỚI)

```kotlin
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
```

### 2. StudentViewModel.kt (CẬP NHẬT)

```kotlin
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
```

### 3. Student.kt (KHÔNG THAY ĐỔI)

```kotlin
package com.example.ex1

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Data class đại diện cho thông tin của một sinh viên
// Sử dụng Parcelable để có thể truyền dữ liệu giữa các Fragment thông qua Safe Args
@Parcelize
data class Student(
    var mssv: String,
    var hoVaTen: String
) : Parcelable
```

---

## CÁC PHƯƠNG THỨC CRUD

### 1. CREATE (Thêm sinh viên)

```kotlin
fun addStudent(student: Student): Boolean {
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
```

### 2. READ (Đọc danh sách sinh viên)

```kotlin
fun getAllStudents(): MutableList<Student> {
    val students = mutableListOf<Student>()
    val db = readableDatabase

    val cursor = db.query(
        TABLE_STUDENTS,
        arrayOf(COLUMN_MSSV, COLUMN_HO_VA_TEN),
        null, null, null, null,
        "$COLUMN_MSSV ASC"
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
```

### 3. UPDATE (Cập nhật sinh viên)

```kotlin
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
```

### 4. DELETE (Xóa sinh viên)

```kotlin
fun deleteStudent(mssv: String): Boolean {
    val db = writableDatabase
    val rowsDeleted = db.delete(
        TABLE_STUDENTS,
        "$COLUMN_MSSV = ?",
        arrayOf(mssv)
    )
    return rowsDeleted > 0
}
```

---

## SO SÁNH TRƯỚC VÀ SAU KHI CẬP NHẬT

| Đặc điểm | Trước (In-Memory) | Sau (SQLite) |
|----------|-------------------|--------------|
| **Lưu trữ** | MutableLiveData trong RAM | SQLite Database |
| **Bền vững** | ❌ Mất khi đóng app | ✅ Lưu vĩnh viễn |
| **ViewModel** | Kế thừa ViewModel | Kế thừa AndroidViewModel |
| **Context** | Không cần | Cần Application Context |
| **Hiệu suất** | Nhanh hơn | Chậm hơn một chút |
| **Dung lượng** | Giới hạn bởi RAM | Giới hạn bởi bộ nhớ thiết bị |

---

## ẢNH CHỤP MÀN HÌNH KẾT QUẢ CHẠY THỬ

### 1. Màn hình Danh sách sinh viên

**[Chèn ảnh chụp toàn màn hình ở đây]**

_Mô tả: Hiển thị danh sách sinh viên được tải từ database SQLite._

---

### 2. Màn hình Thêm sinh viên mới

**[Chèn ảnh chụp toàn màn hình ở đây]**

_Mô tả: Form thêm sinh viên mới. Dữ liệu sẽ được lưu vào SQLite._

---

### 3. Màn hình Danh sách sau khi thêm

**[Chèn ảnh chụp toàn màn hình ở đây]**

_Mô tả: Sinh viên mới đã được thêm vào database và hiển thị trong danh sách._

---

### 4. Kiểm tra dữ liệu vẫn còn sau khi đóng app

**[Chèn ảnh chụp toàn màn hình ở đây]**

_Mô tả: Đóng app và mở lại - dữ liệu vẫn được giữ nguyên từ SQLite._

---

## KẾT LUẬN

Bài tập đã hoàn thành đầy đủ các yêu cầu:

✅ Tạo cơ sở dữ liệu SQLite với bảng `students`  
✅ Thực hiện đầy đủ các thao tác CRUD  
✅ Dữ liệu được lưu trữ bền vững  
✅ Tích hợp hoàn hảo với kiến trúc ViewModel + Fragment  
✅ Code có comment tiếng Việt đầy đủ  

**Ưu điểm của giải pháp:**
- Dữ liệu không bị mất khi đóng ứng dụng
- Dễ dàng mở rộng để thêm các trường thông tin khác
- Có thể truy vấn dữ liệu linh hoạt với SQL
- Tương thích với kiến trúc Android hiện đại (MVVM)

---

**Ngày hoàn thành:** 29/12/2025
