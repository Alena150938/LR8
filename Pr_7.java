package Primer;

import java.io.*;

public class Pr_7 {

    public static void main(String[] args) {
        BufferedReader br = null;
        BufferedWriter out = null;

        try {
            br = new BufferedReader(new FileReader("C:\\MyFile1.txt"), 1024);
            out = new BufferedWriter(new FileWriter("C:\\MyFile2.txt", true), 1024);

            int lineCount = 0;
            String s;

            while ((s = br.readLine()) != null) {
                lineCount++;
                System.out.println(lineCount + ": " + s);
                out.write(s);
                out.newLine();
            }
        } catch (IOException e) {
            System.err.println("Ошибка при работе с файлами: " + e.getMessage());
        } finally {
            if (br != null) {
                try { br.close(); } catch (IOException e) { /* логирование */ }
            }
            if (out != null) {
                try { out.flush(); out.close(); } catch (IOException e) { /* логирование */ }
            }
        }
    }

}
