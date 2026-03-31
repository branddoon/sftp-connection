package com.sftp.connection.sftp_connection.config;

import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.sftp.connection.sftp_connection.properties.SftpProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.util.Properties;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class SftpConfig {

  private final SftpProperties props;
  private final ResourceLoader resourceLoader;

  @Bean
  public JSch jSch() throws Exception {
    JSch jsch = new JSch();

    // ── Configurar clave privada RSA-2048 ──────────────────────
    if (StringUtils.hasText(props.getPrivateKeyPath())) {
      try (InputStream keyStream = resourceLoader
      .getResource(props.getPrivateKeyPath())
      .getInputStream()) {

        byte[] keyBytes = keyStream.readAllBytes();
        byte[] passphrase = StringUtils.hasText(props.getPrivateKeyPassphrase())
        ? props.getPrivateKeyPassphrase().getBytes()
        : null;

        jsch.addIdentity("sftp-key", keyBytes, null, passphrase);
        log.info("Clave privada RSA cargada correctamente");
      }
    }

    return jsch;
  }

  /**
   * Crea y abre una sesión SSH con los parámetros configurados.
   * El llamador es responsable de cerrar la sesión.
   */
  public Session createSession(JSch jsch) throws Exception {
    Session session = jsch.getSession(props.getUsername(), props.getHost(), props.getPort());

    // Autenticación por contraseña como fallback
    if (StringUtils.hasText(props.getPassword())) {
      session.setPassword(props.getPassword());
    }

    // Algoritmos SSH v2 con RSA-2048
    Properties config = new Properties();
    config.put("StrictHostKeyChecking", "no");           // En producción: usar known_hosts
    config.put("PreferredAuthentications", "publickey,password");
    config.put("server_host_key", "ssh-rsa,rsa-sha2-256,rsa-sha2-512");
    config.put("kex", "diffie-hellman-group14-sha256,diffie-hellman-group16-sha512");
    config.put("cipher.c2s", "aes128-ctr,aes256-ctr,aes128-gcm@openssh.com,aes256-gcm@openssh.com");
    config.put("cipher.s2c", "aes128-ctr,aes256-ctr,aes128-gcm@openssh.com,aes256-gcm@openssh.com");
    config.put("mac.c2s", "hmac-sha2-256,hmac-sha2-512");
    config.put("mac.s2c", "hmac-sha2-256,hmac-sha2-512");
    session.setConfig(config);

    session.connect(props.getConnectionTimeout());
    return session;
  }
}