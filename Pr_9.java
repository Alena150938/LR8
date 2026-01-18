package Primer;

import java.io.*;


public class Pr_9 {

    public static void main(String[] args) {
        BufferedReader br = null;
        BufferedWriter bw = null;

        try {
            br = new BufferedReader(
                    new InputStreamReader(
                            new FileInputStream("C:\\MyFile1.txt"), "cp1251"));

            bw = new BufferedWriter
                    (new OutputStreamWriter(
                            new FileOutputStream("C:\\MyFile2.txt"), "cp1251"));

            int lineCount = 0;
            String s;
            while ((s = br.readLine()) != null) {
                lineCount++;
                System.out.println(lineCount + ": " + s);
                bw.write(lineCount + ": " + s);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Ошибка при работе с файлами: " + e.getMessage());
        } finally {
            if (br != null) {
                try { br.close(); } catch (IOException e) { /* логирование */ }
            }
            if (bw != null) {
                try { bw.close(); } catch (IOException e) { /* логирование */ }
            }
        }
    }
}