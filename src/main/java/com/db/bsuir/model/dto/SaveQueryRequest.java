package com.db.bsuir.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveQueryRequest {
    private String name;
    private String query;
}