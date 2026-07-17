package  com.sistema.domain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import  com.sistema.Config.Config;
import  com.sistema.domain.model.Cliente;

public class ClienteDAO 
{
    
 Connection conn;
 PreparedStatement stmt;

    public void inserirClient(Cliente cliente) throws SQLException
    {

        if (cliente.getTelefone() == null || !cliente.getTelefone().matches("\\d{2}-\\d{9}")) {
            System.out.println("Telefone inválido");
            return;
        }

        if (cliente.getTelefone().equals(cliente.getTelefone())) {
            System.out.println("Telefone igual");
            return;
        }

        String sql = "INSERT INTO cliente(id, nome, cpf, telefone) VALUES (?, ?, ?, ?)";

        try {
            conn = Config.getConnection();
            stmt = conn.prepareStatement(sql);

            stmt.setInt(1, cliente.getId());
            stmt.setString(2, cliente.getNome());
            stmt.setString(3, cliente.getCpf());
            stmt.setString(4, cliente.getTelefone());
            
            stmt.executeUpdate();
            stmt.close();
        
        }catch(NullPointerException e){ e.printStackTrace();}
    }

    public List<Cliente> mostrarClientes()
    {
        List<Cliente> lista_Users = new ArrayList<>();
        String sql = "SELECT * FROM cliente";

        try {
            conn = Config.getConnection();
            stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Cliente c = new Cliente();
                c.setId(rs.getInt("id"));
                c.setNome(rs.getString("nome"));
                c.setCpf(rs.getString("Cpf"));
                c.setTelefone(rs.getString("Telefone"));
                lista_Users.add(c);
            }

        }catch(SQLException e){
            e.printStackTrace();
        }
        return lista_Users;
    }

    public void executeUpdate(Cliente cliente) throws SQLException
    {
        String sql = "UPDATE cliente SET telefone = ? WHERE id = ?";

        try {
            conn = Config.getConnection();
            stmt = conn.prepareStatement(sql);

            stmt.setString(1, cliente.getTelefone());
            stmt.setInt(2, cliente.getId());
            int contador = stmt.executeUpdate();

             
            if (contador > 0) {
                System.out.println("Dados alterados");
            }else {
                System.out.println("Os dados não foram alterados");
            }
        } catch (NullPointerException e) {
            System.out.println("O metodo de atualizar não funcionou." + e.getMessage());
        }
    }

    public void delete(int id) throws SQLException
    {
        String sql = "DELETE FROM cliente WHERE id = ?";

        try {
            conn = Config.getConnection();
            stmt = conn.prepareStatement(sql);

            stmt.setInt(1, id);

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("A pessoa com o ID " + id + " foi removido");
            }else {
                System.out.println("ID não encontrado!");
            }
        } catch (NullPointerException e) {
            System.out.println("O metodo não foi possivel realizar a remoção.");
        }
    }

    public Cliente findById(int id)
    {
        String sql = "SELECT * FROM cliente WHERE id = ?";

        try {
            conn = Config.getConnection();
            stmt = conn.prepareStatement(sql);

            stmt.setInt(1,id);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Cliente encontrado");
                return  new Cliente(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("telefone")
            );
        }
        }catch(SQLException e){
            System.out.println("O metodo de buscar usuario não foi realizado");
        }
        return null;
    }

}
