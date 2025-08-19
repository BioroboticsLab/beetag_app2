package com.example.beetag_app_new

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.beetag_app_new.API.ApiTags
import com.example.beetag_app_new.API.BeeApi
import com.example.beetag_app_new.data.BeeBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream

class BeeViewModel : ViewModel() {

    private val _showMessageState = MutableStateFlow(true)
    val showMessageState = _showMessageState.asStateFlow()

    private val _photoShape = MutableStateFlow(Pair(0,0))
    val photoShape = _photoShape.asStateFlow()

    private val _urlState = MutableStateFlow(BeeApi.url)
    val urlState = _urlState.asStateFlow()

    private val remoteRepository = BeeRemoteRepository()

    //TODO: Remove
    private val _currentTags = MutableStateFlow(emptyList<ApiTags>())
    val currentTags = _currentTags.asStateFlow()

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

    fun onTakePhoto(bitmap: Bitmap) : Int {
        _bitmaps.value += BeeBitmap(bitmap)
//        _bitmaps.value.add(BeeBitmap(bitmap))
//        _bitmaps.value = _bitmaps.value
        return _bitmaps.value.lastIndex
    }

    fun deleteBeeBitmap(beeBitmap: BeeBitmap){
        _bitmaps.value -= beeBitmap
    }

    //TODO: remove function
    fun testApi(context: Context){
        var iStream : InputStream? = null

        try {
            iStream = context.assets.open("beetag_app_reduced.jpg")

        }catch(e: Exception){
            Log.e(this.javaClass.name,"could not open file")

        }

        viewModelScope.launch {
            _currentTags.value = remoteRepository.getTagsByInputStream(iStream!!)
        }
    }
    //TODO: might have to remove
    fun decodeInputStream(inputStream : InputStream){
        viewModelScope.launch{
            remoteRepository.getTagsByInputStream(inputStream)
        }
    }

    fun decodeBeeBitmap(beeBitmap : BeeBitmap){
        val bos = ByteArrayOutputStream()
        beeBitmap.bitmap.compress(Bitmap.CompressFormat.PNG, 0, bos)
        viewModelScope.launch {
            beeBitmap.setTag(remoteRepository.getTagsByInputStream(ByteArrayInputStream(bos.toByteArray())))
        }
    }
}