package com.cloudtune.app.network

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface JioSaavnService {
    @GET("api.php")
    fun search(
        @Query("__call") call: String = "search.getResults",
        @Query("q") query: String,
        @Query("p") page: Int = 1,
        @Query("n") n: Int = 20,
        @Query("_format") format: String = "json",
        @Query("_marker") marker: Boolean = true
    ): Call<JioSaavnSearchResponse>
}
