package ru.ssau.web.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "mood_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MoodHistory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mood_id", nullable = false)
    private Mood mood;

    @CreationTimestamp
    @Column(name = "tracked_at", nullable = false, updatable = false)
    private LocalDateTime trackedAt;

    @Column(length = 300)
    private String note;
}