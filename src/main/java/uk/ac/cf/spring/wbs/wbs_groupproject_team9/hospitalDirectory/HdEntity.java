package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;


@Entity
@Getter
@Setter
@Table(name = "hospitals")
public class HdEntity{

    @Id
    @Column(name = "id")
    private UUID id = UUID.randomUUID();

    @Column(name = "name")
    private String name;

    @Column(name = "reference_code")
    private String referralCode;

    @Version
    private Integer version;
}
