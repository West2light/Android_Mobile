# BÁO CÁO BÀI TẬP QUẢN LÝ SINH VIÊN

## THÔNG TIN SINH VIÊN

**Họ và tên:** [Điền họ tên sinh viên]  
**MSSV:** [Điền mã số sinh viên]  
**Lớp:** [Điền lớp]

---

## MÔ TẢ BÀI TẬP

Bài tập yêu cầu cập nhật ứng dụng Quản lý sinh viên với các yêu cầu sau:

- ✅ Sử dụng **Fragment** và **NavigationController** để tạo các trang với các chức năng:
  - Hiển thị danh sách sinh viên
  - Thêm sinh viên mới
  - Cập nhật thông tin sinh viên
- ✅ Sử dụng **ViewModel** để lưu trữ và chia sẻ dữ liệu giữa các Fragment
- ✅ Sử dụng **Data Binding** cho giao diện Thêm sinh viên và Cập nhật thông tin sinh viên

---

## KIẾN TRÚC ỨNG DỤNG

### Các thành phần chính:

1. **MainActivity**: Activity chính chứa NavHostFragment
2. **StudentViewModel**: ViewModel quản lý dữ liệu sinh viên
3. **StudentListFragment**: Fragment hiển thị danh sách sinh viên
4. **AddStudentFragment**: Fragment thêm sinh viên mới (sử dụng Data Binding)
5. **UpdateStudentFragment**: Fragment cập nhật thông tin sinh viên (sử dụng Data Binding)
6. **StudentAdapter**: RecyclerView Adapter hiển thị danh sách sinh viên
7. **Student**: Data class đại diện cho sinh viên (Parcelable)

### Navigation Graph:

```
StudentListFragment (Start)
    ├── -> AddStudentFragment
    └── -> UpdateStudentFragment (với Safe Args)
```

---

## NỘI DUNG CÁC FILE MÃ NGUỒN

### 1. build.gradle.kts (Module: app)

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("androidx.navigation.safeargs.kotlin") version "2.7.6"
    id("kotlin-parcelize")
}

android {
    namespace = "com.example.ex1"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.ex1"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        dataBinding = true
        viewBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    
    // Navigation Component
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.6")
    
    // ViewModel and LiveData
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    
    // Fragment KTX
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
```

### 2. Student.kt (Data Class)

```kotlin
package com.example.ex1

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Data class đại diện cho thông tin của một sinh viên
// Sử dụng Parcelable để có thể truyền dữ liệu giữa các Fragment thông qua Safe Args
@Parcelize
data class Student(
    val mssv: String,
    var hoVaTen: String
) : Parcelable
```

### 3. StudentViewModel.kt (ViewModel)

```kotlin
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
```

### 4. MainActivity.kt (Activity)

```kotlin
package com.example.ex1

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupActionBarWithNavController

/**
 * Activity chính của ứng dụng quản lý sinh viên
 * Sử dụng Navigation Component để quản lý các Fragment
 * Logic quản lý sinh viên được chuyển sang ViewModel và các Fragment
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Xử lý window insets để tránh bị che bởi system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Thiết lập Navigation Controller
        setupNavigation()
    }

    /**
     * Thiết lập Navigation Component
     * Kết nối NavController với ActionBar để hiển thị nút back
     */
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        // Thiết lập ActionBar với NavController để tự động hiển thị nút back
        setupActionBarWithNavController(navController)
    }

    /**
     * Xử lý sự kiện nhấn nút back trên ActionBar
     */
    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
```

### 5. StudentListFragment.kt (Fragment)

```kotlin
package com.example.ex1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ex1.databinding.FragmentStudentListBinding

/**
 * Fragment hiển thị danh sách sinh viên
 * Sử dụng RecyclerView để hiển thị danh sách và FloatingActionButton để thêm sinh viên mới
 */
class StudentListFragment : Fragment() {
    
    // View Binding cho fragment
    private var _binding: FragmentStudentListBinding? = null
    private val binding get() = _binding!!
    
    // ViewModel được chia sẻ giữa các Fragment (activityViewModels)
    private val viewModel: StudentViewModel by activityViewModels()
    
    // Adapter cho RecyclerView
    private lateinit var adapter: StudentAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Thiết lập RecyclerView
        setupRecyclerView()
        
        // Thiết lập sự kiện click cho FloatingActionButton
        setupFabButton()
        
        // Quan sát (observe) dữ liệu từ ViewModel
        observeStudents()
    }

    /**
     * Thiết lập RecyclerView với adapter và layout manager
     */
    private fun setupRecyclerView() {
        adapter = StudentAdapter(
            students = mutableListOf(),
            // Xử lý khi người dùng nhấn nút xóa
            onDeleteClick = { student ->
                viewModel.deleteStudent(student)
            },
            // Xử lý khi người dùng click vào một item để cập nhật thông tin
            onItemClick = { student ->
                // Điều hướng đến UpdateStudentFragment và truyền thông tin sinh viên
                val action = StudentListFragmentDirections
                    .actionStudentListFragmentToUpdateStudentFragment(student)
                findNavController().navigate(action)
            }
        )
        
        binding.recyclerViewStudents.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewStudents.adapter = adapter
    }

    /**
     * Thiết lập sự kiện click cho FloatingActionButton
     */
    private fun setupFabButton() {
        binding.fabAddStudent.setOnClickListener {
            // Điều hướng đến AddStudentFragment
            findNavController().navigate(
                R.id.action_studentListFragment_to_addStudentFragment
            )
        }
    }

    /**
     * Quan sát dữ liệu sinh viên từ ViewModel
     * Khi dữ liệu thay đổi, cập nhật RecyclerView
     */
    private fun observeStudents() {
        viewModel.students.observe(viewLifecycleOwner) { students ->
            adapter.updateStudents(students)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

### 6. AddStudentFragment.kt (Fragment với Data Binding)

```kotlin
package com.example.ex1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.ex1.databinding.FragmentAddStudentBinding

/**
 * Fragment để thêm sinh viên mới
 * Sử dụng Data Binding để bind dữ liệu Student với các EditText
 */
class AddStudentFragment : Fragment() {
    
    // Data Binding cho fragment
    private var _binding: FragmentAddStudentBinding? = null
    private val binding get() = _binding!!
    
    // ViewModel được chia sẻ giữa các Fragment
    private val viewModel: StudentViewModel by activityViewModels()
    
    // Đối tượng Student để bind với form (two-way binding)
    private val newStudent = Student("", "")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddStudentBinding.inflate(inflater, container, false)
        // Gán đối tượng student cho biến trong layout để Data Binding hoạt động
        binding.student = newStudent
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Thiết lập sự kiện click cho các nút
        setupButtons()
    }

    /**
     * Thiết lập sự kiện click cho nút Thêm và Hủy
     */
    private fun setupButtons() {
        // Nút Thêm
        binding.btnAdd.setOnClickListener {
            // Validate dữ liệu đầu vào
            if (!validateInput()) {
                return@setOnClickListener
            }
            
            // Thêm sinh viên vào ViewModel
            val success = viewModel.addStudent(
                Student(newStudent.mssv.trim(), newStudent.hoVaTen.trim())
            )
            
            if (success) {
                Toast.makeText(
                    requireContext(),
                    "Thêm sinh viên thành công",
                    Toast.LENGTH_SHORT
                ).show()
                
                // Quay lại màn hình danh sách
                findNavController().navigateUp()
            } else {
                Toast.makeText(
                    requireContext(),
                    "MSSV đã tồn tại",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        
        // Nút Hủy
        binding.btnCancel.setOnClickListener {
            // Quay lại màn hình danh sách
            findNavController().navigateUp()
        }
    }

    /**
     * Kiểm tra dữ liệu đầu vào
     * @return true nếu dữ liệu hợp lệ, false nếu không
     */
    private fun validateInput(): Boolean {
        // Kiểm tra MSSV không được rỗng
        if (newStudent.mssv.trim().isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Vui lòng nhập MSSV",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }
        
        // Kiểm tra họ tên không được rỗng
        if (newStudent.hoVaTen.trim().isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Vui lòng nhập họ tên",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }
        
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

### 7. UpdateStudentFragment.kt (Fragment với Data Binding)

```kotlin
package com.example.ex1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.ex1.databinding.FragmentUpdateStudentBinding

/**
 * Fragment để cập nhật thông tin sinh viên
 * Sử dụng Data Binding để bind dữ liệu Student với các EditText
 * Nhận thông tin sinh viên từ Safe Args
 */
class UpdateStudentFragment : Fragment() {
    
    // Data Binding cho fragment
    private var _binding: FragmentUpdateStudentBinding? = null
    private val binding get() = _binding!!
    
    // ViewModel được chia sẻ giữa các Fragment
    private val viewModel: StudentViewModel by activityViewModels()
    
    // Nhận argument từ Safe Args (student được truyền từ StudentListFragment)
    private val args: UpdateStudentFragmentArgs by navArgs()
    
    // Sinh viên cần cập nhật (copy để không ảnh hưởng trực tiếp đến danh sách)
    private lateinit var studentToUpdate: Student

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUpdateStudentBinding.inflate(inflater, container, false)
        
        // Lấy student từ arguments và tạo bản copy để bind
        studentToUpdate = args.student.copy()
        
        // Gán đối tượng student cho biến trong layout để Data Binding hoạt động
        binding.student = studentToUpdate
        
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Thiết lập sự kiện click cho các nút
        setupButtons()
    }

    /**
     * Thiết lập sự kiện click cho nút Cập nhật và Hủy
     */
    private fun setupButtons() {
        // Nút Cập nhật
        binding.btnUpdate.setOnClickListener {
            // Validate dữ liệu đầu vào
            if (!validateInput()) {
                return@setOnClickListener
            }
            
            // Cập nhật thông tin sinh viên trong ViewModel
            val success = viewModel.updateStudent(
                studentToUpdate.mssv,
                studentToUpdate.hoVaTen.trim()
            )
            
            if (success) {
                Toast.makeText(
                    requireContext(),
                    "Cập nhật thành công",
                    Toast.LENGTH_SHORT
                ).show()
                
                // Quay lại màn hình danh sách
                findNavController().navigateUp()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Không tìm thấy sinh viên",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        
        // Nút Hủy
        binding.btnCancel.setOnClickListener {
            // Quay lại màn hình danh sách
            findNavController().navigateUp()
        }
    }

    /**
     * Kiểm tra dữ liệu đầu vào
     * @return true nếu dữ liệu hợp lệ, false nếu không
     */
    private fun validateInput(): Boolean {
        // Kiểm tra họ tên không được rỗng
        if (studentToUpdate.hoVaTen.trim().isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Vui lòng nhập họ tên",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }
        
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

### 8. StudentAdapter.kt (RecyclerView Adapter)

```kotlin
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
```

### 9. activity_main.xml (Layout)

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".MainActivity">

    <!-- NavHostFragment là container chứa các Fragment -->
    <!-- Navigation Component sẽ quản lý việc chuyển đổi giữa các Fragment -->
    <androidx.fragment.app.FragmentContainerView
        android:id="@+id/nav_host_fragment"
        android:name="androidx.navigation.fragment.NavHostFragment"
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:defaultNavHost="true"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:navGraph="@navigation/nav_graph" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 10. fragment_student_list.xml (Layout)

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".StudentListFragment">

    <!-- RecyclerView để hiển thị danh sách sinh viên -->
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerViewStudents"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:padding="8dp"
        app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
        tools:listitem="@layout/item_student" />

    <!-- FloatingActionButton để thêm sinh viên mới -->
    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fabAddStudent"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="16dp"
        android:contentDescription="Thêm sinh viên"
        android:src="@android:drawable/ic_input_add" />

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

### 11. fragment_add_student.xml (Layout với Data Binding)

```xml
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- Data Binding: định nghĩa biến student để bind với UI -->
    <data>
        <variable
            name="student"
            type="com.example.ex1.Student" />
    </data>

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:padding="16dp"
        tools:context=".AddStudentFragment">

        <TextView
            android:id="@+id/txtTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Thêm sinh viên mới"
            android:textSize="20sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <!-- EditText cho MSSV với two-way data binding -->
        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilMSSV"
            style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:hint="Mã số sinh viên"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@+id/txtTitle">

            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/editTxtMSSV"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:inputType="text"
                android:text="@={student.mssv}" />
        </com.google.android.material.textfield.TextInputLayout>

        <!-- EditText cho Họ tên với two-way data binding -->
        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilHoVaTen"
            style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:hint="Họ và tên"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@+id/tilMSSV">

            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/editTxtHoVaTen"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:inputType="textPersonName"
                android:text="@={student.hoVaTen}" />
        </com.google.android.material.textfield.TextInputLayout>

        <!-- Nút Thêm -->
        <Button
            android:id="@+id/btnAdd"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:layout_marginEnd="8dp"
            android:text="Thêm"
            app:layout_constraintEnd_toStartOf="@+id/btnCancel"
            app:layout_constraintHorizontal_bias="0.5"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@+id/tilHoVaTen" />

        <!-- Nút Hủy -->
        <Button
            android:id="@+id/btnCancel"
            style="@style/Widget.MaterialComponents.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:text="Hủy"
            app:layout_constraintBottom_toBottomOf="@+id/btnAdd"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintHorizontal_bias="0.5"
            app:layout_constraintStart_toEndOf="@+id/btnAdd"
            app:layout_constraintTop_toTopOf="@+id/btnAdd" />

    </androidx.constraintlayout.widget.ConstraintLayout>
</layout>
```

### 12. fragment_update_student.xml (Layout với Data Binding)

```xml
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- Data Binding: định nghĩa biến student để bind với UI -->
    <data>
        <variable
            name="student"
            type="com.example.ex1.Student" />
    </data>

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:padding="16dp"
        tools:context=".UpdateStudentFragment">

        <TextView
            android:id="@+id/txtTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Cập nhật thông tin sinh viên"
            android:textSize="20sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <!-- EditText cho MSSV (read-only, không cho phép chỉnh sửa) -->
        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilMSSV"
            style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:hint="Mã số sinh viên"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@+id/txtTitle">

            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/editTxtMSSV"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:enabled="false"
                android:inputType="text"
                android:text="@{student.mssv}" />
        </com.google.android.material.textfield.TextInputLayout>

        <!-- EditText cho Họ tên với two-way data binding -->
        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilHoVaTen"
            style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:hint="Họ và tên"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@+id/tilMSSV">

            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/editTxtHoVaTen"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:inputType="textPersonName"
                android:text="@={student.hoVaTen}" />
        </com.google.android.material.textfield.TextInputLayout>

        <!-- Nút Cập nhật -->
        <Button
            android:id="@+id/btnUpdate"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:layout_marginEnd="8dp"
            android:text="Cập nhật"
            app:layout_constraintEnd_toStartOf="@+id/btnCancel"
            app:layout_constraintHorizontal_bias="0.5"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@+id/tilHoVaTen" />

        <!-- Nút Hủy -->
        <Button
            android:id="@+id/btnCancel"
            style="@style/Widget.MaterialComponents.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:text="Hủy"
            app:layout_constraintBottom_toBottomOf="@+id/btnUpdate"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintHorizontal_bias="0.5"
            app:layout_constraintStart_toEndOf="@+id/btnUpdate"
            app:layout_constraintTop_toTopOf="@+id/btnUpdate" />

    </androidx.constraintlayout.widget.ConstraintLayout>
</layout>
```

### 13. nav_graph.xml (Navigation Graph)

```xml
<?xml version="1.0" encoding="utf-8"?>
<navigation xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/nav_graph"
    app:startDestination="@id/studentListFragment">

    <!-- Fragment hiển thị danh sách sinh viên -->
    <fragment
        android:id="@+id/studentListFragment"
        android:name="com.example.ex1.StudentListFragment"
        android:label="Danh sách sinh viên"
        tools:layout="@layout/fragment_student_list">
        
        <!-- Action để chuyển đến màn hình thêm sinh viên -->
        <action
            android:id="@+id/action_studentListFragment_to_addStudentFragment"
            app:destination="@id/addStudentFragment"
            app:enterAnim="@android:anim/slide_in_left"
            app:exitAnim="@android:anim/slide_out_right"
            app:popEnterAnim="@android:anim/slide_in_left"
            app:popExitAnim="@android:anim/slide_out_right" />
        
        <!-- Action để chuyển đến màn hình cập nhật sinh viên -->
        <action
            android:id="@+id/action_studentListFragment_to_updateStudentFragment"
            app:destination="@id/updateStudentFragment"
            app:enterAnim="@android:anim/slide_in_left"
            app:exitAnim="@android:anim/slide_out_right"
            app:popEnterAnim="@android:anim/slide_in_left"
            app:popExitAnim="@android:anim/slide_out_right" />
    </fragment>

    <!-- Fragment thêm sinh viên mới -->
    <fragment
        android:id="@+id/addStudentFragment"
        android:name="com.example.ex1.AddStudentFragment"
        android:label="Thêm sinh viên"
        tools:layout="@layout/fragment_add_student" />

    <!-- Fragment cập nhật thông tin sinh viên -->
    <fragment
        android:id="@+id/updateStudentFragment"
        android:name="com.example.ex1.UpdateStudentFragment"
        android:label="Cập nhật thông tin"
        tools:layout="@layout/fragment_update_student">
        
        <!-- Argument để nhận thông tin sinh viên cần cập nhật -->
        <argument
            android:name="student"
            app:argType="com.example.ex1.Student" />
    </fragment>

</navigation>
```

---

## ẢNH CHỤP MÀN HÌNH KẾT QUẢ CHẠY THỬ

### 1. Màn hình Danh sách sinh viên ban đầu

**[Chèn ảnh chụp toàn màn hình ở đây]**

_Mô tả: Hiển thị danh sách 9 sinh viên mẫu với RecyclerView, có nút FAB ở góc dưới bên phải để thêm sinh viên mới._

---

### 2. Màn hình Thêm sinh viên mới

**[Chèn ảnh chụp toàn màn hình ở đây]**

_Mô tả: Form thêm sinh viên với 2 trường: MSSV và Họ tên, sử dụng Data Binding. Có nút "Thêm" và "Hủy"._

---

### 3. Màn hình Danh sách sinh viên sau khi thêm

**[Chèn ảnh chụp toàn màn hình ở đây]**

_Mô tả: Danh sách sinh viên đã được cập nhật với sinh viên mới vừa thêm vào._

---

### 4. Màn hình Cập nhật thông tin sinh viên

**[Chèn ảnh chụp toàn màn hình ở đây]**

_Mô tả: Form cập nhật thông tin với trường MSSV bị disabled (không cho phép sửa), trường Họ tên có thể chỉnh sửa. Sử dụng Data Binding._

---

### 5. Màn hình Danh sách sinh viên sau khi cập nhật

**[Chèn ảnh chụp toàn màn hình ở đây]**

_Mô tả: Danh sách sinh viên với thông tin đã được cập nhật._

---

## GIẢI THÍCH CÁC THÀNH PHẦN

### Fragment và Navigation

- **StudentListFragment**: Fragment chính hiển thị danh sách sinh viên bằng RecyclerView
- **AddStudentFragment**: Fragment để thêm sinh viên mới, sử dụng Data Binding
- **UpdateStudentFragment**: Fragment để cập nhật thông tin, nhận dữ liệu qua Safe Args
- **Navigation Graph**: Định nghĩa luồng điều hướng giữa các fragment

### ViewModel

- **StudentViewModel**: Quản lý danh sách sinh viên bằng LiveData
- Các Fragment observe LiveData để tự động cập nhật UI khi dữ liệu thay đổi
- Sử dụng `activityViewModels()` để chia sẻ ViewModel giữa các Fragment

### Data Binding

- **AddStudentFragment**: Sử dụng two-way data binding (`@={}`) cho các trường nhập liệu
- **UpdateStudentFragment**: Sử dụng two-way data binding, trường MSSV bị disabled
- Binding tự động đồng bộ dữ liệu giữa UI và data class

### RecyclerView

- Thay thế ListView cũ bằng RecyclerView hiện đại hơn
- Sử dụng View Binding trong Adapter để tối ưu hiệu suất

---

## KẾT LUẬN

Bài tập đã hoàn thành đầy đủ các yêu cầu:

✅ Sử dụng Fragment và NavigationController để tạo 3 màn hình  
✅ Sử dụng ViewModel với LiveData để quản lý và chia sẻ dữ liệu  
✅ Sử dụng Data Binding cho form Thêm và Cập nhật sinh viên  
✅ Sử dụng Safe Args để truyền dữ liệu giữa các Fragment  
✅ Code có comment tiếng Việt đầy đủ  

Ứng dụng hoạt động ổn định với luồng: **Danh sách → Thêm → Danh sách → Cập nhật → Danh sách**

---

**Ngày hoàn thành:** 22/12/2025
