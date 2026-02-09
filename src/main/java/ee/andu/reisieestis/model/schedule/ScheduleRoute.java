package ee.andu.reisieestis.model.schedule;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ScheduleRoute {
    private String id;
    private ScheduleFrom from;
    @JsonProperty("to")
    private ScheduleTo myTo;
    private int distance;
    private List<ScheduleRide> schedule;
}
