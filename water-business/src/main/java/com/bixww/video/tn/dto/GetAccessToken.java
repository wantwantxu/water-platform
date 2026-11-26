package com.bixww.video.tn.dto;


import java.util.List;

public class GetAccessToken {

        private String accessToken;
        private int id;
        private boolean enabled;
        private Object role;
        private String username;
        private boolean accountNonLocked;
        private boolean accountNonExpired;
        private boolean credentialsNonExpired;
        private String password;
        private List<Object> authorities;

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean getEnabled() {
            return enabled;
        }


        public void setUsername(String username) {
            this.username = username;
        }

        public String getUsername() {
            return username;
        }

        public void setAccountNonLocked(boolean accountNonLocked) {
            this.accountNonLocked = accountNonLocked;
        }

        public boolean getAccountNonLocked() {
            return accountNonLocked;
        }

        public void setAccountNonExpired(boolean accountNonExpired) {
            this.accountNonExpired = accountNonExpired;
        }

        public boolean getAccountNonExpired() {
            return accountNonExpired;
        }

        public void setCredentialsNonExpired(boolean credentialsNonExpired) {
            this.credentialsNonExpired = credentialsNonExpired;
        }

        public boolean getCredentialsNonExpired() {
            return credentialsNonExpired;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getPassword() {
            return password;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public Object getRole() {
            return role;
        }

        public void setRole(Object role) {
            this.role = role;
        }

        public boolean isAccountNonLocked() {
            return accountNonLocked;
        }

        public boolean isAccountNonExpired() {
            return accountNonExpired;
        }

        public boolean isCredentialsNonExpired() {
            return credentialsNonExpired;
        }

        public List<Object> getAuthorities() {
            return authorities;
        }

        public void setAuthorities(List<Object> authorities) {
            this.authorities = authorities;
        }

}
