package com.concert.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Equipment {
    @Id
    private String id;
    private String name;
    private String category;   // LIGHT, SOUND, SCREENS, EFFECTS, RIGGING
    private String description;
    private Integer dailyRate;
    private String currency;
    private boolean active;
}
