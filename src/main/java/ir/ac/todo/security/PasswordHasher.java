package ir.ac.todo.security;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;
public final class PasswordHasher {
    private static final int ITERATIONS=210_000, KEY_BITS=256;
    private final SecureRandom random=new SecureRandom();
    public String hash(String password) {
        if(password==null) throw new IllegalArgumentException("Password is required");
        byte[] salt=new byte[16]; random.nextBytes(salt);
        byte[] key=derive(password.toCharArray(),salt,ITERATIONS);
        return "pbkdf2$"+ITERATIONS+"$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(key);
    }
    public boolean verify(String password,String encoded) {
        try {
            String[] p=encoded.split("\\$");
            if(p.length!=4 || !p[0].equals("pbkdf2")) return false;
            byte[] expected=Base64.getDecoder().decode(p[3]);
            byte[] actual=derive(password.toCharArray(),Base64.getDecoder().decode(p[2]),Integer.parseInt(p[1]));
            return java.security.MessageDigest.isEqual(expected,actual);
        } catch(Exception e){return false;}
    }
    private byte[] derive(char[] password,byte[] salt,int iterations) {
        try { PBEKeySpec spec=new PBEKeySpec(password,salt,iterations,KEY_BITS);
            byte[] result=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword(); return result;
        } catch(Exception e){throw new IllegalStateException("Password hashing unavailable",e);}
    }
}
