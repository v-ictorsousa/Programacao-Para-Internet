package autoescola.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import autoescola.factory.ConnectionFactory;
import autoescola.model.Instrutor;

// DAO: Data Access Object. Essa classe cuida de toda a comunicação
// com a tabela de 'instrutores' no banco de dados.
public class InstrutorDao {
    private ConnectionFactory factory;

    public InstrutorDao() {
        this.factory = new ConnectionFactory();
    }
    
    // NOVO MÉTODO: Verifica se um CPF já existe no banco.
    public boolean existeCpf(String cpf) {
        String sql = "SELECT COUNT(id) FROM instrutores WHERE cpf = ?";
        try (Connection conn = factory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, cpf);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Se o COUNT for maior que 0, significa que o CPF já existe.
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar existência de CPF: " + e.getMessage());
        }
        return false;
    }

    // CREATE - Salva um novo instrutor no banco.
    public void inserir(Instrutor instrutor) {
        String sql = "INSERT INTO instrutores (nome, cpf, telefone, especialidade, data_contratacao) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = factory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, instrutor.getNome());
            stmt.setString(2, instrutor.getCpf());
            stmt.setString(3, instrutor.getTelefone());
            stmt.setString(4, instrutor.getEspecialidade());
            stmt.setDate(5, Date.valueOf(instrutor.getDataContratacao()));

            stmt.execute();
            System.out.println("Instrutor inserido com sucesso!");
        } catch (SQLException e) {
            // Se o erro de duplicidade ocorrer, a mensagem será lançada aqui.
            throw new RuntimeException("Erro ao inserir instrutor: " + e.getMessage());
        }
    }

    // READ - Pega todos os instrutores do banco e retorna uma lista.
    public List<Instrutor> listar() {
        String sql = "SELECT * FROM instrutores";
        List<Instrutor> instrutores = new ArrayList<>();

        try (Connection conn = factory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) { 

            while (rs.next()) {
                Instrutor instrutor = new Instrutor();
                instrutor.setId(rs.getInt("id"));
                instrutor.setNome(rs.getString("nome"));
                instrutor.setCpf(rs.getString("cpf"));
                instrutor.setTelefone(rs.getString("telefone"));
                instrutor.setEspecialidade(rs.getString("especialidade"));
                instrutor.setDataContratacao(rs.getDate("data_contratacao").toLocalDate());

                instrutores.add(instrutor);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar instrutores: " + e.getMessage());
        }

        return instrutores;
    }

    // READ - Busca um único instrutor pelo seu ID.
    public Instrutor buscarPorId(Integer id) {
        String sql = "SELECT * FROM instrutores WHERE id = ?";
        Instrutor instrutor = null;

        try (Connection conn = factory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    instrutor = new Instrutor();
                    instrutor.setId(rs.getInt("id"));
                    instrutor.setNome(rs.getString("nome"));
                    instrutor.setCpf(rs.getString("cpf"));
                    instrutor.setTelefone(rs.getString("telefone"));
                    instrutor.setEspecialidade(rs.getString("especialidade"));
                    instrutor.setDataContratacao(rs.getDate("data_contratacao").toLocalDate());
                }
            } 
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar instrutor: " + e.getMessage());
        }

        return instrutor;
    }

    // UPDATE - Atualiza as informações de um instrutor que já existe.
    public void alterar(Instrutor instrutor) {
        String sql = "UPDATE instrutores SET nome = ?, cpf = ?, telefone = ?, " +
                     "especialidade = ?, data_contratacao = ? WHERE id = ?";

        try (Connection conn = factory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, instrutor.getNome());
            stmt.setString(2, instrutor.getCpf());
            stmt.setString(3, instrutor.getTelefone());
            stmt.setString(4, instrutor.getEspecialidade());
            stmt.setDate(5, Date.valueOf(instrutor.getDataContratacao()));
            stmt.setInt(6, instrutor.getId());

            stmt.execute();
            System.out.println("Instrutor alterado com sucesso!");
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar instrutor: " + e.getMessage());
        }
    }

    // DELETE - Remove um instrutor do banco de dados pelo ID.
    public void remover(Integer id) {
        String sql = "DELETE FROM instrutores WHERE id = ?";

        try (Connection conn = factory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.execute();
            System.out.println("Instrutor removido com sucesso!");
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover instrutor: " + e.getMessage());
        }
    }
}