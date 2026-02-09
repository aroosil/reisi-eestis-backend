package ee.andu.reisieestis.model.schedule;

import lombok.Data;

@Data
public class ScheduleRide {
    private String id;
    private double price;
    private ScheduleStart start;
    private ScheduleEnd end;
    private ScheduleCompany company;
}
