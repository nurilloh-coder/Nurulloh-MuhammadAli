package org.example.service;

import lombok.SneakyThrows;
import org.example.entity.Category;
import org.example.entity.Expense;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Optional;

import static org.example.util.Context.*;
import static org.example.util.DBConnection.getStatement;
import static org.example.util.Utils.*;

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
                case "2"-> showCategories();
                case "3"->{addExpenses();}
                case "4"-> showCategory();
                case "5"->{showOverallExpenses();}
            }
        }
    }
    @SneakyThrows
    private static void addExpenses() {
        if (showCategories()) {
            return;
        }
        System.out.println("choose a category name to add expense");
        String categoryName = strScanner.nextLine();
        Optional<Category> first = currentUser.getCategories().stream()
                .filter(category -> category.getName().equals(categoryName))
                .findFirst();
        if (first.isEmpty()) {
            System.out.println("no category found");
            return;
        }
        Category category = first.get();
        System.out.println("enter the sum: ");
        double sum = intScanner.nextDouble();
        System.out.println("explanation: ");
        String explanation = strScanner.nextLine();
        Statement statement = getStatement();
        statement.execute("insert into expense (category_id,price,reason) values ('%d','%s',$$%s$$);".formatted(category.getId(), sum, explanation));
        statement.close();
    }


    @SneakyThrows
    private static void showOverallExpenses() {
        Statement totalSum = getStatement();
        ResultSet resultSet = totalSum.executeQuery("select category_id,sum(price) as sum from expense group by rollup(category_id) having category_id in(select id from category where user_id ='%d')".formatted(currentUser.getId()));
        while(resultSet.next()){
            String name = getCategoryNameById(resultSet.getInt("category_id"));
            if (name==null){
                name="total sum ";
                System.out.println(name + resultSet.getString("sum"));
                continue;
            }
            System.out.println("for "+name+ " you spent: "+ resultSet.getDouble("sum"));
        }


    }

    @SneakyThrows
    private static String getCategoryNameById(int categoryId) {
        Statement getName = getStatement();
        ResultSet resultSet = getName.executeQuery("select name from category where id ='%d'".formatted(categoryId));
        if(resultSet.next()){
            return resultSet.getString("name");
        }
        return null;
    }

    private static void showExpenseByCategory() {
        if (showCategories()) {
            return;
        }
        System.out.println("enter category name to see expenses: ");
        String  categoryName = strScanner.nextLine();
        Optional<Category> first = currentUser.getCategories().stream()
                .filter(category -> category.getName().equals(categoryName))
                .findFirst();
        if (first.isEmpty()){
            System.out.println("no category found");
            return;
        }
        first.get().getExpenses().forEach(System.out::println);
    }

    @SneakyThrows
    private static void showCategory() {
        showCategories();
        System.out.println("choose a category name");
        String categoryName = strScanner.nextLine();
        Statement statement = getStatement();
        ResultSet resultSet = statement.executeQuery("select * from category where user_id = '%d' and name = $$%s$$;".formatted(currentUser.getId(), categoryName));
        int categoryId = 0;
        while (resultSet.next()) {
            categoryId = resultSet.getInt("id");
        }
        statement.close();
        Statement expenses = getStatement();
        ResultSet expensesQuery = expenses.executeQuery("select * from expense where category_id = '%d';".formatted(categoryId));
        while (expensesQuery.next()) {
            Expense expense = new Expense();
            expense.setAmount(expensesQuery.getDouble("price"));
            expense.setReason(expensesQuery.getString("reason"));
            System.out.println(expense.getAmount() + " " + expense.getReason());
        }
    }

    private static boolean showCategories() {
        if (addCategoriesToUser()) {
            return true;
        }
        currentUser.getCategories().forEach(a -> System.out.println(a.getName()));
        return false;
    }

    @SneakyThrows
    private static boolean addCategoriesToUser() {
        if (currentUser.getCategories()== null||currentUser.getCategories().isEmpty()) {
            ArrayList<Category> categories = new ArrayList<>();
            Statement getCat = getStatement();
            ResultSet resultSet = getCat.executeQuery("select * from category where user_id = '%d'".formatted(currentUser.getId()));
            while (resultSet.next()) {
                Category category = new Category();
                category.setId(resultSet.getInt("id"));
                category.setName(resultSet.getString("name"));
                categories.add(category);
            }
            currentUser.setCategories(categories);
        }
        return false;
    }

    private static void addCategory() {
        addCategoriesToUser();
        System.out.println("enter category name");
        String categoryName = strScanner.nextLine();
        Optional<Category> first = currentUser.getCategories().stream().filter(category -> categoryName.equals(category.getName()))
                .findFirst();
        if (first.isPresent()){
            System.out.println("category already exists");
            return;
        }


        Category category = new Category();
        category.setName(categoryName);
        saveCategory(category);
        currentUser.getCategories().add(category);
    }

    @SneakyThrows
    private static void saveCategory(Category category) {
        Statement statement = getStatement();
        statement.execute("insert into category(name, user_id) values ('%s','%d')".formatted(category.getName(),currentUser.getId()));
        statement.close();
    }


}
