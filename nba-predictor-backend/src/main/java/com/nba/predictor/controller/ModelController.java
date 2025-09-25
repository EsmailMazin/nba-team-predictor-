// Type your ModelController class here

package com.nba.predictor.controller;

import org.springframework.web.bind.annotation.*;

import org.springframework.http.ResponseEntity;

import java.io.File;

import java.time.LocalDateTime;

import java.util.*;
import java.util.Date;

@RestController

@RequestMapping("/api/model")

@CrossOrigin(origins = "*")
public class ModelController {

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getModelStatus() {
        Map<String, Object> status = new HashMap<>();
        
        // Check if the Python model file exists
        File modelFile = new File("ultra_accurate_predictor.py");
        boolean modelExists = modelFile.exists();
        
        status.put("modelAvailable", modelExists);
        status.put("modelPath", modelFile.getAbsolutePath());
        status.put("timestamp", LocalDateTime.now());
        status.put("status", modelExists ? "READY" : "MODEL_NOT_FOUND");
        
        if (modelExists) {
            status.put("modelSize", modelFile.length());
            status.put("lastModified", new Date(modelFile.lastModified()));
        }
        
        return ResponseEntity.ok(status);
    }
}