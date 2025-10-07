package com.tecnicaltestvrsoftGUI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderDto {

    private UUID id;

    private String product;

    private int quantity;

    private LocalDateTime created;
}
