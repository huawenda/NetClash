package com.github.kr328.clash.core.model

import android.os.Parcel
import android.os.Parcelable
import com.github.kr328.clash.core.util.Parcelizer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConnectionInfo(
    val id: String,
    val host: String = "",
    val destination: String = "",
    val port: Int = 0,
    val network: String = "",
    val uid: Int = -1,
    @SerialName("package")
    val packageName: String = "",
    val rule: String = "",
    val rulePayload: String = "",
    val chains: List<String> = emptyList(),
    val upload: Long = 0L,
    val download: Long = 0L,
    val start: Long = 0L,
) : Parcelable {
    override fun writeToParcel(parcel: Parcel, flags: Int) {
        Parcelizer.encodeToParcel(serializer(), parcel, this)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<ConnectionInfo> {
        override fun createFromParcel(parcel: Parcel): ConnectionInfo {
            return Parcelizer.decodeFromParcel(serializer(), parcel)
        }

        override fun newArray(size: Int): Array<ConnectionInfo?> {
            return arrayOfNulls(size)
        }
    }
}

@Serializable
data class ConnectionSnapshot(
    val connections: List<ConnectionInfo> = emptyList(),
)
