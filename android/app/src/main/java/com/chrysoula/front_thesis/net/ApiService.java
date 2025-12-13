package com.chrysoula.front_thesis.net;

import com.chrysoula.front_thesis.log_reg_model.LoginRequest;
import com.chrysoula.front_thesis.log_reg_model.RegisterRequest;
import com.chrysoula.front_thesis.log_reg_model.UserDto;
import com.chrysoula.front_thesis.model.DTOback;
import com.chrysoula.front_thesis.model.RecommendationResponse;
import com.chrysoula.front_thesis.model.UserRecoPlaceLogRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

//all backend endpoints used by the app
public interface ApiService {
    @POST("/api/reco")
    Call<RecommendationResponse> fetch(@Body DTOback payload);

    @POST("/api/user-reco-log/place")
    Call<Void> logPlaceVisit(@Body UserRecoPlaceLogRequest body);

    @POST("/api/auth/login")
    Call<UserDto> login(@Body LoginRequest request);

    @POST("/api/auth/register")
    Call<UserDto> register(@Body RegisterRequest request);
}