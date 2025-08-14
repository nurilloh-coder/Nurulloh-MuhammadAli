package org.example.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
@Data
@NoArgsConstructor

public class Category {
    private int id;
    private String name;
    private List<Expense> expenses= new ArrayList<Expense>();

}
