package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "personnel")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonnelEntity {
    @Id
    private UUID id;
    private String code;
    private String nom;
    private String prenom;
    private String role;
    private String departement;
}
