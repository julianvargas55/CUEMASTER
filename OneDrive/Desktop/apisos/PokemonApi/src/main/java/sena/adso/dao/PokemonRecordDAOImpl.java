package sena.adso.dao;

import sena.adso.model.PokemonRecord;
import sena.adso.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PokemonRecordDAOImpl implements PokemonRecordDAO {

    private PokemonRecord map(ResultSet rs) throws SQLException {
        PokemonRecord p = new PokemonRecord();
        p.setId(rs.getInt("id"));
        p.setCodigoRegistro(rs.getString("codigo_registro"));
        p.setPokemonId(rs.getInt("pokemon_id"));
        p.setNombre(rs.getString("nombre"));
        p.setNombreJapones(rs.getString("nombre_japones"));
        p.setTipo1(rs.getString("tipo1"));
        p.setTipo2(rs.getString("tipo2"));
        p.setAltura(rs.getDouble("altura"));
        p.setPeso(rs.getDouble("peso"));
        p.setHabilidad1(rs.getString("habilidad1"));
        p.setHabilidad2(rs.getString("habilidad2"));
        p.setHabilidadOculta(rs.getString("habilidad_oculta"));
        p.setHp(rs.getInt("hp"));
        p.setAtaque(rs.getInt("ataque"));
        p.setDefensa(rs.getInt("defensa"));
        p.setAtaqueEspecial(rs.getInt("ataque_especial"));
        p.setDefensaEspecial(rs.getInt("defensa_especial"));
        p.setVelocidad(rs.getInt("velocidad"));
        p.setSpriteUrl(rs.getString("sprite_url"));
        p.setNombreEntrenador(rs.getString("nombre_entrenador"));
        p.setEmailEntrenador(rs.getString("email_entrenador"));
        p.setApodo(rs.getString("apodo"));
        p.setNivel(rs.getInt("nivel"));
        p.setEsCapturado(rs.getBoolean("es_capturado"));
        Date fc = rs.getDate("fecha_captura");
        p.setFechaCaptura(fc == null ? null : fc.toLocalDate());
        p.setObservaciones(rs.getString("observaciones"));
        Timestamp fr = rs.getTimestamp("fecha_registro");
        p.setFechaRegistro(fr == null ? null : fr.toLocalDateTime());
        return p;
    }

    @Override
    public List<PokemonRecord> getAll() {
        String sql = "SELECT * FROM pokemon_records ORDER BY id DESC";
        List<PokemonRecord> list = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public PokemonRecord getById(int id) {
        String sql = "SELECT * FROM pokemon_records WHERE id=?";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public List<PokemonRecord> search(String query) {
        String sql = "SELECT * FROM pokemon_records WHERE nombre LIKE ? OR apodo LIKE ? OR codigo_registro LIKE ? ORDER BY id DESC";
        List<PokemonRecord> list = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String q = "%" + query + "%";
            ps.setString(1, q);
            ps.setString(2, q);
            ps.setString(3, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public boolean create(PokemonRecord e) {
        String sql = "INSERT INTO pokemon_records (codigo_registro, pokemon_id, nombre, nombre_japones, tipo1, tipo2, altura, peso, habilidad1, habilidad2, habilidad_oculta, hp, ataque, defensa, ataque_especial, defensa_especial, velocidad, sprite_url, nombre_entrenador, email_entrenador, apodo, nivel, es_capturado, fecha_captura, observaciones, fecha_registro) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i=1;
            ps.setString(i++, e.getCodigoRegistro());
            ps.setInt(i++, e.getPokemonId());
            ps.setString(i++, e.getNombre());
            ps.setString(i++, e.getNombreJapones());
            ps.setString(i++, e.getTipo1());
            ps.setString(i++, e.getTipo2());
            ps.setDouble(i++, e.getAltura());
            ps.setDouble(i++, e.getPeso());
            ps.setString(i++, e.getHabilidad1());
            ps.setString(i++, e.getHabilidad2());
            ps.setString(i++, e.getHabilidadOculta());
            ps.setInt(i++, e.getHp());
            ps.setInt(i++, e.getAtaque());
            ps.setInt(i++, e.getDefensa());
            ps.setInt(i++, e.getAtaqueEspecial());
            ps.setInt(i++, e.getDefensaEspecial());
            ps.setInt(i++, e.getVelocidad());
            ps.setString(i++, e.getSpriteUrl());
            ps.setString(i++, e.getNombreEntrenador());
            ps.setString(i++, e.getEmailEntrenador());
            ps.setString(i++, e.getApodo());
            ps.setInt(i++, e.getNivel());
            ps.setBoolean(i++, e.getEsCapturado() != null ? e.getEsCapturado() : false);
            if (e.getFechaCaptura() != null) ps.setDate(i++, Date.valueOf(e.getFechaCaptura())); else ps.setNull(i++, Types.DATE);
            ps.setString(i++, e.getObservaciones());
            ps.setTimestamp(i++, Timestamp.valueOf(e.getFechaRegistro() != null ? e.getFechaRegistro() : LocalDateTime.now()));
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) e.setId(rs.getInt(1));
                }
            }
            return rows > 0;
        } catch (SQLException ex) { ex.printStackTrace(); return false; }
    }

    @Override
    public boolean update(PokemonRecord e) {
        String sql = "UPDATE pokemon_records SET codigo_registro=?, pokemon_id=?, nombre=?, nombre_japones=?, tipo1=?, tipo2=?, altura=?, peso=?, habilidad1=?, habilidad2=?, habilidad_oculta=?, hp=?, ataque=?, defensa=?, ataque_especial=?, defensa_especial=?, velocidad=?, sprite_url=?, nombre_entrenador=?, email_entrenador=?, apodo=?, nivel=?, es_capturado=?, fecha_captura=?, observaciones=? WHERE id=?";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            int i=1;
            ps.setString(i++, e.getCodigoRegistro());
            ps.setInt(i++, e.getPokemonId());
            ps.setString(i++, e.getNombre());
            ps.setString(i++, e.getNombreJapones());
            ps.setString(i++, e.getTipo1());
            ps.setString(i++, e.getTipo2());
            ps.setDouble(i++, e.getAltura());
            ps.setDouble(i++, e.getPeso());
            ps.setString(i++, e.getHabilidad1());
            ps.setString(i++, e.getHabilidad2());
            ps.setString(i++, e.getHabilidadOculta());
            ps.setInt(i++, e.getHp());
            ps.setInt(i++, e.getAtaque());
            ps.setInt(i++, e.getDefensa());
            ps.setInt(i++, e.getAtaqueEspecial());
            ps.setInt(i++, e.getDefensaEspecial());
            ps.setInt(i++, e.getVelocidad());
            ps.setString(i++, e.getSpriteUrl());
            ps.setString(i++, e.getNombreEntrenador());
            ps.setString(i++, e.getEmailEntrenador());
            ps.setString(i++, e.getApodo());
            ps.setInt(i++, e.getNivel());
            ps.setBoolean(i++, e.getEsCapturado() != null ? e.getEsCapturado() : false);
            if (e.getFechaCaptura() != null) ps.setDate(i++, Date.valueOf(e.getFechaCaptura())); else ps.setNull(i++, Types.DATE);
            ps.setString(i++, e.getObservaciones());
            ps.setInt(i++, e.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { ex.printStackTrace(); return false; }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM pokemon_records WHERE id=?";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { ex.printStackTrace(); return false; }
    }
}
