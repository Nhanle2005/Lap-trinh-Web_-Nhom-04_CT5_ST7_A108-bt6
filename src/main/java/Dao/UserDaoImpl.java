package Dao;

import DBController.DB;
import Entity.User;
import java.sql.*;

public class UserDaoImpl implements UserDao {

  private User map(ResultSet rs) throws SQLException {
    User u = new User();
    u.setId(rs.getInt("id"));
    u.setUsername(rs.getString("username"));
    u.setPassword(rs.getString("password"));
    u.setEmail(rs.getString("email"));
    u.setFullName(rs.getString("full_name"));
    u.setPhone(rs.getString("phone"));
    u.setImage(rs.getString("image"));
    u.setRoleId(rs.getInt("role_id"));
    return u;
  }

  @Override public User findById(int id){
    String sql="SELECT * FROM users WHERE id=?";
    try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
      ps.setInt(1,id);
      try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return map(rs); }
    }catch(Exception ignored){}
    return null;
  }

  @Override public User findByUsername(String username){
    String sql="SELECT * FROM users WHERE username=?";
    try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
      ps.setString(1,username);
      try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return map(rs); }
    }catch(Exception ignored){}
    return null;
  }

  @Override public User findByUsernamePassword(String username,String password){
    String sql="SELECT * FROM users WHERE username=? AND password=?";
    try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
      ps.setString(1,username); ps.setString(2,password);
      try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return map(rs); }
    }catch(Exception ignored){}
    return null;
  }

  @Override public User findByEmail(String email){
    String sql="SELECT * FROM users WHERE email=?";
    try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
      ps.setString(1,email);
      try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return map(rs); }
    }catch(Exception ignored){}
    return null;
  }

  @Override public int create(User u){
    String sql="INSERT INTO users(username,password,email,full_name,phone,image,role_id) VALUES(?,?,?,?,?,?,?)";
    try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
      ps.setString(1,u.getUsername()); ps.setString(2,u.getPassword());
      ps.setString(3,u.getEmail());    ps.setString(4,u.getFullName());
      ps.setString(5,u.getPhone());    ps.setString(6,u.getImage());
      ps.setInt(7,u.getRoleId());
      int rows=ps.executeUpdate();
      if(rows>0){ try(ResultSet k=ps.getGeneratedKeys()){ if(k.next()) return k.getInt(1);} }
    }catch(Exception ignored){}
    return -1;
  }

  @Override public void updateProfile(int id,String fullName,String phone,String imageFileName){
    String sql = (imageFileName!=null) ?
      "UPDATE users SET full_name=?, phone=?, image=? WHERE id=?" :
      "UPDATE users SET full_name=?, phone=? WHERE id=?";
    try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
      ps.setString(1,fullName); ps.setString(2,phone);
      if(imageFileName!=null){ ps.setString(3,imageFileName); ps.setInt(4,id); }
      else { ps.setInt(3,id); }
      ps.executeUpdate();
    }catch(Exception ignored){}
  }
}
