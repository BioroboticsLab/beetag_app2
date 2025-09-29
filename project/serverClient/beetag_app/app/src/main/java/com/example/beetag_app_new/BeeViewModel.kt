package com.example.beetag_app_new

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.beetag_app_new.API.BeeApi
import com.example.beetag_app_new.data.BeeBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class BeeViewModel : ViewModel() {

    private val _showMessageState = MutableStateFlow(true)
    val showMessageState = _showMessageState.asStateFlow()

    private val _photoShape = MutableStateFlow(Pair(0,0))
    val photoShape = _photoShape.asStateFlow()

    private val _urlState = MutableStateFlow(BeeApi.url)
    val urlState = _urlState.asStateFlow()

    private val remoteRepository = BeeRemoteRepository()

    private val _bitmaps = MutableStateFlow<List<BeeBitmap>>(emptyList())
    val bitmaps = _bitmaps.asStateFlow()

    var currentSelectedBitmap : BeeBitmap? = null
        private set

    fun setShowMessageState(state : Boolean){
        _showMessageState.value = state
    }

    fun setPhotoShape(shape : Pair<Int,Int>){
        _photoShape.value = shape
    }

    fun setUrl(url: String){
        BeeApi.setUrl(url)
        _urlState.value = BeeApi.url
    }

    fun setSelectedBitmap(beeBitmap: BeeBitmap){
        this.currentSelectedBitmap = beeBitmap
    }

    fun onTakePhoto(bitmap: Bitmap) : BeeBitmap {
        val bbm = BeeBitmap(bitmap)
        _bitmaps.value += bbm
        return bbm
    }

    fun deleteBeeBitmap(beeBitmap: BeeBitmap){
        _bitmaps.value -= beeBitmap
    }

    fun decodeBeeBitmap(beeBitmap : BeeBitmap){
        val bos = ByteArrayOutputStream()
        beeBitmap.bitmap.compress(Bitmap.CompressFormat.PNG, 0, bos)
        viewModelScope.launch {
            beeBitmap.setTag(remoteRepository.getTagsByInputStream(ByteArrayInputStream(bos.toByteArray())))
        }
    }
}