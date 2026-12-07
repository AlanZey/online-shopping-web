package com.example.ecommerce.repository.service;
import com.example.ecommerce.dto.LoginResponse;
import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.repository.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    public void register(String username, String password, String email, String phone) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new RuntimeException("用户名和密码不能为空");
        }
        if (email == null || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new RuntimeException("请输入有效邮箱，用于接收订单确认");
        }
        if (userRepository.existsByUsername(username)) throw new RuntimeException("用户名已存在");
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email); user.setPhone(phone);
        user.setRole(Role.CUSTOMER);
        user.setEnabled(true);
        userRepository.save(user);
    }

    public LoginResponse login(String username, String password) {
        if (username == null || password == null) throw new RuntimeException("用户名和密码不能为空");
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("用户不存在"));
        if (!passwordEncoder.matches(password, user.getPassword())) throw new RuntimeException("密码错误");
        if (Boolean.FALSE.equals(user.getEnabled())) throw new RuntimeException("账号已被停用，请联系销售人员");
        Role role = user.getRole() == null ? Role.CUSTOMER : user.getRole();
        return new LoginResponse(
                jwtUtil.generateToken(user.getId(), user.getUsername(), role),
                user.getUsername(),
                role.name()
        );
    }
}
