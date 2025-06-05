package com.example.beetag_app_new

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.beetag_app_new.API.ApiTags
import com.example.beetag_app_new.API.BeeApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.InputStream

class BeeViewModel : ViewModel() {

    val remoteRepository = BeeRemoteRepository(BeeApi)

    private val _currentTags = MutableStateFlow(emptyList<ApiTags>())
    val currentTags = _currentTags.asStateFlow()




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
}