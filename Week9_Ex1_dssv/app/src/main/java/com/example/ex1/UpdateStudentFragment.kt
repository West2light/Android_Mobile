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
 * Nhận thông tin sinh viên từ Safe Args
 */
class UpdateStudentFragment : Fragment() {
    
    // View Binding cho fragment
    private var _binding: FragmentUpdateStudentBinding? = null
    private val binding get() = _binding!!
    
    // ViewModel được chia sẻ giữa các Fragment
    private val viewModel: StudentViewModel by activityViewModels()
    
    // Nhận argument từ Safe Args (student được truyền từ StudentListFragment)
    private val args: UpdateStudentFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUpdateStudentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Hiển thị thông tin sinh viên lên form
        binding.editTxtMSSV.setText(args.student.mssv)
        binding.editTxtHoVaTen.setText(args.student.hoVaTen)
        
        // Vô hiệu hóa EditText MSSV (không cho phép sửa MSSV)
        binding.editTxtMSSV.isEnabled = false
        
        // Thiết lập sự kiện click cho các nút
        setupButtons()
    }

    /**
     * Thiết lập sự kiện click cho nút Cập nhật và Hủy
     */
    private fun setupButtons() {
        // Nút Cập nhật
        binding.btnUpdate.setOnClickListener {
            val hoVaTen = binding.editTxtHoVaTen.text.toString().trim()
            
            // Validate dữ liệu đầu vào
            if (hoVaTen.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập họ tên", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            // Cập nhật thông tin sinh viên trong ViewModel
            val success = viewModel.updateStudent(args.student.mssv, hoVaTen)
            
            if (success) {
                Toast.makeText(requireContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                // Quay lại màn hình danh sách
                findNavController().navigateUp()
            } else {
                Toast.makeText(requireContext(), "Không tìm thấy sinh viên", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Nút Hủy
        binding.btnCancel.setOnClickListener {
            // Quay lại màn hình danh sách
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
