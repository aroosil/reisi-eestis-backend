package ee.andu.reisieestis.dto;

import ee.andu.reisieestis.model.schedule.ScheduleRide;
import lombok.Data;

@Data
public class RideInfoDTO {
    private String from;
    private String to;
    private ScheduleRide scheduleRide;
}
