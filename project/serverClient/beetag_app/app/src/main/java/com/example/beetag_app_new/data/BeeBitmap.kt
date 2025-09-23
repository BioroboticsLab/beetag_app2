package com.example.beetag_app_new.data

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.beetag_app_new.API.ApiTags


data class BeeBitmap(val bitmap: Bitmap) {
//    var tags : List<ApiTags> = emptyList()
//        set(value) {
//            field = value
//            hasBeenScanned = true
//        }


    var tags by mutableStateOf(emptyList<ApiTags>())
        private set

    var hasBeenScanned by mutableStateOf(false)
        private set

    fun setTag(tags : List<ApiTags>){
        this.tags = tags
        hasBeenScanned = true
    }
    constructor(bitmap: Bitmap, tags: List<ApiTags>) : this(bitmap){
        this.tags = tags
        this.hasBeenScanned = true
    }
}
