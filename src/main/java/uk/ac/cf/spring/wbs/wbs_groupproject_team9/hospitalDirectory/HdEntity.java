package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;


import lombok.Getter;
import lombok.Setter;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;


@Getter
@Setter
@Table(name = "hospitals")
public class HdEntity{

    @Id
    @Column("id")
    private UUID id = UUID.randomUUID();

    @Column("name")
    private String name;

    @Column("reference_code")
    private String referralCode;

    @Version
    private Integer version;
}
