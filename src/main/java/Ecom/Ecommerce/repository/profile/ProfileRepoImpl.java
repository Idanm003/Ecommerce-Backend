package Ecom.Ecommerce.repository.profile;

import Ecom.Ecommerce.config.TablesConfig;
import Ecom.Ecommerce.model.profile.Profile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProfileRepoImpl implements ProfileRepo {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TablesConfig tablesConfig;

    @Override
    public void createProfile(Profile profile) throws Exception {
        String sql = "INSERT INTO " + tablesConfig.getProfiles() +
                " (user_id, first_name, last_name, email, phone, country, city)" +
                " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            jdbcTemplate.update(
                    sql,
                    profile.getUserId(),
                    profile.getFirstName(),
                    profile.getLastName(),
                    profile.getEmail(),
                    profile.getPhone(),
                    profile.getCountry(),
                    profile.getCity()
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public Profile getProfileByUserId(Long userId) {
        String sql = "SELECT * FROM " + tablesConfig.getProfiles() + " WHERE user_id = ?";
        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    new ProfileMapper(),
                    userId
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public void updateProfile(Profile profile) throws Exception {
        String sql = "UPDATE " + tablesConfig.getProfiles() +
                " SET first_name = ?, last_name = ?, email = ?, phone = ?, country = ?, city = ?" +
                " WHERE user_id = ?";
        try {
            jdbcTemplate.update(
                    sql,
                    profile.getFirstName(),
                    profile.getLastName(),
                    profile.getEmail(),
                    profile.getPhone(),
                    profile.getCountry(),
                    profile.getCity(),
                    profile.getUserId()
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
