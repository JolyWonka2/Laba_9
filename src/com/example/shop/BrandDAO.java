package com.example.shop;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BrandDAO {

    public Brand create(Brand brand) throws SQLException {
        String sql = "INSERT INTO brands(name, country) VALUES(?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, brand.getName());
            ps.setString(2, brand.getCountry());
            ps.executeUpdate();

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) brand.setId(rs.getInt(1));
            }
        }
        return brand;
    }

    public Brand findById(int id) throws SQLException {
        String sql = "SELECT id, name, country FROM brands WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else return null;
            }
        }
    }

    public List<Brand> findAll() throws SQLException {
        List<Brand> brands = new ArrayList<>();
        String sql = "SELECT id, name, country FROM brands ORDER BY name";
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                brands.add(mapRow(rs));
            }
        }
        return brands;
    }

    private Brand mapRow(ResultSet rs) throws SQLException {
        Brand brand = new Brand();
        brand.setId(rs.getInt("id"));
        brand.setName(rs.getString("name"));
        brand.setCountry(rs.getString("country"));
        return brand;
    }
}