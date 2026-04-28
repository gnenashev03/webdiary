package ru.ssau.web.entity;

import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class EntryTagId implements Serializable {
    private Long entryId;
    private Long tagId;
}