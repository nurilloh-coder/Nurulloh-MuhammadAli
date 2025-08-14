package org.example.Util;

import org.example.entity.User;

import java.sql.Connection;
import java.util.Scanner;

public interface Utils {
    Scanner intScanner = new Scanner(System.in);
    Scanner strScanner = new Scanner(System.in);
    Connection connection = null;
    User currentUser = null;

}
