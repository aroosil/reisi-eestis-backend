package ee.andu.reisieestis.model.schedule;

import lombok.Data;

import java.util.List;

@Data
public class ScheduleRoot {
    private String id;
    private ScheduleExpirationDate expires;
    public List<ScheduleRoute> routes;
}
