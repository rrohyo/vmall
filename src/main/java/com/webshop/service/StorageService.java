package com.webshop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*; import java.time.LocalDate; import java.util.UUID;

@Service @RequiredArgsConstructor
public class StorageService {
    @Value("${file.upload-dir}") private String uploadDir;

    public String save(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) return null;
        String ymd = LocalDate.now().toString();
        Path dir = Paths.get(uploadDir, ymd);
        Files.createDirectories(dir);
        String ext = getExt(file.getOriginalFilename());
        String name = UUID.randomUUID() + (ext != null ? "." + ext : "");
        Path target = dir.resolve(name);
        file.transferTo(target.toFile());
        return "/uploads/" + ymd + "/" + name;
    }

    private String getExt(String fn){
        if (fn==null) return null;
        int i = fn.lastIndexOf('.');
        return (i>0 && i<fn.length()-1) ? fn.substring(i+1) : null;
    }
}
