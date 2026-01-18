package Primer;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Pr_6 {

    public static void main(String[] args) throws IOException {
        FileReader in = null;
        FileWriter out = null;
        try {
            in = new FileReader("E:\\MyFile1.txt");
            out = new FileWriter("E:\\MyFile2.txt", true);

            int oneByte;
            while ((oneByte = in.read()) != -1) {
                out.append((char) oneByte);
                System.out.print((char) oneByte);
            }
        } catch (IOException e) {
            System.err.println("Ошибка при работе с файлами: " + e.getMessage());
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException e) { /* логирование */ }
            }
            if (out != null) {
                try { out.close(); } catch (IOException e) { /* логирование */ }
            }
        }
    }

}
