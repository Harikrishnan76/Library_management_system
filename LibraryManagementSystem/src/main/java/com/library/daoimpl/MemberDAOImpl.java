package com.library.daoimpl;

import com.library.dao.MemberDAO;
import com.library.entity.Member;
import com.library.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAOImpl implements MemberDAO {

    private Member convertRowToMember(ResultSet result) throws SQLException {
        return new Member(result.getInt("id"), result.getString("name"),
                result.getString("email"), result.getString("phone"));
    }

    @Override
    public boolean addMember(Member member) throws Exception {
        String sql = "INSERT INTO members(name, email, phone) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, member.getName());
            statement.setString(2, member.getEmail());
            statement.setString(3, member.getPhone());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public List<Member> getAllMembers() throws Exception {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members ORDER BY id";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                members.add(convertRowToMember(result));
            }
        }
        return members;
    }

    @Override
    public Member getMemberById(int id) throws Exception {
        String sql = "SELECT * FROM members WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return convertRowToMember(result);
                }
            }
        }
        return null;
    }

    @Override
    public boolean updateMember(Member member) throws Exception {
        String sql = "UPDATE members SET name=?, email=?, phone=? WHERE id=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, member.getName());
            statement.setString(2, member.getEmail());
            statement.setString(3, member.getPhone());
            statement.setInt(4, member.getId());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean deleteMember(int id) throws Exception {
        String sql = "DELETE FROM members WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
