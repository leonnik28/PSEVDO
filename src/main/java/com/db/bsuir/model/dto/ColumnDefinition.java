package com.db.bsuir.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ColumnDefinition {
    private String name;
    private String type;
    private boolean nullable;
}
