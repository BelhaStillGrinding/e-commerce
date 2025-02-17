package com.example.demo.dto;

import com.example.demo.model.OrderState;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class OrderDTO {
    private Long id;
    private LocalDateTime orderDate;
    private double total;
    @Size(min = 1, max = 10,message = "L'ordine non puo contenere piu di 10 prodotti")

    private List<ProductDTO> products;
    @NotNull
    private ClientDTO client;
    private OrderState state;


}
