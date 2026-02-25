package com.example.mrdverkin.data

import android.content.Context
import com.example.mrdverkin.dto.OrderItem
import com.example.mrdverkin.security.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject

class OrderRepositoryImpl(
    private val context: Context
) : OrderRepository {

    override suspend fun getOrders(page: Int): Result<OrderPage> =
        withContext(Dispatchers.IO) {
            try {
                val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
                val sessionId = prefs.getString("JSESSIONID", null)

                val request = Request.Builder()
                    .url("https://fast-door.ru/api/list/sellerList?page=$page&size=10")
                    .addHeader("Cookie", "JSESSIONID=$sessionId")
                    .get()
                    .build()

                val response = NetworkClient.client.newCall(request).execute()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("Ошибка ${response.code}"))
                }

                val json = JSONObject(response.body!!.string())
                val arr = json.getJSONArray("orders")

                val orders = List(arr.length()) {
                    val o = arr.getJSONObject(it)
                    OrderItem(
                        id = o.getInt("id"),
                        fullName = o.getString("fullName"),
                        address = o.getString("address"),
                        phone = o.getString("phone"),
                        dateOrder = o.optString("dateOrder", null),
                        frontDoorQuantity = o.getInt("frontDoorQuantity"),
                        inDoorQuantity = o.getInt("inDoorQuantity"),
                        installerName = o.optString("installerName", null),
                        messageSeller = o.getString("messageSeller"),
                        nickname = o.getString("nickname")
                    )
                }

                Result.success(
                    OrderPage(
                        orders = orders,
                        totalPages = json.getInt("totalPages")
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun deleteOrder(orderId: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
                val sessionId = prefs.getString("JSESSIONID", null)

                val request = Request.Builder()
                    .url("https://fast-door.ru/api/delete?id=$orderId")
                    .addHeader("Cookie", "JSESSIONID=$sessionId")
                    .delete()
                    .build()

                val response = NetworkClient.client.newCall(request).execute()
                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(Exception("Ошибка ${response.code}"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
