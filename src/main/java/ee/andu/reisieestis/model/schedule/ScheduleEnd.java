package ee.andu.reisieestis.model.schedule;

import lombok.Data;

@Data
public class ScheduleEnd {
    private String date;
    private int timezone_type;
    private String timezone;
}
