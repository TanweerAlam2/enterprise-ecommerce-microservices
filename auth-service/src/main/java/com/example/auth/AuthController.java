package com.example.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public AuthController(UserRepository users){this.users=users;}

    public record RegisterRequest(@NotBlank String name, @Email @NotBlank String email,
                                  @Size(min=8) String password) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> register(@Valid @RequestBody RegisterRequest request) {
        if(users.findByEmail(request.email()).isPresent()) throw new IllegalArgumentException("Email already registered");
        UserAccount user=users.save(new UserAccount(request.name(),request.email(),encoder.encode(request.password())));
        return Map.of("id",user.getId(),"name",user.getName(),"email",user.getEmail(),"role",user.getRole());
    }

    @PostMapping("/login")
    public Map<String,Object> login(@Valid @RequestBody LoginRequest request) {
        UserAccount user=users.findByEmail(request.email())
            .orElseThrow(()->new IllegalArgumentException("Invalid email or password"));
        if(!encoder.matches(request.password(),user.getPasswordHash()))
            throw new IllegalArgumentException("Invalid email or password");
        // Demo-only login response. Add signed JWT/OIDC before exposing protected APIs.
        return Map.of("message","Login successful","userId",user.getId(),"email",user.getEmail(),"role",user.getRole());
    }
}
