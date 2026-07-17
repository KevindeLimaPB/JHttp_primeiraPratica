package com.sistema.severs;

import com.sun.net.httpserver.HttpServer;

import com.sistema.controlls.ClienteControllers;

public class appServer 
{

    public static void carregarRoots(HttpServer server )
    {
        server.createContext("/clientes", new ClienteControllers());
    }
    
}