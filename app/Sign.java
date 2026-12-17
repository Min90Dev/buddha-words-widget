import com.android.apksig.*;
import java.io.*; import java.security.*; import java.security.cert.*; import java.util.*;
public class Sign {
  public static void main(String[] a) throws Exception {
    if (a[0].equals("verify")) {
      ApkVerifier.Result r = new ApkVerifier.Builder(new File(a[1])).build().verify();
      System.out.println("verified=" + r.isVerified() + " v1=" + r.isVerifiedUsingV1Scheme() + " v2=" + r.isVerifiedUsingV2Scheme());
      for (Object e : r.getErrors()) System.out.println("ERR " + e);
      for (Object e : r.getWarnings()) System.out.println("WARN " + e);
      return;
    }
    KeyStore ks = KeyStore.getInstance("PKCS12"); char[] pw = a[2].toCharArray();
    try (InputStream in = new FileInputStream(a[1])) { ks.load(in, pw); }
    PrivateKey k = (PrivateKey) ks.getKey("maeum", pw);
    X509Certificate c = (X509Certificate) ks.getCertificate("maeum");
    ApkSigner.SignerConfig sc = new ApkSigner.SignerConfig.Builder("maeum", k, Collections.singletonList(c)).build();
    new ApkSigner.Builder(Collections.singletonList(sc)).setInputApk(new File(a[3])).setOutputApk(new File(a[4]))
      .setMinSdkVersion(24).setV1SigningEnabled(false).setV2SigningEnabled(true).build().sign();
    System.out.println("signed " + a[4]);
  }
}
