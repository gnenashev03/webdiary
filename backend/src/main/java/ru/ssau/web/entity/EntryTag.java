package ru.ssau.web.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "entry_tags")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class EntryTag {

    @EmbeddedId
    private EntryTagId id = new EntryTagId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("entryId")
    @JoinColumn(name = "entry_id")
    private Entry entry;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("tagId")
    @JoinColumn(name = "tag_id")
    private Tag tag;

    @CreationTimestamp
    @Column(name = "assigned_at", nullable = false, updatable = false)
    private LocalDateTime assignedAt;

    public EntryTag(Entry entry, Tag tag) {
        this.entry = entry;
        this.tag = tag;
        this.id.setEntryId(entry.getId());
        this.id.setTagId(tag.getId());
    }
}