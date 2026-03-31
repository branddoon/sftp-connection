package com.sftp.connection.sftp_connection.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "sftp")
public class SftpProperties {
  private String host;
  private int port = 22;
  private String username;
  private String password;
  private String privateKeyPath;
  private String privateKeyPassphrase;
  private String remoteBasePath;
  private int connectionTimeout = 10000;
  private int sessionTimeout = 30000;
}
