# BÁO CÁO BÀI TẬP ỨNG DỤNG QUẢN LÝ FILE

## THÔNG TIN SINH VIÊN

**Họ và tên:** [Điền họ tên sinh viên]  
**MSSV:** [Điền mã số sinh viên]  
**Lớp:** [Điền lớp]

---

## MÔ TẢ BÀI TẬP

Xây dựng ứng dụng quản lý file trên Android với các chức năng quản lý file và thư mục trong bộ nhớ ngoài (sdcard).

**Yêu cầu đã thực hiện:**
- ✅ Hiển thị danh sách thư mục và tập tin trong bộ nhớ ngoài (sdcard)
- ✅ Đối với thư mục: Click vào tên để hiển thị nội dung, Context menu để đổi tên và xóa (có AlertDialog xác nhận)
- ✅ Đối với file: Click vào tên để hiển thị nội dung (file văn bản TXT, ảnh BMP/JPG/PNG), Context menu để đổi tên, xóa, sao chép file (có AlertDialog xác nhận)
- ✅ Option menu để tạo thư mục mới và tạo file văn bản mới (hiển thị trong overflow menu - dấu 3 chấm)
- ✅ Xử lý quyền truy cập bộ nhớ cho các phiên bản Android khác nhau
- ✅ Toolbar ẩn/hiện khi cuộn (scroll behavior) cho ViewTextActivity và ViewImageActivity

---

## KIẾN TRÚC ỨNG DỤNG

### Sơ đồ kiến trúc:

```
┌─────────────────────────────────────────────────────┐
│                    MainActivity                      │
│  (Hiển thị danh sách file/thư mục với RecyclerView) │
└─────────────────────────────────────────────────────┘
                          │
         ┌────────────────┼────────────────┐
         ▼                ▼                ▼
┌─────────────────┐ ┌──────────────┐ ┌─────────────────┐
│  ViewTextActivity│ │ViewImageActivity│ │   FileAdapter   │
│  (Xem file TXT) │ │ (Xem ảnh)    │ │ (RecyclerView)  │
└─────────────────┘ └──────────────┘ └─────────────────┘
                          │
                          ▼
              ┌───────────────────────┐
              │   External Storage     │
              │   (SDCard/Storage)    │
              └───────────────────────┘
```

### Các thành phần chính:

| Thành phần | Mô tả |
|------------|-------|
| `MainActivity` | Activity chính quản lý danh sách file/thư mục, xử lý permissions, context menu, option menu |
| `FileAdapter` | Adapter cho RecyclerView hiển thị danh sách file và thư mục với icon và thông tin |
| `ViewTextActivity` | Activity hiển thị nội dung file văn bản (.txt) với Toolbar có scroll behavior |
| `ViewImageActivity` | Activity hiển thị ảnh (.jpg, .jpeg, .png, .bmp) với Toolbar có scroll behavior |
| Layout files | `activity_main.xml`, `item_file.xml`, `activity_view_text.xml`, `activity_view_image.xml` |
| Menu resources | `main_menu.xml` (option menu), `context_menu_folder.xml`, `context_menu_file.xml` |

---

## CÁC CHỨC NĂNG CHÍNH

### 1. Hiển thị danh sách file và thư mục

- Sử dụng RecyclerView để hiển thị danh sách
- Sắp xếp: thư mục trước, sau đó đến file (theo tên)
- Hiển thị icon khác nhau cho thư mục và các loại file
- Hiển thị thông tin: số mục trong thư mục hoặc kích thước file

### 2. Điều hướng thư mục

- Click vào thư mục để vào bên trong
- Nút Back để quay lại thư mục cha
- Hiển thị tên thư mục hiện tại trên ActionBar

### 3. Xem file

- **File văn bản (.txt)**: Mở trong ViewTextActivity, hiển thị nội dung trong NestedScrollView với Toolbar ẩn/hiện khi cuộn
- **File ảnh (.jpg, .jpeg, .png, .bmp)**: Mở trong ViewImageActivity, hiển thị ảnh với Toolbar ẩn/hiện khi cuộn

### 4. Context Menu cho thư mục

- **Đổi tên**: Hiển thị AlertDialog với EditText để nhập tên mới
- **Xóa**: Hiển thị AlertDialog xác nhận trước khi xóa (xóa đệ quy)

### 5. Context Menu cho file

- **Đổi tên**: Hiển thị AlertDialog với EditText để nhập tên mới
- **Xóa**: Hiển thị AlertDialog xác nhận trước khi xóa
- **Sao chép**: Hiển thị AlertDialog chọn thư mục đích (thư mục cha, thư mục con, thư mục cùng cấp) để sao chép file

### 6. Option Menu (Overflow Menu - dấu 3 chấm)

- **Tạo thư mục mới**: Hiển thị AlertDialog để nhập tên thư mục
- **Tạo file văn bản mới**: Hiển thị AlertDialog để nhập tên file (tự động thêm .txt nếu chưa có)

### 7. Xử lý quyền truy cập

- Android 13+: READ_MEDIA_IMAGES, READ_MEDIA_VIDEO
- Android 11+: MANAGE_EXTERNAL_STORAGE (All files access)
- Android 10-12: READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE
- Sử dụng ActivityResultContracts để yêu cầu quyền

---

## NỘI DUNG CÁC FILE MÃ NGUỒN

### 1. MainActivity.kt

```kotlin
package com.example.file_management

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerViewFiles: RecyclerView
    private lateinit var textViewEmpty: TextView
    private lateinit var fileAdapter: FileAdapter
    private var currentDirectory: File? = null
    private var selectedFile: File? = null

    // Permission launcher
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.all { it.value }) {
            loadFiles()
        } else {
            Toast.makeText(this, "Cần quyền truy cập bộ nhớ để sử dụng ứng dụng", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        recyclerViewFiles = findViewById(R.id.recyclerViewFiles)
        textViewEmpty = findViewById(R.id.textViewEmpty)

        fileAdapter = FileAdapter(
            mutableListOf(),
            onItemClick = { file -> handleItemClick(file) },
            onItemLongClick = { file, view -> handleItemLongClick(file, view) }
        )

        recyclerViewFiles.layoutManager = LinearLayoutManager(this)
        recyclerViewFiles.adapter = fileAdapter

        // Kiểm tra và yêu cầu quyền
        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        val permissions = mutableListOf<String>()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
            permissions.add(Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            // Android 12 và thấp hơn
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
                permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }

        val permissionsToRequest = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        } else {
            loadFiles()
        }
    }

    private fun loadFiles() {
        val directory = currentDirectory ?: getExternalStorageDirectory()
        currentDirectory = directory

        if (directory != null && directory.exists() && directory.isDirectory) {
            try {
                val files = directory.listFiles()?.sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name })?.toMutableList()
                    ?: mutableListOf()
                
                fileAdapter.updateFiles(files)
                
                if (files.isEmpty()) {
                    textViewEmpty.visibility = View.VISIBLE
                    recyclerViewFiles.visibility = View.GONE
                } else {
                    textViewEmpty.visibility = View.GONE
                    recyclerViewFiles.visibility = View.VISIBLE
                }

                // Hiển thị đường dẫn đầy đủ hoặc tên thư mục
                val title = if (directory.absolutePath == Environment.getExternalStorageDirectory()?.absolutePath) {
                    "SD Card"
                } else {
                    directory.name
                }
                supportActionBar?.title = title
            } catch (e: SecurityException) {
                Toast.makeText(this, "Không có quyền truy cập thư mục này", Toast.LENGTH_SHORT).show()
                textViewEmpty.visibility = View.VISIBLE
                recyclerViewFiles.visibility = View.GONE
            } catch (e: Exception) {
                Toast.makeText(this, "Lỗi khi đọc thư mục: ${e.message}", Toast.LENGTH_SHORT).show()
                textViewEmpty.visibility = View.VISIBLE
                recyclerViewFiles.visibility = View.GONE
            }
        } else {
            Toast.makeText(this, "Không thể truy cập thư mục: ${directory?.absolutePath}", Toast.LENGTH_LONG).show()
        }
    }

    private fun getExternalStorageDirectory(): File? {
        // Luôn thử truy cập thư mục công khai (SD Card root)
        val publicStorage = Environment.getExternalStorageDirectory()
        
        if (publicStorage != null && publicStorage.exists()) {
            try {
                val files = publicStorage.listFiles()
                if (files != null) {
                    return publicStorage
                }
            } catch (e: SecurityException) {
                android.util.Log.e("MainActivity", "SecurityException: ${e.message}")
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Exception: ${e.message}")
            }
        }
        
        // Fallback: thử các đường dẫn khác
        val alternativePaths = listOf(
            File("/storage/emulated/0"),
            File("/sdcard"),
            getExternalFilesDir(null)?.parentFile?.parentFile
        )
        
        for (path in alternativePaths) {
            if (path != null && path.exists()) {
                try {
                    val files = path.listFiles()
                    if (files != null) {
                        return path
                    }
                } catch (e: Exception) {
                    continue
                }
            }
        }
        
        return getExternalFilesDir(null)?.parentFile?.parentFile
    }

    private fun handleItemClick(file: File) {
        if (file.isDirectory) {
            currentDirectory = file
            loadFiles()
        } else {
            openFile(file)
        }
    }

    private fun openFile(file: File) {
        val extension = file.extension.lowercase()
        when (extension) {
            "txt" -> {
                val intent = Intent(this, ViewTextActivity::class.java)
                intent.putExtra("file_path", file.absolutePath)
                startActivity(intent)
            }
            "jpg", "jpeg", "png", "bmp" -> {
                val intent = Intent(this, ViewImageActivity::class.java)
                intent.putExtra("file_path", file.absolutePath)
                startActivity(intent)
            }
            else -> {
                Toast.makeText(this, "Không hỗ trợ loại file này", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleItemLongClick(file: File, view: View) {
        selectedFile = file
        val popupMenu = PopupMenu(this, view)
        
        if (file.isDirectory) {
            popupMenu.menuInflater.inflate(R.menu.context_menu_folder, popupMenu.menu)
        } else {
            popupMenu.menuInflater.inflate(R.menu.context_menu_file, popupMenu.menu)
        }
        
        popupMenu.setOnMenuItemClickListener { item ->
            handleContextMenuItemSelected(file, item)
            true
        }
        
        popupMenu.show()
    }

    private fun handleContextMenuItemSelected(file: File, item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_rename_folder, R.id.menu_rename_file -> {
                renameFile(file)
                true
            }
            R.id.menu_delete_folder, R.id.menu_delete_file -> {
                deleteFile(file)
                true
            }
            R.id.menu_copy_file -> {
                copyFile(file)
                true
            }
            else -> false
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_create_folder -> {
                createNewFolder()
                true
            }
            R.id.menu_create_file -> {
                createNewTextFile()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun renameFile(file: File) {
        // Kiểm tra quyền trước khi đổi tên
        if (!checkWritePermission()) {
            showWritePermissionDialog()
            return
        }

        val parentDir = file.parentFile
        if (parentDir == null || !parentDir.canWrite()) {
            showErrorDialog(
                "Không có quyền ghi",
                "Không có quyền ghi vào thư mục: ${parentDir?.absolutePath ?: "không xác định"}\n\n" +
                        "Vui lòng cấp quyền 'All files access' trong Settings."
            )
            return
        }

        if (!file.exists()) {
            showErrorDialog("Lỗi", "File hoặc thư mục không tồn tại.")
            return
        }

        val input = EditText(this)
        input.setText(file.name)
        input.selectAll()

        AlertDialog.Builder(this)
            .setTitle("Đổi tên ${if (file.isDirectory) "thư mục" else "file"}")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                val newName = input.text.toString().trim()
                
                if (newName.isEmpty()) {
                    Toast.makeText(this, "Tên không được để trống", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (newName == file.name) {
                    Toast.makeText(this, "Tên mới giống tên cũ", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val invalidChars = charArrayOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')
                if (newName.any { it in invalidChars }) {
                    showErrorDialog(
                        "Tên không hợp lệ",
                        "Tên không được chứa các ký tự: / \\ : * ? \" < > |"
                    )
                    return@setPositiveButton
                }

                val newFile = File(file.parent, newName)
                
                if (newFile.exists()) {
                    showErrorDialog(
                        "Tên đã tồn tại",
                        "Đã có ${if (newFile.isDirectory) "thư mục" else "file"} với tên '$newName' trong thư mục này."
                    )
                    return@setPositiveButton
                }

                try {
                    if (file.renameTo(newFile)) {
                        Toast.makeText(this, "Đổi tên thành công", Toast.LENGTH_SHORT).show()
                        loadFiles()
                    } else {
                        showErrorDialog("Không thể đổi tên", "Không thể đổi tên file/thư mục.")
                    }
                } catch (e: Exception) {
                    showErrorDialog("Lỗi", "Đã xảy ra lỗi khi đổi tên: ${e.message}")
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun checkWritePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun showWritePermissionDialog() {
        val message = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            "Để đổi tên thư mục, ứng dụng cần quyền 'All files access'.\n\n" +
                    "Vui lòng cấp quyền này trong Settings."
        } else {
            "Để đổi tên thư mục, ứng dụng cần quyền ghi vào bộ nhớ.\n\n" +
                    "Vui lòng cấp quyền WRITE_EXTERNAL_STORAGE."
        }

        AlertDialog.Builder(this)
            .setTitle("Cần quyền ghi")
            .setMessage(message)
            .setPositiveButton("Mở Settings") { _, _ ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    try {
                        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                        intent.data = Uri.parse("package:$packageName")
                        startActivity(intent)
                    } catch (e: Exception) {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        intent.data = Uri.parse("package:$packageName")
                        startActivity(intent)
                    }
                } else {
                    requestWritePermission()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun requestWritePermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            val permissions = arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            requestPermissionLauncher.launch(permissions)
        }
    }

    private fun showErrorDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun deleteFile(file: File) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa ${file.name}?")
            .setPositiveButton("Xóa") { _, _ ->
                if (file.isDirectory) {
                    if (file.deleteRecursively()) {
                        Toast.makeText(this, "Đã xóa thư mục", Toast.LENGTH_SHORT).show()
                        loadFiles()
                    } else {
                        Toast.makeText(this, "Không thể xóa thư mục", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    if (file.delete()) {
                        Toast.makeText(this, "Đã xóa file", Toast.LENGTH_SHORT).show()
                        loadFiles()
                    } else {
                        Toast.makeText(this, "Không thể xóa file", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun copyFile(file: File) {
        if (file.isDirectory) {
            Toast.makeText(this, "Không thể sao chép thư mục", Toast.LENGTH_SHORT).show()
            return
        }

        // Lấy danh sách thư mục có thể sao chép đến
        val availableDirectories = mutableListOf<File>()
        val displayNames = mutableListOf<String>()

        // Thêm thư mục cha (nếu có)
        val parentDir = currentDirectory?.parentFile
        if (parentDir != null && parentDir.exists() && parentDir.canWrite()) {
            availableDirectories.add(parentDir)
            displayNames.add(".. (Thư mục cha: ${parentDir.name})")
        }

        // Thêm các thư mục con trong thư mục hiện tại
        val subDirs = currentDirectory?.listFiles()?.filter { 
            it.isDirectory && it.absolutePath != file.absolutePath 
        }?.toList() ?: emptyList()
        for (dir in subDirs) {
            availableDirectories.add(dir)
            displayNames.add(dir.name)
        }

        // Thêm các thư mục anh em (cùng cấp)
        if (parentDir != null && parentDir.exists()) {
            val siblingDirs = parentDir.listFiles()?.filter { 
                it.isDirectory && 
                it.absolutePath != currentDirectory?.absolutePath &&
                it.canWrite()
            }?.toList() ?: emptyList()
            
            for (dir in siblingDirs) {
                if (!availableDirectories.contains(dir)) {
                    availableDirectories.add(dir)
                    displayNames.add("${dir.name} (cùng cấp)")
                }
            }
        }

        if (availableDirectories.isEmpty()) {
            Toast.makeText(this, "Không có thư mục nào để sao chép đến", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Chọn thư mục đích")
            .setItems(displayNames.toTypedArray()) { _, which ->
                val targetDir = availableDirectories[which]
                val targetFile = File(targetDir, file.name)
                
                // Xác nhận nếu file đã tồn tại
                if (targetFile.exists()) {
                    AlertDialog.Builder(this)
                        .setTitle("File đã tồn tại")
                        .setMessage("File '${file.name}' đã tồn tại trong thư mục đích. Bạn có muốn ghi đè không?")
                        .setPositiveButton("Ghi đè") { _, _ ->
                            performCopy(file, targetFile)
                        }
                        .setNegativeButton("Hủy", null)
                        .show()
                } else {
                    performCopy(file, targetFile)
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun performCopy(sourceFile: File, targetFile: File) {
        try {
            sourceFile.copyTo(targetFile, overwrite = true)
            Toast.makeText(this, "Sao chép thành công đến ${targetFile.parent}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi khi sao chép: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createNewFolder() {
        val input = EditText(this)
        input.hint = "Tên thư mục"

        AlertDialog.Builder(this)
            .setTitle("Tạo thư mục mới")
            .setView(input)
            .setPositiveButton("Tạo") { _, _ ->
                val folderName = input.text.toString().trim()
                if (folderName.isNotEmpty()) {
                    val newFolder = File(currentDirectory, folderName)
                    if (newFolder.mkdirs()) {
                        Toast.makeText(this, "Tạo thư mục thành công", Toast.LENGTH_SHORT).show()
                        loadFiles()
                    } else {
                        Toast.makeText(this, "Không thể tạo thư mục", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun createNewTextFile() {
        val input = EditText(this)
        input.hint = "Tên file (ví dụ: example.txt)"

        AlertDialog.Builder(this)
            .setTitle("Tạo file văn bản mới")
            .setView(input)
            .setPositiveButton("Tạo") { _, _ ->
                var fileName = input.text.toString().trim()
                if (fileName.isNotEmpty()) {
                    if (!fileName.endsWith(".txt")) {
                        fileName += ".txt"
                    }
                    val newFile = File(currentDirectory, fileName)
                    try {
                        if (newFile.createNewFile()) {
                            newFile.writeText("")
                            Toast.makeText(this, "Tạo file thành công", Toast.LENGTH_SHORT).show()
                            loadFiles()
                        } else {
                            Toast.makeText(this, "File đã tồn tại", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this, "Lỗi khi tạo file: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    override fun onBackPressed() {
        if (currentDirectory != null && currentDirectory != getExternalStorageDirectory()) {
            currentDirectory = currentDirectory?.parentFile
            loadFiles()
        } else {
            super.onBackPressed()
        }
    }
}
```

### 2. FileAdapter.kt

```kotlin
package com.example.file_management

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.io.File

/**
 * Adapter cho RecyclerView hiển thị danh sách file và thư mục
 */
class FileAdapter(
    private val files: MutableList<File>,
    private val onItemClick: (File) -> Unit,
    private val onItemLongClick: (File, View) -> Unit
) : RecyclerView.Adapter<FileAdapter.FileViewHolder>() {

    class FileViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageViewIcon: ImageView = itemView.findViewById(R.id.imageViewIcon)
        val textViewFileName: TextView = itemView.findViewById(R.id.textViewFileName)
        val textViewFileInfo: TextView = itemView.findViewById(R.id.textViewFileInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_file, parent, false)
        return FileViewHolder(view)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val file = files[position]

        // Hiển thị tên file/thư mục
        holder.textViewFileName.text = file.name

        // Hiển thị thông tin
        if (file.isDirectory) {
            holder.imageViewIcon.setImageResource(android.R.drawable.ic_menu_agenda)
            val fileCount = file.listFiles()?.size ?: 0
            holder.textViewFileInfo.text = "$fileCount mục"
        } else {
            // Xác định icon dựa trên extension
            when (file.extension.lowercase()) {
                "txt" -> holder.imageViewIcon.setImageResource(android.R.drawable.ic_menu_edit)
                "jpg", "jpeg", "png", "bmp" -> holder.imageViewIcon.setImageResource(android.R.drawable.ic_menu_gallery)
                else -> holder.imageViewIcon.setImageResource(android.R.drawable.ic_menu_view)
            }
            
            // Hiển thị kích thước file
            val size = file.length()
            val sizeText = when {
                size < 1024 -> "$size B"
                size < 1024 * 1024 -> "${size / 1024} KB"
                else -> "${size / (1024 * 1024)} MB"
            }
            holder.textViewFileInfo.text = sizeText
        }

        // Xử lý click
        holder.itemView.setOnClickListener {
            onItemClick(file)
        }

        // Xử lý long click để hiển thị context menu
        holder.itemView.setOnLongClickListener {
            onItemLongClick(file, it)
            true
        }
    }

    override fun getItemCount(): Int = files.size

    fun updateFiles(newFiles: List<File>) {
        files.clear()
        files.addAll(newFiles)
        notifyDataSetChanged()
    }
}
```

### 3. ViewTextActivity.kt

```kotlin
package com.example.file_management

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import java.io.File

/**
 * Activity để hiển thị nội dung file văn bản
 * Sử dụng CoordinatorLayout với Toolbar có scroll behavior
 * ActionBar sẽ ẩn khi cuộn xuống và hiện khi cuộn lên
 */
class ViewTextActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_text)

        // Thiết lập Toolbar thay cho ActionBar mặc định
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val filePath = intent.getStringExtra("file_path")
        val textViewContent: TextView = findViewById(R.id.textViewContent)

        if (filePath != null) {
            val file = File(filePath)
            if (file.exists() && file.canRead()) {
                try {
                    val content = file.readText()
                    textViewContent.text = content
                    supportActionBar?.title = file.name
                } catch (e: Exception) {
                    textViewContent.text = "Lỗi khi đọc file: ${e.message}"
                }
            } else {
                textViewContent.text = "Không thể đọc file"
            }
        } else {
            textViewContent.text = "Không có đường dẫn file"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
```

### 4. ViewImageActivity.kt

```kotlin
package com.example.file_management

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import java.io.File

/**
 * Activity để hiển thị ảnh
 * Sử dụng CoordinatorLayout với Toolbar có scroll behavior
 * ActionBar sẽ ẩn khi cuộn xuống và hiện khi cuộn lên
 */
class ViewImageActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_image)

        // Thiết lập Toolbar thay cho ActionBar mặc định
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val filePath = intent.getStringExtra("file_path")
        val imageViewContent: ImageView = findViewById(R.id.imageViewContent)

        if (filePath != null) {
            val file = File(filePath)
            if (file.exists() && file.canRead()) {
                try {
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    imageViewContent.setImageBitmap(bitmap)
                    supportActionBar?.title = file.name
                } catch (e: Exception) {
                    imageViewContent.setImageResource(android.R.drawable.ic_dialog_alert)
                }
            } else {
                imageViewContent.setImageResource(android.R.drawable.ic_dialog_alert)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
```

---

## CẤU TRÚC LAYOUT

### 1. activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".MainActivity">

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerViewFiles"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:padding="8dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:listitem="@layout/item_file" />

    <TextView
        android:id="@+id/textViewEmpty"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Không có file hoặc thư mục nào"
        android:textSize="16sp"
        android:visibility="gone"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 2. activity_view_text.xml (với Toolbar có scroll behavior)

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".ViewTextActivity">

    <com.google.android.material.appbar.AppBarLayout
        android:id="@+id/appBarLayout"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar">

        <androidx.appcompat.widget.Toolbar
            android:id="@+id/toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            android:background="?attr/colorPrimary"
            app:layout_scrollFlags="scroll|enterAlways"
            app:popupTheme="@style/ThemeOverlay.AppCompat.Light" />
    </com.google.android.material.appbar.AppBarLayout>

    <androidx.core.widget.NestedScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        app:layout_behavior="@string/appbar_scrolling_view_behavior">

        <TextView
            android:id="@+id/textViewContent"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:padding="16dp"
            android:text="Nội dung file"
            android:textSize="14sp" />
    </androidx.core.widget.NestedScrollView>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

### 3. activity_view_image.xml (với Toolbar có scroll behavior)

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".ViewImageActivity">

    <com.google.android.material.appbar.AppBarLayout
        android:id="@+id/appBarLayout"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar">

        <androidx.appcompat.widget.Toolbar
            android:id="@+id/toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            android:background="?attr/colorPrimary"
            app:layout_scrollFlags="scroll|enterAlways"
            app:popupTheme="@style/ThemeOverlay.AppCompat.Light" />
    </com.google.android.material.appbar.AppBarLayout>

    <androidx.core.widget.NestedScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        app:layout_behavior="@string/appbar_scrolling_view_behavior">

        <ImageView
            android:id="@+id/imageViewContent"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:adjustViewBounds="true"
            android:scaleType="fitCenter"
            android:contentDescription="Image content" />
    </androidx.core.widget.NestedScrollView>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

### 4. item_file.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="4dp"
    app:cardCornerRadius="8dp"
    app:cardElevation="2dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="12dp">

        <ImageView
            android:id="@+id/imageViewIcon"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:src="@android:drawable/ic_menu_agenda"
            android:contentDescription="File icon" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginStart="12dp"
            android:orientation="vertical">

            <TextView
                android:id="@+id/textViewFileName"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="File name"
                android:textSize="16sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/textViewFileInfo"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0 KB"
                android:textSize="12sp"
                android:textColor="@android:color/darker_gray" />
        </LinearLayout>
    </LinearLayout>
</androidx.cardview.widget.CardView>
```

---

## CẤU TRÚC MENU

### 1. main_menu.xml (Option Menu - hiển thị trong overflow menu)

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">
    <item
        android:id="@+id/menu_create_folder"
        android:icon="@android:drawable/ic_menu_add"
        android:title="Tạo thư mục mới"
        app:showAsAction="never" />
    <item
        android:id="@+id/menu_create_file"
        android:icon="@android:drawable/ic_menu_edit"
        android:title="Tạo file văn bản mới"
        app:showAsAction="never" />
</menu>
```

### 2. context_menu_folder.xml (Context Menu cho thư mục)

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@+id/menu_rename_folder"
        android:title="Đổi tên" />
    <item
        android:id="@+id/menu_delete_folder"
        android:title="Xóa" />
</menu>
```

### 3. context_menu_file.xml (Context Menu cho file)

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@+id/menu_rename_file"
        android:title="Đổi tên" />
    <item
        android:id="@+id/menu_delete_file"
        android:title="Xóa" />
    <item
        android:id="@+id/menu_copy_file"
        android:title="Sao chép" />
</menu>
```

---

## THEMES

### themes.xml

```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <!-- Base application theme. -->
    <style name="Base.Theme.File_Management" parent="Theme.AppCompat.Light.DarkActionBar">
        <!-- Customize your light theme here. -->
        <item name="colorPrimary">@color/design_default_color_primary</item>
        <item name="colorPrimaryDark">@color/design_default_color_primary_dark</item>
        <item name="colorAccent">@color/design_default_color_secondary</item>
    </style>

    <style name="Theme.File_Management" parent="Base.Theme.File_Management" />
    
    <!-- Theme cho Activity sử dụng custom Toolbar (không có ActionBar mặc định) -->
    <style name="Theme.File_Management.NoActionBar" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="colorPrimary">@color/design_default_color_primary</item>
        <item name="colorPrimaryDark">@color/design_default_color_primary_dark</item>
        <item name="colorAccent">@color/design_default_color_secondary</item>
    </style>
</resources>
```

---

## XỬ LÝ PERMISSIONS

### AndroidManifest.xml (phần permissions)

```xml
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
<uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE"
    tools:ignore="ScopedStorage" />
```

### Cách xử lý permission theo phiên bản Android

| Phiên bản Android | Permissions cần thiết |
|-------------------|----------------------|
| Android 13+ (API 33+) | READ_MEDIA_IMAGES, READ_MEDIA_VIDEO |
| Android 11-12 (API 30-32) | MANAGE_EXTERNAL_STORAGE (All files access) |
| Android 10 (API 29) | READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE |
| Android 9 và thấp hơn | READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE |

---

## KẾT LUẬN

Ứng dụng quản lý file đã được xây dựng hoàn chỉnh với các chức năng:
- Duyệt và hiển thị danh sách file/thư mục trong bộ nhớ ngoài
- Xem nội dung file văn bản (.txt) và ảnh (.jpg, .png, .bmp) với Toolbar ẩn/hiện khi cuộn
- Context menu cho phép đổi tên, xóa thư mục và file
- Context menu cho phép sao chép file đến thư mục khác (thư mục cha, thư mục con, thư mục cùng cấp)
- Option menu (overflow menu - dấu 3 chấm) cho phép tạo thư mục mới và file văn bản mới
- Xử lý quyền truy cập bộ nhớ phù hợp với các phiên bản Android khác nhau
