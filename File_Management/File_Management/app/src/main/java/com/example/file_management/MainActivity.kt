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
            // Kiểm tra xem có thể list files không (quan trọng cho Android 10+)
            try {
                val files = publicStorage.listFiles()
                if (files != null) {
                    // Có thể truy cập được, trả về thư mục công khai
                    return publicStorage
                }
            } catch (e: SecurityException) {
                // Không có quyền truy cập, thử các cách khác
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
        
        // Cuối cùng, fallback về thư mục riêng của ứng dụng
        return getExternalFilesDir(null)?.parentFile?.parentFile
    }

    private fun handleItemClick(file: File) {
        if (file.isDirectory) {
            // Điều hướng vào thư mục
            currentDirectory = file
            loadFiles()
        } else {
            // Mở file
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

        // Kiểm tra xem có thể ghi vào thư mục cha không
        val parentDir = file.parentFile
        if (parentDir == null || !parentDir.canWrite()) {
            showErrorDialog(
                "Không có quyền ghi",
                "Không có quyền ghi vào thư mục: ${parentDir?.absolutePath ?: "không xác định"}\n\n" +
                        "Vui lòng cấp quyền 'All files access' trong Settings."
            )
            return
        }

        // Kiểm tra file/folder có tồn tại không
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
                
                // Validate tên mới
                if (newName.isEmpty()) {
                    Toast.makeText(this, "Tên không được để trống", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (newName == file.name) {
                    Toast.makeText(this, "Tên mới giống tên cũ", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Kiểm tra ký tự không hợp lệ trong tên file
                val invalidChars = charArrayOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')
                if (newName.any { it in invalidChars }) {
                    showErrorDialog(
                        "Tên không hợp lệ",
                        "Tên không được chứa các ký tự: / \\ : * ? \" < > |"
                    )
                    return@setPositiveButton
                }

                val newFile = File(file.parent, newName)
                
                // Kiểm tra tên mới đã tồn tại chưa
                if (newFile.exists()) {
                    showErrorDialog(
                        "Tên đã tồn tại",
                        "Đã có ${if (newFile.isDirectory) "thư mục" else "file"} với tên '$newName' trong thư mục này."
                    )
                    return@setPositiveButton
                }

                // Thử đổi tên
                android.util.Log.d("MainActivity", "Attempting to rename: ${file.absolutePath} to ${newFile.absolutePath}")
                
                try {
                    if (file.renameTo(newFile)) {
                        android.util.Log.d("MainActivity", "Rename successful")
                        Toast.makeText(this, "Đổi tên thành công", Toast.LENGTH_SHORT).show()
                        loadFiles()
                    } else {
                        android.util.Log.e("MainActivity", "Rename failed: renameTo() returned false")
                        
                        // Xác định nguyên nhân lỗi
                        val errorMessage = when {
                            !file.exists() -> "File hoặc thư mục không tồn tại."
                            newFile.exists() -> "Tên mới đã tồn tại."
                            !parentDir.canWrite() -> "Không có quyền ghi vào thư mục này."
                            file.isDirectory && file.listFiles()?.any { !it.canWrite() } == true -> 
                                "Thư mục chứa file không thể ghi."
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager() ->
                                "Cần quyền 'All files access' để đổi tên thư mục trên Android 11+."
                            else -> "Không thể đổi tên. Có thể do:\n" +
                                    "- Không có quyền ghi\n" +
                                    "- Thư mục đang được sử dụng\n" +
                                    "- Thư mục hệ thống không thể đổi tên"
                        }
                        
                        showErrorDialog("Không thể đổi tên", errorMessage)
                    }
                } catch (e: SecurityException) {
                    android.util.Log.e("MainActivity", "SecurityException during rename: ${e.message}", e)
                    showErrorDialog(
                        "Lỗi quyền truy cập",
                        "Không có quyền đổi tên file/thư mục này.\n\n" +
                                "Vui lòng cấp quyền 'All files access' trong Settings."
                    )
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Exception during rename: ${e.message}", e)
                    showErrorDialog("Lỗi", "Đã xảy ra lỗi khi đổi tên: ${e.message}")
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    /**
     * Kiểm tra quyền ghi vào external storage
     */
    private fun checkWritePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ cần MANAGE_EXTERNAL_STORAGE
            Environment.isExternalStorageManager()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10: có thể ghi vào thư mục riêng, nhưng cần WRITE_EXTERNAL_STORAGE cho thư mục công khai
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // Android 9 trở xuống
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Hiển thị dialog yêu cầu quyền ghi
     */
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
                    // Mở Settings để cấp MANAGE_EXTERNAL_STORAGE
                    try {
                        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                        intent.data = Uri.parse("package:$packageName")
                        startActivity(intent)
                    } catch (e: Exception) {
                        // Fallback: mở Settings chung
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        intent.data = Uri.parse("package:$packageName")
                        startActivity(intent)
                    }
                } else {
                    // Yêu cầu quyền WRITE_EXTERNAL_STORAGE
                    requestWritePermission()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    /**
     * Yêu cầu quyền WRITE_EXTERNAL_STORAGE (cho Android 10 trở xuống)
     */
    private fun requestWritePermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            val permissions = arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            requestPermissionLauncher.launch(permissions)
        }
    }

    /**
     * Hiển thị dialog lỗi chi tiết
     */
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
            displayNames.add(" .. (Thư mục cha: ${parentDir.name})")
        }

        // Thêm các thư mục con trong thư mục hiện tại
        val subDirs = currentDirectory?.listFiles()?.filter { it.isDirectory && it.absolutePath != file.absolutePath }?.toList() ?: emptyList()
        for (dir in subDirs) {
            availableDirectories.add(dir)
            displayNames.add(" ${dir.name}")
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
                    displayNames.add(" ${dir.name} (cùng cấp)")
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
