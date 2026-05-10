package chnu341.myproject1.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@ToString
@Document

public class Item {
    @Id
    private String id;
    private String name;
    private String code;
    private String description;

    public Item(String name, String code, String description) {
        this.name = name;
        this.code = code;
        this.description = description;

    }

    @Override
    public boolean equals(Object o) {
        if(this==o) return true;
        if(o==null || getClass() != o.getClass()) return false;

        Item item = (Item) o;
        return getId(). equals(item.getId());

    }

@Override
    public int hashCode() { return getId().hashCode();}

}
