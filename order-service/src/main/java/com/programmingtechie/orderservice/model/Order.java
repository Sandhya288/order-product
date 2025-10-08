package com.programmingtechie.orderservice.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "t_orders") // Table in DB for orders
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment primary key
    private Long id;

    private String orderNumber; // Unique identifier for the order (e.g., "ORD123")

    @OneToMany(cascade = CascadeType.ALL) // One order can have many line items
    private List<OrderLineItems> orderLineItemsList;
}

//This class represents the whole order itself.
//For example:

//Order Number: ORD123

//Contains:

//Laptop (2 qty, 50,000 each)

//Phone (3 qty, 20,000 each)


//Why two different classes?
//Because they represent different levels of data:
//Order = Parent entity → represents a complete order (overall transaction).
//OrderLineItems = Child entity → represents each product inside that order.

// Relationship:

//Order has one-to-many relation with OrderLineItems.
//In database:
//t_orders table stores order details.
//t_order_line_items table stores individual product details with a foreign key pointing to t_orders.

