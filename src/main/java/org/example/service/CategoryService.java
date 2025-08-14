package org.example.service;

import org.example.entity.Category;

import static org.example.Util.Utils.*;

public class CategoryService {
    public static void service(){
        while(true){
            System.out.println("""
                    0 exit
                    1 add category
                    2 show categories
                    3 add expense
                    4 show expense by category
                    5 show overall expense
                    """);
            switch (strScanner.nextLine()){
                case "0"->{return;}
                case "1"->{addCategory();}
                case "2"->{}
                case "3"->{}
                case "4"->{}
                case "5"->{}
            }
        }
    }

    private static void addCategory() {
        System.out.println("enter category name");
        String categoryName = strScanner.nextLine();
        currentUser.getCategories().stream().filter(category -> categoryName.equals(category.getName()))
                .findFirst().ifPresent(category -> {
                    System.out.println("you already have a category with that name");
                });
        Category category = new Category();
        currentUser.setCategories();
    }
}
