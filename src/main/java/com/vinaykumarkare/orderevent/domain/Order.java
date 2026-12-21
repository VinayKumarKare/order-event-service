package com.vinaykumarkare.orderevent.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="orders", uniqueConstraints=@UniqueConstraint(columnNames="idempotency_key"))
public class Order {
    @Id private UUID id;
    @Column(name="idempotency_key", nullable=false) private String idempotencyKey;
    private String customerId; private String itemCode; private int quantity; private BigDecimal amount;
    private String status; private Instant createdAt;
    protected Order() {}
    public Order(String key,String customerId,String itemCode,int quantity,BigDecimal amount){
        this.id=UUID.randomUUID(); this.idempotencyKey=key; this.customerId=customerId; this.itemCode=itemCode;
        this.quantity=quantity; this.amount=amount; this.status="CREATED"; this.createdAt=Instant.now();
    }
    public UUID getId(){return id;} public String getCustomerId(){return customerId;}
    public String getItemCode(){return itemCode;} public int getQuantity(){return quantity;}
    public BigDecimal getAmount(){return amount;} public String getStatus(){return status;}
    public Instant getCreatedAt(){return createdAt;}
}
