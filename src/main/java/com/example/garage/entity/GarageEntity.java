package com.example.garage.entity;

//import com.example.garage.entity.enums.DayOfWeek;
import java.time.DayOfWeek;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "garages")
@Getter
@Setter
public class GarageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String address;
    @Column(nullable = false)
    private String telephone;
    @Column(nullable = false)
    private String email;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private Map<DayOfWeek, List<OpeningTime>> horairesOuverture;

    @OneToMany(mappedBy = "garage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleEntity> vehicles = new ArrayList<>();

    public static class OpeningTime {
        private LocalDate startTime;
        private LocalDate endTime;

        public OpeningTime() {}

        public OpeningTime(LocalDate startTime, LocalDate endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public LocalDate getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalDate startTime) {
            this.startTime = startTime;
        }

        public LocalDate getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalDate endTime) {
            this.endTime = endTime;
        }
    }
}
