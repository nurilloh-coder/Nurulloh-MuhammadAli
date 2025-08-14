package org.example.entity;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
public class User {
    private int id;
    private String username;
    private String password;
    private List<Category> categories= new ArrayList<Category>();
}


