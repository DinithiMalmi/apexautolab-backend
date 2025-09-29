package com.apexautolab.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final Map<String, String> otpStorage = new HashMap<>();

    private static final String API_URL = "https://smslenz.lk/api/send-sms";
    private static final String USER_ID = "691";
    private static final String API_KEY = "fc5970e7-793c-4427-b011-26d8f0a58b60";
    private static final String SENDER_ID = "SMSlenzDEMO";

    public String generateOtp(String phone) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        otpStorage.put(phone, otp);
        sendSms(phone, "Your ApexAutoLab OTP is " + otp);
        return otp;
    }

    public boolean verifyOtp(String phone, String otp) {
        return otp.equals(otpStorage.get(phone));
    }

    private void sendSms(String phone, String message) {
        RestTemplate restTemplate = new RestTemplate();
        Map<String, String> params = new HashMap<>();
        params.put("user_id", USER_ID);
        params.put("api_key", API_KEY);
        params.put("sender_id", SENDER_ID);
        params.put("contact", "+94" + phone.substring(1));
        params.put("message", message);
        restTemplate.postForObject(API_URL, params, String.class);
    }
}
