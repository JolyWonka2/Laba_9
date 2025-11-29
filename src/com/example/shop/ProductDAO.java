package com.example.shop;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public Product create(Product p) throws SQLException {
        String sql = "INSERT INTO products(name, sku, price, category_id, brand_id) VALUES(?,?,?,?,?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setString(2, p.getSku());
            ps.setDouble(3, p.getPrice());


            if (p.getCategoryId() != null) ps.setInt(4, p.getCategoryId());
            else ps.setNull(4, Types.INTEGER);


            if (p.getBrandId() != null) ps.setInt(5, p.getBrandId());
            else ps.setNull(5, Types.INTEGER);

            ps.executeUpdate();


            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
        return p;
    }

    public Product findById(int id) throws SQLException {

        String sql = "SELECT id, name, sku, price, category_id, brand_id FROM products WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    return null;
                }
            }
        }
    }


    public List<Product> findAll(String nameLike, Integer categoryId, Integer brandId, String sortBy, boolean asc) throws SQLException {

        StringBuilder sb = new StringBuilder("SELECT id, name, sku, price, category_id, brand_id FROM products WHERE 1=1");
        List<Object> params = new ArrayList<>();


        if (nameLike != null && !nameLike.isEmpty()) {
            sb.append(" AND name LIKE ?");
            params.add("%" + nameLike + "%");
        }

        if (categoryId != null) {
            sb.append(" AND category_id = ?");
            params.add(categoryId);
        }

        if (brandId != null) {
            sb.append(" AND brand_id = ?");
            params.add(brandId);
        }


        if ("price".equalsIgnoreCase(sortBy) || "name".equalsIgnoreCase(sortBy)) {
            sb.append(" ORDER BY ").append(sortBy).append(asc ? " ASC" : " DESC");
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setSku(rs.getString("sku"));
        p.setPrice(rs.getDouble("price"));

        int cid = rs.getInt("category_id");
        if (!rs.wasNull()) {
            p.setCategoryId(cid);
        }


        int bid = rs.getInt("brand_id");
        if (!rs.wasNull()) {
            p.setBrandId(bid);
        }
        return p;
    }
}