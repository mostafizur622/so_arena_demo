package com.arena.smc.util;

import static com.arena.print.BaseApplication.context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.annotation.NonNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import okio.Buffer;
import retrofit2.Retrofit;
import retrofit2.converter.scalars.ScalarsConverterFactory;

/**
 * Creadted BY tanvir3488 on 3/14/2023.
 */
public class JAPIClient {


        private static Retrofit retrofit = null;

        public static Retrofit getClient() {

            HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(interceptor)
                    .connectTimeout(15, TimeUnit.MINUTES)
                    .readTimeout(15, TimeUnit.MINUTES)
                    .writeTimeout(15, TimeUnit.MINUTES)
                    .addInterceptor(new Interceptor() {
                @NonNull
                @Override
                public Response intercept(@NonNull Chain chain) throws IOException {

                    try {
                        Request request = chain.request();
                        RequestBody oldBody = request.body();

                        Buffer buffer = new Buffer();
                        oldBody.writeTo(buffer);

                        String strOldBody = buffer.readUtf8();
                        Log.e("test", "intercept: "+chain.request().body().toString() );
                        JSONObject finaljsonObject = new JSONObject(strOldBody);


                        finaljsonObject.put("user_id", getPreference("user_id"));
                        finaljsonObject.put("so_id", getPreference("so_id"));
                        finaljsonObject.put("store_id", getPreference("store_id"));
                        finaljsonObject.put("user_group_id", getPreference("user_group_id"));
                        finaljsonObject.put("mac_id", getPreference("mac_id"));
                        finaljsonObject.put("territory_id", getPreference("territory_id"));
                        finaljsonObject.put("child_territory_id", getPreference("child_territory_id"));
                        finaljsonObject.put("tso_id", getPreference("tso_id"));
                        finaljsonObject.put("territory_product_group_id", getPreference("territory_product_group_id"));
                        finaljsonObject.put("office_id",getPreference("office_id"));
                        finaljsonObject.put("mac",getPreference("mac"));

                        Request.Builder rb =chain.request().newBuilder();


                        Request r = rb.post(
                                RequestBody.create(
                                        MediaType.get("application/json; charset=utf-8"),finaljsonObject.toString()
                                )
                        ).build();

                        Log.e("request", finaljsonObject.toString() );
                     Response response =   chain.proceed(r);
                        return response;
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }



                }
            }).build();




            retrofit = new Retrofit.Builder()
                    .baseUrl(URL.DOMAIN1)
                    .addConverterFactory(ScalarsConverterFactory.create())
                    .client(client)
                    .build();



            return retrofit;
        }



    public static String getPreference(String key)
    {
        String value="";
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        value = prefs.getString(key, "null");

        return value;

    }

    }

