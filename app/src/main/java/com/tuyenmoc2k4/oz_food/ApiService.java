package com.tuyenmoc2k4.oz_food;

import com.tuyenmoc2k4.oz_food.models.LoginRequest;
import com.tuyenmoc2k4.oz_food.models.LoginResponse;
import com.tuyenmoc2k4.oz_food.models.RegisterRequest;
import com.tuyenmoc2k4.oz_food.models.RegisterResponse;

import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    // Users
    @POST("api/users/register")
    Call<RegisterResponse> userRegister(@Body RegisterRequest body);

    @POST("api/users/login")
    Call<LoginResponse> userLogin(@Body LoginRequest body);

    @GET("api/users")
    Call<ResponseBody> getUsers(@Header("Authorization") String bearerToken);

    @GET("api/users/{id}")
    Call<ResponseBody> getUserById(@Header("Authorization") String bearerToken, @Path("id") String id);

    @PUT("api/users/{id}")
    Call<ResponseBody> updateUser(@Header("Authorization") String bearerToken, @Path("id") String id, @Body Map<String, Object> body);

    @DELETE("api/users/{id}")
    Call<ResponseBody> deleteUser(@Header("Authorization") String bearerToken, @Path("id") String id);

    // Auth (duplicate endpoints as separate router)
    @POST("api/auth/register")
    Call<ResponseBody> authRegister(@Body Map<String, Object> body);

    @POST("api/auth/login")
    Call<ResponseBody> authLogin(@Body Map<String, Object> body);

    // Categories
    @GET("api/categories")
    Call<ResponseBody> getCategories();

    @GET("api/categories/{id}")
    Call<ResponseBody> getCategoryById(@Path("id") String id);

    @POST("api/categories")
    Call<ResponseBody> createCategory(@Header("Authorization") String bearerToken, @Body Map<String, Object> body);

    @PUT("api/categories/{id}")
    Call<ResponseBody> updateCategory(@Header("Authorization") String bearerToken, @Path("id") String id, @Body Map<String, Object> body);

    @DELETE("api/categories/{id}")
    Call<ResponseBody> deleteCategory(@Header("Authorization") String bearerToken, @Path("id") String id);

    // Restaurants
    @GET("api/restaurants")
    Call<ResponseBody> getRestaurants();

    @GET("api/restaurants/{id}")
    Call<ResponseBody> getRestaurantById(@Path("id") String id);

    @POST("api/restaurants")
    Call<ResponseBody> createRestaurant(@Header("Authorization") String bearerToken, @Body Map<String, Object> body);

    @PUT("api/restaurants/{id}")
    Call<ResponseBody> updateRestaurant(@Header("Authorization") String bearerToken, @Path("id") String id, @Body Map<String, Object> body);

    @DELETE("api/restaurants/{id}")
    Call<ResponseBody> deleteRestaurant(@Header("Authorization") String bearerToken, @Path("id") String id);

    // Foods
    @GET("api/foods")
    Call<List<com.tuyenmoc2k4.oz_food.models.Food>> getFoods(@Query("categoryId") String categoryId, @Query("restaurantId") String restaurantId);

    @GET("api/foods/{id}")
    Call<ResponseBody> getFoodById(@Path("id") String id);

    @POST("api/foods")
    Call<ResponseBody> createFood(@Header("Authorization") String bearerToken, @Body Map<String, Object> body);

    @PUT("api/foods/{id}")
    Call<ResponseBody> updateFood(@Header("Authorization") String bearerToken, @Path("id") String id, @Body Map<String, Object> body);

    @DELETE("api/foods/{id}")
    Call<ResponseBody> deleteFood(@Header("Authorization") String bearerToken, @Path("id") String id);

    // Cart (requires auth)
    @GET("api/cart")
    Call<ResponseBody> getCart(@Header("Authorization") String bearerToken);

    @POST("api/cart/add")
    Call<ResponseBody> addToCart(@Header("Authorization") String bearerToken, @Body Map<String, Object> body);

    @PUT("api/cart/update")
    Call<ResponseBody> updateCartItem(@Header("Authorization") String bearerToken, @Body Map<String, Object> body);

    @DELETE("api/cart/remove")
    Call<ResponseBody> removeCartItem(@Header("Authorization") String bearerToken, @Body Map<String, Object> body);

    @DELETE("api/cart/clear")
    Call<ResponseBody> clearCart(@Header("Authorization") String bearerToken);

    // Orders (requires auth, some admin)
    @POST("api/order/create")
    Call<ResponseBody> createOrder(@Header("Authorization") String bearerToken, @Body Map<String, Object> body);

    @GET("api/order")
    Call<ResponseBody> getUserOrders(@Header("Authorization") String bearerToken);

    @GET("api/order/{id}")
    Call<ResponseBody> getOrderById(@Header("Authorization") String bearerToken, @Path("id") String id);

    @PUT("api/order/{id}/status")
    Call<ResponseBody> updateOrderStatus(@Header("Authorization") String bearerToken, @Path("id") String id, @Body Map<String, Object> body);

    // Payments (requires auth, some admin)
    @POST("api/payment/create")
    Call<ResponseBody> createPayment(@Header("Authorization") String bearerToken, @Body Map<String, Object> body);

    @GET("api/payment")
    Call<ResponseBody> getUserPayments(@Header("Authorization") String bearerToken);

    @GET("api/payment/all")
    Call<ResponseBody> getAllPayments(@Header("Authorization") String bearerToken);

    @PUT("api/payment/{id}/status")
    Call<ResponseBody> updatePaymentStatus(@Header("Authorization") String bearerToken, @Path("id") String id, @Body Map<String, Object> body);

    // Reviews
    @POST("api/review")
    Call<ResponseBody> addReview(@Header("Authorization") String bearerToken, @Body Map<String, Object> body);

    @GET("api/review/food/{foodId}")
    Call<ResponseBody> getReviewsByFood(@Path("foodId") String foodId);

    @GET("api/review/restaurant/{restaurantId}")
    Call<ResponseBody> getReviewsByRestaurant(@Path("restaurantId") String restaurantId);
}
