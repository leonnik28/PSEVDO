package com.db.bsuir.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SavedQuery {
    private int id;
    private String name;
    private String query;
    private LocalDateTime createdAt;
}
