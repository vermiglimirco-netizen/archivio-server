package it.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;


public class Server 
{
    public static void main(String[] args) 
    {

        final int PORTA = 3000;

        try(ServerSocket server = new ServerSocket(PORTA))
        {
            //System.out.println("Server avviato su porta : " + PORTA);

            while (true) 
            {
                try 
                (
                    Socket socketClient = server.accept();
                    BufferedReader in = new BufferedReader(new InputStreamReader(socketClient.getInputStream()));
                    PrintWriter out = new PrintWriter(socketClient.getOutputStream(), true);
                )
                {

                    
                    
                    String richiesta = in.readLine();
                    //System.out.println("Richiesta del Client: " + richiesta);

                    richiesta = richiesta.trim();

                    if (richiesta.isEmpty()) 
                    {
                    // Riga vuota.
                    } 
                    else {
                    String[] parti = richiesta.split("\\s+");
                    // Per PRELEVA e RESTITUISCI: parti[0] contiene il comando, parti[1] contiene}
                             
                    out.println("risposta");

                } 
                catch (Exception e) 
                {
                    System.out.println(e.getMessage());
                } ;
            }            
        } 
        catch (IOException e) 
        {
        System.err.println(e.getMessage());
        }
    }
}