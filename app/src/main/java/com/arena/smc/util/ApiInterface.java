package com.arena.smc.util;

import org.json.JSONObject;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

/******
 **** Created By  TANVIR3488 AT 12/10/24 10:15 AM
 ******/


public interface ApiInterface {
    @Headers("Content-Type: application/json")
    @POST("user_login.json")
    public  Call<String> GET_ATTENDANCE_STATUS(@Body RequestBody JSONObject);


}
