package ru.ssau.web.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "moods")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Builder
public class Mood {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(length = 10)
    private String emoji;


}