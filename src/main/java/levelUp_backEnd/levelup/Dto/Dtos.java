package levelUp_backEnd.levelup.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import levelUp_backEnd.levelup.Model.Preferences;

public class Dtos {

    public static class LoginRequest {
        @Email @NotBlank
        public String email;
        @NotBlank
        public String password;
    }

    public static class RegisterRequest {
        @NotBlank public String name;
        @Email @NotBlank public String email;
        @NotBlank public String password;
        @NotBlank public String address;
        @NotBlank public String phone;
        public String role;
    }

    public static class UpdateProfileRequest {
        public String name;
        @Email
        public String email;
        public String address;
        public String phone;
        public String role;
        public Preferences preferences;
    }

    public static class UserResponse {
        public Long id;
        public String name;
        public String email;
        public String address;
        public String phone;
        public String role;
        public Preferences preferences;
    }
}
