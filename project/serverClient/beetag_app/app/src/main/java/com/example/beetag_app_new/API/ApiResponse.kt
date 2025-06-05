package com.example.beetag_app_new.API

data class ApiResponse(
    val nTags : Int,
    val tags : List<ApiTags>
) {
}