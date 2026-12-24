package com.github.libretube.extensions

import android.os.Bundle
import android.os.Parcelable
import androidx.core.os.BundleCompat
import java.io.Serializable

inline fun <reified T : Parcelable> Bundle.parcelable(key: String?): T? {
    return BundleCompat.getParcelable(this, key, T::class.java)
}

inline fun <reified T : Parcelable> Bundle.parcelableList(key: String?): ArrayList<T>? {
    return BundleCompat.getParcelableArrayList(this, key, T::class.java)
}

inline fun <reified T : Parcelable> Bundle.parcelableArrayList(key: String?): ArrayList<T>? {
    return BundleCompat.getParcelableArrayList(this, key, T::class.java)
}

inline fun <reified T : Serializable> Bundle.serializable(key: String?): T? {
    return BundleCompat.getSerializable(this, key, T::class.java)
}


/**
 * Create a [Bundle] by adding values to it with one of the type-safe [put] methods.
 */
inline fun buildBundle(block: Bundle.() -> Unit): Bundle = Bundle().apply(block)

fun Bundle.put(key: String, value: String?) = putString(key, value)
fun Bundle.put(key: String, value: Boolean) = putBoolean(key, value)
fun Bundle.put(key: String, value: Int) = putInt(key, value)
fun Bundle.put(key: String, value: Long?) =
    if (value != null) putLong(key, value) else putString(key, null)
fun Bundle.put(key: String, value: Parcelable?) = putParcelable(key, value)
fun Bundle.put(key: String, value: Serializable?) = putSerializable(key, value)
fun Bundle.put(key: String, value: Array<String>?) = putStringArray(key, value)
fun Bundle.put(key: String, value: List<Parcelable>) =
    putParcelableArrayList(key, ArrayList(value))
