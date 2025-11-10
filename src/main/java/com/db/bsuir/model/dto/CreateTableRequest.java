package com.db.bsuir.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateTableRequest {
    private String tableName;
    private List<ColumnDefinition> columns;
}