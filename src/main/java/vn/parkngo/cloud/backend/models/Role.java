package vn.parkngo.cloud.backend.models;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Getter
@Setter
@Document(collection = "role")
public class Role {
    public String genId() {
        return "role-" + new ObjectId();
    }

    public Role() {
        this.id = genId();
    }

    @Id
    private String id;

    private String name;
    private String description;
    private List<Permission> permissions;
    private String headquarterId;
    private String parkingStationId;
    private Boolean isPublic;
}