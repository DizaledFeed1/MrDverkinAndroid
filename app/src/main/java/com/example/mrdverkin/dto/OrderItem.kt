package com.example.mrdverkin.dto

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.Path

data class Role(
    val authority: String
)

data class OrderItem(
    val id: Int,
    val fullName: String,
    val phone: String,
    val address: String,
    val messageSeller: String,
    val frontDoorQuantity: Int,
    val inDoorQuantity: Int,
    val installerName: String?,
    val messageMainInstaller: String? = null,
    val dateOrder: String,
    val nickname: String?
)

data class OrderResponse(
    val orderAttribute: OrderItem, // Это поле должно быть в ответе от сервера
    val role: List<Role> // Добавляем список ролей
)
interface OrderApi {
    @GET("api/edit/{id}")
    suspend fun getOrder(
        @Path("id") id: Int,
        @Header("Cookie") session: String
    ): OrderResponse

    @PATCH("api/edit/{id}")
    suspend fun patchOrder(
        @Path("id") id: Int,
        @Body request: OrderItem,
        @Header("Cookie") session: String
    ): Response<Unit>

}

//data class MainInstallerResponse(
//    val installers: List<Installer>,
//    val orders: List<OrderItem>,
//    val availabilityList: List<AvailabilityDate>,
//    val currentPage: Int,
//    val totalPages: Int
//)
//
//data class Installer(
//    val id: Int,
//    val fullName: String,
//    val phone: String
//)



object RetrofitInstance {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://fast-door.ru/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: OrderApi = retrofit.create(OrderApi::class.java)
}

