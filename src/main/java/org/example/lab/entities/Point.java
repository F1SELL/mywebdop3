package org.example.lab.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class Point implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal x;
    private BigDecimal y;
    private Float r;
    private Boolean hit;
    private LocalDateTime currentTime;
    private Long executionTime;
    private String userId;

    public Boolean isHit(){

        return this.hit;
    }

    public Boolean getHit(){

        return this.hit;
    }
}
