package it.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//punto uno connessione sulla porta 3000

public class Server 
{
    public static void main(String[] args) 
    {

        final int PORTA = 3000;
        ExecutorService pool = Executors.newFixedThreadPool(10);

        try
        (
            ServerSocket server = new ServerSocket(PORTA);
        )
        {
            System.out.println("Server in ascolto sulla porta " + PORTA);
            while (true) 
            {
                try
                {
                    Socket socketclient = server.accept(); 
                    pool.execute(new ClientHandler(socketclient));
                }
                catch(IOException e)
                {
                    System.err.println("Errore di connessione: " + e.getMessage());
                }
            }            
        } 
        catch (IOException e) 
        {
            System.err.println("Impossobile avviare il server: " + e.getMessage());            
        }
        pool.shutdown();        
    }
}