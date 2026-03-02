package models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Tự động tạo getters, setters, toString, equals, và hashCode
@NoArgsConstructor // Tự động tạo constructor không tham số
@AllArgsConstructor // Tự động tạo constructor có tất cả các tham số
@Entity
@Table(name = "OrderDetails")
public class OrderDetail {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Quan hệ Many-to-One: Một chi tiết thuộc về một Order
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    // Quan hệ Many-to-One: Một chi tiết liên kết với một Shirt
    @ManyToOne
    @JoinColumn(name = "shirt_id")
    private Shirt shirt;

    @Column(name = "quantity")
    private int quantity;

    @Column(name = "price")
    private Double price; // Giá của 1 sản phẩm lúc mua
}