package com.example.ex1

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data class đại diện cho thông tin của một sinh viên
 */
@Parcelize
data class Student(
    val mssv: String,
    var hoVaTen: String,
    var soDienThoai: String,
    var diaChi: String
) : Parcelable

