/** Repository specializat pentru autentificare si inregistrare.
 *
 * @author Toea Mariana
 * @version 29 Noiembrie 2025
 */

package com.firma.inchirieri.repository;
import com.firma.inchirieri.model.SignupRequest;
import com.firma.inchirieri.model.User;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

@Repository
public class AuthRepository
{
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public User findByEmailAndPassword(String email, String parola) {
        String sql = "SELECT * FROM Utilizatori WHERE Email = ? AND Parola = ?";
        List<User> users = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(User.class), email, parola);
        return users.isEmpty() ? null : users.get(0);
    }

    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(1) FROM Utilizatori WHERE Email = ?";
        Integer cnt = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return cnt != null && cnt > 0;
    }

    public int insertUser(String email, String parola, String rol) {
        String sql = "INSERT INTO Utilizatori (Email, Parola, Rol) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, email);
            ps.setString(2, parola);
            ps.setString(3, rol);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        return key == null ? 0 : key.intValue();
    }

    public int insertClient(SignupRequest r) {

        String sql = """
        INSERT INTO Clienti
        (Nume, Prenume, CNP, DataNasterii, Email, NumarTelefon, Strada, Numar, Oras, Judet, Sector, Tara)
        OUTPUT INSERTED.ClientID
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                r.getNume(),
                r.getPrenume(),
                r.getCnp(),
                r.getDataNasterii() != null ? new java.sql.Date(r.getDataNasterii().getTime()) : null,
                r.getEmail(),
                r.getNumarTelefon(),
                r.getStrada(),
                r.getNumar(),
                r.getOras(),
                r.getJudet(),
                r.getSector(),
                r.getTara()
        );
    }

    public Map<String, Object> findClientNameById(Integer clientId) {

        String sql = "SELECT Nume, Prenume FROM Clienti WHERE ClientID = ?";

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, clientId);

        return rows.isEmpty() ? null : rows.get(0);
    }
    public Map<String, Object> findAngajatNameById(Integer angajatId) {
        String sql = "SELECT Nume, Prenume FROM Angajati WHERE AngajatID = ?";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, angajatId);

        return rows.isEmpty() ? null : rows.get(0);
    }

    public void updateUserClientId(int userId, int clientId) {
        jdbcTemplate.update(
                "UPDATE Utilizatori SET ClientID = ? WHERE UtilizatorID = ?",
                clientId, userId
        );
    }

    public boolean cnpExists(String cnp) {
        String sql = "SELECT COUNT(*) FROM Clienti WHERE CNP = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, cnp);
        return count != null && count > 0;
    }
}
