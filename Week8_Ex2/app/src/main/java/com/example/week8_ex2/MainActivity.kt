package com.example.week8_ex2

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    
    // Khai báo các view trong giao diện
    private lateinit var etNumber: EditText              // EditText để nhập số nguyên
    private lateinit var radioOdd: RadioButton           // RadioButton cho số lẻ
    private lateinit var radioEven: RadioButton          // RadioButton cho số chẵn
    private lateinit var radioPrime: RadioButton         // RadioButton cho số nguyên tố
    private lateinit var radioSquare: RadioButton        // RadioButton cho số chính phương
    private lateinit var radioPerfect: RadioButton       // RadioButton cho số hoàn hảo
    private lateinit var radioFibonacci: RadioButton     // RadioButton cho số Fibonacci
    private lateinit var llNumberList: LinearLayout      // LinearLayout chứa danh sách số
    private lateinit var tvNoNumbers: TextView           // TextView hiển thị thông báo không có số
    private lateinit var scrollView: ScrollView          // ScrollView để cuộn danh sách
    
    // Danh sách các RadioButton để quản lý việc chỉ chọn một
    private val radioButtons = mutableListOf<RadioButton>()
    // Cờ để tránh vòng lặp vô hạn khi cập nhật RadioButton
    private var isUpdatingRadioButtons = false
    
    /**
     * Hàm onCreate - Khởi tạo Activity
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()  // Bật chế độ edge-to-edge
        setContentView(R.layout.activity_main)  // Set layout cho Activity
        
        // Xử lý window insets để tránh nội dung bị che bởi system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        initViews()         // Khởi tạo các view
        setupListeners()    // Thiết lập các listener
        updateNumberList()  // Cập nhật danh sách số ban đầu
    }
    
    /**
     * Khởi tạo các view từ layout
     */
    private fun initViews() {
        // Tìm và gán các view từ layout
        etNumber = findViewById(R.id.etNumber)
        radioOdd = findViewById(R.id.radioOdd)
        radioEven = findViewById(R.id.radioEven)
        radioPrime = findViewById(R.id.radioPrime)
        radioSquare = findViewById(R.id.radioSquare)
        radioPerfect = findViewById(R.id.radioPerfect)
        radioFibonacci = findViewById(R.id.radioFibonacci)
        llNumberList = findViewById(R.id.llNumberList)
        tvNoNumbers = findViewById(R.id.tvNoNumbers)
        scrollView = findViewById(R.id.scrollView)
        
        // Thêm tất cả RadioButton vào danh sách để quản lý
        radioButtons.addAll(listOf(radioOdd, radioEven, radioPrime, radioSquare, radioPerfect, radioFibonacci))
    }
    
    /**
     * Thiết lập các listener cho các view
     */
    private fun setupListeners() {
        // Lắng nghe sự thay đổi trong EditText
        etNumber.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                // Khi text thay đổi, cập nhật danh sách số
                updateNumberList()
            }
        })
        
        // Lắng nghe sự thay đổi của RadioButton - đảm bảo chỉ một được chọn
        radioButtons.forEach { radioButton ->
            radioButton.setOnCheckedChangeListener { button, isChecked ->
                // Chỉ xử lý khi RadioButton được check và không đang trong quá trình cập nhật
                if (isChecked && !isUpdatingRadioButtons) {
                    isUpdatingRadioButtons = true
                    // Bỏ chọn tất cả các RadioButton khác
                    radioButtons.forEach { if (it != button) it.isChecked = false }
                    isUpdatingRadioButtons = false
                    // Cập nhật danh sách số khi thay đổi lựa chọn
                    updateNumberList()
                }
            }
        }
    }
    
    /**
     * Cập nhật danh sách số dựa trên giá trị trong EditText và RadioButton được chọn
     */
    private fun updateNumberList() {
        val inputText = etNumber.text.toString().trim()
        
        // Nếu input rỗng, hiển thị thông báo không có số
        if (inputText.isEmpty()) {
            showNoNumbersMessage()
            return
        }
        
        // Chuyển đổi text thành số nguyên
        val maxNumber = inputText.toIntOrNull()
        // Nếu không phải số hợp lệ hoặc <= 0, hiển thị thông báo
        if (maxNumber == null || maxNumber <= 0) {
            showNoNumbersMessage()
            return
        }
        
        // Lấy danh sách số dựa trên RadioButton được chọn
        val numbers = when {
            radioOdd.isChecked -> getOddNumbers(maxNumber)           // Số lẻ
            radioEven.isChecked -> getEvenNumbers(maxNumber)         // Số chẵn
            radioPrime.isChecked -> getPrimeNumbers(maxNumber)       // Số nguyên tố
            radioSquare.isChecked -> getSquareNumbers(maxNumber)     // Số chính phương
            radioPerfect.isChecked -> getPerfectNumbers(maxNumber)   // Số hoàn hảo
            radioFibonacci.isChecked -> getFibonacciNumbers(maxNumber) // Số Fibonacci
            else -> emptyList()
        }
        
        // Hiển thị danh sách số hoặc thông báo nếu không có số nào
        if (numbers.isEmpty()) {
            showNoNumbersMessage()
        } else {
            showNumberList(numbers)
        }
    }
    
    /**
     * Hiển thị danh sách số trong LinearLayout
     * @param numbers Danh sách số cần hiển thị
     */
    private fun showNumberList(numbers: List<Int>) {
        // Xóa tất cả view cũ trong LinearLayout
        llNumberList.removeAllViews()
        // Ẩn TextView thông báo không có số
        tvNoNumbers.visibility = TextView.GONE
        // Hiển thị ScrollView
        scrollView.visibility = ScrollView.VISIBLE
        
        // Duyệt qua từng số và tạo TextView để hiển thị
        numbers.forEachIndexed { index, number ->
            // Tạo TextView để hiển thị số
            val textView = TextView(this)
            textView.text = number.toString()
            textView.textSize = 16f
            // Tính padding dựa trên density của màn hình
            val padding = (16 * resources.displayMetrics.density).toInt()
            textView.setPadding(padding, padding, padding, padding)
            
            // Thêm TextView vào LinearLayout
            llNumberList.addView(textView)
            
            // Thêm divider (đường kẻ phân cách) sau mỗi item trừ item cuối cùng
            if (index < numbers.size - 1) {
                val divider = View(this)
                val dividerParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (1 * resources.displayMetrics.density).toInt()
                )
                divider.layoutParams = dividerParams
                divider.setBackgroundColor(0xFFE0E0E0.toInt())  // Màu xám nhạt
                llNumberList.addView(divider)
            }
        }
    }
    
    /**
     * Hiển thị thông báo khi không có số nào thỏa mãn
     */
    private fun showNoNumbersMessage() {
        // Xóa tất cả view trong danh sách
        llNumberList.removeAllViews()
        // Ẩn ScrollView
        scrollView.visibility = ScrollView.GONE
        // Hiển thị TextView thông báo
        tvNoNumbers.visibility = TextView.VISIBLE
    }
    
    // ========== Các hàm tính toán các loại số ==========
    
    /**
     * Lấy danh sách số lẻ nhỏ hơn max
     * @param max Số giới hạn trên (không bao gồm)
     * @return Danh sách số lẻ
     */
    private fun getOddNumbers(max: Int): List<Int> {
        return (1 until max).filter { it % 2 != 0 }
    }
    
    /**
     * Lấy danh sách số chẵn nhỏ hơn max
     * @param max Số giới hạn trên (không bao gồm)
     * @return Danh sách số chẵn
     */
    private fun getEvenNumbers(max: Int): List<Int> {
        return (2 until max).filter { it % 2 == 0 }
    }
    
    /**
     * Lấy danh sách số nguyên tố nhỏ hơn max
     * @param max Số giới hạn trên (không bao gồm)
     * @return Danh sách số nguyên tố
     */
    private fun getPrimeNumbers(max: Int): List<Int> {
        if (max <= 2) return emptyList()
        return (2 until max).filter { isPrime(it) }
    }
    
    /**
     * Kiểm tra một số có phải là số nguyên tố không
     * @param n Số cần kiểm tra
     * @return true nếu n là số nguyên tố, false nếu không
     */
    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        if (n == 2) return true
        if (n % 2 == 0) return false  // Số chẵn > 2 không phải số nguyên tố
        
        // Chỉ kiểm tra các số lẻ từ 3 đến căn bậc hai của n
        var i = 3
        while (i * i <= n) {
            if (n % i == 0) return false
            i += 2
        }
        return true
    }
    
    /**
     * Lấy danh sách số chính phương nhỏ hơn max
     * Số chính phương là bình phương của một số nguyên (1, 4, 9, 16, 25, ...)
     * @param max Số giới hạn trên (không bao gồm)
     * @return Danh sách số chính phương
     */
    private fun getSquareNumbers(max: Int): List<Int> {
        val squares = mutableListOf<Int>()
        var i = 1
        while (true) {
            val square = i * i
            if (square >= max) break  // Dừng nếu bình phương >= max
            squares.add(square)
            i++
        }
        return squares
    }
    
    /**
     * Lấy danh sách số hoàn hảo nhỏ hơn max
     * Số hoàn hảo là số bằng tổng các ước số dương của nó (trừ chính nó)
     * Ví dụ: 6 = 1 + 2 + 3
     * @param max Số giới hạn trên (không bao gồm)
     * @return Danh sách số hoàn hảo
     */
    private fun getPerfectNumbers(max: Int): List<Int> {
        return (1 until max).filter { isPerfect(it) }
    }
    
    /**
     * Kiểm tra một số có phải là số hoàn hảo không
     * @param n Số cần kiểm tra
     * @return true nếu n là số hoàn hảo, false nếu không
     */
    private fun isPerfect(n: Int): Boolean {
        if (n < 2) return false
        
        var sum = 1  // Bắt đầu với 1 (ước số luôn có)
        var i = 2
        
        // Chỉ kiểm tra đến căn bậc hai của n
        while (i * i <= n) {
            if (n % i == 0) {
                sum += i  // Thêm ước số i
                // Thêm ước số n/i nếu i != n/i (tránh đếm trùng)
                if (i * i != n) {
                    sum += n / i
                }
            }
            i++
        }
        
        // Số hoàn hảo khi tổng các ước số (trừ chính nó) bằng chính nó
        return sum == n
    }
    
    /**
     * Lấy danh sách số Fibonacci nhỏ hơn max
     * Dãy Fibonacci: 1, 1, 2, 3, 5, 8, 13, 21, ...
     * Mỗi số bằng tổng hai số trước đó
     * @param max Số giới hạn trên (không bao gồm)
     * @return Danh sách số Fibonacci
     */
    private fun getFibonacciNumbers(max: Int): List<Int> {
        if (max <= 1) return emptyList()
        
        val fibonacci = mutableListOf<Int>()
        var a = 0  // Số Fibonacci thứ (n-2)
        var b = 1  // Số Fibonacci thứ (n-1)
        
        // Tính các số Fibonacci cho đến khi >= max
        while (b < max) {
            fibonacci.add(b)
            val next = a + b  // Số Fibonacci tiếp theo
            a = b
            b = next
        }
        
        return fibonacci
    }
}