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
