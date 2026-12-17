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
                    inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Richiesta vuota.\n");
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
                            inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Nome file non valido.\n");
                            continue;
                        }                     
                        
                        // controlli: ricerca dell'estensione secondo la priorità stabilita
                        String[] tipoTrovato = isFileEsistente(nomeFile);

                        if (tipoTrovato == null)
                        {
                            inviaRisposta(out, 404, "Not Found", "text/plain; charset=utf-8", "Il file \"" + nomeFile + "\" non esiste.\n");
                            continue;
                        }

                        else
                        {
                            String estensione = tipoTrovato[0];   // es. "txt"
                            String contentType = tipoTrovato[1];  // es. "text/plain; charset=utf-8"

                            //invio della risposta completa (Stato + Intestazione + Riga vuota + Contenuto)
                            String nomeFileCompleto = nomeFile + "." + estensione;
                            Path percorso = Paths.get(CARTELLA_DOCUMENTI, nomeFileCompleto);
                            
                            try
                            {
                                byte[] dati = Files.readAllBytes(percorso);
                                String contenuto = new String(dati, StandardCharsets.UTF_8);
                                inviaRisposta(out, 200, "OK", contentType, contenuto);
                            }
                            catch (IOException e)
                            {
                                out.println("ERR READ");
                                System.err.println("Errore di lettura file: " + e.getMessage());
                            }
                        }
                    }
                    else
                    {
                        inviaRisposta(out, 501, "Not Implemented", "text/plain; charset=utf-8", "Comando \"" + parti[0] + "\" non supportato.\n");
                    }
                }
                else
                {
                    inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Sintassi non valida. Usa: LEGGI nome\n");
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
    private String[] isFileEsistente(String nomeFile)
    {
        for (String[] ext : ESTENSIONI_AMMESSE) 
        {
            File file = new File(CARTELLA_DOCUMENTI, nomeFile + "." + ext[0]);
            if (file.isFile()) 
            {
                System.out.println("Trovato: " + file.getAbsolutePath());
                return ext;
            }
        }
        return null; 
    }


    private void inviaRisposta(PrintWriter out, int codice, String frase, String contentType, String contenuto)
    {
        byte[] dati = contenuto.getBytes(StandardCharsets.UTF_8);

        out.println(codice + " " + frase);
        out.println("Content-Type: " + contentType);
        out.println("Content-Length: " + dati.length);
        out.println(); // riga vuota
        out.print(contenuto);
        out.flush();
    }



}

    



