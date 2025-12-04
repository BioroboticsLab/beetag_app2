package com.example.beetag_app_new

import android.graphics.Bitmap
import android.graphics.Bitmap.createBitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.beetag_app_new.API.BeeApi
import com.example.beetag_app_new.data.BeeBitmap
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.lang.Thread.sleep

class BeeViewModel : ViewModel() {

    private val _showMessageState = MutableStateFlow(true)
    val showMessageState = _showMessageState.asStateFlow()

    private val _intervalCheckedState = MutableStateFlow(false)
    val intervalCheckedState = _intervalCheckedState.asStateFlow()

    private val _urlState = MutableStateFlow(BeeApi.url)
    val urlState = _urlState.asStateFlow()

    private val remoteRepository = BeeRemoteRepository()

    private val _bitmapInterval = MutableStateFlow<BeeBitmap>(BeeBitmap(createBitmap(1,1,Bitmap.Config.ARGB_4444)))
    val bitmapInterval = _bitmapInterval.asStateFlow()

    private val _bitmaps = MutableStateFlow<List<BeeBitmap>>(emptyList())
    val bitmaps = _bitmaps.asStateFlow()

    var currentSelectedBitmap : BeeBitmap? = null
        private set

    fun setBitmapInterval(bitmap : Bitmap){
        _bitmapInterval.value = BeeBitmap(bitmap)
    }

    fun setShowMessageState(state : Boolean){
        _showMessageState.value = state
    }

    fun setIntervalCheckedState(state : Boolean){
        _intervalCheckedState.value = state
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
            beeBitmap.setTag(remoteRepository.getTagsByInputStream(ByteArrayInputStream(bos.toByteArray()),save = true))
        }
    }


    fun decodeBeeBitmapInterval(takePhoto : () -> Unit){
        Log.d("decodeBeeBitmapInterval", "starting decode interval")

        val bos = ByteArrayOutputStream()
        viewModelScope.launch {
            while(intervalCheckedState.value) {
                bos.reset()
                Log.d("decodeBeeBitmapInterval", "will take photo ... ")
                takePhoto()
                _bitmapInterval.value.bitmap.compress(Bitmap.CompressFormat.PNG, 0, bos)
                Log.d("decodeBeeBitmapInterval", "photo taken and compressed")
                _bitmapInterval.value.setTag(
                    remoteRepository.getTagsByInputStream(
                        ByteArrayInputStream(bos.toByteArray()),
                        save = false
                    )
                )
                Log.d("decodeBeeBitmapInterval", "photo scanned")
                sleep(2500)
            }
        }
        Log.d("decodeBeeBitmapInterval","interval interrupted")
    }
}