// 📄 model/Tarea.kt
package model

import android.os.Parcel
import android.os.Parcelable

data class Tarea(
    val id: Int = 0,
    val idLista: Int,
    val titulo: String,
    val descripcion: String,
    var completada: Boolean,
    var fechaVencimiento: Long? = null
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readByte() != 0.toByte(),
        parcel.readValue(Long::class.java.classLoader) as? Long
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeInt(idLista)
        parcel.writeString(titulo)
        parcel.writeString(descripcion)
        parcel.writeByte(if (completada) 1 else 0)
        parcel.writeValue(fechaVencimiento)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<Tarea> {
        override fun createFromParcel(parcel: Parcel): Tarea = Tarea(parcel)
        override fun newArray(size: Int): Array<Tarea?> = arrayOfNulls(size)
    }
}

