package ee.andu.reisieestis.repository;

import ee.andu.reisieestis.entity.SchedulesEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PricesRepository extends JpaRepository<SchedulesEntry, Long> {
    SchedulesEntry findByScheduleId(String scheduleId);
}
