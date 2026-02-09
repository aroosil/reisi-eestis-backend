package ee.andu.reisieestis.controller;

import ee.andu.reisieestis.dto.OrderDto;
import ee.andu.reisieestis.dto.RideInfoDTO;
import ee.andu.reisieestis.entity.Order;
import ee.andu.reisieestis.model.schedule.ScheduleRoot;
import ee.andu.reisieestis.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
public class OrderController {

//    TODO: getPrices, createOrder, checkPayment(to OrderService)

    @Autowired
    private OrderService orderService;

    @GetMapping("orders")
    public List<Order> getOrders(){
        return orderService.getOrders();
    }

    @GetMapping("schedules")
    private ScheduleRoot getPrices() {
        return orderService.getPrices();
    }

    @GetMapping("ride")
    public RideInfoDTO getRide(@RequestParam String rideId){
        return orderService.getScheduleRide(rideId);
    }

    @PostMapping("order")
    private Order makeOrder(@RequestBody OrderDto order) {
        return orderService.makeOrder(order);
    }
}
