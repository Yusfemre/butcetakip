package com.example.butcetakip.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public class UserDTO {

    public static class Request {
        @NotBlank
        private String username;

        @NotBlank
        private String password;

        public Request() {}

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class Response {
        private Long id;
        private String username;
        private Set<String> roles;

        public Response() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public Set<String> getRoles() { return roles; }
        public void setRoles(Set<String> roles) { this.roles = roles; }
    }
}
