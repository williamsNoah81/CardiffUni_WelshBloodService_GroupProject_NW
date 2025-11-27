package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.UUID;

// Represents a category in the db
@Entity
@Table(name = "categories")
@Data
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String name;
}
