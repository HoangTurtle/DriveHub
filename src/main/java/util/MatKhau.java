package util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MatKhau {
    public static final int VONG_LAP = 600000;
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private MatKhau() {
    }

    public static boolean khop(char[] matKhau, byte[] salt, int soVongLap, byte[] bamDaLuu)
            throws GeneralSecurityException {
        byte[] bam = null;
        try {
            bam = bam(matKhau, salt, soVongLap);
            return MessageDigest.isEqual(bam, bamDaLuu);
        } finally {
            if (bam != null) {
                Arrays.fill(bam, (byte) 0);
            }
        }
    }

    public static byte[] taoSalt() {
        byte[] salt = new byte[16];
        NGAU_NHIEN.nextBytes(salt);
        return salt;
    }

    public static byte[] bam(char[] matKhau, byte[] salt, int soVongLap) throws GeneralSecurityException {
        PBEKeySpec thongSo = new PBEKeySpec(matKhau, salt, soVongLap, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(thongSo).getEncoded();
        } finally {
            thongSo.clearPassword();
        }
    }
}
