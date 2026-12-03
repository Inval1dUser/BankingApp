package com.bankingapp.presentation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

public class InputHelper {
    private final Scanner sc = new Scanner(System.in);

    public String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    public Long readLong(String prompt) {
        while (true){
            String line = readLine(prompt);
            try{
                return Long.parseLong(line);
            } catch (NumberFormatException e){
                return null;
            }
        }
    }

    public BigDecimal readAmount(String prompt) {
        while(true){
            String line = readLine(prompt);
            try{
                return new BigDecimal(line);
            } catch (NumberFormatException e){
                return null;
            }
        }

    }

    public LocalDate readDate(String prompt) {
        while(true){
            String line = readLine(prompt);
            try{
                return LocalDate.parse(line);
            } catch(Exception e){
                return null;
            }
        }
    }

     public void pressEnterToContinue(){
        readLine("\n\nPress [Enter] to return to main menu...");
     }
}
