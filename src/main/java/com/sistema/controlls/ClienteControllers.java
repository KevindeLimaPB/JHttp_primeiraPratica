package com.sistema.controlls;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.util.*;
import com.sistema.domain.ClienteDAO;
import com.sistema.domain.model.Cliente;
import com.google.gson.Gson;

public class ClienteControllers implements HttpHandler {

    
    private ClienteDAO clienteDAO = new ClienteDAO();
    
    @Override
    public void handle(HttpExchange exchange) throws IOException 
    {
        String reponse = exchange.getRequestMethod();
               

        switch (reponse) 
        {
            case "GET" -> {
                String roots = exchange.getRequestURI().getPath();
                switch (roots) {
                    case "/clientes/users" -> listaUser(exchange);
                    case "/clientes/user" -> findById(exchange);
                    default -> enviarResposta(exchange, "Nenhuma requisição get foi encontrada", 404);
                }
            }
            case "POST" -> saveUser(exchange);
            case "PUT" -> atualizarDados(exchange);
            case "DELETE" -> delete(exchange);
            default -> enviarResposta(exchange, "Não foi possivel encontrar o que deseja", 405);
        }
    }

    private void listaUser(HttpExchange exchange) throws IOException//SELECT FROM
    {
        Gson gson = new Gson();
        String response = gson.toJson(clienteDAO.mostrarClientes());//transforma o objeto em JSON

        enviarResposta(exchange, response, 200);
    }

    private void findById(HttpExchange exchange) throws IOException
    {
        String query = exchange.getRequestURI().getQuery();
        int id = -1;
        
        if (query != null && query.startsWith("id=")) {
            try{
            id = Integer.parseInt(query.split("=")[1]);
            }catch(NumberFormatException e){enviarResposta(exchange, "ID invalido", 400);}
        }

        ClienteDAO dao = new ClienteDAO();
        Gson gson = new Gson();
        Cliente cliente = dao.findById(id);
        String json = gson.toJson(cliente);

        if (cliente == null) {
            enviarResposta(exchange, "Nenhum cliente com esse ID", 404);
            return;
        }
            enviarResposta(exchange,"\nCliente encontrado\n" + json,200);
        
    }


    private void saveUser(HttpExchange exchange) throws IOException//INSERT
    {
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), 
        StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        
        StringBuilder jsonBuilder = new StringBuilder();
        String linha;
        while ((linha = br.readLine()) != null) {
            jsonBuilder.append(linha);
        }

        String jsonRecebido = jsonBuilder.toString();
        Gson gson = new Gson();
        Cliente novoCliente = gson.fromJson(jsonRecebido, Cliente.class);
        try {
        clienteDAO.inserirClient(novoCliente);
        }catch(SQLException e){System.err.println("ERRO ao inserir" + e.getMessage());}

        String response = "Cliente adicionado " + "\n" + jsonBuilder;

        enviarResposta(exchange, response, 201);
    }
    

    private void atualizarDados(HttpExchange exchange) throws IOException //PUT
    {
        String query = exchange.getRequestURI().getQuery();
        int id = -1;
        if (query != null && query.startsWith("id=")) {
            try {
                id = Integer.parseInt(query.split("=")[1]);
            } catch (NumberFormatException e) {
                enviarResposta(exchange, "{\"erro\":\"ID inválido\"}", 400);
                return;
            }
        }else {
            enviarResposta(exchange, "{\"erro\":\"ID obrigatório na URL (?id=X)\"}", 400);
        }
        StringBuilder jsonBuilder = new StringBuilder();
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody(),
            StandardCharsets.UTF_8))){   
            String linha;
            while ((linha = reader.readLine()) != null) {
                jsonBuilder.append(linha);
            }
        }
        String jsonRecebido = jsonBuilder.toString();
        Gson gson = new Gson();
        Cliente cliente = gson.fromJson(jsonRecebido, Cliente.class);
        cliente.setId(id);
        ClienteDAO dao = new ClienteDAO();
        try {
            dao.executeUpdate(cliente);
        } catch (SQLException e) {
            System.out.println("ERRO NA ENTRADA DA ATUALIZAÇÃO" + e.getMessage());
        }
    }

    private void delete(HttpExchange exchange) throws IOException
    {
        String query = exchange.getRequestURI().getQuery();
        int id = 0;
        if (query != null && query.startsWith("id=")) {
            try {
                id = Integer.parseInt(query.split("=")[1]);
            } catch (NumberFormatException e) {
                enviarResposta(exchange,"{\"Erro\":\"ID inválido\"}", 400);
                return;
            }
        }else {
            enviarResposta(exchange, "{\"Erro\":\"ID obrigatorio\"}", 400);
        }

       

        ClienteDAO dao = new ClienteDAO();

        try {
            dao.delete(id);
            enviarResposta(exchange, "Cliente deletado com sucesso " , 202);
        } catch (SQLException e) {
            System.out.println("ERRO ao deletar" + e.getMessage());
        }
        
    }

    private void enviarResposta(HttpExchange exchange, String response, int cod) throws IOException
    {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(cod, bytes.length);
        
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

}
