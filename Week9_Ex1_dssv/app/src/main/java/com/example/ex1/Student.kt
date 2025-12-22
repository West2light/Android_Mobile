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

