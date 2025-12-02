package sena.jj.com.dto;

import sena.jj.com.model.Usuario;

public class AuthResponse {
    private String token;
    private String type;
    private Usuario user;

    public AuthResponse() {}

    public AuthResponse(String token, String type, Usuario user) {
        this.token = token;
        this.type = type;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Usuario getUser() {
        return user;
    }

    public void setUser(Usuario user) {
        this.user = user;
    }
}
