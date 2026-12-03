import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class ClientHandler implements Runnable
{
    private final Socket socket;
    private static final String CARTELLA_DOCUMENTI = "documenti";

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run()
    {
        try 
        (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        ) 
        {
            String richiesta = in.readLine();
            if (richiesta == null) {
                return;
            }

            richiesta = richiesta.trim();
            if (richiesta.isEmpty()) 
            {
                out.println("ERR SYNTAX");
                return;
            }

                    String[] parti = richiesta.split("\\s+");

                    if(parti.length>1)
                    {
                        if(parti[0].equals("LEGGI"))
                        {
                            String nomeFile = parti[1];
                            if (!isNomeFileValido(nomeFile)) {
                                out.println("Nome file non ammesso");
                                return;
                            }
                            

                        }
                        else
                            out.println("ERR UNKNOWNCMD");
                    }
                    else
                    {
                        out.println("ERR SYNTAX");
                    }
          
            }
        catch (IOException e) 
        {
            System.err.println(e.getMessage());
        }

        


    }

    /*private boolean isNomeFileValido(String nome) {
        if (!nome.endsWith(".txt") || nome.length() <= 4) {
            return false;
        }
        if (nome.contains("/") || nome.contains("\\") || nome.contains("..")) {
            return false;
        }
        return true;
    }*/

}

    



