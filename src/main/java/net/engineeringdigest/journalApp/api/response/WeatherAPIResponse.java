package net.engineeringdigest.journalApp.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class WeatherAPIResponse {


    private Current current;


@Getter
@Setter
public class Current{
    @JsonProperty("temperature")
        private int temp;
        private int feelslike;

    }

}
