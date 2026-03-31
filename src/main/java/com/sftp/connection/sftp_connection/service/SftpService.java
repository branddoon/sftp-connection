package com.sftp.connection.sftp_connection.service;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.sftp.connection.sftp_connection.config.SftpConfig;
import com.sftp.connection.sftp_connection.properties.SftpProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Vector;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
public class SftpService {

  private final JSch jSch;
  private final SftpConfig sftpConfig;
  private final SftpProperties props;

  // ─────────────────────────────────────────────────────────────
  // API pública
  // ─────────────────────────────────────────────────────────────

  /** Sube un archivo al servidor SFTP */
  public void upload(String remoteFileName, InputStream inputStream) {
    withChannel(channel -> {
      try {
        String remotePath = props.getRemoteBasePath() + "/" + remoteFileName;
        channel.put(inputStream, remotePath);
        log.info("Archivo subido: {}", remotePath);
      } catch (Exception e) {
        throw new RuntimeException("Error subiendo archivo: " + remoteFileName, e);
      }
    });
  }

  /** Descarga un archivo del servidor SFTP */
  public void download(String remoteFileName, OutputStream outputStream) {
    withChannel(channel -> {
      try {
        String remotePath = props.getRemoteBasePath() + "/" + remoteFileName;
        channel.get(remotePath, outputStream);
        log.info("Archivo descargado: {}", remotePath);
      } catch (Exception e) {
        throw new RuntimeException("Error descargando archivo: " + remoteFileName, e);
      }
    });
  }

  /** Lista archivos en el directorio remoto */
  public List<String> listFiles(String remoteDir) {
    final List<String> files = new java.util.ArrayList<>();
    withChannel(channel -> {
      try {
        String path = props.getRemoteBasePath() + "/" + remoteDir;
        @SuppressWarnings("unchecked")
        Vector<ChannelSftp.LsEntry> entries = channel.ls(path);
        entries.stream()
        .filter(e -> !e.getAttrs().isDir())
        .map(ChannelSftp.LsEntry::getFilename)
        .forEach(files::add);
      } catch (Exception e) {
        throw new RuntimeException("Error listando directorio: " + remoteDir, e);
      }
    });
    return files;
  }

  /** Elimina un archivo remoto */
  public void delete(String remoteFileName) {
    withChannel(channel -> {
      try {
        String remotePath = props.getRemoteBasePath() + "/" + remoteFileName;
        channel.rm(remotePath);
        log.info("Archivo eliminado: {}", remotePath);
      } catch (Exception e) {
        throw new RuntimeException("Error eliminando archivo: " + remoteFileName, e);
      }
    });
  }

  // ─────────────────────────────────────────────────────────────
  // Gestión de sesión y canal
  // ─────────────────────────────────────────────────────────────

  /**
   * Patrón template: abre sesión + canal, ejecuta operación, cierra todo.
   */
  private void withChannel(Consumer<ChannelSftp> operation) {
    Session session = null;
    ChannelSftp channel = null;
    try {
      session = sftpConfig.createSession(jSch);
      channel = (ChannelSftp) session.openChannel("sftp");
      channel.connect(props.getSessionTimeout());
      operation.accept(channel);
    } catch (Exception e) {
      log.error("Error en operación SFTP: {}", e.getMessage(), e);
      throw new RuntimeException("Operación SFTP fallida", e);
    } finally {
      if (channel != null && channel.isConnected()) channel.disconnect();
      if (session != null && session.isConnected()) session.disconnect();
    }
  }
}
