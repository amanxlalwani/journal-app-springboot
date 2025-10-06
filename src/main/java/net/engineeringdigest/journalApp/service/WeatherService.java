package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.api.response.WeatherAPIResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.xml.ws.Response;

@Service
public class WeatherService {

    @Autowired
    private RestTemplate restTemplate ;

    private static final String KEY="993f45ccf26efffc53e35d07a6acf230";
    private static final String API="https://api.weatherstack.com/current?access_key=KEY&query=CITY";

    public WeatherAPIResponse getWeather(String city){
    String finalAPI=API.replace("KEY",KEY).replace("CITY",city);
    ResponseEntity<WeatherAPIResponse> response=restTemplate.exchange(finalAPI,HttpMethod.GET,null,WeatherAPIResponse.class);
    return  response.getBody();
    }

}
