package chapter1_challenge_1_1;

import java.util.Scanner;

public class Main{
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter a positive integer: ");
        int number = sc.nextInt();

        if (number < 1000) {
            System.out.println("Please enter an integer with at least 4 digits.");
            return;
        }

        String numStr = Integer.toString(number);
        int firstDigit = Character.getNumericValue(numStr.charAt(0));
        int secondDigit = Character.getNumericValue(numStr.charAt(1));
        int lastDigit = Character.getNumericValue(numStr.charAt(numStr.length() - 1));
        int secondLastDigit = Character.getNumericValue(numStr.charAt(numStr.length() - 2));

        int product = firstDigit * lastDigit;
        int sum = secondDigit + secondLastDigit;
        
        String code = "" + product + sum;

        System.out.println("The decrypted code is: " + code);
    }
}