import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import javax.crypto.spec.SecretKeySpec;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.xml.bind.DatatypeConverter;
import java.security.Key;
import java.util.Date;

@Path("/auth")
public class AuthenticationResource {

    private static final String SECRET_KEY = "mysecretkey";
    private static final String ISSUER = "myissuer";
    private static final long EXPIRATION_TIME = 86400000; // 1 day

    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerUser(User user) {
        // Register user logic
        return Response.ok().build();
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(User user) {
        // Login logic
        String token = generateToken(user);
        return Response.ok(token).build();
    }

    private String generateToken(User user) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        Date expirationTime = new Date(System.currentTimeMillis() + EXPIRATION_TIME);
        Key signingKey = new SecretKeySpec(DatatypeConverter.parseBase64Binary(SECRET_KEY), signatureAlgorithm.getJcaName());
        String token = Jwts.builder()
                .setId(user.getId())
                .setIssuedAt(new Date())
                .setNotBefore(new Date())
                .setExpiration(expirationTime)
                .setIssuer(ISSUER)
                .setSubject(user.getUsername())
                .signWith(signatureAlgorithm, signingKey)
                .compact();
        return token;
    }

    @POST
    @Path("/validate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response validateToken(@Context UriInfo uriInfo) {
        String token = uriInfo.getQueryParameters().getFirst("token");
        try {
            Jws<Claims> jws = Jwts.parser().setSigningKey(DatatypeConverter.parseBase64Binary(SECRET_KEY)).parseClaimsJws(token);
            String username = jws.getBody().getSubject();
            // Validate user logic
            return Response.ok().build();
        } catch (JwtException e) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
    }
}

class User {
    private String id;
    private String username;
    private String password;

    public User() {}

    public User(String id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}