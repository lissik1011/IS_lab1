package ru.itmo.bookcreature.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@ApplicationScoped
public class Accounts {
    @PersistenceContext(unitName = "bookCreaturePU")
    private EntityManager em;
    private static final int ITERATIONS = 210000;

    private String hash(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
        try {
            return Base64.getEncoder().encodeToString(
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }

    @Transactional
    public boolean register(String name, String password) {
        if (name == null || !name.matches("[A-Za-z0-9_]{3,32}"))
            throw new IllegalArgumentException("Логин: 3–32 латинские буквы, цифры или подчёркивания");
        if (password == null || password.length() < 8 || password.length() > 128)
            throw new IllegalArgumentException("Пароль: от 8 до 128 символов");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return em.createNativeQuery("insert into book_app_user(username,salt,password_hash) values "
                                    + "(?1,?2,?3) on conflict (username) do nothing")
                   .setParameter(1, name)
                   .setParameter(2, Base64.getEncoder().encodeToString(salt))
                   .setParameter(3, hash(password, salt))
                   .executeUpdate()
            == 1;
    }

    public boolean authenticate(String name, String password) {
        if (name == null || password == null || name.length() > 32 || password.length() > 128)
            return false;
        var rows = em.createNativeQuery("select salt,password_hash from book_app_user where username=?1")
                       .setParameter(1, name)
                       .getResultList();
        if (rows.isEmpty())
            return false;
        Object[] row = (Object[]) rows.get(0);
        byte[] salt = Base64.getDecoder().decode((String) row[0]);
        return MessageDigest.isEqual(
            Base64.getDecoder().decode((String) row[1]), Base64.getDecoder().decode(hash(password, salt)));
    }
}
