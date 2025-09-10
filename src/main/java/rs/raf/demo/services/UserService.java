package rs.raf.demo.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.apache.commons.codec.digest.DigestUtils;
import rs.raf.demo.entities.User;
import rs.raf.demo.entities.user.Status;
import rs.raf.demo.entities.dto.UserRequestDTO;
import rs.raf.demo.repositories.user.UserRepository;

import javax.inject.Inject;
import java.util.Date;
import java.util.List;

public class UserService {
    //?

    @Inject
    UserRepository userRepository;

    public String login(String email, String password)
    {
        String hashedPassword = DigestUtils.sha256Hex(password);

        User user = this.userRepository.findUser(email);
        if (user == null || !user.getHashedPassword().equals(hashedPassword)) {
            return null;
        }

        Date issuedAt = new Date();
        Date expiresAt = new Date(issuedAt.getTime() + 24*60*60*1000); // One day

        Algorithm algorithm = Algorithm.HMAC256("secret");

        // JWT-om mozete bezbedono poslati informacije na FE
        // Tako sto sve sto zelite da posaljete zapakujete u claims mapu
        return JWT.create()
                .withIssuedAt(issuedAt)
                .withExpiresAt(expiresAt)
                .withSubject(email)
                .withClaim("type", user.getType().name())
                .withClaim("status", user.getStatus().name())
                .sign(algorithm);
    }

    public boolean isAuthorized(String token){
        Algorithm algorithm = Algorithm.HMAC256("secret");
        JWTVerifier verifier = JWT.require(algorithm).build();
        DecodedJWT jwt = verifier.verify(token);

        String email = jwt.getSubject();
//        jwt.getClaim("role").asString();

        User user = this.userRepository.findUser(email);

        return user != null && user.getStatus().name().equals("ACTIVE");
    }

    public boolean isAdmin(String token) {
        Algorithm algorithm = Algorithm.HMAC256("secret");
        DecodedJWT jwt = JWT.require(algorithm).build().verify(token);
        return "ADMIN".equals(jwt.getClaim("type").asString());
    }

    public List<User> getAllUsers() {
        return userRepository.allUsers();
    }

    public void addUser(UserRequestDTO user) {
        String hashedPassword = DigestUtils.sha256Hex(user.getPassword());
        User newUser = new User(user.getEmail(), user.getFirstName(), user.getLastName(), user.getType(), user.getStatus(), hashedPassword);
        userRepository.addUser(newUser);
    }

    public void updateUser(User user) {
        userRepository.updateUser(user);
    }

    public void changeStatus(String email, Status status) {
        userRepository.changeStatus(email, status);
    }

    public User findByEmail(String email) {
        return this.userRepository.findUser(email);
    }

}
