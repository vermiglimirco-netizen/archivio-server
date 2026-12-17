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
    private static final String VERSIONE_PROTOCOLLO = "ARCH/1.0";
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

                EsitoValidazione esito = isNomeFileValido(parti);
                if (esito.nomeFile == null)
                {
                    inviaRisposta(out, esito.codiceErrore, esito.fraseErrore, "text/plain; charset=utf-8", esito.messaggioErrore);
                    continue;
                }
                        String nomeFile = esito.nomeFile;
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
                                inviaRisposta(out, 500, "Internal Server Error", "text/plain; charset=utf-8", "Errore durante la lettura del file.\n");
                                System.err.println("Errore di lettura file: " + e.getMessage());
                    
                            }
                        }
                    }
        }       
        catch (IOException e) 
        {
            System.err.println("Errore di comunicazione con il client: " + e.getMessage());
        }
        System.out.println("Connessione con il client chiusa.");

        


    }

     private EsitoValidazione isNomeFileValido(String[] parti) 
    {
        // 1. Parti diverse da tre -> 400 Bad Request
        if (parti == null || parti.length != 3) 
        {
            return new EsitoValidazione(400, "Bad Request", "Sintassi non valida. Usa: LEGGI /nome ARCH/1.0\n");
        }

        String comando = parti[0];
        String risorsa = parti[1];
        String versione = parti[2];

        //Risorsa che non inizia con / -> 400 Bad Request
        if (!risorsa.startsWith("/")) 
        {
            return new EsitoValidazione(400, "Bad Request", "La risorsa deve iniziare con /.\n");
        }

        //Versione che non inizia con ARCH/ -> 400 Bad Request
        if (!versione.startsWith("ARCH/")) 
        {
            return new EsitoValidazione(400, "Bad Request", "Versione del protocollo non valida.\n");
        }

        //Versione ARCH/ diversa da ARCH/1.0 -> 505 Version Not Supported
        if (!versione.equals(VERSIONE_PROTOCOLLO)) 
        {
            return new EsitoValidazione(505, "Version Not Supported", "Versione " + versione + " non supportata.\n");
        }

        //Comando diverso da LEGGI -> 501 Not Implemented
        if (!comando.equals("LEGGI")) 
        {
            return new EsitoValidazione(501, "Not Implemented", "Comando \"" + comando + "\" non supportato.\n");
        }

        //Controllo del nome della tappa 2 sulla risorsa senza la / iniziale -> 400 Bad Request
        String nome = risorsa.substring(1);
        if (nome.isEmpty() || nome.contains(".") || nome.contains("/") || nome.contains("\\")) 
        {
            return new EsitoValidazione(400, "Bad Request", "Nome file non valido.\n");
        }
        return new EsitoValidazione(nome);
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

    



