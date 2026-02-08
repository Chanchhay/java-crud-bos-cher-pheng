package model.repository;

import model.entities.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// dao - data access object
public class StudentRepository {
    private final String dbUrl = "jdbc:postgresql://localhost:5432/postgres";
    private final String userName = "postgres";
    private final String password = "123";
    public List<Student> findAll(){
        String sql = """
                SELECT * FROM students;
                """;
        try(Connection connection = DriverManager.getConnection(
                dbUrl,userName,password
        )){
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);
            List<Student> students = new ArrayList<>();
            while (resultSet.next()){
                Student student = new Student();
                mapRowToStudent(resultSet, student);
                students.add(student);
            }
            return students;
        }catch (Exception exception){
            System.out.println("Error in fetching all students from database: " + exception.getMessage());
        }
        return null;
    }

    private void mapRowToStudent(ResultSet resultSet, Student student) throws SQLException {
        student.setId(resultSet.getInt("id"));
        student.setUuid(resultSet.getString("uuid"));
        student.setUserName(resultSet.getString("user_name"));
        student.setEmail(resultSet.getString("email"));
        student.setPassword(resultSet.getString("password"));
        student.setProfile(resultSet.getString("profile"));
        student.setCardId(resultSet.getString("card_id"));
        student.setBirthOfDate(resultSet.getDate("birth_of_date").toLocalDate());
    }

    public Student save(Student student){
        String sql = """
                INSERT INTO students (uuid, user_name, email, password, card_id, profile, birth_of_date)
                VALUES(?,?,?,?,?,?,?)
                """ ;
        try(Connection connection = DriverManager.getConnection(
                dbUrl,userName,password
        )){
            PreparedStatement statement = connection.prepareStatement(sql);
            saveExtract(student, statement);
            statement.setDate(7, Date.valueOf(student.getBirthOfDate()));
            int rowAffected = statement.executeUpdate();
            if(rowAffected>0){
                System.out.println("New student has been added");
                return student;
            }else {
                System.out.println("Insert new student failed.");
            }
        }catch (Exception exception){
            System.out.println("Error during insert student data: " + exception.getMessage());
        }
        return null;
    }

    private void saveExtract(Student student, PreparedStatement statement) throws SQLException {
        statement.setString(1,student.getUuid());
        statement.setString(2,student.getUserName(                // return fresh data from DB (safer)
));
        statement.setString(3,student.getEmail());
        statement.setString(4,student.getPassword());
        statement.setString(5,student.getCardId());
        statement.setString(6,student.getProfile());
    }

    public Optional<Student> findByUuid(String uuid) {
        String sql = "SELECT * FROM students WHERE uuid = ?;";
        try (Connection con = DriverManager.getConnection(dbUrl, userName, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, uuid);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return Optional.empty();

            Student student = new Student();
            mapRowToStudent(rs, student);
            return Optional.of(student);

        } catch (Exception e) {
            System.out.println("Repo findByUuid error: " + e.getMessage());
            return Optional.empty();
        }
    }

    // ✅ DELETE
    public int deleteByUuid(String uuid) {
        String sql = "DELETE FROM students WHERE uuid = ?;";
        try (Connection con = DriverManager.getConnection(dbUrl, userName, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, uuid);
            return ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error deleteByUuid: " + e.getMessage());
            return 0;
        }
    }

    // ✅ UPDATE by UUID
    public int updateByUuid(Student student) {
        String sql = """
                UPDATE students
                SET user_name = ?,
                    email = ?,
                    password = ?,
                    profile = ?,
                    card_id = ?,
                    birth_of_date = ?
                WHERE uuid = ?;
                """;

        try (Connection con = DriverManager.getConnection(dbUrl, userName, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getUserName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPassword());
            ps.setString(4, student.getProfile());
            ps.setString(5, student.getCardId());

            if (student.getBirthOfDate() != null) {
                ps.setDate(6, Date.valueOf(student.getBirthOfDate()));
            } else {
                ps.setNull(6, Types.DATE);
            }

            ps.setString(7, student.getUuid());

            return ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error updateByUuid: " + e.getMessage());
            return 0;
        }
    }
}
