package com.sftp.connection.sftp_connection.controller;

import com.sftp.connection.sftp_connection.service.SftpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/sftp")
@RequiredArgsConstructor
public class SftpController {

  private final SftpService sftpService;

  @PostMapping("/upload")
  public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
    sftpService.upload(file.getOriginalFilename(), file.getInputStream());
    return ResponseEntity.ok("Archivo subido: " + file.getOriginalFilename());
  }

  @GetMapping("/download/{filename}")
  public void download(@PathVariable String filename, HttpServletResponse response) throws IOException {
    response.setHeader("Content-Disposition", "attachment; filename=" + filename);
    sftpService.download(filename, response.getOutputStream());
  }

  @GetMapping("/list")
  public ResponseEntity<List<String>> list(@RequestParam(defaultValue = "") String dir) {
    return ResponseEntity.ok(sftpService.listFiles(dir));
  }

  @DeleteMapping("/{filename}")
  public ResponseEntity<String> delete(@PathVariable String filename) {
    sftpService.delete(filename);
    return ResponseEntity.ok("Eliminado: " + filename);
  }
}