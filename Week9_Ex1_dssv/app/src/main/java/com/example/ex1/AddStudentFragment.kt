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
