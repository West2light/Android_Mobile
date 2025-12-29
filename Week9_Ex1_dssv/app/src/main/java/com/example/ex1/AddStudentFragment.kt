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
 * Sử dụng View Binding để quản lý view
 */
class AddStudentFragment : Fragment() {
    
    // View Binding cho fragment
    private var _binding: FragmentAddStudentBinding? = null
    private val binding get() = _binding!!
    
    // ViewModel được chia sẻ giữa các Fragment
    private val viewModel: StudentViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddStudentBinding.inflate(inflater, container, false)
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
            val mssv = binding.editTxtMSSV.text.toString().trim()
            val hoVaTen = binding.editTxtHoVaTen.text.toString().trim()
            
            // Validate dữ liệu đầu vào
            if (mssv.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập MSSV", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (hoVaTen.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập họ tên", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            // Thêm sinh viên vào ViewModel
            val success = viewModel.addStudent(Student(mssv, hoVaTen))
            
            if (success) {
                Toast.makeText(requireContext(), "Thêm sinh viên thành công", Toast.LENGTH_SHORT).show()
                // Quay lại màn hình danh sách
                findNavController().navigateUp()
            } else {
                Toast.makeText(requireContext(), "MSSV đã tồn tại", Toast.LENGTH_SHORT).show()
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
