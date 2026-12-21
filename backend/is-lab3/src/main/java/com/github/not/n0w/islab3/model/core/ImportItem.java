package com.github.not.n0w.islab3.model.core;

import com.github.not.n0w.islab3.model.user.UserEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
public class ImportItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    private ImportStatus status;

    @Column(name = "objects_count")
    private Integer objectsCount;

    @Column(name = "object_key")
    private String objectKey;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;
}
