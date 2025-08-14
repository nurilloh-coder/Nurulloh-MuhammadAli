package org.example.service;

import lombok.SneakyThrows;
import org.example.entity.User;

import java.sql.ResultSet;
import java.sql.Statement;

import static org.example.util.DBConnection.*;
import static org.example.util.Context.*;
import static org.example.util.Utils.*;

public class AuthService {
    public static void service(){
        while (true){
            System.out.println("""
                    0 exit
                    1 sing up
                    2 sing in
                    """);
            switch (intScanner.nextInt()){
                case 0-> {
                    return;
                }
                case 1-> singUp();
                case 2-> singIn();
            }
        }
    }

    @SneakyThrows
    private static void singIn() {
        System.out.println("Welcome back enter your username");
        String username = strScanner.nextLine();
        System.out.println("enter your password");
        String password = strScanner.nextLine();
        Statement statement = getStatement();
        ResultSet resultSet = statement.executeQuery("select * from users where username = '%s' and password = '%s';".formatted(username, password));
        while (resultSet.next()){
            User user = new User();
            user.setId(resultSet.getInt("id"));
            user.setUsername(resultSet.getString("username"));
            user.setPassword(resultSet.getString("password"));
            System.out.println("welcome to your profile: "+username);
            currentUser = user;
            CategoryService.service();
        }
    }

    @SneakyThrows
    private static void singUp() {
        System.out.println("Welcome! enter your username");
        String username = strScanner.nextLine();
        System.out.println("Welcome! enter your password");
        String password = strScanner.nextLine();
        if (password.length() < 4) {
            System.out.println("Password too short");
        }
        Statement statement = getStatement();
        ResultSet resultSet = statement.executeQuery("select * from users where username = '%s'".formatted(username));
        if (resultSet.next()){
            System.out.println("username already exists!");
            return;
        }
        statement.close();
        Statement insert = getStatement();
        String sql = "insert into users(username,password) values ('%s','%s');".formatted(username, password);
        insert.execute(sql);
        insert.close();
        System.out.println("operation has been successful!");
    }
}

