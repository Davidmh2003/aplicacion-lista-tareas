package model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val email: String,
    val password: String,
    val rol: String = "normal"
) : Parcelable