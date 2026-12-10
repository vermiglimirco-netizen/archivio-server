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

//connessione con chiusura automatica al client

public class ClientHandler implements Runnable
{
    private final Socket socket;
    private static final String CARTELLA_DOCUMENTI = "src/main/resources/documenti";
    private static final String[][] ESTENSIONI_AMMESSE = 
    {
        {"txt", "text/plain; charset=utf-8"},
        {"md",  "text/markdown; charset=utf-8"},
        {"csv", "text/csv; charset=utf-8"},
    };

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

            // controlli: richiesta vuota
            while ((richiesta = in.readLine()) != null) 
            {
                System.out.println("Ricevuto: [" + richiesta + "]");
                richiesta = richiesta.trim();

                if (richiesta.isEmpty())
                {
                    out.println("ERR SYNTAX");
                    continue;
                }

                String[] parti = richiesta.split("\\s+");

                // controlli: richiesta con sintassi corretta
                if (parti.length == 2)
                {
                    // controlli: richiesta corretta
                    if (parti[0].equals("LEGGI"))
                    {
                        String nomeFile = parti[1];
                        if (!isNomeFileValido(nomeFile)) 
                        {
                            out.println("ERR SYNTAX");
                            continue;
                        }                     
                        
                        // controlli: ricerca dell'estensione secondo la priorità stabilita
                        String estensioneTrovata = isFileEsistente(nomeFile);
                        
                        if (estensioneTrovata == null)
                        {
                            out.println("ERR NOTFOUND");
                            continue;
                        }

                        else
                        {
                            //invio della risposta completa (Stato + Intestazione + Riga vuota + Contenuto)
                            String nomeFileCompleto = nomeFile + "." + estensioneTrovata;
                            Path percorso = Paths.get(CARTELLA_DOCUMENTI, nomeFileCompleto);
                            boolean statoInviato = false;
                            byte[] dati = Files.readAllBytes(percorso);
                            String contenuto = new String(dati, StandardCharsets.UTF_8);
                            
                            
                            try (BufferedReader lettore = Files.newBufferedReader(percorso, StandardCharsets.UTF_8))
                            {
                                out.println("OK FILE");
                                out.println("Content-Type: " + estensioneTrovata);
                                out.println("Content-Length: " + dati.length);
                                out.println(); // riga vuota
                                statoInviato = true;

                                //String riga;
                                //while ((riga = lettore.readLine()) != null)
                                //{
                                //    out.println(riga);
                                //}

                                out.println(contenuto);
                                out.flush();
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

    //funzione per capire se il nome del file è valido
    private boolean isNomeFileValido(String nome) 
    {
        if (nome == null || nome.isEmpty()) {
            return false;
        }
        if (nome.contains(".") || nome.contains("/") || nome.contains("\\")) {
            return false;
        }
        return true;
        
    }

    //funzione per capire se il file passato esiste nella cartella documenti
    private String isFileEsistente(String nomeFile)
    {
        for (String[] ext : ESTENSIONI_AMMESSE) 
        {
            File file = new File(CARTELLA_DOCUMENTI, nomeFile + "." + ext[0]);
            if (file.isFile()) 
            {
                System.out.println("Trovato: " + file.getAbsolutePath());
                return ext[1];
            }
        }
        return null; 
    }



}

    



