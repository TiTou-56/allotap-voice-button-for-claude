import com.android.apksig.ApkSigner;
import com.android.apksig.ApkVerifier;
import java.io.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.List;

/** Signs an APK, then checks the signature. Args: keystore alias in.apk out.apk (password in KS_PASS). */
public class Sign {
    public static void main(String[] a) throws Exception {
        char[] pass = System.getenv("KS_PASS").toCharArray();
        KeyStore ks = KeyStore.getInstance("PKCS12");
        try (InputStream in = new FileInputStream(a[0])) { ks.load(in, pass); }
        ApkSigner.SignerConfig signer = new ApkSigner.SignerConfig.Builder("cert",
                (PrivateKey) ks.getKey(a[1], pass), List.of((X509Certificate) ks.getCertificate(a[1]))).build();
        new ApkSigner.Builder(List.of(signer)).setInputApk(new File(a[2])).setOutputApk(new File(a[3]))
                .setMinSdkVersion(29).setV1SigningEnabled(false).setV2SigningEnabled(true)
                .setV3SigningEnabled(true).build().sign();
        if (!new ApkVerifier.Builder(new File(a[3])).build().verify().isVerified())
            throw new IllegalStateException("Bad signature");
        System.out.println("Built " + a[3]);
    }
}
