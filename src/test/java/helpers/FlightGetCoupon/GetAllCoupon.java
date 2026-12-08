package helpers.FlightGetCoupon;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;
import okhttp3.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class GetAllCoupon {

    public static String getAllCoupon() throws IOException {
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("text/plain");
        RequestBody body = RequestBody.create(mediaType, "");
        Request request = new Request.Builder()
                .url("http://18.138.20.165:6008/api/Coupon/GetAll?Code=&PageNumber=1&PageSize=10")
                .addHeader("Accept", "application/json, text/plain, */*")
                .addHeader("Accept-Language", "en-US,en;q=0.9")
                .addHeader("Authorization", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJodHRwOi8vc2NoZW1hcy54bWxzb2FwLm9yZy93cy8yMDA1LzA1L2lkZW50aXR5L2NsYWltcy9zaWQiOiIzMDIwMiIsIm5hbWVpZCI6IjMwMjAyIiwicm9sZSI6IlN1cGVyIEFkbWluIiwiZW1haWwiOiJ6YWthcmlhc2hhaGVkLnRlY2hub25leHRAZ21haWwuY29tIiwidW5pcXVlX25hbWUiOiJ6YWthcmlhc2hhaGVkLnRlY2hub25leHRAZ21haWwuY29tIiwiUm9sZUlkIjoiMSIsIkJyYW5jaElkIjoiMSIsIkJyYW5jaE5hbWUiOiJGaXJzdCBUcmlwIiwiSXNTdXBlckFkbWluIjoiRmFsc2UiLCJJc01hc3RlckFkbWluIjoiRmFsc2UiLCJVc2VyTmFtZSI6Ilpha2FyaWEgU2hhaGVkIiwianRpIjoiMWVhYWM4OTEtYmQwYy00NDRlLTk0MWUtYzA2OGVmNTA0ODM0IiwibmJmIjoxNzQxNTA5NzY5LCJleHAiOjE3NDE1MzQ5NjksImlhdCI6MTc0MTUwOTc2OSwiaXNzIjoiaHR0cHM6Ly9sb2NhbGhvc3Q6NDQzMDQiLCJhdWQiOiJodHRwczovL2xvY2FsaG9zdDo1MDAwIn0.R5GfpvnllXyA3iLVIkJk5JeJc9zoixxu4peK7K9Kcjk")
                .addHeader("Cache-Control", "no-cache")
                .addHeader("Connection", "keep-alive")
                .addHeader("Origin", "http://13.229.20.77:6050")
                .addHeader("Pragma", "no-cache")
                .addHeader("Referer", "http://13.229.20.77:6050/")
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Safari/537.36")
                .addHeader("X-Active-Route", "coupon")
                .build();
        Response response = client.newCall(request).execute();

        return response.body().string();
    }

    public static void getActiveCoupon(String validDate, String activationDate, String flightTypeName) throws IOException {
        String response = getAllCoupon();
        Object document = Configuration.defaultConfiguration().jsonProvider().parse(response);

        List<Map<String, Object>> data = JsonPath.read(document, "$.data");
        for (Map<String, Object> coupon : data) {
            String validFrom = (String) coupon.get("validFrom");
            String validTo = (String) coupon.get("validTo");
            String activationStart = (String) coupon.get("activationStart");
            String activationEnd = (String) coupon.get("activationEnd");
            boolean isActive = (Boolean) coupon.get("isActive");
            String couponFlightTypeName = (String) coupon.get("flightTypeName");

            if (isActive &&
                    validDate.compareTo(validFrom) >= 0 && validDate.compareTo(validTo) <= 0 &&
                    activationDate.compareTo(activationStart) >= 0 && activationDate.compareTo(activationEnd) <= 0 &&
                    flightTypeName.equals(couponFlightTypeName)) {
                String code = (String) coupon.get("code");
                System.out.println("Coupon Code: " + code);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        getActiveCoupon("2025-03-09T12:30:58Z", "2025-03-09T12:30:58Z", "Domestic");
    }

}
