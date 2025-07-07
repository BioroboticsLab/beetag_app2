package com.example.beetag_app_new.data

import android.graphics.Bitmap
import com.example.beetag_app_new.API.ApiTags

data class BeeBitmap(val bitmap: Bitmap) {
    var tags : List<ApiTags>? = null
        set(value) {
            field = value
            hasBeenScanned = true
        }
    var hasBeenScanned : Boolean = false
        private set

    constructor(bitmap: Bitmap, tags: List<ApiTags>) : this(bitmap){
        this.tags = tags
    }
}
