package ee.andu.reisieestis.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Date created;
    private String firstName;
    private String lastName;

    private String fromValue;
    private String toValue;

    private String start;
    private String endValue;
    private String timezone;
    private double price;
    private String company;
}
