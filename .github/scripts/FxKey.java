import java.io.File;
import java.security.Key;
import java.security.KeyStore;
import java.util.Collections;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Prints the key that unlocks the app's protected media (the intro animation).
 * It is derived from the owner's signing private key, so it can only be made where that key is
 * available (the CI secret), and it never appears in this public repository.
 *
 * Usage: java FxKey.java <keystore> <store password> [key password]
 */
public class FxKey {
    public static void main(String[] a) throws Exception {
        char[] sp = a[1].toCharArray();
        char[] kp = (a.length > 2 && !a[2].isEmpty() ? a[2] : a[1]).toCharArray();
        KeyStore ks = KeyStore.getInstance(new File(a[0]), sp);
        for (String alias : Collections.list(ks.aliases())) {
            if (!ks.isKeyEntry(alias)) continue;
            Key k = ks.getKey(alias, kp);
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(k.getEncoded(), "HmacSHA256"));
            byte[] out = mac.doFinal("nox-fx-v1".getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : out) sb.append(String.format("%02x", b));
            System.out.print(sb);
            return;
        }
        throw new IllegalStateException("no private key in keystore");
    }
}
