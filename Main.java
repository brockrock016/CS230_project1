// CS 230 Project 1-Horvath/Lehman
// Brock Horvath and Brandyn Lehman
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


      public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter a Java statement:");
        System.out.println("Example: println(\"Hi\") or result = 3+5");

        String input = scanner.nextLine();

        List<String> assembly = new ArrayList<>();
        List<String> machineCode = new ArrayList<>();


        try {
            if (input.startsWith("println(")||input.endsWith(")")) {

                printCompiler(input, assembly, machineCode);
            }
            else if (input.startsWith("result")) {
                   additionCompiler(input, assembly, machineCode);
            }
            else {
                System.out.println("Invalid input, must be within println(\"_\") or result = _+_");
                return;
            }

            System.out.println("Assembly:");

            for (String line : assembly) {
                System.out.println(line);
            }

            System.out.println("Machine Code:");

            for (String code : machineCode) {
                System.out.print(code+" ");
            }

            System.out.println();

        } catch (IllegalArgumentException e) {

            System.out.println("Error: " + e.getMessage());

        }
        scanner.close();
    }


    public static void printCompiler(
            String input,
            List<String> assembly,
            List<String> machineCode) {

        String message = getString(input);

        for (int i = 0; i < message.length(); i++) {

            int ascii = message.charAt(i);

            if (ascii > 255) {
                throw new IllegalArgumentException(
                        "Single byte characters only. Must be 255 or lower.");
            }

            String hex = String.format("%02X", ascii);

            assembly.add("LDBA 0x" + hex + ", i");
            assembly.add("STBA 0xFC16, d");

            machineCode.add("D0");
            machineCode.add("00");
            machineCode.add(hex);
            machineCode.add("F1");
            machineCode.add("FC");
            machineCode.add("16");
            machineCode.add("00");
        }
        assembly.add("STOP");
        assembly.add(".END");


    }

      private static String getString(String input) {
          int firstQuote = input.indexOf('"');
          int lastQuote = input.lastIndexOf('"');

          if (firstQuote == -1 || lastQuote <= firstQuote) {
              throw new IllegalArgumentException(
                      "Invalid println statement.");
          }

          if (!input.substring(lastQuote + 1).trim().matches("\\);?")) {
             throw new IllegalArgumentException(
                       "Unexpected characters after println message.");
           }

          return input.substring(
                  firstQuote + 1, lastQuote);
      }


    public static void additionCompiler(
            String input,
            List<String> assembly,
            List<String> machineCode) {

        String expression = input.substring(
                input.indexOf('=') + 1).trim();

        expression = expression.replace(";", "");

        String[] numbers = expression.split("\\+");

        if (numbers.length != 2) {
            throw new IllegalArgumentException(
                    "Please enter two numbers.");
        }

        int firstNumber = Integer.parseInt(numbers[0]);
        int secondNumber = Integer.parseInt(numbers[1]);

        if (firstNumber < -32768 || firstNumber > 32767 ||
                secondNumber < -32768 || secondNumber > 32767) {

            throw new IllegalArgumentException(
                    "Numbers must be between -32768 and 32767.");
        }

        String firstHex = String.format("%04X", firstNumber & 0xFFFF);

        String secondHex = String.format("%04X", secondNumber & 0xFFFF);

        assembly.add("LDWA 0x" + firstHex + ", i");
        assembly.add("ADDA 0x" + secondHex + ", i");
        assembly.add("STOP");
        assembly.add(".END");

        machineCode.add("C0");
        machineCode.add(firstHex.substring(0, 2));
        machineCode.add(firstHex.substring(2, 4));
        machineCode.add("60");
        machineCode.add(secondHex.substring(0, 2));
        machineCode.add(secondHex.substring(2, 4));
        machineCode.add("00");

        System.out.println("result: " + ( firstNumber + secondNumber));
    }
