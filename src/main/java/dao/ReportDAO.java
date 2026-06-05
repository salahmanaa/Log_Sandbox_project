package dao;

import model.Report;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class ReportDAO {

    public ReportDAO() {}

    public Report findById(int id) {
        // TODO: Implement database logic
        return null;
    }

    public Report findByShareToken(String token) {
        // TODO: Implement database logic
        return null;
    }

    public boolean create(Report report) {
        // TODO: Implement database logic
        return false;
    }

    public List<Report> findByUserId(int userId) {
        // TODO: Implement database logic
        return null;
    }
}
