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
