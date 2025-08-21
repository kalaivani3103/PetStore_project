package org.hcl.petstore.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name="order_id")
    private Orders orders;

    private Integer petId;
    private String petName;
    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean returned;
    private LocalDate returnedDate;

}
