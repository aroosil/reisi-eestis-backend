package ee.andu.reisieestis.service;

import ee.andu.reisieestis.dto.OrderDto;
import ee.andu.reisieestis.dto.RideInfoDTO;
import ee.andu.reisieestis.entity.SchedulesEntry;
import ee.andu.reisieestis.helper.JsonReadWriteHelper;
import ee.andu.reisieestis.entity.Order;
import ee.andu.reisieestis.model.schedule.ScheduleRide;
import ee.andu.reisieestis.model.schedule.ScheduleRoot;
import ee.andu.reisieestis.model.schedule.ScheduleRoute;
import ee.andu.reisieestis.repository.OrderRepository;
import ee.andu.reisieestis.repository.PricesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class OrderService {

    // Cache
    private ScheduleRoot todaySchedule;
    private Double expirationTimestamp = null;
    private double nextCheckTimestamp;

    private final double cacheTimeLength = 5 * 60; // seconds

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private PricesRepository pricesRepository;
    @Autowired
    private JsonReadWriteHelper  jsonReadWriteHelper;

    public List<Order> getOrders(){
        return orderRepository.findAll();
    }

    public RideInfoDTO getScheduleRide(String rideId){
        ScheduleRoot root = getPrices();
        List<ScheduleRoute> routes = root.getRoutes();

        for(ScheduleRoute route : routes){
            List<ScheduleRide> rides = route.getSchedule();
            for(ScheduleRide ride : rides){
                if (Objects.equals(ride.getId(), rideId)) {
                    RideInfoDTO rideInfoDTO = new RideInfoDTO();
                    rideInfoDTO.setFrom(route.getFrom().getName());
                    rideInfoDTO.setTo(route.getMyTo().getName());
                    rideInfoDTO.setScheduleRide(ride);
                    return rideInfoDTO;
                }
            }
        }
        return null;
    }

    public Order makeOrder(OrderDto orderRequest) {
        System.out.println(orderRequest.toString());
        Order order = new Order();

        order.setCreated(new Date());
        order.setFirstName(orderRequest.getFirstName());
        order.setLastName(orderRequest.getLastName());

        RideInfoDTO rideInfoDTO = getScheduleRide(orderRequest.getRideId());

        if (rideInfoDTO == null){
            throw new RuntimeException("Ride Not Found");
        }
        System.out.println("Ride Info: " + rideInfoDTO.toString());
        order.setFromValue(rideInfoDTO.getFrom());
        order.setToValue(rideInfoDTO.getTo());

        order.setStart(rideInfoDTO.getScheduleRide().getStart().getDate());
        order.setEndValue(rideInfoDTO.getScheduleRide().getEnd().getDate());
        order.setPrice(rideInfoDTO.getScheduleRide().getPrice());
        order.setTimezone(rideInfoDTO.getScheduleRide().getStart().getTimezone());
        order.setCompany(rideInfoDTO.getScheduleRide().getCompany().getState());

        orderRepository.save(order);
        return order;
    }

    public ScheduleRoot getPrices() {
        if (canTakeFromCache()) {
            return todaySchedule;
        }

        String url = "https://assignments.novater.com/v1/bus/schedule";
        String token = "Basic YW5kcmVhczplMDI0Zjk1ODljMWU5ZDY0YjM0Y2IxMjU3ZDljOWRmYw==";
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<HttpHeaders> entity = new HttpEntity<>(null, headers);

        ScheduleRoot response = restTemplate.exchange(url, HttpMethod.GET, entity, ScheduleRoot.class).getBody();
        if (response == null) {
            throw new RuntimeException("Failed to get schedule");
        }
        // if not in repo, then save and log
        if (pricesRepository.findByScheduleId(response.getId()) == null) {
            // Save id to repo
            SchedulesEntry entry = new SchedulesEntry();
            entry.setScheduleId(response.getId());
            SchedulesEntry savedEntry = pricesRepository.save(entry);
            // Create JSON file with id as name
            ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
            String json = ow.writeValueAsString(response);
            jsonReadWriteHelper.writeJsonToFile(json, response.getId());
            // Limit to price_log_max_count amount of logs
            int price_log_max_count = 15;
            if (savedEntry.getId() > price_log_max_count) {
                long idToDelete = savedEntry.getId() - price_log_max_count;
                pricesRepository.deleteById(idToDelete);
            }
        }
        // update expiration timestamp
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS", Locale.ENGLISH);
        LocalDateTime localDateTime = LocalDateTime.parse(response.getExpires().getDate(), formatter);
        expirationTimestamp = (double) localDateTime.atZone(ZoneId.of("UTC")).toInstant().getEpochSecond();

        // cache schedule
        todaySchedule = response;
        setNextCheckTimestamp();

        return response;
    }

    private boolean canTakeFromCache() {
        // check if has been initiated
        if (todaySchedule == null || expirationTimestamp == null) {
            System.out.println("needs to initialise");
            return false;
        }
        long now = Instant.now().getEpochSecond();
        // time for next request
        if (nextCheckTimestamp < now) {
            System.out.println("time for next request");
            return false;
        }
        setNextCheckTimestamp();
        System.out.println("take from cache");
        return true;
    }

    private void setNextCheckTimestamp() {
        double nextTimestamp = Instant.now().getEpochSecond() + cacheTimeLength;
        nextCheckTimestamp = Math.min(expirationTimestamp, nextTimestamp);
    }
}
