package ru.ssau.web.dto.userdto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public class UserRequestDto {
    @Size(min = 3, max = 50, message = "Логин от 3 до 50 символов")
    private String username;
    @Email(message = "Некорректный формат email")
    private String email;
    @Size(min = 6, max = 100, message = "Пароль от 6 до 100 символов")
    private String password;
    public UserRequestDto() {}
    public UserRequestDto(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
