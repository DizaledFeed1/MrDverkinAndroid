package com.example.mrdverkin.security

import okhttp3.OkHttpClient

object NetworkClient {
    private val cookieJar = MyCookieJar()

    val client: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .build()
}
