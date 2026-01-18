package Primer;


import java.io.*;

public class Pr_10 {

    public static void main(String[] args) {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream("C:\\MyFile1.txt"), "cp1251"));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(new FileOutputStream("C:\\MyFile2.txt"), "cp1251"))) {

            int lineCount = 0;
            String s;
            while ((s = br.readLine()) != null) {
                lineCount++;
                out.println(lineCount + ": " + s);
            }
        } catch (IOException e) {
            System.err.println("Ошибка при работе с файлами: " + e.getMessage());
        }
    }
}
