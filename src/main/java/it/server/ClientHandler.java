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
             // 1) null va controllato PRIMA di chiamare trim()
            if (richiesta == null)
            {
                return; // chiuso senza scrivere nulla
            }
            System.out.println("Ricevuto: [" + richiesta + "]");

            richiesta = richiesta.trim();

            // 2) richiesta vuota
            if (richiesta.isEmpty())
            {
                System.out.println("ERR SYNTAX");
                return;
            }

            String[] parti = richiesta.split("\\s+");

            if(parti.length>1 && parti.length<3)
            {
                if(parti[0].equals("LEGGI"))
                {
                    String nomeFile = parti[1];
                    if (!isNomeFileValido(nomeFile)) 
                    {
                        out.println("ERR SYNTAX");
                        return;
                    }
                    
                    if (!isFileEsistente(nomeFile))
                    {
                        out.println("ERR NOTFOUND");
                        return;
                    }
                    else
                    {
                    
                        Path percorso = Paths.get(CARTELLA_DOCUMENTI, nomeFile); //documenti , saluto.txt   /documenti/saluto.txt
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
                                System.out.println("ERR READ");
                            }
                            else
                            {
                                // niente secondo stato nel contenuto: solo log sulla console
                                System.err.println("Lettura interrotta: " + e.getMessage());
                            }
                        }
                    }
                }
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

    



