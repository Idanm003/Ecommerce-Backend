package Ecom.Ecommerce.repository.user;

import Ecom.Ecommerce.config.TablesConfig;
import Ecom.Ecommerce.model.user.CustomerUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepoImpl implements UserRepo {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TablesConfig tablesConfig;

    @Override
    public Long createUser(CustomerUser customerUser) throws Exception {
        String sql = "INSERT INTO " + tablesConfig.getUsers() +
                " (username, password, roles)" +
                " VALUES (?, ?, ?)";
        try {
            jdbcTemplate.update(
                    sql,
                    customerUser.getUsername(),
                    customerUser.getPassword(),
                    customerUser.getRoles()
            );
            return jdbcTemplate.queryForObject(
                    "SELECT LAST_INSERT_ID()",
                    Long.class
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public CustomerUser findUserByUsername(String username) {
        String sql = "SELECT * FROM " + tablesConfig.getUsers() + " WHERE username = ?";
        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    new UserMapper(),
                    username
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public void updateUser(CustomerUser customerUser) throws Exception {
        String sql = "UPDATE " + tablesConfig.getUsers() +
                " SET username = ?, password = ?" +
                " WHERE id = ?";
        try {
            jdbcTemplate.update(
                    sql,
                    customerUser.getUsername(),
                    customerUser.getPassword(),
                    customerUser.getId()
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void deleteUserById(Long id) throws Exception {
        String sql = "DELETE FROM " + tablesConfig.getUsers() + " WHERE id = ?";
        try {
            jdbcTemplate.update(
                    sql,
                    id
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
