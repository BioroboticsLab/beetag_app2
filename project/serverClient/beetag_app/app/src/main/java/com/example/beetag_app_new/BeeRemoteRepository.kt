package com.example.beetag_app_new

import android.util.Log
import com.example.beetag_app_new.API.ApiTags
import com.example.beetag_app_new.API.BeeApi
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.InputStream



class BeeRemoteRepository() {

    suspend fun getTagsByFile(file: File){


        val body = MultipartBody.Builder().setType(MultipartBody.FORM).addFormDataPart(
            "file",
            file.name,
            RequestBody.create(MediaType.parse("image/jpeg"),file)
        ).build()
        try{
            Log.d(this.javaClass.name,"getTagsByFile() started")
            //currentTags = BeeApi.retrofitService.uploadAndGetTags(body).tags
        }catch(e: Exception){
            Log.e(this.javaClass.name,"getTagsByFile() failed")
        }
    }


    suspend fun getTagsByInputStream(inputStream : InputStream, type: String = "image/jpeg", save : Boolean) : List<ApiTags>{
        val part = MultipartBody.Part.createFormData(
            "file",
            "tempName",
            RequestBody.create(MediaType.parse(type),inputStream.readBytes())
        )

        try{
            Log.d(this.javaClass.name,"getTagsByInputStream() started")
            val response = if(save) {BeeApi.retrofitService.uploadAndGetTags(part)} else {BeeApi.retrofitService.uploadAndGetTagsNoSave(part)}
            Log.d(this.javaClass.name,"Request successful. ${response.nTags} Tags found")
            return response.tags


        }catch(e: Exception){
            Log.e(this.javaClass.name,"getTagsByInputStream() failed \n $e")
            return emptyList()
        }

    }

}