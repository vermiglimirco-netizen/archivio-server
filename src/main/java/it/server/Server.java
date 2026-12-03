package it.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class Server 
{
    public static void main(String[] args) 
    {

        final int PORTA = 3000;
        ExecutorService pool = Executors.newFixedThreadPool(10);

        try
        (
            ServerSocket server = new ServerSocket(PORTA);
            Socket socketClient = server.accept();
        )
        {
            while (true) 
            {
                pool.execute(new ClientHandler(socketClient));
            }            
        } 
        catch (IOException e) 
        {
            System.err.println(e.getMessage());            
        }
        pool.shutdown();        
    }
}