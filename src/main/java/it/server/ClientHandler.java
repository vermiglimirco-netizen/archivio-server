package it.server;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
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
    private static final String CARTELLA_DOCUMENTI = "src/main/resources/documenti";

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
            String richiesta ;

            while ((richiesta = in.readLine()) != null) 
            {
                System.out.println("Ricevuto: [" + richiesta + "]");
                richiesta = richiesta.trim();

                // 1) Richiesta vuota: invia errore al client e passa al prossimo comando
                if (richiesta.isEmpty())
                {
                    out.println("ERR SYNTAX");
                    continue;
                }

                // 2) Comando opzionale per permettere al client di disconnettersi volontariamente
                if (richiesta.equalsIgnoreCase("QUIT") || richiesta.equalsIgnoreCase("ESCI"))
                {
                    out.println("OK BYE");
                    break;
                }

                String[] parti = richiesta.split("\\s+");

                if (parti.length == 2)
                {
                    if (parti[0].equals("LEGGI"))
                    {
                        String nomeFile = parti[1];
                        if (!isNomeFileValido(nomeFile)) 
                        {
                            out.println("ERR SYNTAX");
                            continue;
                        }
                        else if (!isFileEsistente(nomeFile))
                        {
                            out.println("ERR NOTFOUND");
                            continue;
                        }
                        else
                        {
                            Path percorso = Paths.get(CARTELLA_DOCUMENTI, nomeFile);
                            boolean statoInviato = false;
                            
                            try (BufferedReader lettore = Files.newBufferedReader(percorso, StandardCharsets.UTF_8))
                            {
                                out.println("OK FILE");
                                out.println(); // riga vuota
                                statoInviato = true;

                                String riga;
                                while ((riga = lettore.readLine()) != null)
                                {
                                    out.println(riga);
                                }
                            }
                            catch (IOException e)
                            {
                                if (!statoInviato)
                                {
                                    out.println("ERR READ");
                                }
                                else
                                {
                                    System.err.println("Lettura interrotta: " + e.getMessage());
                                }
                            }
                        }
                    }
                    else
                    {
                        out.println("ERR UNKNOWNCMD");
                    }
                }
                else
                {
                    out.println("ERR SYNTAX");
                }
            }
        }       
        catch (IOException e) 
        {
            System.err.println("Errore di comunicazione con il client: " + e.getMessage());
        }
        System.out.println("Connessione con il client chiusa.");

        


    }

    private boolean isNomeFileValido(String nome) {
        if (!nome.endsWith(".txt") || nome.length() <= 4) {
            return false;
        }
        if (nome.contains("/") || nome.contains("\\") || nome.contains("..")) {
            return false;
        }
        return true;
    }

    private boolean isFileEsistente(String nomeFile)
    {
        File file = new File(CARTELLA_DOCUMENTI, nomeFile);
        System.out.println(file.getAbsolutePath());
        return file.isFile();
    }



}

    



