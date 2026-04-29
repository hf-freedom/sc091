package com.coupon.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class Product implements Serializable {
    private String id;
    private String name;
    private BigDecimal price;
    private String category;
}
